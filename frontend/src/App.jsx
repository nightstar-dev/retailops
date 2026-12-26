import { useState } from 'react'
import { productPayload } from './product.js'
import './App.css'

const empty = { barcode:'', name:'', category:'', price:'', stockQuantity:'' }
const fields = [['barcode','Barcode'],['name','Product name'],['category','Category'],['price','Price'],['stockQuantity','Stock quantity']]
export default function App() {
  const [token,setToken]=useState('')
  const [items,setItems]=useState([])
  const [form,setForm]=useState(empty)
  const [editId,setEditId]=useState(null)
  const [status,setStatus]=useState('Enter your local API token to load products.')
  const [busy,setBusy]=useState(false)
  const [connected,setConnected]=useState(false)
  async function request(path, options={}) {
    const response=await fetch('/api/products'+path,{...options,headers:{'X-Nightstar-Token':token,'Content-Type':'application/json'}})
    if(!response.ok) throw new Error('Request failed (HTTP '+response.status+').')
    return response.status===204?null:response.json()
  }
  async function run(action) {
    setBusy(true)
    try { await action() } catch(error) { setStatus(error.message) } finally {setBusy(false)}
  }
  async function load() {setItems(await request(''));setConnected(true);setStatus('Catalog refreshed.')}
  function select(item) {
    setEditId(item.id)
    setForm(Object.fromEntries(fields.map(([key])=>[key,String(item[key])])))
  }
  function reset() {setEditId(null);setForm(empty)}
  async function save(event) {
    event.preventDefault()
    await run(async()=> {
      const body=JSON.stringify(productPayload(form))
      await request(editId===null?'':'/'+editId,{method:editId===null?'POST':'PUT',body})
      reset();await load();setStatus('Product saved.')
    })
  }
  async function remove(item) {
    if(!window.confirm('Delete '+item.name+'?'))return
    await run(async()=>{await request('/'+item.id,{method:'DELETE'});if(editId===item.id)reset();await load();setStatus('Product deleted.')})
  }
  return <main>
    <header><span>NIGHTSTAR DEV</span><h1>RetailOps</h1><p>Fictional store · Product catalog</p></header>
    <section className="access"><label>Local API token<input type="password" autoComplete="off" disabled={busy} value={token} onChange={event=>{setToken(event.target.value);setConnected(false);setItems([]);reset()}}/></label><button disabled={busy||!token} onClick={()=>run(load)}>Load products</button></section>
    <p role="status">{status}</p>
    <section><h2>{editId===null?'Add product':'Edit product'}</h2><form onSubmit={save} className="product-form">
      {fields.map(([key,label])=><label key={key}>{label}<input required disabled={!connected||busy} value={form[key]} onChange={event=>setForm({...form,[key]:event.target.value})}/></label>)}
      <button disabled={!connected||busy}>Save product</button><button type="button" className="secondary" onClick={reset} disabled={busy}>Clear</button>
    </form></section>
    <section><h2>Products ({items.length})</h2><div className="table-scroll"><table><thead><tr>{['Barcode','Name','Category','Price','Stock','Actions'].map(name=><th key={name}>{name}</th>)}</tr></thead><tbody>
      {items.map(item=><tr key={item.id}><td>{item.barcode}</td><td>{item.name}</td><td>{item.category}</td><td>{item.price}</td><td>{item.stockQuantity}</td><td><button className="secondary" disabled={busy} onClick={()=>select(item)}>Edit</button> <button className="danger" disabled={busy} onClick={()=>remove(item)}>Delete</button></td></tr>)}
    </tbody></table></div>{items.length===0&&<p>No products loaded.</p>}</section>
  </main>
}
