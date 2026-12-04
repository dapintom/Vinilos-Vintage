import AgregarCarrito from './AgregarCarrito';
import React, { useEffect, useRef, useState } from 'react';
import { imagenProducto } from '../utils/imagenes';
export const isAlbum = p => ['Vinilo', 'CD', 'Casete'].includes(p.categoria?.nombre);
export default function AlbumDetail({
  product: p,
  items,
  close,
  addProduct,
  money,
  openReviews
}) {
  const dialog = useRef(null),
    [message, setMessage] = useState('');
  useEffect(() => {
    const el = dialog.current;
    el.showModal();
    return () => el.close();
  }, []);
  const count = items.find(i => i.id === p.id)?.cantidad || 0;
  return <dialog ref={dialog} className="album-dialog" onCancel={e => {
    e.preventDefault();
    close();
  }} onClick={e => {
    if (e.target === dialog.current) close();
  }} aria-labelledby="album-title"><div className="album-inner"><button className="btn-close album-close" aria-label="Cerrar" onClick={close} /><div className="album-layout"><div><img className="album-cover" src={imagenProducto(p)} alt={p.titulo} /><p className="mt-3">{p.categoria.nombre} · {p.genero?.nombre}</p><h3>{money(p.precio)}</h3><p>Stock: {p.stock} · En carrito: {count}</p><div className="d-grid gap-1"><AgregarCarrito key={p.id} product={p} items={items} add={async product => { setMessage(''); await addProduct(product); }} onError={setMessage} /></div><p role="status" className="mt-2">{message}</p></div><div><h2 id="album-title">{p.titulo}</h2><p>{p.artista.nombre} · {p.anio}</p><p>Formato: {p.categoria.nombre}</p><p>Género: {p.genero?.nombre}</p><button className="btn btn-outline-success" onClick={() => { close(); openReviews(p); }}>Ver reseñas</button></div></div></div></dialog>;
}
