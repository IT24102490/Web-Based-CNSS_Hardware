function Quotations({ quotations, materials, onCreate, onEdit, onDelete }) {
  return <section className="panel orders-panel">
    <div className="panel-heading"><div><h2>Quotation register</h2><p className="muted">{quotations.length} quotations in the selected branch</p></div></div>
    <div className="table-wrap"><table><thead><tr><th>Quotation</th><th>Customer</th><th>Material</th><th>Quantity</th><th>Date</th><th>Labour cost</th><th>Total amount</th><th>Valid until</th><th>Status</th><th>Actions</th></tr></thead><tbody>
      {quotations.map((quotation) => {
        const material = materials.find((item) => item.id === quotation.materialId)
        return <tr key={quotation.id}>
          <td><strong>QUO-{String(quotation.id).padStart(4, '0')}</strong></td>
          <td>{quotation.customerName}</td>
          <td>{material?.name || '—'}</td>
          <td>{quotation.quantity == null ? '—' : `${Number(quotation.quantity).toLocaleString()} ${material?.unit || ''}`}</td>
          <td>{quotation.quotationDate}</td>
          <td>{Number(quotation.labourCost || 0).toLocaleString()}</td>
          <td>{Number(quotation.amount).toLocaleString()}</td>
          <td>{quotation.validUntil}</td>
          <td><span className="status quotation">{quotation.status}</span></td>
          <td className="row-actions"><button className="action-button edit-action" onClick={() => onEdit(quotation)}>Edit</button><button className="action-button delete-action" onClick={() => onDelete(quotation.id)}>Delete</button></td>
        </tr>
      })}
      {!quotations.length && <tr><td colSpan="10">No quotations have been created.</td></tr>}
    </tbody></table></div>
    <button className="button primary module-action" onClick={onCreate}>+ Create quotation</button>
  </section>
}

export default Quotations
