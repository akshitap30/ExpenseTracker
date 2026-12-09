import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowDownUp, ArrowLeft, ArrowRight, CalendarDays, Check, ChevronDown, CirclePlus, FilterX, Pencil, Search, SlidersHorizontal, Trash2 } from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import { expenseApi } from '../api/expenseApi'
import { errorMessage } from '../api/client'
import { EmptyState, LoadingBlock, PageError } from '../components/States'
import { ExpenseForm } from '../components/ExpenseForm'
import { dateLabel, initials, money } from '../lib/format'
import type { Expense, ExpenseInput, SpringPage } from '../types/api'
import { manageDialogKeyboard } from '../lib/dialog'

const categories = ['Food', 'Transport', 'Shopping', 'Bills', 'Health', 'Entertainment', 'Travel', 'Education', 'Other']
const PAGE_SIZE = 12

export default function Expenses() {
  const qc = useQueryClient()
  const [search, setSearch] = useState('')
  const [debouncedSearch, setDebouncedSearch] = useState('')
  const [category, setCategory] = useState('')
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [sort, setSort] = useState('newest')
  const [page, setPage] = useState(0)
  const [editing, setEditing] = useState<Expense | undefined>()
  const [adding, setAdding] = useState(false)
  const [confirmDelete, setConfirmDelete] = useState<Expense | null>(null)
  const [notice, setNotice] = useState('')
  useEffect(() => { const timer = setTimeout(() => setDebouncedSearch(search.trim()), 300); return () => clearTimeout(timer) }, [search])
  useEffect(() => setPage(0), [debouncedSearch, category, from, to])

  const query = useQuery({
    queryKey: ['expenses', 'list', { debouncedSearch, category, from, to, page: from || to || debouncedSearch || category ? undefined : page }],
    queryFn: async () => {
      if (from || to) return { kind: 'list' as const, items: await expenseApi.all() }
      if (debouncedSearch) return { kind: 'list' as const, items: await expenseApi.search(debouncedSearch) }
      if (category) return { kind: 'list' as const, items: await expenseApi.byCategory(category) }
      const result: SpringPage<Expense> = await expenseApi.page(page, PAGE_SIZE)
      return { kind: 'page' as const, result }
    },
  })
  const reload = () => { qc.invalidateQueries({ queryKey: ['expenses'] }); qc.invalidateQueries({ queryKey: ['expense-summary'] }) }
  const mutationOptions = { onSuccess: () => { reload(); setAdding(false); setEditing(undefined); setConfirmDelete(null); setNotice('Changes saved. Your transactions are up to date.'); setTimeout(() => setNotice(''), 3500) } }
  const create = useMutation({ mutationFn: expenseApi.create, ...mutationOptions })
  const update = useMutation({ mutationFn: ({ id, values }: { id: number; values: ExpenseInput }) => expenseApi.update(id, values), ...mutationOptions })
  const remove = useMutation({ mutationFn: (id: number) => expenseApi.remove(id), ...mutationOptions })

  const source = query.data?.kind === 'page' ? query.data.result.content : query.data?.items ?? []
  const filterCategories = [...new Set([...categories, ...source.map((expense) => expense.category)])]
  const filtered = useMemo(() => source.filter((expense) => (!debouncedSearch || expense.title.toLowerCase().includes(debouncedSearch.toLowerCase())) && (!category || expense.category === category) && (!from || expense.date >= from) && (!to || expense.date <= to)), [source, debouncedSearch, category, from, to])
  const sorted = useMemo(() => [...filtered].sort((a, b) => {
    if (sort === 'oldest') return a.date.localeCompare(b.date) || a.id - b.id
    if (sort === 'amount-high') return b.amount - a.amount
    if (sort === 'amount-low') return a.amount - b.amount
    return b.date.localeCompare(a.date) || b.id - a.id
  }), [filtered, sort])
  const pageResult = query.data?.kind === 'page' ? query.data.result : null
  const serverMode = pageResult !== null
  const totalPages = pageResult ? pageResult.totalPages : Math.max(1, Math.ceil(sorted.length / PAGE_SIZE))
  const visible = serverMode ? sorted : sorted.slice(page * PAGE_SIZE, (page + 1) * PAGE_SIZE)
  const hasFilters = Boolean(search || category || from || to)
  const clearFilters = () => { setSearch(''); setDebouncedSearch(''); setCategory(''); setFrom(''); setTo(''); setSort('newest') }

  return <>
    <div className="toolbar-card"><div className="toolbar-search"><Search size={17}/><input aria-label="Search expenses by title" placeholder="Search your transactions…" value={search} onChange={(e) => setSearch(e.target.value)} /></div><span className="toolbar-separator"/><label className="toolbar-select"><SlidersHorizontal size={15}/><select value={category} aria-label="Filter by category" onChange={(e) => setCategory(e.target.value)}><option value="">All categories</option>{filterCategories.map((item) => <option key={item}>{item}</option>)}</select><ChevronDown size={13}/></label><label className="toolbar-select sort-select"><ArrowDownUp size={15}/><select value={sort} aria-label="Sort transactions" onChange={(e) => setSort(e.target.value)}><option value="newest">Newest first</option><option value="oldest">Oldest first</option><option value="amount-high">Amount: high to low</option><option value="amount-low">Amount: low to high</option></select><ChevronDown size={13}/></label><button className="button button-primary toolbar-add" onClick={() => setAdding(true)}><CirclePlus size={16}/><span>Add expense</span></button></div>
    <details className="date-filter"><summary><CalendarDays size={15}/> Date range <ChevronDown size={13}/></summary><div className="date-popover"><label>From<input type="date" value={from} onChange={(e) => setFrom(e.target.value)} /></label><label>To<input type="date" value={to} onChange={(e) => setTo(e.target.value)} /></label><button onClick={() => { setFrom(''); setTo('') }}>Clear dates</button></div></details>
    {notice && <div className="inline-success"><Check size={15}/>{notice}</div>}
    <section className="surface transaction-table-card">
      <div className="table-heading"><div><span className="eyebrow">YOUR ACTIVITY</span><h2>All transactions<span className="heading-period">.</span></h2></div><div className="table-heading-meta"><span className="result-count">{pageResult ? pageResult.totalElements : sorted.length} {hasFilters ? 'matching' : 'recorded'} entries</span>{hasFilters && <button className="clear-filters" onClick={clearFilters}><FilterX size={14}/> Clear filters</button>}</div></div>
      {query.isLoading ? <div className="table-loading"><LoadingBlock label="Collecting your transactions"/><div className="skeleton-rows"><i/><i/><i/><i/></div></div> : query.isError ? <PageError message={errorMessage(query.error, 'Unable to load your transactions.')} retry={() => query.refetch()} /> : visible.length ? <>
        <div className="expense-table-wrap"><table className="expense-table"><thead><tr><th>DESCRIPTION</th><th>CATEGORY</th><th>DATE</th><th>AMOUNT</th><th><span className="sr-only">Actions</span></th></tr></thead><tbody>{visible.map((expense, index) => <tr key={expense.id}><td><div className="table-merchant"><span className={`transaction-monogram monogram-${index % 5}`}>{initials(expense.title)}</span><span><strong>{expense.title}</strong><small>{expense.description || (expense.receiptPath ? 'Receipt attached' : 'Expense recorded')}</small></span></div></td><td><span className={`category-tag category-tag-${index % 5}`}><i/>{expense.category}</span></td><td className="table-date">{dateLabel(expense.date)}</td><td className="table-amount">{money(expense.amount)}</td><td><div className="row-actions"><button aria-label={`Edit ${expense.title}`} onClick={() => setEditing(expense)}><Pencil size={15}/></button><button aria-label={`Delete ${expense.title}`} onClick={() => setConfirmDelete(expense)}><Trash2 size={15}/></button></div></td></tr>)}</tbody></table></div>
        <div className="mobile-expense-list">{visible.map((expense, index) => <article className="mobile-expense-card" key={expense.id}><div className="mobile-expense-top"><div className="table-merchant"><span className={`transaction-monogram monogram-${index % 5}`}>{initials(expense.title)}</span><span><strong>{expense.title}</strong><small>{expense.category} · {dateLabel(expense.date)}</small></span></div><strong>{money(expense.amount)}</strong></div>{expense.description && <p>{expense.description}</p>}<div className="mobile-expense-actions"><button onClick={() => setEditing(expense)}><Pencil size={14}/> Edit</button><button onClick={() => setConfirmDelete(expense)}><Trash2 size={14}/> Delete</button></div></article>)}</div>
      </> : <EmptyState title={hasFilters ? 'No matches this time' : 'Your story starts here'} detail={hasFilters ? 'Try widening your date range or changing the filters.' : 'Add your first transaction and begin seeing the bigger picture.'} action={hasFilters ? <button className="text-button" onClick={clearFilters}>Clear your filters</button> : <button className="text-button" onClick={() => setAdding(true)}>Add an expense <ArrowRight size={13}/></button>} />}
      {!query.isLoading && !query.isError && totalPages > 1 && <div className="pagination"><span>Page {page + 1} of {totalPages}</span><div><button aria-label="Previous page" disabled={page === 0} onClick={() => setPage((n) => Math.max(0, n - 1))}><ArrowLeft size={15}/></button><button aria-label="Next page" disabled={page + 1 >= totalPages} onClick={() => setPage((n) => n + 1)}><ArrowRight size={15}/></button></div></div>}
    </section>
    {(adding || editing) && <ExpenseForm initial={editing} busy={create.isPending || update.isPending} onClose={() => { setAdding(false); setEditing(undefined) }} onSubmit={(values) => editing ? update.mutate({ id: editing.id, values }) : create.mutate(values)} />}
    {confirmDelete && <div className="modal-backdrop"><section className="modal-panel confirm-panel" role="dialog" aria-modal="true" onKeyDown={(event) => manageDialogKeyboard(event, () => setConfirmDelete(null))}><span className="confirm-icon"><Trash2 size={19}/></span><h2>Remove this transaction?</h2><p><b>{confirmDelete.title}</b> · {money(confirmDelete.amount)} will be removed from your records.</p><div className="modal-actions"><button autoFocus className="button button-quiet" onClick={() => setConfirmDelete(null)}>Keep it</button><button className="button button-danger" disabled={remove.isPending} onClick={() => remove.mutate(confirmDelete.id)}>{remove.isPending ? 'Removing…' : 'Remove transaction'}</button></div></section></div>}
    {(create.isError || update.isError || remove.isError) && <div className="toast-error" role="alert">{errorMessage(create.error || update.error || remove.error, 'Your changes could not be saved.')}</div>}
  </>
}
