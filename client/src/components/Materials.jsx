function isLowStock(material) {
  return Number(material.availableQuantity ?? material.quantity) < 300 || Number(material.inspectionShortageCount || 0) > 0
}

function formatQuantity(value) {
  return Number(value).toLocaleString(undefined, { maximumFractionDigits: 2 })
}

function MaterialTable({ materials, onEdit, onDelete, emptyMessage }) {
  return <div className="table-wrap"><table><thead><tr><th>Material ID</th><th>Material</th><th>Unit price</th><th>Available stock</th><th>Supplier</th><th>Branch</th><th>Availability</th><th>Actions</th></tr></thead><tbody>
    {materials.map((material) => {
      const lowStock = isLowStock(material)
      return <tr key={material.id}>
        <td><strong>{material.materialCode}</strong><small>Low stock below 300 {material.unit}</small></td>
        <td>{material.name}{Number(material.inspectionShortageCount) > 0 && <><small className="form-error">Inspection needs up to {formatQuantity(material.inspectionShortageQuantity)} {material.unit}; replenish stock.</small>{(material.inspectionShortageReasons || []).map((reason) => <small className="form-error" key={reason}>{reason}</small>)}</>}</td>
        <td>{Number(material.price || 0).toLocaleString()}</td>
        <td><strong>{formatQuantity(material.availableQuantity ?? material.quantity)} {material.unit}</strong></td>
        <td>{material.supplier || '—'}</td>
        <td><span className="branch-tag"><i />{material.branch}</span></td>
        <td><span className={`status ${lowStock ? 'fabrication' : 'delivery'}`}>{lowStock ? 'Low stock' : 'Available'}</span></td>
        <td className="row-actions"><button className="action-button edit-action" onClick={() => onEdit(material)}>Update</button><button className="action-button delete-action" onClick={() => onDelete(material.id)}>Remove</button></td>
      </tr>
    })}
    {!materials.length && <tr><td colSpan="8">{emptyMessage}</td></tr>}
  </tbody></table></div>
}

function Materials({ materials, onCreate, onEdit, onDelete }) {
  const lowStock = materials.filter(isLowStock)
  const available = materials.filter((material) => !isLowStock(material))

  return <>
    <section className="panel orders-panel">
      <div className="panel-heading"><div><h2>Low stock</h2><p className="muted">{lowStock.length} materials need replenishment. Stock below 300 or uncovered site inspection demand appears here.</p></div></div>
      <MaterialTable materials={lowStock} onEdit={onEdit} onDelete={onDelete} emptyMessage="No materials currently need replenishment." />
    </section>
    <section className="panel orders-panel">
      <div className="panel-heading"><div><h2>Materials</h2><p className="muted">{available.length} materials with sufficient available stock.</p></div></div>
      <MaterialTable materials={available} onEdit={onEdit} onDelete={onDelete} emptyMessage="No other materials have been added for this branch." />
      <button className="button primary module-action" onClick={onCreate}>+ Add material stock</button>
    </section>
  </>
}

export default Materials
