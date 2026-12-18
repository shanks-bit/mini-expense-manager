import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import type { Dashboard, Expense } from './types'

const money = (n: number) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(n)
const currentMonth = new Date().toISOString().slice(0, 7)
const today = new Date().toISOString().slice(0, 10)

export default function App() {
  const [month, setMonth] = useState(currentMonth)
  const [dashboard, setDashboard] = useState<Dashboard | null>(null)
  const [expenses, setExpenses] = useState<Expense[]>([])
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [form, setForm] = useState({ date: today, amount: '', vendor: '', description: '' })
  const [rule, setRule] = useState({ vendor: '', category: '' })

  async function load() {
    const [d, e] = await Promise.all([
      fetch(`/api/dashboard?month=${month}`).then(r => { if (!r.ok) throw new Error('Dashboard request failed'); return r.json() }),
      fetch('/api/expenses').then(r => { if (!r.ok) throw new Error('Expense request failed'); return r.json() })
    ])
    setDashboard(d); setExpenses(e)
  }
  useEffect(() => { load().catch(e => setMessage(e.message)) }, [month])

  async function addExpense(e: FormEvent) {
    e.preventDefault(); setBusy(true); setMessage('')
    try {
      const response = await fetch('/api/expenses', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...form, amount: Number(form.amount) })
      })
      const data = await response.json()
      if (!response.ok) throw new Error(data.error || 'Could not save expense')
      setForm({ date: today, amount: '', vendor: '', description: '' })
      setMessage(`Saved under ${data.category}.`); await load()
    } catch (e) { setMessage(e instanceof Error ? e.message : 'Unexpected error') }
    finally { setBusy(false) }
  }

  async function importCsv(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const input = e.currentTarget.elements.namedItem('file') as HTMLInputElement
    if (!input.files?.[0]) return
    const body = new FormData(); body.append('file', input.files[0]); setBusy(true); setMessage('')
    try {
      const response = await fetch('/api/expenses/import', { method: 'POST', body })
      const result = await response.json()
      if (!response.ok) throw new Error(result.error || 'Import failed')
      setMessage(`Imported ${result.imported} row(s). ${result.errors.length} row(s) skipped.${result.errors.length ? ' ' + result.errors.join(' | ') : ''}`)
      input.value = ''; await load()
    } catch (e) { setMessage(e instanceof Error ? e.message : 'Import failed') }
    finally { setBusy(false) }
  }

  async function saveRule(e: FormEvent) {
    e.preventDefault()
    try {
      const response = await fetch('/api/rules', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(rule) })
      const result = await response.json()
      if (!response.ok) throw new Error(result.error || 'Could not save rule')
      setMessage(`Rule saved: ${result.vendor} → ${result.category}. New expenses will use it.`)
      setRule({ vendor: '', category: '' })
    } catch (e) { setMessage(e instanceof Error ? e.message : 'Could not save rule') }
  }

  return <main className="shell">
    <header><div><p className="eyebrow">PERSONAL FINANCE</p><h1>Expense Manager</h1><p className="muted">A clear view of where your money goes.</p></div>
      <label className="month">Dashboard month<input type="month" value={month} onChange={e => setMonth(e.target.value)} /></label>
    </header>
    {message && <div className="notice" role="status">{message}</div>}

    <section className="stats">
      <article className="stat"><span>Monthly spend</span><strong>{money(Object.values(dashboard?.monthlyCategoryTotals || {}).reduce((a, b) => a + b, 0))}</strong></article>
      <article className="stat"><span>Categories</span><strong>{Object.keys(dashboard?.monthlyCategoryTotals || {}).length}</strong></article>
      <article className="stat alert"><span>All-time anomalies</span><strong>{dashboard?.anomalyCount ?? 0}</strong></article>
    </section>

    <section className="grid two">
      <article className="panel"><h2>Add an expense</h2>
        <form onSubmit={addExpense} className="form-grid">
          <label>Date<input type="date" required value={form.date} onChange={e => setForm({ ...form, date: e.target.value })}/></label>
          <label>Amount (₹)<input type="number" min="0.01" step="0.01" required placeholder="0.00" value={form.amount} onChange={e => setForm({ ...form, amount: e.target.value })}/></label>
          <label className="wide">Vendor name<input required maxLength={160} placeholder="e.g. Swiggy" value={form.vendor} onChange={e => setForm({ ...form, vendor: e.target.value })}/></label>
          <label className="wide">Description<input maxLength={500} placeholder="What was this expense for?" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}/></label>
          <button disabled={busy}>Add expense</button>
        </form>
      </article>
      <article className="panel"><h2>Import CSV</h2><p className="muted">Upload a file with date, amount, vendor and description columns.</p>
        <form onSubmit={importCsv} className="stack"><input type="file" name="file" accept=".csv,text/csv" required/><button className="secondary" disabled={busy}>Upload CSV</button></form>
        <div className="sample">date,amount,vendor,description<br/>2026-12-01,450,Swiggy,Dinner</div>
      </article>
    </section>

    <section className="grid two">
      <article className="panel"><h2>Monthly category totals</h2>
        {Object.entries(dashboard?.monthlyCategoryTotals || {}).length === 0 ? <p className="muted">No expenses for this month yet.</p> :
          <div className="bar-list">{Object.entries(dashboard!.monthlyCategoryTotals).sort((a,b) => b[1]-a[1]).map(([category,total]) => {
            const max = Math.max(...Object.values(dashboard!.monthlyCategoryTotals))
            return <div className="bar-row" key={category}><div><span>{category}</span><b>{money(total)}</b></div><div className="track"><i style={{ width: `${max ? total/max*100 : 0}%` }}/></div></div>
          })}</div>}
      </article>
      <article className="panel"><h2>Top 5 vendors</h2>
        {dashboard?.topVendors.length ? <ol className="rank-list">{dashboard.topVendors.map(v => <li key={v.vendor}><span>{v.vendor}</span><b>{money(v.total)}</b></li>)}</ol> : <p className="muted">No vendor spend for this month.</p>}
      </article>
    </section>

    <section className="panel"><div className="section-heading"><div><h2>Anomalies</h2><p className="muted">Expenses greater than 3× the average of other expenses in their category.</p></div><span className="pill">{dashboard?.anomalyCount ?? 0} flagged</span></div>
      {dashboard?.anomalies.length ? <div className="table-wrap"><table><thead><tr><th>Date</th><th>Vendor</th><th>Category</th><th>Amount</th><th>Category peer average</th></tr></thead><tbody>
        {dashboard.anomalies.map(a => <tr className="anomaly-row" key={a.id}><td>{a.date}</td><td>{a.vendor}</td><td>{a.category}</td><td>{money(a.amount)}</td><td>{a.categoryAverage == null ? '—' : money(a.categoryAverage)}</td></tr>)}
      </tbody></table></div> : <p className="muted">No anomalies detected.</p>}
    </section>

    <section className="panel"><h2>Vendor categorization rules</h2><p className="muted">Add or override exact vendor matches. Matching ignores case and extra spaces.</p>
      <form onSubmit={saveRule} className="rule-form">
        <label>Vendor<input required placeholder="e.g. Swiggy" value={rule.vendor} onChange={e => setRule({ ...rule, vendor: e.target.value })}/></label>
        <label>Category<input required placeholder="e.g. Food" value={rule.category} onChange={e => setRule({ ...rule, category: e.target.value })}/></label>
        <button className="secondary">Save rule</button>
      </form>
      <p className="rule-hint">Starter rules are seeded in the database on first run: Swiggy → Food, Zomato → Food, Uber → Transport, Netflix → Entertainment, Amazon → Shopping.</p>
    </section>

    <section className="panel"><h2>Recent expenses</h2>
      {expenses.length ? <div className="table-wrap"><table><thead><tr><th>Date</th><th>Vendor</th><th>Category</th><th>Description</th><th>Amount</th><th>Status</th></tr></thead><tbody>
        {expenses.slice(0, 30).map(x => <tr key={x.id} className={x.anomaly ? 'anomaly-row' : ''}><td>{x.date}</td><td>{x.vendor}</td><td>{x.category}</td><td>{x.description || '—'}</td><td>{money(x.amount)}</td><td>{x.anomaly ? <span className="flag">Anomaly</span> : <span className="ok">Normal</span>}</td></tr>)}
      </tbody></table></div> : <p className="muted">Your expenses will appear here.</p>}
    </section>
    <footer>Mini Expense Manager · Built with React, Spring Boot and PostgreSQL</footer>
  </main>
}
