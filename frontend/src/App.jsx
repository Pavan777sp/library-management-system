import { useEffect, useState, createContext, useContext } from 'react'
import { Routes, Route, Navigate, Link, useNavigate } from 'react-router-dom'
import { BookOpen, LayoutDashboard, Users, Library, History, LogOut, Search, Plus, RotateCcw, Wallet, Menu, X } from 'lucide-react'
import api from './api'

const AuthContext = createContext(null)
const useAuth = () => useContext(AuthContext)

function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('library_user')
    return raw ? JSON.parse(raw) : null
  })
  const login = data => {
    localStorage.setItem('library_token', data.token)
    const safe = { email: data.email, role: data.role, memberId: data.memberId, name: data.name }
    localStorage.setItem('library_user', JSON.stringify(safe)); setUser(safe)
  }
  const logout = () => {
    localStorage.removeItem('library_token'); localStorage.removeItem('library_user'); setUser(null)
  }
  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>
}
function Protected({ children, admin = false }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (admin && user.role !== 'ADMIN') return <Navigate to="/" replace />
  return children
}
function Shell({ children }) {
  const { user, logout } = useAuth()
  const [open, setOpen] = useState(false)
  const nav = [
    { to: '/', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/books', label: 'Books', icon: BookOpen },
    ...(user?.role === 'ADMIN' ? [
      { to: '/members', label: 'Members', icon: Users },
      { to: '/issues', label: 'Issue / Return', icon: Library },
      { to: '/history', label: 'All History', icon: History }
    ] : [
      { to: '/my-history', label: 'My History', icon: History },
      { to: '/my-fines', label: 'My Fines', icon: Wallet }
    ])
  ]
  return <div className="app-shell">
    <aside className={`sidebar ${open ? 'show' : ''}`}>
      <div className="brand"><span className="brand-mark"><BookOpen size={22}/></span><div><b>Libra</b><small>LIBRARY SYSTEM</small></div><button className="mobile-close" onClick={() => setOpen(false)}><X/></button></div>
      <div className="nav-caption">WORKSPACE</div>
      {nav.map(n => <Link key={n.to} to={n.to} className="side-link" onClick={() => setOpen(false)}><n.icon size={18}/>{n.label}</Link>)}
      <div className="sidebar-bottom"><div className="user-mini"><div className="avatar">{user?.name?.[0] || 'A'}</div><div><b>{user?.name}</b><small>{user?.role}</small></div></div><button className="logout" onClick={logout}><LogOut size={17}/> Sign out</button></div>
    </aside>
    <main className="main-area">
      <header className="topbar"><button className="mobile-menu" onClick={() => setOpen(true)}><Menu/></button><span className="topbar-label">Library workspace</span><div className="top-user"><span>{user?.name}</span><span className="role-pill">{user?.role}</span></div></header>
      <div className="page-content">{children}</div>
    </main>
    {open && <div className="mobile-overlay" onClick={() => setOpen(false)} />}
  </div>
}
function PageTitle({ eyebrow, title, description, action }) {
  return <div className="page-title"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p>{description}</p></div>{action}</div>
}
function Notice({ error, success }) {
  if (!error && !success) return null
  return <div className={`alert ${error ? 'alert-danger' : 'alert-success'}`}>{error || success}</div>
}
function Login() {
  const { login, user } = useAuth(), nav = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' }), [error, setError] = useState(''), [busy, setBusy] = useState(false)
  if (user) return <Navigate to="/" replace/>
  const submit = async e => {
    e.preventDefault(); setBusy(true); setError('')
    try { const { data } = await api.post('/auth/login', form); login(data); nav('/') }
    catch (err) { setError(err.response?.data?.message || 'Login failed. Check your email and password.') }
    finally { setBusy(false) }
  }
  return <div className="auth-page"><div className="auth-card"><div className="auth-logo"><BookOpen size={26}/></div><div className="eyebrow">LIBRARY MANAGEMENT</div><h1>Welcome back</h1><p className="muted">Sign in to continue to your library workspace.</p><Notice error={error}/><form onSubmit={submit}><label>Email address</label><input className="form-control" type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/><label>Password</label><input className="form-control" type="password" required value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/><button className="btn btn-primary w-100 mt-3" disabled={busy}>{busy?'Signing in...':'Sign in'}</button></form><div className="auth-foot">New library member? <Link to="/register">Create an account</Link></div></div></div>
}
function Register() {
  const nav = useNavigate(), { login } = useAuth()
  const [form,setForm] = useState({name:'',email:'',contact:'',password:''}), [error,setError]=useState(''), [busy,setBusy]=useState(false)
  const submit=async e=>{e.preventDefault();setBusy(true);setError('');try{const {data}=await api.post('/auth/register',form);login(data);nav('/')}catch(err){setError(err.response?.data?.message||'Registration failed.')}finally{setBusy(false)}}
  return <div className="auth-page"><div className="auth-card"><div className="auth-logo"><BookOpen size={26}/></div><div className="eyebrow">JOIN THE LIBRARY</div><h1>Create account</h1><p className="muted">Register as a library member.</p><Notice error={error}/><form onSubmit={submit}><label>Full name</label><input className="form-control" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/><label>Email</label><input className="form-control" type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/><label>Contact</label><input className="form-control" value={form.contact} onChange={e=>setForm({...form,contact:e.target.value})}/><label>Password (minimum 8 characters)</label><input className="form-control" type="password" minLength="8" required value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/><button className="btn btn-primary w-100 mt-3" disabled={busy}>{busy?'Creating...':'Create account'}</button></form><div className="auth-foot">Already registered? <Link to="/login">Sign in</Link></div></div></div>
}
function Dashboard() {
  const { user }=useAuth(), [data,setData]=useState(null), [error,setError]=useState('')
  useEffect(()=>{if(user.role==='ADMIN')api.get('/dashboard').then(r=>setData(r.data)).catch(e=>setError(e.response?.data?.message||'Unable to load dashboard.'))},[user])
  return <><PageTitle eyebrow="OVERVIEW" title={`Good day, ${user.name.split(' ')[0]}`} description="Here is what is happening in your library today."/>
    {user.role==='ADMIN' ? <>{error&&<Notice error={error}/>}<div className="stat-grid">{[['Book titles',data?.books??'—',BookOpen],['Available copies',data?.availableCopies??'—',Library],['Active members',data?.members??'—',Users],['Active issues',data?.activeIssues??'—',History]].map(([label,val,Icon])=><div className="stat-card" key={label}><div className="stat-icon"><Icon size={20}/></div><span>{label}</span><strong>{val}</strong></div>)}</div><div className="welcome-panel"><div><div className="eyebrow">ADMINISTRATOR ACCESS</div><h2>Manage your library with clarity.</h2><p>Maintain the catalogue, manage members, and track borrowing activity from one workspace.</p><Link className="btn btn-light" to="/books">Explore books</Link></div><BookOpen className="welcome-art" size={118}/></div></>:
    <div className="welcome-panel"><div><div className="eyebrow">MEMBER ACCESS</div><h2>Your reading journey starts here.</h2><p>Search the catalogue, check availability, and keep track of your borrowing history and pending fines.</p><Link className="btn btn-light" to="/books">Browse catalogue</Link></div><BookOpen className="welcome-art" size={118}/></div>}</>
}
function Books() {
  const {user}=useAuth(), [items,setItems]=useState([]), [keyword,setKeyword]=useState(''), [error,setError]=useState(''), [modal,setModal]=useState(false), [edit,setEdit]=useState(null), [form,setForm]=useState({title:'',author:'',category:'',totalCopies:1}), [busy,setBusy]=useState(false), [success,setSuccess]=useState('')
  const load=async(q=keyword)=>{try{const r=await api.get('/books',{params:q?{keyword:q}:{}});setItems(r.data);setError('')}catch(e){setError(e.response?.data?.message||'Could not load books.')}}
  useEffect(()=>{load('')},[])
  const open=(book=null)=>{setEdit(book);setForm(book?{title:book.title,author:book.author,category:book.category||'',totalCopies:book.totalCopies}:{title:'',author:'',category:'',totalCopies:1});setModal(true)}
  const save=async e=>{e.preventDefault();setBusy(true);setError('');try{if(edit)await api.put(`/books/${edit.id}`,form);else await api.post('/books',form);setModal(false);setSuccess(edit?'Book updated.':'Book added.');load()}catch(err){setError(err.response?.data?.message||'Save failed.')}finally{setBusy(false)}}
  const remove=async id=>{if(!confirm('Deactivate this book?'))return;try{await api.delete(`/books/${id}`);load();setSuccess('Book deactivated.')}catch(e){setError(e.response?.data?.message||'Delete failed.')}}
  return <><PageTitle eyebrow="CATALOGUE" title="Books" description="Search and manage the library collection." action={user.role==='ADMIN'?<button className="btn btn-primary" onClick={()=>open()}><Plus size={17}/> Add book</button>:null}/>
    <Notice error={error} success={success}/><div className="toolbar"><div className="search-box"><Search size={18}/><input placeholder="Search title, author or category..." value={keyword} onChange={e=>setKeyword(e.target.value)} onKeyDown={e=>e.key==='Enter'&&load()}/></div><button className="btn btn-outline-secondary" onClick={()=>load()}>Search</button></div>
    <div className="table-card"><div className="table-responsive"><table className="table align-middle"><thead><tr><th>BOOK</th><th>AUTHOR</th><th>CATEGORY</th><th>COPIES</th><th>AVAILABILITY</th>{user.role==='ADMIN'&&<th>ACTIONS</th>}</tr></thead><tbody>{items.map(b=><tr key={b.id}><td><div className="book-cell"><div className="book-cover"><BookOpen size={19}/></div><div><b>{b.title}</b><small>LIB-{String(b.id).padStart(4,'0')}</small></div></div></td><td>{b.author}</td><td><span className="category-pill">{b.category||'General'}</span></td><td>{b.availableCopies} / {b.totalCopies}</td><td><span className={`status ${b.availableCopies?'available':'unavailable'}`}>{b.availableCopies?'Available':'Checked out'}</span></td>{user.role==='ADMIN'&&<td><button className="btn btn-sm btn-outline-primary me-1" onClick={()=>open(b)}>Edit</button><button className="btn btn-sm btn-outline-danger" onClick={()=>remove(b.id)}>Remove</button></td>}</tr>)}</tbody></table>{!items.length&&<div className="empty-state">No books found. Try another search.</div>}</div></div>
    {modal&&<div className="modal-backdrop-custom"><div className="form-modal"><div className="modal-head"><h3>{edit?'Edit book':'Add a book'}</h3><button onClick={()=>setModal(false)}>×</button></div><form onSubmit={save}><label>Title</label><input className="form-control" required value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/><label>Author</label><input className="form-control" required value={form.author} onChange={e=>setForm({...form,author:e.target.value})}/><label>Category</label><input className="form-control" value={form.category} onChange={e=>setForm({...form,category:e.target.value})}/><label>Total copies</label><input className="form-control" type="number" min="1" required value={form.totalCopies} onChange={e=>setForm({...form,totalCopies:Number(e.target.value)})}/><div className="modal-actions"><button type="button" className="btn btn-light" onClick={()=>setModal(false)}>Cancel</button><button className="btn btn-primary" disabled={busy}>{busy?'Saving...':'Save book'}</button></div></form></div></div>}</>
}
function Members() {
  const [items,setItems]=useState([]),[error,setError]=useState(''),[form,setForm]=useState({name:'',email:'',contact:''}),[success,setSuccess]=useState('')
  const load=()=>api.get('/users').then(r=>setItems(r.data)).catch(e=>setError(e.response?.data?.message||'Could not load members.'))
  useEffect(()=>{load()},[])
  const add=async e=>{e.preventDefault();try{await api.post('/users',form);setForm({name:'',email:'',contact:''});setSuccess('Member added.');load()}catch(e){setError(e.response?.data?.message||'Could not add member.')}}
  const deactivate=async id=>{if(!confirm('Deactivate this member?'))return;try{await api.delete(`/users/${id}`);load()}catch(e){setError(e.response?.data?.message||'Could not deactivate member.')}}
  return <><PageTitle eyebrow="PEOPLE" title="Members" description="Manage registered library members."/><Notice error={error} success={success}/><div className="content-grid"><div className="table-card"><div className="section-heading">Member directory</div><div className="table-responsive"><table className="table align-middle"><thead><tr><th>NAME</th><th>EMAIL</th><th>CONTACT</th><th></th></tr></thead><tbody>{items.map(m=><tr key={m.id}><td><b>{m.name}</b></td><td>{m.email}</td><td>{m.contact||'—'}</td><td><button className="btn btn-sm btn-outline-danger" onClick={()=>deactivate(m.id)}>Deactivate</button></td></tr>)}</tbody></table></div></div><div className="panel-card"><h3>Add member</h3><form onSubmit={add}><label>Name</label><input className="form-control" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/><label>Email</label><input className="form-control" type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/><label>Contact</label><input className="form-control" value={form.contact} onChange={e=>setForm({...form,contact:e.target.value})}/><button className="btn btn-primary w-100 mt-3">Add member</button></form></div></div></>
}
function Issues() {
  const [items,setItems]=useState([]),[books,setBooks]=useState([]),[members,setMembers]=useState([]),[form,setForm]=useState({bookId:'',userId:''}),[error,setError]=useState(''),[success,setSuccess]=useState('')
  const load=()=>api.get('/issues').then(r=>setItems(r.data)).catch(e=>setError(e.response?.data?.message||'Could not load issue records.'))
  useEffect(()=>{load();api.get('/books').then(r=>setBooks(r.data));api.get('/users').then(r=>setMembers(r.data))},[])
  const issue=async e=>{e.preventDefault();try{await api.post('/issues',{bookId:Number(form.bookId),userId:Number(form.userId)});setSuccess('Book issued successfully.');setError('');load()}catch(e){setError(e.response?.data?.message||'Issue failed.')}}
  const ret=async id=>{try{const r=await api.put(`/issues/${id}/return`);setSuccess(`Returned. Fine: ₹${r.data.fineAmount}`);setError('');load()}catch(e){setError(e.response?.data?.message||'Return failed.')}}
  return <><PageTitle eyebrow="CIRCULATION" title="Issue & return" description="Issue books to members and process returns."/><Notice error={error} success={success}/><div className="panel-card issue-form"><h3>Issue a book</h3><form className="issue-controls" onSubmit={issue}><select className="form-select" required value={form.bookId} onChange={e=>setForm({...form,bookId:e.target.value})}><option value="">Select available book</option>{books.filter(b=>b.availableCopies>0).map(b=><option key={b.id} value={b.id}>{b.title} ({b.availableCopies} available)</option>)}</select><select className="form-select" required value={form.userId} onChange={e=>setForm({...form,userId:e.target.value})}><option value="">Select member</option>{members.map(m=><option key={m.id} value={m.id}>{m.name} — {m.email}</option>)}</select><button className="btn btn-primary"><Plus size={16}/> Issue book</button></form><small className="muted">Borrowing period: 14 days. Overdue fine: ₹5 per day.</small></div><div className="table-card mt-4"><div className="section-heading">Recent issue records</div><div className="table-responsive"><table className="table align-middle"><thead><tr><th>BOOK / MEMBER</th><th>ISSUED</th><th>DUE DATE</th><th>STATUS</th><th>FINE</th><th></th></tr></thead><tbody>{items.map(i=><tr key={i.id}><td><b>{i.bookTitle}</b><small className="d-block muted">{i.userName}</small></td><td>{i.issueDate}</td><td>{i.dueDate}</td><td><span className={`status ${i.returned?'returned':'available'}`}>{i.returned?'Returned':'Active'}</span></td><td>₹{i.fineAmount}</td><td>{!i.returned&&<button className="btn btn-sm btn-outline-primary" onClick={()=>ret(i.id)}><RotateCcw size={14}/> Return</button>}</td></tr>)}</tbody></table></div></div></>
}
function HistoryPage({mine=false}) {
  const {user}=useAuth(),[items,setItems]=useState([]),[error,setError]=useState('')
  useEffect(()=>{const url=mine?`/users/${user.memberId}/issues`:'/issues';api.get(url).then(r=>setItems(r.data)).catch(e=>setError(e.response?.data?.message||'Could not load history.'))},[])
  return <><PageTitle eyebrow="RECORDS" title={mine?'My borrowing history':'Borrowing history'} description="Review issue dates, due dates and return status."/><Notice error={error}/><div className="table-card"><div className="table-responsive"><table className="table align-middle"><thead><tr><th>BOOK</th>{!mine&&<th>MEMBER</th>}<th>ISSUE DATE</th><th>DUE DATE</th><th>RETURN DATE</th><th>FINE</th><th>STATUS</th></tr></thead><tbody>{items.map(i=><tr key={i.id}><td><b>{i.bookTitle}</b></td>{!mine&&<td>{i.userName}</td>}<td>{i.issueDate}</td><td>{i.dueDate}</td><td>{i.returnDate||'—'}</td><td>₹{i.fineAmount}</td><td><span className={`status ${i.returned?'returned':'available'}`}>{i.returned?'Returned':'Active'}</span></td></tr>)}</tbody></table>{!items.length&&<div className="empty-state">No borrowing records yet.</div>}</div></div></>
}
function Fines() {
  const {user}=useAuth(),[items,setItems]=useState([]),[error,setError]=useState('')
  useEffect(()=>{api.get(`/users/${user.memberId}/fines`).then(r=>setItems(r.data)).catch(e=>setError(e.response?.data?.message||'Could not load fines.'))},[])
  const total=items.reduce((s,i)=>s+Number(i.pendingFine),0)
  return <><PageTitle eyebrow="ACCOUNT" title="Pending fines" description="Current overdue charges for books you have not returned."/><Notice error={error}/><div className="fine-total"><span>Total pending fine</span><strong>₹{total.toFixed(2)}</strong></div><div className="table-card mt-4"><div className="table-responsive"><table className="table"><thead><tr><th>BOOK</th><th>DUE DATE</th><th>OVERDUE DAYS</th><th>PENDING FINE</th></tr></thead><tbody>{items.map(i=><tr key={i.issueId}><td>{i.bookTitle}</td><td>{i.dueDate}</td><td>{i.overdueDays}</td><td>₹{i.pendingFine}</td></tr>)}</tbody></table>{!items.length&&<div className="empty-state">You have no pending overdue fines.</div>}</div></div></>
}
function AppRoutes() {
  return <Routes><Route path="/login" element={<Login/>}/><Route path="/register" element={<Register/>}/>
    <Route path="/" element={<Protected><Shell><Dashboard/></Shell></Protected>}/>
    <Route path="/books" element={<Protected><Shell><Books/></Shell></Protected>}/>
    <Route path="/members" element={<Protected admin><Shell><Members/></Shell></Protected>}/>
    <Route path="/issues" element={<Protected admin><Shell><Issues/></Shell></Protected>}/>
    <Route path="/history" element={<Protected admin><Shell><HistoryPage/></Shell></Protected>}/>
    <Route path="/my-history" element={<Protected><Shell><HistoryPage mine/></Shell></Protected>}/>
    <Route path="/my-fines" element={<Protected><Shell><Fines/></Shell></Protected>}/>
    <Route path="*" element={<Navigate to="/" replace/>}/>
  </Routes>
}
export default function App() { return <AuthProvider><AppRoutes/></AuthProvider> }
