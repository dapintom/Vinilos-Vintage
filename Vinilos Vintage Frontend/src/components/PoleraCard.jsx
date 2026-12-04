import AgregarCarrito from './AgregarCarrito';
import React, {useState} from 'react';
import {imagenProducto} from '../utils/imagenes';
export function variante(p) {
 const parts = p.titulo.split(' - ');
 const talla = /^(S|M|L|XL)$/i.test(parts.at(-1)) ? parts.pop().toUpperCase() : '';
 const color = /^(negro|negra|blanco|blanca|rojo vino|burdeo|vino)$/i.test(parts.at(-1)) ? parts.pop() : '';
 return {nombre:parts.join(' - '), talla, color};
}
export function gruposPoleras(products) {
 const groups = new Map();
 for(const p of products) {const key = p.artista?.id + '|' + variante(p).nombre; if(!groups.has(key)) groups.set(key, []); groups.get(key).push(p);}
 return [...groups.entries()];
}
export default function PoleraCard({products,items,money,add,reviews,onError}) {
 const colors = [...new Set(products.map(p=>variante(p).color))];
 const [color,setColor] = useState(colors[0]);
 const [talla,setTalla] = useState('M');
 const options = products.filter(p=>variante(p).color === (colors.includes(color)?color:colors[0]));
 const p = options.find(p=>variante(p).talla===talla) || options[0];
 const available = x => x && x.stock > (items.find(i=>i.id===x.id)?.cantidad || 0);
 return <div className="col-6 col-md-4 col-lg-3"><article className="card h-100 shadow-sm"><img className="card-img-top" src={imagenProducto(p)} alt={variante(p).nombre}/><div className="card-body"><small>Polera · {p.genero?.nombre}</small><h5>{variante(p).nombre}</h5><strong>{money(p.precio)}</strong>{colors.length>1 && <label className="d-block mt-2">Color<select className="form-select" value={color} onChange={e=>setColor(e.target.value)}>{colors.map(c=><option key={c} value={c}>{c || 'Sin especificar'}</option>)}</select></label>}<p className="mb-1 mt-2">Talla</p><div className="d-flex flex-wrap gap-1">{['S','M','L','XL'].map(t=>{const x=options.find(p=>variante(p).talla===t);return <button key={t} className={'btn btn-sm '+(variante(p).talla===t?'btn-success':'btn-outline-success')} disabled={!available(x)} onClick={()=>setTalla(t)}>{t}</button>})}</div><p className="mt-2">Stock: {p.stock}</p><div className="d-grid gap-2"><AgregarCarrito key={p.id} product={p} items={items} add={add} onError={onError} /><button className="btn btn-outline-success" onClick={()=>reviews(p)}>Ver reseñas</button></div></div></article></div>;
}
