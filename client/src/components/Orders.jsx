function Orders({ orders, onCreate, onEdit, onDelete }) {
  const rejectedOrders = orders.filter((order) => order.status === 'Rejected')
  return (
    <section className="panel orders-panel">
      <div className="panel-heading">
        <div>
          <h2>Order queue</h2>
          <p className="muted">{orders.length} orders in the selected branch</p>
        </div>
      </div>
      {rejectedOrders.length > 0 && <div className="order-rejection-notice" role="alert"><strong>{rejectedOrders.length} order{rejectedOrders.length === 1 ? '' : 's'} rejected after site inspection.</strong> Review the rejection reason in the order list below.</div>}
      <OrderTable orders={orders} onEdit={onEdit} onDelete={onDelete} />
      <button className="button primary module-action" onClick={onCreate}>+ Register order</button>
    </section>
  )
}

export function OrderTable({ orders, onEdit, onDelete }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Order</th><th>Customer</th><th>Branch</th><th>Status</th><th>Due date</th><th>Value</th>{onEdit && <th>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr key={order.id}>
              <td><strong>{order.id}</strong><small>{order.type}</small></td>
              <td>{order.customer}</td>
              <td><span className="branch-tag"><i />{order.branch}</span></td>
              <td><span className={`status ${order.status.toLowerCase()}`}>{order.status}</span>{order.rejectionReason && <small className="form-error">{order.rejectionReason}</small>}</td>
              <td>{order.due}</td>
              <td><strong>{order.value}</strong></td>
              {onEdit && <td className="row-actions"><button className="action-button edit-action" onClick={() => onEdit(order)} title={`Edit ${order.id}`}>Edit</button><button className="action-button delete-action" onClick={() => onDelete(order.dbId)} title={`Delete ${order.id}`}>Delete</button></td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default Orders
