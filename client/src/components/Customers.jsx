function Customers({ customers, archivedCustomers = [], onCreate, onEdit, onArchive, canManage }) {
  return (
    <>
    <section className="panel orders-panel">
      <div className="panel-heading">
        <div>
          <h2>Customer directory</h2>
          <p className="muted">{customers.length} records in the shared system</p>
        </div>
      </div>
      <div className="customer-grid">
        {customers.map((customer) => <CustomerCard customer={customer} key={customer.id} onEdit={onEdit} onArchive={onArchive} canManage={canManage} />)}
      </div>
      {canManage && <button className="button primary module-action" onClick={onCreate}>+ Create customer</button>}
    </section>
    {canManage && <section className="panel orders-panel">
      <div className="panel-heading"><div><h2>Archived customers</h2><p className="muted">{archivedCustomers.length} archived records</p></div></div>
      <div className="customer-grid">
        {archivedCustomers.map((customer) => <CustomerCard customer={customer} key={customer.id} canManage={false} />)}
      </div>
      {!archivedCustomers.length && <p className="muted">No customers have been archived.</p>}
    </section>}
    </>
  )
}

function CustomerCard({ customer, onEdit, onArchive, canManage }) {
  const initials = customer.name.split(' ').map((part) => part[0]).join('')

  return (
    <div className="customer-card">
      <div className="customer-avatar">{initials}</div>
      <div>
        <strong>{customer.name}</strong>
        <p>{customer.phone}</p>
        <small>{customer.id} / {customer.branch} / {customer.orders} orders</small>
        {canManage && <span className="row-actions"><button className="action-button edit-action" onClick={() => onEdit(customer)}>Edit</button><button className="action-button delete-action" onClick={() => onArchive(customer.dbId)}>Archive</button></span>}
      </div>
    </div>
  )
}

export default Customers
