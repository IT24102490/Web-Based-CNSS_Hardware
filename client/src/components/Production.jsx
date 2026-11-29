import { useState } from 'react'

function Production({ jobs, orders, onCreate, onEdit, onAllocate }) {
    const orderName = (id) => orders.find((order) => order.dbId === id)?.id || `Order #${id}`

    return <section className="panel orders-panel">
        <div className="panel-heading"><div><h2>Production jobs</h2><p className="muted">{jobs.length} active fabrication jobs</p></div><button className="button primary" onClick={onCreate}>+ Start production job</button></div>
        <div className="table-wrap"><table><thead><tr><th>Order</th><th>Stage</th><th>Progress</th><th>Status</th><th>Final quotation</th><th>Actions</th></tr></thead><tbody>
            {jobs.map((job) => <tr key={job.id}><td><strong>{orderName(job.orderId)}</strong><small>{job.dueDate || 'No due date'}</small></td><td>{job.stage}</td><td>{job.progress}%</td><td><span className="status fabrication">{job.status}</span></td><td>{Number(job.quotationAmount || 0).toLocaleString()}</td><td className="row-actions"><button className="action-button edit-action" onClick={() => onEdit(job)}>Update</button><button className="action-button edit-action" onClick={() => onAllocate(job)}>Materials</button></td></tr>)}
            {!jobs.length && <tr><td colSpan="6">No production jobs have been created for this branch.</td></tr>}
        </tbody></table></div>
    </section>
}

function dateInputValue(value) {
    if (!value) return ''
    const date = new Date(value)
    if (Number.isNaN(date.getTime())) return ''
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

export function ProductionModal({ job, eligibleOrders, onClose, onSubmit }) {
    const editing = Boolean(job)
    const [selectedOrderId, setSelectedOrderId] = useState(job ? String(job.orderId) : '')
    const selectedOrder = eligibleOrders.find((order) => String(order.dbId) === selectedOrderId)
    const branch = selectedOrder?.branch || job?.branch || ''
    const quotationAmount = selectedOrder?.quotationAmount ?? job?.quotationAmount
    const orderLabel = selectedOrder ? `${selectedOrder.id} - ${selectedOrder.customer}` : `Order #${job?.orderId || ''}`
    const submit = (event) => {
        event.preventDefault()
        const form = new FormData(event.currentTarget)
        onSubmit({
            orderId: Number(editing ? job.orderId : selectedOrderId),
            branch,
            startDate: form.get('startDate'),
            dueDate: form.get('dueDate'),
            stage: form.get('stage'),
            progress: Number(form.get('progress')),
            status: form.get('status'),
        })
    }
    return <div className="modal-backdrop" onMouseDown={onClose}><div className="modal" onMouseDown={(event) => event.stopPropagation()}><div className="modal-heading"><h2>{editing ? 'Update production job' : 'Start production job'}</h2><button className="close-button" onClick={onClose}>x</button></div><form onSubmit={submit}>
        {editing ? <label>Order<input value={orderLabel} readOnly /><input type="hidden" name="orderId" value={job.orderId} /></label> : <label>Accepted order<select name="orderId" required value={selectedOrderId} onChange={(event) => setSelectedOrderId(event.target.value)} disabled={!eligibleOrders.length}><option value="">{eligibleOrders.length ? 'Select accepted order' : 'No accepted orders ready for production'}</option>{eligibleOrders.map((order) => <option value={order.dbId} key={order.dbId}>{order.id} - {order.customer}</option>)}</select></label>}
        <label>Final quotation amount<input value={quotationAmount == null ? '' : `LKR ${Number(quotationAmount).toLocaleString()}`} readOnly placeholder="Select an accepted order" /></label>
        <div className="form-row"><label>Start date<input name="startDate" type="date" required defaultValue={dateInputValue(job?.startDate)} /></label><label>Due date<input name="dueDate" type="date" defaultValue={dateInputValue(job?.dueDate)} /></label></div>
        <div className="form-row"><label>Stage<select name="stage" defaultValue={job?.stage || 'Cutting'}>{['Cutting', 'Welding', 'Assembly', 'Finishing', 'Rework'].map((value) => <option key={value}>{value}</option>)}</select></label><label>Progress (%)<input name="progress" type="number" min="0" max="100" required defaultValue={job?.progress ?? 0} /></label></div>
        <label>Status<select name="status" defaultValue={['Fabrication', 'Rework', 'Completed'].includes(job?.status) ? job.status : 'Fabrication'}><option>Fabrication</option><option>Rework</option><option>Completed</option></select></label>
        <label>Inspector<input value="Quotation & Site Inspection" readOnly /></label>
        <label>Branch<input value={branch} readOnly placeholder="Selected automatically from the order" /><input type="hidden" name="branch" value={branch} /></label>
        <div className="form-actions"><button type="button" className="button secondary" onClick={onClose}>Cancel</button><button className="button primary" disabled={!branch || (!editing && !eligibleOrders.length)}>{editing ? 'Save changes' : 'Create job'}</button></div>
    </form></div></div>
}

export function MaterialAllocationModal({ job, materials, onClose, onSubmit }) {
    const submit = (event) => { event.preventDefault(); const form = new FormData(event.currentTarget); onSubmit({ materialId: Number(form.get('materialId')), requiredQuantity: Number(form.get('requiredQuantity')), allocatedQuantity: Number(form.get('allocatedQuantity')), usedQuantity: Number(form.get('usedQuantity')) }) }
    return <div className="modal-backdrop" onMouseDown={onClose}><div className="modal" onMouseDown={(event) => event.stopPropagation()}><div className="modal-heading"><h2>Allocate materials</h2><button className="close-button" onClick={onClose}>x</button></div><form onSubmit={submit}><label>Material<select name="materialId" required>{materials.map((material) => <option value={material.id} key={material.id}>{material.name} ({material.quantity} {material.unit} in stock)</option>)}</select></label><label>Required quantity<input name="requiredQuantity" type="number" min="0.01" step="0.01" required /></label><label>Allocated quantity<input name="allocatedQuantity" type="number" min="0" step="0.01" required defaultValue="0" /></label><label>Used quantity<input name="usedQuantity" type="number" min="0" step="0.01" required defaultValue="0" /></label><div className="form-actions"><button type="button" className="button secondary" onClick={onClose}>Cancel</button><button className="button primary">Save material</button></div></form></div></div>
}

function StatusField({ name, value, options }) { return <label>{name.replace(/([A-Z])/g, ' $1').replace(/^./, (letter) => letter.toUpperCase())}<select name={name} defaultValue={value || options[0]}>{options.map((option) => <option key={option}>{option}</option>)}</select></label> }

export default Production
