import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowDownToLine, ArrowUpRight, FileImage, FileText, Paperclip, Receipt, UploadCloud } from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import { expenseApi } from '../api/expenseApi'
import { errorMessage } from '../api/client'
import { EmptyState, LoadingBlock, PageError } from '../components/States'
import { dateLabel, money } from '../lib/format'
import type { Expense } from '../types/api'

export default function Receipts() {
  const qc = useQueryClient()
  const [selected, setSelected] = useState('')
  const [file, setFile] = useState<File | null>(null)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const expenses = useQuery({ queryKey: ['expenses', 'all'], queryFn: expenseApi.all })
  const receiptUrl = useMemo(() => file ? URL.createObjectURL(file) : '', [file])
  useEffect(() => () => { if (receiptUrl) URL.revokeObjectURL(receiptUrl) }, [receiptUrl])
  const upload = useMutation({ mutationFn: ({ id, file: picked }: { id: number; file: File }) => expenseApi.uploadReceipt(id, picked), onSuccess: () => { qc.invalidateQueries({ queryKey: ['expenses'] }); setFile(null); setMessage('Receipt attached to your expense.'); setError(''); setTimeout(() => setMessage(''), 3500) }, onError: (err) => setError(errorMessage(err, 'We could not upload this receipt. Try another file or enter the expense manually.')) })
  const records = expenses.data ?? []
  const withReceipts = records.filter((expense) => expense.receiptPath)
  const selectedExpense = records.find((expense) => String(expense.id) === selected)
  const download = async (expense: Expense) => {
    try {
      const blob = await expenseApi.downloadReceipt(expense.id)
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a'); link.href = url; link.download = expense.receiptPath?.split('/').pop() || `receipt-${expense.id}`; link.click()
      URL.revokeObjectURL(url)
    } catch (err) { setError(errorMessage(err, 'We could not open this receipt.')) }
  }
  const openReceipt = async (expense: Expense) => {
    try {
      const blob = await expenseApi.downloadReceipt(expense.id)
      const url = URL.createObjectURL(blob); window.open(url, '_blank', 'noopener,noreferrer'); window.setTimeout(() => URL.revokeObjectURL(url), 60_000)
    } catch (err) { setError(errorMessage(err, 'We could not open this receipt.')) }
  }
  return <>
    <section className="receipt-intro"><div><span className="eyebrow">DOCUMENTS, ATTACHED TO SPENDING</span><h2>Keep the paper trail<br/><em>light.</em></h2><p>Receipts are stored with their expense. Upload a file below, then open it directly from the matching record.</p><div className="receipt-limit"><Paperclip size={14}/> PDF, JPG or PNG <i/> Up to 10 MB</div></div><div className="receipt-illustration"><div className="receipt-back"/><div className="receipt-sheet"><span className="receipt-brand-mark"><Receipt size={16}/></span><span className="receipt-line long"/><span className="receipt-line"/><span className="receipt-line short"/><span className="receipt-rule"/><span className="receipt-total">₹ ····</span><span className="receipt-stamp"><FileText size={17}/></span></div><span className="receipt-star star-a">✳</span><span className="receipt-star star-b">✦</span></div></section>
    {message && <div className="inline-success">{message}</div>}{error && <div className="form-alert receipt-alert" role="alert">{error}</div>}
    <section className="receipts-layout"><article className="surface upload-panel"><div className="section-head"><div><span className="eyebrow">ATTACH A RECEIPT</span><h2>Make it easy to find<span className="heading-period">.</span></h2></div><span className="upload-index">01</span></div>
      {expenses.isLoading ? <LoadingBlock label="Finding your expense records"/> : expenses.isError ? <PageError message={errorMessage(expenses.error, 'Unable to load expenses.')} retry={() => expenses.refetch()} /> : records.length ? <><label className="receipt-select-label">Which expense belongs to this receipt?<select value={selected} onChange={(e) => { setSelected(e.target.value); setError('') }}><option value="">Select an expense</option>{records.map((expense) => <option key={expense.id} value={expense.id}>{expense.title} · {money(expense.amount)} · {dateLabel(expense.date)}{expense.receiptPath ? ' (replace receipt)' : ''}</option>)}</select></label>
        <label className={`dropzone ${file ? 'dropzone-picked' : ''}`}><input type="file" accept="application/pdf,image/jpeg,image/png,.pdf,.jpg,.jpeg,.png" onChange={(e) => { setFile(e.target.files?.[0] ?? null); setError('') }} /><span className="dropzone-icon">{file?.type.startsWith('image/') ? <FileImage size={22}/> : <UploadCloud size={22}/>}</span><strong>{file ? file.name : 'Drop a receipt here'}</strong><span>{file ? `${(file.size / 1024 / 1024).toFixed(2)} MB · ready to upload` : 'or click to browse your files'}</span><small>PDF, JPG or PNG · 10 MB max</small></label>
        {file?.type.startsWith('image/') && <div className="receipt-preview"><img src={receiptUrl} alt="Selected receipt preview"/><span>Preview before upload</span></div>}{file?.type === 'application/pdf' && <div className="pdf-preview"><FileText size={16}/><span>{file.name}</span><small>PDF selected · review the file before attaching</small></div>}
        <button className="button button-primary full-button" disabled={!file || !selectedExpense || upload.isPending} onClick={() => file && selectedExpense && upload.mutate({ id: selectedExpense.id, file })}>{upload.isPending ? 'Uploading securely…' : <><UploadCloud size={16}/> Attach to expense</>}</button>
      </> : <EmptyState title="Add an expense first" detail="Receipts are attached to an existing transaction. Create one before uploading a receipt." />}</article>
      <article className="surface attached-panel"><div className="section-head"><div><span className="eyebrow">YOUR FILE CABINET</span><h2>Attached receipts<span className="heading-period">.</span></h2></div><span className="receipt-count">{withReceipts.length.toString().padStart(2,'0')}</span></div>
        {expenses.isLoading ? <LoadingBlock label="Locating attached receipts"/> : expenses.isError ? null : withReceipts.length ? <div className="attached-list">{withReceipts.map((expense, i) => <div className="attached-row" key={expense.id}><div className={`attached-file-icon file-icon-${i % 4}`}><FileText size={18}/></div><div className="attached-meta"><strong>{expense.title}</strong><span>{expense.category} · {dateLabel(expense.date)}</span><small>{expense.receiptPath?.toLowerCase().endsWith('.pdf') ? 'PDF document' : 'Receipt file'} · {money(expense.amount)}</small></div><div className="attached-actions"><button aria-label={`Open receipt for ${expense.title}`} onClick={() => openReceipt(expense)}><ArrowUpRight size={15}/></button><button aria-label={`Download receipt for ${expense.title}`} onClick={() => download(expense)}><ArrowDownToLine size={15}/></button></div></div>)}</div> : <EmptyState title="No receipts attached" detail="Files you attach to expenses will be organized here." />}
        <div className="receipt-privacy"><span className="privacy-lock">⌑</span><p>Receipts are private to your account and only accessible with your signed-in session.</p></div>
      </article>
    </section>
  </>
}
