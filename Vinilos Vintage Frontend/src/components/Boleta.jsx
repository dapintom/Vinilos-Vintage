import React from 'react';

const money = n => new Intl.NumberFormat('es-CL', {
  style: 'currency',
  currency: 'CLP'
}).format(n);
export default function Boleta({
  orden,
  detalles,
  pago
}) {
  const print = () => {
    const el = document.getElementById(`boleta-${orden.id}`);
    el.classList.add('boleta-imprimir');
    const hidden = [];
    for (let node = el; node.parentElement && node !== document.body; node = node.parentElement) {
      for (const sibling of node.parentElement.children) if (sibling !== node) {
        sibling.classList.add('boleta-ocultar');
        hidden.push(sibling);
      }
    }
    document.body.classList.add('imprimiendo-boleta');
    try {
      window.print();
    } finally {
      hidden.forEach(node => node.classList.remove('boleta-ocultar'));
      el.classList.remove('boleta-imprimir');
      document.body.classList.remove('imprimiendo-boleta');
    }
  };
  return <section className="boleta-wrap">
    <article className="boleta" id={`boleta-${orden.id}`}>
      <header className="boleta-header"><svg viewBox="0 0 80 80" width="76" height="76" role="img" aria-label="Logo Vinilos Vintage"><circle cx="40" cy="40" r="37" fill="#173e32" /><g fill="none" stroke="#9bc5a9" strokeWidth="1.5"><circle cx="40" cy="40" r="29" /><circle cx="40" cy="40" r="24" /><circle cx="40" cy="40" r="19" /></g><circle cx="40" cy="40" r="12" fill="#bde1c4" /><circle cx="40" cy="40" r="3" fill="#173e32" /></svg><div><h2>VINILOS VINTAGE</h2></div></header>
      <div className="boleta-meta"><h3>Boleta Nº {String(orden.id).padStart(6, '0')}</h3><p>Fecha: {new Date(orden.fecha).toLocaleString('es-CL')}</p><p>Cliente: {orden.cliente.nombre}</p><p>Correo: {orden.cliente.correo}</p><p>Dirección: {orden.cliente.direccion}</p><p>Pago: {pago.metodoPago.nombre} · {pago.estado}</p>{pago.ultimosCuatroDigitos && <p>Tarjeta: **** **** **** {pago.ultimosCuatroDigitos}</p>}</div>
      <table><thead><tr><th>Producto / formato</th><th>Cant.</th><th>Unitario</th><th>Subtotal</th></tr></thead><tbody>{detalles.map(d => <tr key={d.id}><td>{d.titulo}<small>{d.formato}</small></td><td>{d.cantidad}</td><td>{money(d.precioUnitario)}</td><td>{money(d.subtotal)}</td></tr>)}</tbody></table>
      <div className="boleta-total">TOTAL <strong>{money(orden.total)}</strong></div><footer className="boleta-pie">¡Gracias por tu compra!<small>Comprobante simulado · Sin validez tributaria ante el SII.</small></footer>
    </article>
    <div className="d-flex flex-wrap gap-2 mt-3"><button type="button" className="btn btn-success" onClick={print}><i className="bi bi-printer" /> Imprimir boleta</button><button type="button" className="btn btn-outline-success" onClick={print}><i className="bi bi-file-earmark-pdf" /> Guardar boleta como PDF</button></div><small className="text-muted">Para guardar como PDF, selecciona «Guardar como PDF» en el destino de impresión.</small>
  </section>;
}
