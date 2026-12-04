import React, { useEffect, useRef, useState } from 'react';

export default function AgregarCarrito({ product, items, add, onError }) {
  const [estado, setEstado] = useState('normal');
  const timer = useRef(null);
  const ocupado = useRef(false);
  const activo = useRef(true);
  const cantidad = items.find(i => i.id === product.id)?.cantidad || 0;
  useEffect(() => {
    activo.current = true;
    return () => { activo.current = false; clearTimeout(timer.current); };
  }, []);

  async function agregar() {
    if (ocupado.current) return;
    ocupado.current = true;
    clearTimeout(timer.current);
    setEstado('cargando');
    try {
      await add(product);
      if (!activo.current) return;
      setEstado('agregado');
      timer.current = setTimeout(() => setEstado('normal'), 2000);
    } catch (e) {
      if (!activo.current) return;
      setEstado('normal');
      onError?.(e.message);
    } finally {
      ocupado.current = false;
    }
  }

  const agregado = estado === 'agregado';
  const cargando = estado === 'cargando';
  return <>
    <button type="button" className={`btn btn-success vv-add-button ${agregado ? 'vv-added' : ''}`}
      disabled={cargando || agregado || cantidad >= product.stock || product.stock <= 0} onClick={agregar}>
      <i aria-hidden="true" className={`bi ${agregado ? 'bi-check-circle-fill' : cargando ? 'bi-hourglass-split' : 'bi-cart-plus'} me-2`} />
      {agregado ? '¡Agregado al carrito!' : cargando ? 'Agregando...' : product.stock <= 0 ? 'Sin stock' : cantidad >= product.stock ? 'Máximo disponible' : 'Agregar al carrito'}
    </button>
    <span className="small text-success text-center" role="status">{cantidad > 0 ? `En carrito: ${cantidad}` : ''}</span>
  </>;
}
