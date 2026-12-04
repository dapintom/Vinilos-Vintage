import AgregarCarrito from './components/AgregarCarrito';
import PoleraCard, { gruposPoleras, variante } from './components/PoleraCard';
import { imagenProducto } from './utils/imagenes';
import AlbumDetail, { isAlbum } from './components/AlbumDetail';
import logo from './assets/logo.png';
import collage1 from './assets/collage1.webp';
import collage2 from './assets/collage2.webp';
import Admin from './components/Admin';
import Boleta from './components/Boleta';
import React, { useEffect, useState } from 'react';
import { api, BASE } from './api/api';
import { CarritoProvider, useCarrito } from './context/CarritoContext';
import { AuthProvider, useAuth } from './context/AuthContext';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import './styles.css';



const money = n => new Intl.NumberFormat('es-CL', {
  style: 'currency',
  currency: 'CLP'
}).format(n);
const blank = {
  nombre: '',
  correo: '',
  telefono: '',
  direccion: ''
};
function Shop() {
  const {
      items,
      add,
      qty,
      clear,
      sync
    } = useCarrito(),
    {
      user,
      login,
      logout
    } = useAuth();


  const [albumId, setAlbumId] = useState(null),
    [page, P] = useState('inicio'),
    [products, S] = useState([]),
    [cats, C] = useState([]),
    [genres, G] = useState([]),
    [artists, A] = useState([]),
    [methods, M] = useState([]),
    [cat, F] = useState(''),
    [genre, H] = useState(''),
    [artist, I] = useState(''),
    [search, Q] = useState(''),
    [error, E] = useState(''),
    [client, K] = useState(blank),
    [method, D] = useState(''),
    [tarjeta, setTarjeta] = useState(''),
    [cvv, setCvv] = useState(''),
    [vencimiento, setVencimiento] = useState(''),
    [result, R] = useState(null),
    [selected, V] = useState(null),
    [reviews, W] = useState([]),
    [popular, SP] = useState([]),
    [review, Y] = useState({
      nombre: '',
      comentario: '',
      calificacion: 5
    }),
    [orders, O] = useState([]),
    [detail, T] = useState(null),
    [creds, U] = useState({
      correo: '',
      clave: ''
    }),
    [busy, B] = useState(false);
  const run = async fn => {
    E('');
    try {
      await fn();
    } catch (e) {
      E(e.message);
    }
  };
  const refresh = async () => {
    const data = await api('productos');
    S(data);
    sync(data);
    return data;
  };
  const invalid = data => items.some(i => {
    const p = data.find(p => p.id === i.id);
    return !p || !Number.isInteger(i.cantidad) || i.cantidad < 1 || i.cantidad > p.stock;
  });
  const invalidCart = items.some(i => i.cantidad > i.stock);
  useEffect(() => {
    run(async () => {
      await Promise.all([refresh(), api('categorias').then(C), api('resenas').then(W), api('productos/populares').then(SP).catch(() => {}), api('generos').then(G), api('artistas').then(A), api('metodos-pago').then(x => {
        M(x);
        D(x[0]?.id || '');
      })]);
    });
  }, []);
  function go(p) {
    E('');
    P(p);
    if (['catalogo', 'carrito', 'pago', 'admin', 'stock'].includes(p)) run(refresh);
    if (p === 'inicio') {
      run(() => api('resenas').then(W));
      api('productos/populares').then(SP).catch(() => {});
    }
    if (p === 'resenas') run(() => api('resenas').then(W));
    if (p === 'ventas') run(() => api('ordenes').then(O));
  }
  async function buy(e) {
    e.preventDefault();
    if (busy) return;
    if (tarjeta.length !== 16 || cvv.length !== 3 || !(/^(0[1-9]|1[0-2])[0-9]{2}$/.test(vencimiento) && (2000 + Number(vencimiento.slice(2)))*12 + Number(vencimiento.slice(0,2)) >= new Date().getFullYear()*12 + new Date().getMonth()+1)) { E('Completa los datos ficticios de pago.'); return; }
    B(true);
    await run(async () => {
      const data = await refresh();
      if (invalid(data)) {
        P('carrito');
        throw Error('El stock cambió. Ajusta las cantidades antes de comprar.');
      }
      if (items.some(i => data.find(p => p.id === i.id).precio !== i.precio)) {
        throw Error('Los precios cambiaron. Revisa el total actualizado y confirma nuevamente.');
      }
      let x;
      try {
        x = await api('ordenes', 'POST', {
          cliente: client,
          metodoPagoId: Number(method),
          ultimosCuatroDigitos: tarjeta.slice(-4),
          items: items.map(i => ({
            productoId: i.id,
            cantidad: i.cantidad
          }))
        });
      } catch (e) {
        await refresh().catch(() => {});
        throw e;
      }
      R(x);
      setTarjeta('');
      setCvv('');
      setVencimiento('');
      clear();
      P('confirmacion');
      await refresh().catch(() => {});
    });
    B(false);
  }


  const changeQuantity = (item, n) => run(async () => {
    if (!Number.isInteger(n) || n < 0) return;
    if (n > item.cantidad) {
      const data = await refresh();
      const actual = data.find(p => p.id === item.id);
      if (!actual || n > actual.stock) throw Error('No hay suficientes unidades disponibles');
    }
    qty(item.id, n);
  });



  const addAlbum = async p => {
    const data = await refresh();
    const actual = data.find(i => i.id === p.id);
    if (!actual || actual.stock <= 0 || items.some(i => i.id === p.id && i.cantidad >= actual.stock)) throw Error('No hay más unidades disponibles');
    add(actual);
  };
  const album = products.find(p => p.id === albumId);
  const total = items.reduce((n, i) => n + i.precio * i.cantidad, 0);
  const catalog = (category = "", query = "") => {
    F(String(cats.find(c => c.nombre === category)?.id || ""));
    H("");
    I("");
    Q(query);
    go("catalogo");
    window.scrollTo(0, 0);
  };


  const button = (p, label) => <button className="btn btn-outline-success" onClick={() => go(p)}>{label}</button>;
  const field = (obj, set, key, type = 'text') => <input required className="form-control mb-2" type={type} placeholder={key} aria-label={key} value={obj[key]} onChange={e => set({
    ...obj,
    [key]: e.target.value
  })} />;


  const select = (values, value, set, label) => <select className="form-select" value={value} onChange={e => set(e.target.value)}><option value="">{label}</option>{values.map(x => <option key={x.id} value={x.id}>{x.nombre}</option>)}</select>;
  return <><nav className="vv-nav p-3"><div className="container"><button className="brand-logo" onClick={() => go('inicio')}><img src={logo} alt="Vinilos Vintage" /><small>EST. 2026</small></button><div className="vv-links">{button('inicio', 'Inicio')}<button onClick={() => catalog()}>Catálogo</button>{['Vinilo', 'CD', 'Casete', 'Polera'].map(c => <button key={c} onClick={() => catalog(c)}>{c === 'CD' ? c : c + 's'}</button>)}{button('resenas', 'Reseñas')}</div><div className="vv-tools"><form className="search-box" onSubmit={e => {
            e.preventDefault();
            catalog('', search);
          }}><input aria-label="Buscar" placeholder="Busca tu artista, álbum o producto favorito..." value={search} onChange={e => Q(e.target.value)} /><button className="btn btn-outline-success" aria-label="Buscar"><i className="bi bi-search" /></button></form><button type="button" className={`vv-cart-icon ${page === 'carrito' ? 'is-active' : ''}`} onClick={() => go('carrito')} aria-label={`Carrito: ${items.reduce((n, i) => n + i.cantidad, 0)} unidades`} aria-current={page === 'carrito' ? 'page' : undefined}><i className="bi bi-cart3" aria-hidden="true" /><span className="vv-cart-count" aria-live="polite">{items.reduce((n, i) => n + i.cantidad, 0)}</span></button>{user ? <>{button('ventas', 'Ventas')}{user.rol === 'ADMIN' && <>{button('stock', 'Stock')}{button('admin', 'Administración')}</>}<span>{user.rol}</span><button className="btn btn-success" onClick={() => run(async () => {
              await logout();
              go('catalogo');
            })}>Cerrar sesión</button></> : button('login', 'Login')}</div></div></nav><main className="container py-4">{error && <div role="alert" className="alert alert-danger">{error}</div>}{page === 'inicio' && <Home products={products} reviews={reviews} popular={popular} catalog={catalog} go={go} openAlbum={p => setAlbumId(p.id)} />}{page === 'catalogo' && <><h2>Explora el catálogo</h2><div className="row g-2 mb-4"><div className="col-md"><input className="form-control" placeholder="Buscar producto o artista" value={search} onChange={e => Q(e.target.value)} /></div><div className="col-md">{select(cats, cat, F, 'Todas las categorías')}</div><div className="col-md">{select(genres, genre, H, 'Todos los géneros')}</div><div className="col-md">{select(artists, artist, I, 'Todos los artistas')}</div></div><div className="row g-3">{!products.some(p => (!cat || p.categoria.id == cat) && (!genre || p.genero.id == genre) && (!artist || p.artista.id == artist) && (p.titulo + ' ' + p.artista.nombre).toLowerCase().includes(search.toLowerCase())) && <p>Producto no disponible</p>}{gruposPoleras(products.filter(p => (!cat || p.categoria.id == cat) && (!genre || p.genero.id == genre) && (!artist || p.artista.id == artist) && (p.titulo + ' ' + p.artista.nombre).toLowerCase().includes(search.toLowerCase())).filter(p=>p.categoria.nombre === "Polera")).map(([key, variants]) => <PoleraCard key={key} products={variants} items={items} money={money} add={addAlbum} onError={E} reviews={p=>run(async()=>{V(p);W(await api("resenas/producto/"+p.id));P("detalle");})}/>)}{products.filter(p => (!cat || p.categoria.id == cat) && (!genre || p.genero.id == genre) && (!artist || p.artista.id == artist) && (p.titulo + ' ' + p.artista.nombre).toLowerCase().includes(search.toLowerCase())).filter(p=>p.categoria.nombre !== "Polera").map(p => <div className="col-6 col-md-4 col-lg-3" key={p.id}><article className="card h-100 shadow-sm">{isAlbum(p) ? <button className="album-image-button" onClick={() => setAlbumId(p.id)} aria-label={"Ver detalle de " + p.titulo}><img className="card-img-top" src={imagenProducto(p)} alt={p.titulo} /><span>Ver detalle del álbum</span></button> : <img className="card-img-top" src={imagenProducto(p)} alt={p.titulo} />}<div className="card-body"><small>{p.categoria.nombre} · {p.genero.nombre}</small><h5>{p.titulo}</h5><p>{p.artista.nombre}{p.anio ? ` · ${p.anio}` : ''}</p><strong>{money(p.precio)}</strong><p>Stock: {p.stock} <span className={`badge ${p.stock <= 0 ? 'bg-danger' : p.stock <= 5 ? 'bg-warning text-dark' : 'bg-success'}`}>{p.stock <= 0 ? 'Sin stock' : p.stock <= 5 ? 'Últimas unidades' : 'Disponible'}</span></p><div className="d-grid gap-2 mt-2"><AgregarCarrito product={p} items={items} add={addAlbum} onError={E} /><button className="btn btn-outline-success" onClick={() => run(async () => {
                    V(p);
                    W(await api('resenas/producto/' + p.id));
                    P('detalle');
                  })}>Ver reseñas</button></div></div></article></div>)}</div></>}{page === 'resenas' && <><h2>Reseñas de clientes</h2><ReviewList reviews={reviews} /></>}{page === 'detalle' && selected && <><h2>{selected.titulo}</h2><img width="180" src={imagenProducto(selected)} /><h3>Reseñas</h3><ReviewList reviews={reviews} /><form onSubmit={e => {
          e.preventDefault();
          run(async () => {
            await api('resenas', 'POST', {
              ...review,
              producto: {
                id: selected.id
              }
            });
            W(await api('resenas/producto/' + selected.id));
            Y({
              nombre: '',
              comentario: '',
              calificacion: 5
            });
          });
        }}>{field(review, Y, 'nombre')}{field(review, Y, 'comentario')}<div className="mb-2" aria-label="Calificación">{[1, 2, 3, 4, 5].map(n => <button type="button" key={n} className={'review-star ' + (n <= review.calificacion ? 'filled' : '')} aria-label={n + ' estrellas'} aria-pressed={n === review.calificacion} onClick={() => Y({
              ...review,
              calificacion: n
            })}>★</button>)}</div><button className="btn btn-success">Publicar reseña</button></form></>}{page === 'carrito' && <><h2>Tu carrito</h2><div className="d-flex gap-2 mb-3">{button('catalogo', 'Seguir comprando')}{items.length > 0 && <button className="btn btn-outline-danger" onClick={() => {
            if (window.confirm('¿Vaciar carrito?')) clear();
          }}>Vaciar carrito</button>}</div><PurchaseSummary items={items} change={changeQuantity} />{items.length > 0 && <button className="btn btn-success mt-3" disabled={invalidCart || busy} onClick={() => run(async () => {
          const data = await refresh();
          if (invalid(data)) throw Error('Ajusta las cantidades al stock disponible');
          P('pago');
        })}>Continuar compra</button>}</>}{page === 'pago' && <form onSubmit={buy}><h2>Datos de compra</h2><PurchaseSummary items={items} change={changeQuantity} disabled={busy} /><button type="button" className="btn btn-outline-success my-3" onClick={() => go('carrito')} disabled={busy}>Volver al carrito</button>{field(client, K, 'nombre')}{field(client, K, 'correo', 'email')}{field(client, K, 'telefono')}{field(client, K, 'direccion')}<fieldset className="vv-payment" disabled={busy}><legend>Método de pago</legend><div className="vv-payment-grid">{methods.map(x => {
              const credit = x.nombre.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase().includes("credito");
              return <label key={x.id} className={`vv-payment-card ${credit ? "credit" : "debit"} ${String(method) === String(x.id) ? "selected" : ""}`}><input type="radio" name="metodoPago" required value={x.id} checked={String(method) === String(x.id)} onChange={e => D(e.target.value)} /><span className="vv-payment-art" aria-hidden="true"><i className={credit ? "bi bi-credit-card-2-back" : "bi bi-credit-card"} /><i className="bi bi-sim" /></span><strong>{x.nombre}</strong>{String(method) === String(x.id) && <i className="bi bi-check-circle-fill vv-payment-check" aria-hidden="true" />}</label>;
            })}</div><p className="small mt-2">Pago de prueba: utiliza únicamente números ficticios, nunca datos reales.</p><div className="row g-3 mb-3"><div className="col-md-6"><label htmlFor="tarjeta-demo" className="form-label">Número de tarjeta ficticia</label><input id="tarjeta-demo" className="form-control" inputMode="numeric" autoComplete="off" required value={tarjeta.replace(/(.{4})(?=.)/g, '$1 ')} onChange={e => setTarjeta(e.target.value.replace(/[^0-9]/g, '').slice(0, 16))} placeholder="0000 0000 0000 0000" /></div><div className="col-md-3"><label htmlFor="vencimiento-demo" className="form-label">Vencimiento ficticio</label><input id="vencimiento-demo" className="form-control" inputMode="numeric" autoComplete="off" required value={vencimiento.length > 2 ? vencimiento.slice(0,2) + '/' + vencimiento.slice(2) : vencimiento} onChange={e => setVencimiento(e.target.value.replace(/[^0-9]/g, '').slice(0,4))} placeholder="MM/AA" /></div><div className="col-md-3"><label htmlFor="cvv-demo" className="form-label">CVV ficticio</label><input id="cvv-demo" type="password" className="form-control" inputMode="numeric" autoComplete="off" required value={cvv} onChange={e => setCvv(e.target.value.replace(/[^0-9]/g, '').slice(0, 3))} placeholder="000" /></div></div></fieldset><button className="btn btn-success" disabled={busy || tarjeta.length !== 16 || cvv.length !== 3 || !(/^(0[1-9]|1[0-2])[0-9]{2}$/.test(vencimiento) && (2000 + Number(vencimiento.slice(2)))*12 + Number(vencimiento.slice(0,2)) >= new Date().getFullYear()*12 + new Date().getMonth()+1) || !items.length || invalidCart || !methods.some(x => String(x.id) === String(method))}>Confirmar compra · {money(total)}</button></form>}{page === 'confirmacion' && result && <><h2>Compra confirmada #{result.orden.id}</h2><p className="text-success fw-bold" role="status">✓ PAGO {result.pago.estado}</p><Boleta orden={result.orden} detalles={result.detalles} pago={result.pago} />{button('catalogo', 'Volver al catálogo')}</>}{page === 'login' && <form className="mx-auto" style={{
        maxWidth: 420
      }} onSubmit={e => {
        e.preventDefault();
        run(async () => {
          await login(creds);
          U({
            correo: '',
            clave: ''
          });
          go('catalogo');
        });
      }}><h2>Iniciar sesión</h2>{field(creds, U, 'correo', 'email')}{field(creds, U, 'clave', 'password')}<button className="btn btn-success">Entrar</button></form>}{page === 'ventas' && user && <><h2>Historial de ventas</h2>{orders.map(o => <div key={o.id} className="border p-3"><strong>Orden #{o.id} · {o.cliente.nombre} · {money(o.total)}</strong> <button className="btn btn-outline-success" onClick={() => run(async () => T({
            id: o.id,
            ds: await api('detalles-orden/orden/' + o.id),
            p: await api('pagos/orden/' + o.id)
          }))}>Detalle</button>{detail?.id === o.id && <><div className="d-flex justify-content-end mt-3"><button type="button" className="btn btn-outline-secondary" onClick={() => T(null)}>Cerrar detalle</button></div><Boleta orden={o} detalles={detail.ds} pago={detail.p} /></>}</div>)}</>}{page === 'admin' && user?.rol === 'ADMIN' && <Admin products={products} cats={cats} genres={genres} artists={artists} refresh={refresh} user={user} />} {page === 'stock' && user?.rol === 'ADMIN' && <><h2>Gestionar stock</h2>{products.map(p => <form key={p.id} className="d-flex gap-2 mb-2" onSubmit={e => {
          e.preventDefault();
          const stock = Number(new FormData(e.currentTarget).get('stock'));
          run(async () => {
            await api('productos/' + p.id + '/stock', 'PATCH', {
              stock
            });
            await refresh();
          });
        }}><span className="me-auto">{p.titulo} · {p.categoria.nombre}</span><input name="stock" type="number" min="0" required defaultValue={p.stock} style={{
            width: 90
          }} /><button className="btn btn-outline-success">Guardar</button></form>)}</>}</main>{album && <AlbumDetail key={album.id} product={album} items={items} close={() => setAlbumId(null)} addProduct={addAlbum} money={money} openReviews={p => run(async () => { V(p); W(await api("resenas/producto/" + p.id)); P("detalle"); })} />}<footer className="vv-footer container">
      <div className="vv-footer-grid">
        <div>
          <button className="vv-footer-brand" onClick={() => go('inicio')}><img src={logo} alt="Vinilos Vintage" /></button>
          <p className="fst-italic">La música nunca pasa de moda.</p>
          <p>Rock · Metal · Grunge · Blues · R&amp;B</p>
          <small>EST. 2026</small>
        </div>
        <div>
          <h5>Explora nuestra tienda</h5>
          <div className="vv-footer-links">
            {['Vinilo', 'CD', 'Casete', 'Polera'].map(c => <button key={c} onClick={() => { catalog(c); window.scrollTo(0, 0); }}>{c === 'CD' ? c : c + 's'}</button>)}
          </div>
          <h5 className="mt-3">Métodos de pago</h5>
          <p><i className="bi bi-credit-card me-2" aria-hidden="true" />Débito y crédito</p>
        </div>
      </div>
      <div className="vv-footer-bottom">© 2026 Vinilos Vintage · Todos los derechos reservados.<br /><small></small></div>
    </footer></>;
}
;
export default function App() {
  return <AuthProvider><CarritoProvider><Shop /></CarritoProvider></AuthProvider>;
}



