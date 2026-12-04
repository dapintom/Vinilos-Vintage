package com.vinilosvintage.service;

import com.vinilosvintage.entity.*;
import com.vinilosvintage.dto.*;
import com.vinilosvintage.repository.*;
import com.vinilosvintage.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class OrdenService {
    private final OrdenRepository repo;
    private final ProductoRepository productos;
    private final ClienteRepository clientes;
    private final DetalleOrdenRepository detalles;
    private final PagoRepository pagos;
    private final MetodoPagoRepository metodos;
    public List<Orden> listar() {
        return repo.findAll();
    }

    public Orden buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public Orden guardar(Orden x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    public record Item(Long productoId, Integer cantidad) {
    }

    public record Compra(Cliente cliente, Long metodoPagoId, String ultimosCuatroDigitos, List<Item> items) {
    }

    public record Resultado(Orden orden, List<DetalleOrden> detalles, Pago pago) {
    }

    @Transactional
    public Resultado comprar(Compra c) {
        if (c == null || c.cliente() == null || c.cliente().getNombre() == null || c.cliente().getNombre().isBlank() || c.cliente().getCorreo() == null || c.cliente().getCorreo().isBlank() || c.items() == null || c.items().isEmpty() || c.metodoPagoId() == null) throw new BadRequestException("Compra incompleta");
        if (c.ultimosCuatroDigitos() == null || !c.ultimosCuatroDigitos().matches("[0-9]{4}")) throw new BadRequestException("Tarjeta ficticia inválida");
        MetodoPago m = metodos.findById(c.metodoPagoId()).orElseThrow(() -> new BadRequestException("Método inválido"));
        Map<Long, Integer> cantidades = new TreeMap<>();
        for (Item i : c.items()) {
            if (i.productoId() == null || i.cantidad() == null || i.cantidad()<1 || i.cantidad()> 1000) throw new BadRequestException("Cantidad inválida");
            cantidades.merge(i.productoId(), i.cantidad(), Math::addExact);
        }
        List<DetalleOrden> ds = new ArrayList<>();
        int total = 0;
        for (var e : cantidades.entrySet()) {
            Producto p = productos.bloquear(e.getKey()).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
            if (p.getStock()<e.getValue()) throw new ConflictException("Stock insuficiente: " + p.getTitulo());
            DetalleOrden d = new DetalleOrden();
            d.setProducto(p);
            d.setTitulo(p.getTitulo());
            d.setFormato(p.getCategoria().getNombre());
            d.setCantidad(e.getValue());
            d.setPrecioUnitario(p.getPrecio());
            d.setSubtotal(Math.multiplyExact(p.getPrecio(), e.getValue()));
            total = Math.addExact(total, d.getSubtotal());
            ds.add(d);
            p.setStock(p.getStock() - e.getValue());
        }
        Cliente cliente = c.cliente();
        cliente.setId(null);
        clientes.save(cliente);
        Orden o = new Orden();
        o.setCliente(cliente);
        o.setFecha(java.time.LocalDateTime.now());
        o.setTotal(total);
        o.setEstado("PAGADA");
        repo.save(o);
        for (DetalleOrden d : ds) d.setOrden(o);
        detalles.saveAll(ds);
        Pago pago = new Pago();
        pago.setOrden(o);
        pago.setMetodoPago(m);
        pago.setMonto(total);
        pago.setEstado("APROBADO");
        pago.setUltimosCuatroDigitos(c.ultimosCuatroDigitos());
        pagos.save(pago);
        return new Resultado(o, ds, pago);
    }

    @Transactional
    public ResultadoCompraDTO comprarDTO(CompraDTO c) {
        if (c == null) throw new BadRequestException("Compra incompleta");
        Resultado r = comprar(new Compra(c.cliente() == null ? null : c.cliente().entidad(), c.metodoPagoId(), c.ultimosCuatroDigitos(), c.items() == null ? null : c.items().stream().map(i -> {
            if (i == null) throw new BadRequestException("Item inválido");
            return new Item(i.productoId(), i.cantidad());
        }).toList()));
        return new ResultadoCompraDTO(OrdenDTO.desde(r.orden()), r.detalles().stream().map(DetalleOrdenDTO::desde).toList(), PagoDTO.desde(r.pago()));
    }

}
