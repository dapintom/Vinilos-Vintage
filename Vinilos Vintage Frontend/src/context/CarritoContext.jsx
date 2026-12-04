import React, { createContext, useContext, useState, useEffect } from 'react';
const C = createContext();
export const useCarrito = () => useContext(C);
export function CarritoProvider({
  children
}) {
  const [items, set] = useState(() => {
    try {
      const data = JSON.parse(localStorage.getItem('vv-carrito') || '[]');
      return Array.isArray(data) ? data.filter(i => Number.isInteger(i.cantidad) && i.cantidad > 0) : [];
    } catch {
      return [];
    }
  });
  useEffect(() => {
    localStorage.setItem('vv-carrito', JSON.stringify(items));
  }, [items]);
  function sync(productos) {
    set(old => old.map(i => {
      const p = productos.find(p => p.id === i.id);
      return p ? {
        ...p,
        cantidad: i.cantidad
      } : {
        ...i,
        stock: 0
      };
    }));
  }
  function add(p) {
    if (!Number.isInteger(p.stock) || p.stock <= 0) return;
    set(old => {
      const x = old.find(i => i.id === p.id);
      return x ? old.map(i => i.id === p.id ? {
        ...p,
        cantidad: i.cantidad < p.stock ? i.cantidad + 1 : i.cantidad
      } : i) : [...old, {
        ...p,
        cantidad: 1
      }];
    });
  }
  function qty(id, n) {
    if (!Number.isInteger(n) || n < 0) return;
    set(old => n === 0 ? old.filter(i => i.id !== id) : old.map(i => i.id === id && (n <= i.stock || n < i.cantidad) ? {
      ...i,
      cantidad: n
    } : i));
  }
  return <C.Provider value={{
    items,
    add,
    qty,
    sync,
    clear: () => set([])
  }}>{children}</C.Provider>;
}