function ReviewList({
  reviews
}) {
  return <>{reviews.some(x => x.codigoDemo) && <p className="small text-muted mb-3">Incluye reseñas de ejemplo del proyecto académico.</p>}{!reviews.length && <p>Aún no hay reseñas.</p>}{reviews.map(x => <article className="review-card" key={x.id}><img className={'review-avatar ' + (x.codigoDemo === 'demo-1' ? 'review-photo' : '')} src={(x.fotoPerfil || '/imagenes/perfiles/default.svg')} alt="Foto de perfil" /><div><strong>{x.nombre}</strong><div aria-label={x.calificacion + ' de 5 estrellas'}><span className="review-stars">{'★'.repeat(x.calificacion)}</span><span className="review-empty">{'★'.repeat(5 - x.calificacion)}</span></div><small>{x.producto?.titulo} · {x.fecha?.slice(0, 10)}</small><p className="mb-0 mt-2">{x.comentario}</p></div></article>)}</>;
}


function Home({
  products,
  reviews,
  popular,
  catalog,
  go,
  openAlbum
}) {
  const vinyl = products.filter(p => p.categoria?.nombre === 'Vinilo');
  const classics = ['Nevermind', 'Master of Puppets', 'Hybrid Theory', 'Ten', 'Dirt', 'Skid Row'].map(t => vinyl.find(p => p.titulo === t)).filter(Boolean);
  const latest = [...vinyl].sort((a, b) => (b.anio || 0) - (a.anio || 0)).slice(0, 3);
  const cards = ps => <div className="home-grid">{ps.map(p => <button className="home-product" key={p.id} onClick={() => isAlbum(p) ? openAlbum(p) : catalog(p.categoria.nombre, p.titulo)}><img src={imagenProducto(p)} alt={p.titulo} /><strong>{p.titulo}</strong><small>{p.artista.nombre} · {p.categoria.nombre}</small><b>{money(p.precio)}</b></button>)}</div>;
  return <div className="vv-home"><section className="home-banner"><div className="home-collage"><img src={collage1} alt="Referencia musical noventera" /><img src={collage2} alt="Estética rock rebelde" /></div><div><small>BACK TO THE 90s</small><h1>LA MÚSICA<br /> NUNCA PASA DE MODA</h1><p>ROCK · METAL · GRUNGE · BLUES · R&amp;B</p><button className="btn btn-success" onClick={() => catalog()}>EXPLORAR CATÁLOGO</button></div></section><section><h2>Encuentra tu estilo</h2><div className="home-categories">{[['Vinilo', 'disc'], ['CD', 'disc-fill'], ['Casete', 'cassette'], ['Polera', 'bag']].map(([c, i]) => <button key={c} onClick={() => catalog(c)}><i className={'bi bi-' + i} />{c === 'CD' ? c : c + 's'}</button>)}</div></section><section><h2>Clásicos imperdibles</h2>{cards(classics)}<button className="btn btn-outline-success mt-3" onClick={() => catalog()}>Ver catálogo completo</button></section><section><h2>Los más populares</h2>{popular.length ? cards(popular) : <p>Aún no hay ventas registradas. Explora nuestros clásicos.</p>}</section><section><h2>Novedades musicales</h2>{cards(latest)}</section><section><h2>La música nos une</h2><p>{reviews.length ? (reviews.reduce((n, r) => n + r.calificacion, 0) / reviews.length).toFixed(2).replace('.', ',') + ' / 5 · ' + reviews.length + ' reseñas' : 'Aún no hay reseñas'}</p><ReviewList reviews={reviews.slice(0, 4)} /><button className="btn btn-outline-success" onClick={() => go('resenas')}>Ver todas las reseñas</button></section></div>;
}



