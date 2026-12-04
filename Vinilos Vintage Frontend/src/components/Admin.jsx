import React, { useEffect, useState } from 'react';
import { api } from '../api/api';
export default function Admin({
  products,
  cats,
  genres,
  artists,
  refresh,
  user
}) {
  const [tab, setTab] = useState('productos');
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const loadUsers = async () => setUsers(await api('usuarios'));
  useEffect(() => {
    loadUsers().catch(e => setError(e.message));
  }, []);
  const change = (key, value) => setForm(old => ({
    ...old,
    [key]: value
  }));
  const start = row => {
    setError('');
    setMessage('');
    setForm(tab === 'productos' ? {
      id: row?.id,
      titulo: row?.titulo || '',
      anio: row?.anio ?? '',
      imagen: row?.imagen || '/imagenes/album-1.svg',
      precio: row?.precio ?? '',
      stock: row?.stock ?? 0,
      artista: row?.artista?.id ?? '',
      categoria: row?.categoria?.id ?? '',
      genero: row?.genero?.id ?? ''
    } : {
      id: row?.id,
      nombre: row?.nombre || '',
      correo: row?.correo || '',
      rol: row?.rol || 'VENDEDOR',
      clave: ''
    });
  };
  const execute = async fn => {
    setBusy(true);
    setError('');
    setMessage('');
    try {
      await fn();
      setMessage('Cambios guardados en la base de datos.');
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };
  const save = e => {
    e.preventDefault();
    execute(async () => {
      const {
        id,
        ...data
      } = form;
      const body = tab === 'productos' ? {
        ...data,
        anio: data.anio === '' ? null : Number(data.anio),
        precio: Number(data.precio),
        stock: Number(data.stock),
        artista: {
          id: Number(data.artista)
        },
        categoria: {
          id: Number(data.categoria)
        },
        genero: {
          id: Number(data.genero)
        }
      } : data;
      await api(tab + (id ? '/' + id : ''), id ? 'PUT' : 'POST', body);
      setForm(null);
      await (tab === 'productos' ? refresh() : loadUsers());
    });
  };
  const remove = row => {
    if (!window.confirm('¿Eliminar este registro?')) return;
    execute(async () => {
      await api(tab + '/' + row.id, 'DELETE');
      setForm(null);
      await (tab === 'productos' ? refresh() : loadUsers());
    });
  };
  const input = (key, label, type = 'text', extra = {}) => <label className="form-label d-block">{label}<input className="form-control" type={type} value={form[key]} onChange={e => change(key, e.target.value)} {...extra} /></label>;
  const select = (key, label, options) => <label className="form-label d-block">{label}<select required className="form-select" value={form[key]} onChange={e => change(key, e.target.value)}><option value="">Seleccionar</option>{options.map(x => <option key={x.id} value={x.id}>{x.nombre}</option>)}</select></label>;
  return <section><h2>Panel de administración</h2><div className="d-flex gap-2 mb-3">{['productos', 'usuarios'].map(t => <button key={t} disabled={busy} className={'btn ' + (tab === t ? 'btn-success' : 'btn-outline-success')} onClick={() => {
        setTab(t);
        setForm(null);
        setError('');
        setMessage('');
        if (t === 'usuarios') loadUsers().catch(e => setError(e.message));
      }}>{t === 'productos' ? 'Productos' : 'Usuarios'}</button>)}</div>
    {error && <div role="alert" className="alert alert-danger">{error}</div>}{message && <div role="status" className="alert alert-success">{message}</div>}
    <button disabled={busy} className="btn btn-success mb-3" onClick={() => start(null)}>Crear {tab === 'productos' ? 'producto' : 'usuario'}</button>
    {form && <form onSubmit={save} className="card p-3 mb-3"><fieldset disabled={busy}><h3>{form.id ? 'Editar' : 'Crear'} {tab === 'productos' ? 'producto' : 'usuario'}</h3>{tab === 'productos' ? <>{input('titulo', 'Título', 'text', {
            required: true,
            maxLength: 255
          })}{input('anio', 'Año', 'number', {
            min: 1,
            step: 1
          })}{input('imagen', 'Ruta de imagen', 'text', {
            required: true
          })}{input('precio', 'Precio', 'number', {
            required: true,
            min: 1,
            step: 1
          })}{input('stock', 'Stock', 'number', {
            required: true,
            min: 0,
            step: 1
          })}{select('artista', 'Artista', artists)}{select('categoria', 'Categoría', cats)}{select('genero', 'Género', genres)}</> : <>{input('nombre', 'Nombre', 'text', {
            required: true
          })}{input('correo', 'Correo', 'email', {
            required: true
          })}{input('clave', form.id ? 'Nueva contraseña (opcional)' : 'Contraseña', 'password', {
            required: !form.id,
            maxLength: 72,
            autoComplete: 'new-password'
          })}{select('rol', 'Rol', [{
            id: 'ADMIN',
            nombre: 'Administrador'
          }, {
            id: 'VENDEDOR',
            nombre: 'Vendedor'
          }])}</>}<button className="btn btn-success me-2">Guardar</button><button type="button" className="btn btn-secondary" onClick={() => setForm(null)}>Cancelar</button></fieldset></form>}
    <div className="table-responsive"><table className="table align-middle"><thead><tr><th>ID</th><th>{tab === 'productos' ? 'Producto' : 'Nombre'}</th><th>{tab === 'productos' ? 'Precio / stock' : 'Correo / rol'}</th><th>Acciones</th></tr></thead><tbody>{(tab === 'productos' ? products : users).map(row => <tr key={row.id}><td>{row.id}</td><td>{row.titulo || row.nombre}{row.categoria && <small className="d-block">{row.categoria.nombre}</small>}</td><td>{tab === 'productos' ? `${row.precio} / ${row.stock}` : `${row.correo} / ${row.rol}`}</td><td><button disabled={busy} className="btn btn-sm btn-outline-success me-2" onClick={() => start(row)}>Editar</button><button disabled={busy || tab === 'usuarios' && row.id === user.id} className="btn btn-sm btn-outline-danger" onClick={() => remove(row)}>Eliminar</button></td></tr>)}</tbody></table></div></section>;
}
