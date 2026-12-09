import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useForm } from 'react-hook-form'
import { api } from '../api/client'
import { useEffect, useState } from 'react'
import type { Expense, ExpenseInput } from '../types/api'
import { X } from 'lucide-react'
import { todayInput } from '../lib/format'
import { manageDialogKeyboard } from '../lib/dialog'

const schema = z.object({
  title: z.string().trim().min(1, 'Add a description'),
  amount: z.coerce.number().positive('Amount must be greater than zero'),
  category: z.string().trim().min(1, 'Choose a category'),
  date: z.string().min(1, 'Choose a date'),
  description: z.string().optional(),
})
type FormInput = z.input<typeof schema>
type FormValues = z.output<typeof schema>
const categories = ['Food', 'Transport', 'Shopping', 'Bills', 'Health', 'Entertainment', 'Travel', 'Education', 'Other']

export function ExpenseForm({ initial, busy, onClose, onSubmit }: {
  initial?: Expense; busy: boolean; onClose: () => void; onSubmit: (values: ExpenseInput) => void
}) {
  const [scanning, setScanning] = useState(false)
  const [scanMessage, setScanMessage] = useState('')
  async function scan(file?: File) {
    if (!file) return
    if (file.size > 4 * 1024 * 1024) { setScanMessage('Choose an image under 4 MB.'); return }
    setScanning(true)
    try {
      const body = new FormData()
      body.append('file', file)
      const { data } = await api.post('/api/receipts/scan', body, {timeout: 45000})
      if (data.merchant) setValue('title', data.merchant)
      if (data.amount > 0) setValue('amount', data.amount)
      if (data.category) setValue('category', data.category)
      setScanMessage('Review the suggested fields and date, then confirm with Add expense.')
    } catch { setScanMessage('Could not read this receipt. You can enter the details below.') }
    finally { setScanning(false) }
  }
  const { register, setValue, handleSubmit, formState: { errors }, reset } = useForm<FormInput, unknown, FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { title: initial?.title ?? '', amount: initial?.amount, category: initial?.category ?? '', date: initial?.date ?? todayInput(), description: initial?.description ?? '' },
  })
  useEffect(() => { reset({ title: initial?.title ?? '', amount: initial?.amount, category: initial?.category ?? '', date: initial?.date ?? todayInput(), description: initial?.description ?? '' }) }, [initial, reset])
  return <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) onClose() }}>
    <section className="modal-panel" role="dialog" aria-modal="true" aria-labelledby="expense-modal-title" onKeyDown={(event) => manageDialogKeyboard(event, onClose)}>
      <header className="modal-header"><div><span className="eyebrow">{initial ? 'REFINE THE RECORD' : 'NEW TRANSACTION'}</span><h2 id="expense-modal-title">{initial ? 'Edit expense' : 'Add an expense'}</h2></div><button className="icon-button" onClick={onClose} aria-label="Close"><X size={18} /></button></header>
      <form onSubmit={handleSubmit((values) => onSubmit({ ...values, description: values.description || undefined }))} className="expense-form">
        {!initial && <label>Scan a receipt with AI
          <small>Choosing a JPEG or PNG sends it to the configured AI provider for extraction.</small>
          <input type="file" accept="image/jpeg,image/png" disabled={scanning} onChange={(e) => void scan(e.target.files?.[0])} />
          <small role="status">{scanning ? 'Reading receipt…' : scanMessage}</small></label>}
        <label>Description<input autoFocus placeholder="e.g. Sunday market" {...register('title')} />{errors.title && <small>{errors.title.message}</small>}</label>
        <div className="form-row"><label>Amount<input type="number" min="0.01" step="0.01" placeholder="0.00" {...register('amount')} />{errors.amount && <small>{errors.amount.message}</small>}</label><label>Date<input type="date" {...register('date')} />{errors.date && <small>{errors.date.message}</small>}</label></div>
        <label>Category<input list="expense-categories" placeholder="Choose or type a category" {...register('category')} /><datalist id="expense-categories">{categories.map((category) => <option key={category} value={category} />)}</datalist>{errors.category && <small>{errors.category.message}</small>}</label>
        <label>Note <span className="muted">· optional</span><textarea rows={3} placeholder="A little context for later" {...register('description')} /></label>
        <div className="modal-actions"><button type="button" className="button button-quiet" onClick={onClose}>Cancel</button><button className="button button-primary" disabled={busy || scanning}>{busy ? 'Saving…' : initial ? 'Save changes' : 'Add expense'}</button></div>
      </form>
    </section>
  </div>
}