function PurchaseSummary({
  items,
  change,
  disabled = false
}) {
  const total = items.reduce((n, i) => n + i.precio * i.cantidad, 0);
  return <section className="purchase-summary"><h3>Resumen de compra</h3>{!items.length ? <p>Tu carrito está vacío.</p> : <>{items.map(i => <article className="purchase-item" key={i.id}><img src={imagenProducto(i)} alt={i.titulo} /><div><strong>{i.titulo}</strong><div>{i.artista?.nombre} · {i.categoria?.nombre}{i.anio ? ` · ${i.anio}` : ''}</div>{i.categoria?.nombre === "Polera" && <div>Talla: {variante(i).talla || "Sin especificar"} · Color: {variante(i).color || "Sin especificar"}</div>}<small>Precio unitario: {money(i.precio)}</small><div className={i.cantidad > i.stock ? 'text-danger' : 'text-muted'}>Stock: {i.stock}{i.cantidad > i.stock ? ' · Reduce la cantidad' : ''}</div></div><div><label htmlFor={'qty-' + i.id}>Cantidad</label><div className="purchase-qty"><button type="button" className="btn btn-outline-success" disabled={disabled || i.cantidad <= 1} onClick={() => change(i, i.cantidad - 1)} aria-label={'Reducir ' + i.titulo}>−</button><select id={'qty-' + i.id} className="form-select" value={i.cantidad} disabled={disabled || i.stock <= 0} onChange={e => change(i, Number(e.target.value))}>{i.cantidad > i.stock && <option value={i.cantidad}>{i.cantidad}</option>}{Array.from({
                length: i.stock
              }, (_, j) => <option key={j + 1} value={j + 1}>{j + 1}</option>)}</select><button type="button" className="btn btn-outline-success" disabled={disabled || i.cantidad >= i.stock} onClick={() => change(i, i.cantidad + 1)} aria-label={'Aumentar ' + i.titulo}>+</button></div><button type="button" className="btn btn-link text-danger p-0" disabled={disabled} onClick={() => change(i, 0)}>Quitar</button></div><div><small>Subtotal</small><strong className="d-block">{money(i.precio * i.cantidad)}</strong></div></article>)}<div className="purchase-total"><span>{items.reduce((n, i) => n + i.cantidad, 0)} unidades</span><strong>Total: {money(total)}</strong></div></>}</section>;
}
