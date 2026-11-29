import { useState } from 'react'

function SiteInspections({ inspections, orders, materials, branch, onCreate, onEdit }) {
  const orderName = (id) => orders.find((order) => order.dbId === id)?.id || `Order #${id}`
  return <section className="panel orders-panel"><div className="panel-heading"><div><h2>Site inspections</h2><p className="muted">Schedule visits, confirm requirements, and check stock</p></div><button className="button primary" onClick={() => onCreate(null)}>+ Schedule inspection</button></div><div className="table-wrap"><table><thead><tr><th>Order</th><th>Date</th><th>Inspector</th><th>Status</th><th>Product / quantity</th><th>Measurements</th><th>Actions</th></tr></thead><tbody>{inspections.map((item) => { const material = materials.find((entry) => entry.id === item.materialId); return <tr key={item.id}><td><strong>{orderName(item.orderId)}</strong></td><td>{item.scheduledDate || 'Not scheduled'}</td><td>{item.inspector || 'Unassigned'}</td><td><span className="status inspection">{item.status}</span></td><td>{material ? `${material.name} — ${item.requestedQuantity ?? 'Quantity pending'} ${material.unit}` : 'Pending'}</td><td>{item.measurements || 'Pending'}</td><td><button className="action-button edit-action" onClick={() => onEdit(item)}>Update</button></td></tr>})}{!inspections.length && <tr><td colSpan="7">No site inspections have been scheduled.</td></tr>}</tbody></table></div></section>
}

function dateInputValue(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

export function SiteInspectionModal({ inspection, orders, materials, branch, onClose, onSubmit }) {
  const editing = Boolean(inspection)
  const initialOrder = orders.find((order) => order.dbId === inspection?.orderId)
  const [selectedOrderId, setSelectedOrderId] = useState(String(inspection?.orderId || ''))
  const [materialId, setMaterialId] = useState(String(inspection?.materialId || initialOrder?.materialId || ''))
  const [status, setStatus] = useState(inspection?.status === 'Rejected' ? 'Scheduled' : inspection?.status || 'Scheduled')
  const selectedOrder = orders.find((order) => String(order.dbId) === selectedOrderId)
  const inspectionBranch = inspection?.branch || selectedOrder?.branch || (branch === 'All branches' ? 'Homagama' : branch)
  const branchMaterials = materials.filter((material) => material.branch === inspectionBranch)
  const selectedMaterial = branchMaterials.find((material) => String(material.id) === materialId)
  const submit = (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    onSubmit({ orderId: Number(editing ? inspection.orderId : selectedOrderId), branch: inspectionBranch, status: form.get('status'), scheduledDate: form.get('scheduledDate'), inspector: form.get('inspector'), measurements: form.get('measurements'), notes: form.get('notes'), materialId: materialId ? Number(materialId) : null, requestedQuantity: form.get('requestedQuantity') ? Number(form.get('requestedQuantity')) : null })
  }
  return <div className="modal-backdrop" onMouseDown={onClose}><div className="modal" onMouseDown={(event) => event.stopPropagation()}><div className="modal-heading"><h2>{editing ? 'Update site inspection' : 'Schedule site inspection'}</h2><button className="close-button" onClick={onClose}>x</button></div><form onSubmit={submit}>{editing ? <><input type="hidden" name="orderId" value={inspection.orderId} /><label>Order<input value={`${selectedOrder?.id || `Order #${inspection.orderId}`} - ${selectedOrder?.customer || ''}`} readOnly /></label></> : <label>Order<select name="orderId" required value={selectedOrderId} onChange={(event) => { setSelectedOrderId(event.target.value); const order = orders.find((item) => String(item.dbId) === event.target.value); setMaterialId(String(order?.materialId || '')) }}><option value="">Select inspection-required order</option>{orders.filter((order) => order.measurementMode === 'Inspection required' && order.status === 'Quotation').map((order) => <option value={order.dbId} key={order.dbId}>{order.id} - {order.customer}</option>)}</select></label>}<label>Visit date<input name="scheduledDate" type="date" required defaultValue={dateInputValue(inspection?.scheduledDate)} /></label><label>Inspector<input name="inspector" required defaultValue={inspection?.inspector || ''} /></label><label>Status<select name="status" value={status} onChange={(event) => setStatus(event.target.value)}>{['Scheduled', 'In Progress', 'Completed'].map((value) => <option key={value}>{value}</option>)}</select></label><label>Product / material<select value={materialId} onChange={(event) => setMaterialId(event.target.value)}><option value="">Select material</option>{branchMaterials.map((material) => <option value={material.id} key={material.id}>{material.name} — {material.availableQuantity ?? material.quantity} {material.unit} available</option>)}</select></label><label>Requested quantity<input name="requestedQuantity" type="number" min="0.01" step="0.01" required={status === 'Completed'} defaultValue={inspection?.requestedQuantity ?? ''} /><small>{selectedMaterial ? `Available stock: ${selectedMaterial.availableQuantity ?? selectedMaterial.quantity} ${selectedMaterial.unit}` : 'Select a material to see available stock'}</small></label><label>Measurements<textarea name="measurements" required={status === 'Completed'} defaultValue={inspection?.measurements || ''} placeholder="Record confirmed customer measurements" /></label><label>Notes<textarea name="notes" defaultValue={inspection?.notes || ''} /></label><label>Branch<input value={inspectionBranch} readOnly /><input type="hidden" name="branch" value={inspectionBranch} /></label><div className="form-actions"><button type="button" className="button secondary" onClick={onClose}>Cancel</button><button className="button primary">{editing ? 'Save changes' : 'Schedule inspection'}</button></div></form></div></div>
}

export default SiteInspections
