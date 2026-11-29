import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import LoginPageComponent from './components/LoginPage.jsx'
import CustomersComponent from './components/Customers.jsx'
import OrdersComponent from './components/Orders.jsx'
import DeliveryComponent from './components/Delivery.jsx'
import MaterialsComponent from './components/Materials.jsx'
import ProductionComponent, { ProductionModal, MaterialAllocationModal } from './components/Production.jsx'
import QuotationsComponent from './components/Quotations.jsx'
import SiteInspectionsComponent, { SiteInspectionModal } from './components/SiteInspections.jsx'
import './App.css'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'
const apiFetch = (path, options = {}) => fetch(`${API_BASE_URL}${path}`, {
  credentials: 'include',
  ...options,
  headers: { ...(options.headers || {}) },
})

const roleAccess = {
  ADMIN: ['Overview', 'Customers', 'Orders', 'Quotations', 'Site inspections', 'Production', 'Materials', 'Delivery & installation', 'User accounts'],
  ORDER_MANAGER: ['Overview', 'Customers', 'Orders'],
  SITE_INSPECTOR: ['Overview', 'Quotations', 'Site inspections'],
  PRODUCTION_STAFF: ['Overview', 'Production', 'Materials'],
  DELIVERY_INSTALLATION_STAFF: ['Overview', 'Delivery & installation'],
}

const workspaceItems = [
  { label: 'Overview', icon: '::' },
  { label: 'Customers', icon: '[]' },
  { label: 'Orders', icon: '##' },
  { label: 'Quotations', icon: '$' },
  { label: 'Site inspections', icon: '[]' },
  { label: 'User accounts', icon: '@' },
]

const operationItems = [
  { label: 'Production', icon: '>>' },
  { label: 'Materials', icon: '()' },
  { label: 'Delivery & installation', icon: '->' },
]

const pipelineStages = [
  { title: 'Quotation', count: '4', color: 'purple', items: ['ORD-2026-015', 'ORD-2026-014'] },
  { title: 'Inspection', count: '6', color: 'blue', items: ['ORD-2026-016', 'ORD-2026-011'] },
  { title: 'Fabrication', count: '8', color: 'orange', items: ['ORD-2026-018', 'ORD-2026-012'] },
  { title: 'Delivery', count: '4', color: 'green', items: ['ORD-2026-017', 'ORD-2026-009'] },
]

const branchOptions = ['All branches', 'Homagama', 'Kotte']

const viewPaths = {
  Overview: '/',
  Customers: '/customers',
  Orders: '/orders',
  Quotations: '/quotations',
  'Site inspections': '/site-inspections',
  Production: '/production',
  Materials: '/materials',
  'Delivery & installation': '/delivery',
  'User accounts': '/users',
}

const pathViews = Object.fromEntries(Object.entries(viewPaths).map(([view, path]) => [path, view]))

const activities = [
  { initials: 'KS', name: 'Kasun S.', text: 'updated fabrication progress', time: '09:42', color: 'orange' },
  { initials: 'NM', name: 'Nimal M.', text: 'scheduled a site inspection', time: '09:18', color: 'blue' },
  { initials: 'RP', name: 'Ruwani P.', text: 'created a new customer', time: '08:56', color: 'green' },
  { initials: 'SA', name: 'Sajith A.', text: 'marked delivery as complete', time: 'Yesterday', color: 'purple' },
]

const moduleCopy = {
  Customers: ['Customers', 'Central customer records for both branches.', 'Create customer'],
  Orders: ['Orders', 'Track every request from registration to completion.', 'Register order'],
  Quotations: ['Quotations', 'Prepare accurate quotations from standard rates.', 'New quotation'],
  'Site inspections': ['Site inspections', 'Schedule visits and capture measurements.', 'Schedule inspection'],
  Production: ['Production', 'Monitor fabrication progress and quality checks.', 'View production queue'],
  Materials: ['Materials', 'Keep material availability visible before fabrication.', 'New purchase request'],
  'Delivery & installation': ['Delivery & installation', 'Coordinate deliveries, lorry assignments and handovers.', 'Schedule delivery'],
  'User accounts': ['User accounts', 'Create staff accounts and assign role-based access.', 'Create user'],
}

function toCustomerRow(customer) {
  return {
    dbId: customer.id,
    id: `CUS-${String(customer.id).padStart(4, '0')}`,
    name: customer.name,
    phone: customer.phone,
    branch: customer.branch,
    orders: customer.orderCount,
    email: customer.email || '',
    address: customer.address || '',
  }
}

function toOrderRow(order) {
  return {
    dbId: order.id,
    id: order.orderNumber,
    customer: order.customerName,
    customerId: order.customerId,
    type: order.productType,
    materialId: order.materialId,
    branch: order.branch,
    status: order.status,
    due: order.dueDate,
    value: order.estimatedValue || '—',
    measurementMode: order.measurementMode,
    measurements: order.measurements || '',
    requestedQuantity: order.requestedQuantity,
    rejectionReason: order.rejectionReason,
  }
}

function toProductionOrderOption(order) {
  return { dbId: order.id, id: order.orderNumber, customer: order.customerName, branch: order.branch, quotationAmount: order.quotationAmount }
}

function App() {
  const navigate = useNavigate()
  const location = useLocation()
  const [user, setUser] = useState(() => {
    const savedUser = sessionStorage.getItem('cnss-user')
    return savedUser ? JSON.parse(savedUser) : null
  })
  const [showCustomerForm, setShowCustomerForm] = useState(false)
  const [editingCustomer, setEditingCustomer] = useState(null)
  const [showOrderForm, setShowOrderForm] = useState(false)
  const [editingOrder, setEditingOrder] = useState(null)
  const [showMaterialForm, setShowMaterialForm] = useState(false)
  const [editingMaterial, setEditingMaterial] = useState(null)
  const [showUserForm, setShowUserForm] = useState(false)
  const [editingUser, setEditingUser] = useState(null)
  const [notice, setNotice] = useState('')
  const [customers, setCustomers] = useState([])
  const [archivedCustomers, setArchivedCustomers] = useState([])
  const [orders, setOrders] = useState([])
  const [materials, setMaterials] = useState([])
  const [quotations, setQuotations] = useState([])
  const [siteInspections, setSiteInspections] = useState([])
  const [inspectionModal, setInspectionModal] = useState(null)
  const [showQuotationForm, setShowQuotationForm] = useState(false)
  const [editingQuotation, setEditingQuotation] = useState(null)
  const [deliveryData, setDeliveryData] = useState({ lorries: [], deliveries: [], teams: [], installations: [] })
  const [productionJobs, setProductionJobs] = useState([])
  const [productionOrders, setProductionOrders] = useState([])
  const [productionModal, setProductionModal] = useState(null)
  const [operationModal, setOperationModal] = useState(null)
  const [users, setUsers] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [sidebarOpen, setSidebarOpen] = useState(true)
  const [darkMode, setDarkMode] = useState(() => localStorage.getItem('cnss-dark-mode') === 'true')
  const [selectedBranch, setSelectedBranch] = useState(() => {
    const savedUser = sessionStorage.getItem('cnss-user')
    const currentUser = savedUser ? JSON.parse(savedUser) : null
    return ['ORDER_MANAGER', 'SITE_INSPECTOR', 'DELIVERY_INSTALLATION_STAFF'].includes(currentUser?.role) ? 'All branches' : currentUser?.branch && currentUser.branch !== 'All branches' ? currentUser.branch : 'All branches'
  })
  const activeView = pathViews[location.pathname] || 'Overview'

  const login = async (username, password) => {
    const response = await apiFetch('/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
    })

    const result = await response.json()
    if (!response.ok) {
      throw new Error(result.message || 'Invalid username or password')
    }

    sessionStorage.setItem('cnss-user', JSON.stringify(result))
    setUser(result)
    setSelectedBranch(result.branch === 'All branches' || ['ORDER_MANAGER', 'SITE_INSPECTOR', 'DELIVERY_INSTALLATION_STAFF'].includes(result.role) ? 'All branches' : result.branch)
    navigate('/')
    setNotice('')
    if (result.role === 'ADMIN') {
      await loadUsers(result.role)
    }
  }

  const logout = async () => {
    await apiFetch('/auth/logout', { method: 'POST' }).catch(() => {})
    sessionStorage.removeItem('cnss-user')
    setUser(null)
    navigate('/login')
  }

  const returnToLogin = (message = '') => {
    sessionStorage.removeItem('cnss-user')
    setUser(null)
    if (message) setNotice(message)
  }

  const changeBranch = (branch) => {
    if (user.branch !== 'All branches' && !['ORDER_MANAGER', 'SITE_INSPECTOR', 'DELIVERY_INSTALLATION_STAFF'].includes(user.role) && branch !== user.branch) {
      return
    }
    setSelectedBranch(branch)
  }

  const loadData = async () => {
    setIsLoading(true)

    try {
      const canAccessMaterials = ['ADMIN', 'PRODUCTION_STAFF', 'SITE_INSPECTOR', 'ORDER_MANAGER'].includes(user?.role)
      const canManageCustomers = ['ADMIN', 'ORDER_MANAGER'].includes(user?.role)
      const canAccessQuotations = ['ADMIN', 'SITE_INSPECTOR'].includes(user?.role)
      const canAccessDelivery = ['ADMIN', 'DELIVERY_INSTALLATION_STAFF'].includes(user?.role)
      const canAccessProduction = ['ADMIN', 'PRODUCTION_STAFF'].includes(user?.role)
      const emptyResponse = () => Promise.resolve({ ok: true, status: 200, json: async () => [] })
      const [customerResponse, archivedCustomerResponse, orderResponse, materialResponse, quotationResponse, lorryResponse, deliveryResponse, teamResponse, installationResponse, productionResponse, productionOrdersResponse, inspectionResponse] = await Promise.all([
        apiFetch('/customers'),
        canManageCustomers ? apiFetch('/customers/archived') : emptyResponse(),
        apiFetch('/orders'),
        canAccessMaterials ? apiFetch('/materials') : emptyResponse(),
        canAccessQuotations ? apiFetch('/quotations') : emptyResponse(),
        canAccessDelivery ? apiFetch('/lorries') : emptyResponse(),
        canAccessDelivery ? apiFetch('/deliveries') : emptyResponse(),
        canAccessDelivery ? apiFetch('/installation-teams') : emptyResponse(),
        canAccessDelivery ? apiFetch('/installations') : emptyResponse(),
        canAccessProduction ? apiFetch('/production-jobs') : emptyResponse(),
        canAccessProduction ? apiFetch('/production-jobs/eligible-orders') : emptyResponse(),
        canAccessQuotations ? apiFetch('/site-inspections') : emptyResponse(),
      ])

      if ([customerResponse, archivedCustomerResponse, orderResponse, materialResponse, quotationResponse, lorryResponse, deliveryResponse, teamResponse, installationResponse, productionResponse, productionOrdersResponse, inspectionResponse].some((response) => response.status === 401)) {
        returnToLogin('Your session has expired. Please sign in again.')
        return
      }
      const namedResponses = [
        ['/customers', customerResponse], ['/customers/archived', archivedCustomerResponse], ['/orders', orderResponse], ['/materials', materialResponse],
        ['/quotations', quotationResponse], ['/lorries', lorryResponse], ['/deliveries', deliveryResponse],
        ['/installation-teams', teamResponse], ['/installations', installationResponse],
        ['/production-jobs', productionResponse], ['/production-jobs/eligible-orders', productionOrdersResponse], ['/site-inspections', inspectionResponse],
      ]
      const responses = await Promise.all(namedResponses.map(async ([path, response]) => ({
        path,
        response,
        data: response.ok ? await response.json() : null,
      })))
      const data = Object.fromEntries(responses.map(({ path, data }) => [path, data]))

      if (customerResponse.ok) setCustomers(data['/customers'].map(toCustomerRow))
      if (archivedCustomerResponse.ok) setArchivedCustomers(data['/customers/archived'].map(toCustomerRow))
      if (orderResponse.ok) setOrders(data['/orders'].map(toOrderRow))
      if (materialResponse.ok) setMaterials(data['/materials'])
      if (quotationResponse.ok) setQuotations(data['/quotations'])
      if (lorryResponse.ok && deliveryResponse.ok && teamResponse.ok && installationResponse.ok) {
        setDeliveryData({ lorries: data['/lorries'], deliveries: data['/deliveries'], teams: data['/installation-teams'], installations: data['/installations'] })
      }
      if (productionResponse.ok) setProductionJobs(data['/production-jobs'])
      if (productionOrdersResponse.ok) setProductionOrders(data['/production-jobs/eligible-orders'].map(toProductionOrderOption))
      if (inspectionResponse.ok) setSiteInspections(data['/site-inspections'])

      const failures = responses.filter(({ response }) => !response.ok)
      if (failures.length) {
        const messages = await Promise.all(failures.slice(0, 3).map(async ({ path, response }) => {
          const body = await response.json().catch(() => null)
          const reason = body?.detail || body?.message || body?.error || response.statusText || 'request failed'
          if (path === '/production-jobs/eligible-orders' && response.status === 404) {
            return `The production orders endpoint is missing. Restart the backend so the current version loads.`
          }
          if (path === '/materials' && response.status === 403) {
            return `Access denied for /api/materials (${response.status}): ${reason}. Restart the backend if it has not been updated.`
          }
          return `/api${path} failed (${response.status}): ${reason}`
        }))
        setNotice(`Some records could not be loaded. ${messages.join(' ')}`)
      }
    } catch (error) {
      setNotice(`${error.message} Make sure the Spring backend is running on port 8080.`)
    } finally {
      setIsLoading(false)
    }
  }

  const loadUsers = async (currentRole = user?.role) => {
    if (currentRole !== 'ADMIN') {
      return
    }

    try {
      const response = await apiFetch('/users')
      if (!response.ok) {
        throw new Error('The server could not load user accounts.')
      }
      setUsers(await response.json())
    } catch (error) {
      setNotice(error.message)
    }
  }

  useEffect(() => {
    if (!user) return
    loadData()
    if (user?.role === 'ADMIN') {
      loadUsers()
    }
  }, [user?.role])

  const showView = (view) => {
    if (!user || !roleAccess[user.role]?.includes(view)) {
      return
    }
    navigate(viewPaths[view] || '/')
    setNotice('')
  }

  const addCustomer = (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)

    const payload = {
      name: form.get('name'),
      phone: form.get('phone'),
      email: form.get('email'),
      address: form.get('address'),
      branch: form.get('branch'),
    }
    if (editingCustomer) {
      updateCustomer(editingCustomer.dbId, payload)
      return
    }
    saveRecord('/customers', payload, 'Customer record created successfully', setShowCustomerForm)
  }

  const addOrder = (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const payload = {
      customerId: Number(form.get('customerId')),
      materialId: Number(form.get('materialId')),
      branch: form.get('branch'),
      dueDate: form.get('due'),
      measurementMode: form.get('measurementMode'),
      measurements: form.get('measurements'),
    }

    if (editingOrder) {
      updateOrder(editingOrder.dbId, payload)
      return
    }

    saveRecord('/orders', payload, 'Order registered and added to the pipeline', setShowOrderForm)
  }

  const updateOrder = async (id, payload) => {
    try {
      const response = await apiFetch(`/orders/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })
      const result = await response.json()
      if (!response.ok) {
        throw new Error(result.message || 'The server rejected the update.')
      }
      setShowOrderForm(false)
      setEditingOrder(null)
      setNotice(`Order updated for ${result.customerName}`)
      await loadData()
    } catch (error) {
      setNotice(`Could not update the order: ${error.message}`)
    }
  }

  const updateCustomer = async (id, payload) => {
    try {
      const response = await apiFetch(`/customers/${id}`, {
        method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload),
      })
      const result = await response.json()
      if (!response.ok) throw new Error(result.message || 'The server rejected the customer update.')
      setShowCustomerForm(false)
      setEditingCustomer(null)
      setNotice(`Customer updated: ${result.name}`)
      await loadData()
    } catch (error) {
      setNotice(`Could not update the customer: ${error.message}`)
    }
  }

  const archiveCustomer = async (id) => {
    if (!window.confirm('Archive this customer? Their existing orders will be kept.')) return
    try {
      const response = await apiFetch(`/customers/${id}`, { method: 'DELETE' })
      if (!response.ok) {
        const result = await response.json()
        throw new Error(result.message || 'The server rejected the archive request.')
      }
      setNotice('Customer archived')
      await loadData()
    } catch (error) {
      setNotice(`Could not archive the customer: ${error.message}`)
    }
  }

  const deleteOrder = async (id) => {
    if (!window.confirm('Delete this order?')) {
      return
    }

    try {
      const response = await apiFetch(`/orders/${id}`, { method: 'DELETE' })
      if (!response.ok) {
        const result = await response.json()
        throw new Error(result.message || 'The server rejected the deletion.')
      }
      setNotice('Order deleted')
      await loadData()
    } catch (error) {
      setNotice(`Could not delete the order: ${error.message}`)
    }
  }

  const transitionOrder = async (id, status) => {
    try {
      const response = await apiFetch(`/orders/${id}/status`, {
        method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ status }),
      })
      const result = await response.json()
      if (!response.ok) throw new Error(result.message || 'The workflow change was rejected.')
      setNotice(`${result.id} moved to ${result.status}`)
      await loadData()
    } catch (error) {
      setNotice(`Could not update workflow: ${error.message}`)
    }
  }

  const saveMaterial = async (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const payload = {
      name: form.get('name'), price: Number(form.get('price')), quantity: Number(form.get('quantity')),
      unit: form.get('unit'), supplier: form.get('supplier'), branch: form.get('branch'),
    }
    const path = editingMaterial ? `/materials/${editingMaterial.id}` : '/materials'
    try {
      const response = await apiFetch(path, { method: editingMaterial ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const result = await response.json()
      if (response.status === 401) {
        returnToLogin('Your session has expired. Please sign in again.')
        return
      }
      if (!response.ok) throw new Error(result.message || 'The server rejected the material record.')
      setShowMaterialForm(false)
      setEditingMaterial(null)
      setNotice(editingMaterial ? `Material stock updated: ${result.name}` : `Material added: ${result.name}`)
      await loadData()
    } catch (error) { setNotice(`Could not save material: ${error.message}`) }
  }

  const deleteMaterial = async (id) => {
    if (!window.confirm('Remove this material from inventory?')) return
    try {
      const response = await apiFetch(`/materials/${id}`, { method: 'DELETE' })
      if (response.status === 401) {
        returnToLogin('Your session has expired. Please sign in again.')
        return
      }
      if (!response.ok) { const result = await response.json(); throw new Error(result.message || 'The server rejected the removal.') }
      setNotice('Material removed from inventory')
      await loadData()
    } catch (error) { setNotice(`Could not remove material: ${error.message}`) }
  }

  const saveOperation = async (type, record, payload) => {
    const paths = { lorry: 'lorries', delivery: 'deliveries', team: 'installation-teams', installation: 'installations' }
    try {
      const response = await apiFetch(`/${paths[type]}${record?.id ? `/${record.id}` : ''}`, { method: record?.id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const result = await response.json()
      if (response.status === 401) { returnToLogin('Your session has expired. Please sign in again.'); return }
      if (!response.ok) throw new Error(result.message || 'The server rejected this record.')
      setOperationModal(null)
      setNotice(`${type === 'team' ? 'Installation team' : type[0].toUpperCase() + type.slice(1)} ${record?.id ? 'updated' : 'created'}`)
      await loadData()
    } catch (error) { setNotice(`Could not save record: ${error.message}`) }
  }

  const saveProductionJob = async (record, payload) => {
    try {
      const response = await apiFetch(`/production-jobs${record?.id ? `/${record.id}` : ''}`, { method: record?.id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const result = await response.json()
      if (response.status === 401) { returnToLogin('Your session has expired. Please sign in again.'); return }
      if (!response.ok) throw new Error(result.message || 'The server rejected this production job.')
      setProductionModal(null); setNotice(`Production job ${record?.id ? 'updated' : 'created'}`); await loadData()
    } catch (error) { setNotice(`Could not save production job: ${error.message}`) }
  }

  const allocateProductionMaterial = async (job, payload) => {
    try {
      const createResponse = await apiFetch(`/production-jobs/${job.id}/materials`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const created = await createResponse.json()
      if (!createResponse.ok) throw new Error(created.message || 'The material requirement was rejected.')
      const updateResponse = await apiFetch(`/production-jobs/materials/${created.id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const updated = await updateResponse.json()
      if (!updateResponse.ok) throw new Error(updated.message || 'The material allocation was rejected.')
      setProductionModal(null); setNotice('Material allocated to production job'); await loadData()
    } catch (error) { setNotice(`Could not allocate material: ${error.message}`) }
  }

  const deleteOperation = async (type, id) => {
    const paths = { lorry: 'lorries', delivery: 'deliveries', team: 'installation-teams', installation: 'installations' }
    if (!window.confirm(`Delete this ${type === 'team' ? 'installation team' : type}?`)) return
    try {
      const response = await apiFetch(`/${paths[type]}/${id}`, { method: 'DELETE' })
      if (response.status === 401) { returnToLogin('Your session has expired. Please sign in again.'); return }
      if (!response.ok) { const result = await response.json(); throw new Error(result.message || 'The server rejected the deletion.') }
      setNotice('Record deleted')
      await loadData()
    } catch (error) { setNotice(`Could not delete record: ${error.message}`) }
  }

  const saveQuotation = async (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const orderId = form.get('orderId') ? Number(form.get('orderId')) : null
    const selectedOrder = orders.find((order) => order.dbId === orderId)
    if (!selectedOrder) { setNotice('Select an order before saving the quotation.'); return }
    if (form.get('status') === 'Accepted' && selectedOrder.measurementMode === 'Inspection required' && !selectedOrder.measurements) { setNotice('Complete the site inspection and confirm measurements before accepting this quotation.'); return }
    const payload = { orderId, materialId: Number(form.get('materialId')), quantity: Number(form.get('quantity')), labourCost: Number(form.get('labourCost') || 0), quotationDate: form.get('quotationDate'), validUntil: form.get('validUntil'), status: form.get('status'), branch: form.get('branch') }
    try {
      const response = await apiFetch(`/quotations${editingQuotation ? `/${editingQuotation.id}` : ''}`, { method: editingQuotation ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const result = await response.json()
      if (response.status === 401) { returnToLogin('Your session has expired. Please sign in again.'); return }
      if (!response.ok) throw new Error(result.message || 'The server rejected the quotation.')
      setShowQuotationForm(false); setEditingQuotation(null); setNotice(`Quotation ${editingQuotation ? 'updated' : 'created'}`); await loadData()
    } catch (error) { setNotice(`Could not save quotation: ${error.message}`) }
  } 

  const saveInspection = async (record, payload) => {
    try {
      const response = await apiFetch(`/site-inspections${record?.id ? `/${record.id}` : ''}`, { method: record?.id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
      const result = await response.json()
      if (response.status === 401) { returnToLogin('Your session has expired. Please sign in again.'); return }
      if (!response.ok) throw new Error(result.message || 'The inspection was rejected.')
      setInspectionModal(null); setNotice(`Site inspection ${record?.id ? 'updated' : 'scheduled'}`); await loadData()
    } catch (error) { setNotice(`Could not save site inspection: ${error.message}`) }
  }

  const deleteQuotation = async (id) => {
    if (!window.confirm('Delete this quotation?')) return
    try { const response = await apiFetch(`/quotations/${id}`, { method: 'DELETE' }); if (!response.ok) { const result = await response.json(); throw new Error(result.message || 'The server rejected the deletion.') }; setNotice('Quotation deleted'); await loadData() } catch (error) { setNotice(`Could not delete quotation: ${error.message}`) }
  }

  const addUser = (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)

    const payload = {
      username: form.get('username'),
      password: form.get('password'),
      displayName: form.get('displayName'),
      role: form.get('role'),
      branch: form.get('branch'),
    }

    if (editingUser) {
      updateUser(editingUser.id, payload)
      return
    }

    saveUser(payload)
  }

  const saveUser = async (payload) => {
    try {
      const response = await apiFetch('/users', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      const result = await response.json()
      if (!response.ok) {
        throw new Error(result.message || 'The server rejected this account.')
      }

      setShowUserForm(false)
      setEditingUser(null)
      setNotice(`User account created for ${result.displayName}`)
      await loadUsers('ADMIN')
    } catch (error) {
      setNotice(`Could not create the account: ${error.message}`)
    }
  }

  const updateUser = async (id, payload) => {
    try {
      const response = await apiFetch(`/users/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      const result = await response.json()
      if (!response.ok) {
        throw new Error(result.message || 'The server rejected the update.')
      }

      setShowUserForm(false)
      setEditingUser(null)
      setNotice(`User account updated for ${result.displayName}`)
      await loadUsers('ADMIN')
    } catch (error) {
      setNotice(`Could not update the account: ${error.message}`)
    }
  }

  const deleteUser = async (id) => {
    if (!window.confirm('Delete this user account?')) {
      return
    }

    try {
      const response = await apiFetch(`/users/${id}`, {
        method: 'DELETE',
      })
      const result = response.status === 204 ? null : await response.json()
      if (!response.ok) {
        throw new Error(result?.message || 'The server rejected the deletion.')
      }
      setNotice('User account deleted')
      await loadUsers('ADMIN')
    } catch (error) {
      setNotice(`Could not delete the account: ${error.message}`)
    }
  }

  const saveRecord = async (path, payload, successMessage, closeForm) => {
    try {
      const response = await apiFetch(path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })

      if (!response.ok) {
        const result = await response.json().catch(() => null)
        if (response.status === 403) {
          throw new Error(result?.detail || result?.message || 'Access denied (403). If you are signed in as an Order Manager, restart the Spring backend so it loads the updated cross-branch authorization.')
        }
        throw new Error(result?.detail || result?.message || result?.error || `The server rejected this record (${response.status}).`)
      }

      closeForm(false)
      setNotice(successMessage)
      await loadData()
    } catch (error) {
      setNotice(`Could not save the record: ${error.message}`)
    }
  }

  if (!user) {
    return <LoginPageComponent onLogin={login} />
  }

  return (
    <div className={`${sidebarOpen ? 'app-shell' : 'app-shell sidebar-hidden'}${darkMode ? ' dark-theme' : ''}`}>
      <Sidebar
        user={user}
        activeView={activeView}
        selectedBranch={selectedBranch}
        onBranchChange={changeBranch}
        onNavigate={showView}
        onLogout={logout}
        isOpen={sidebarOpen}
      />
      <main className="main-content">
        <Topbar activeView={activeView} onToggleSidebar={() => setSidebarOpen((open) => !open)} sidebarOpen={sidebarOpen} darkMode={darkMode} onToggleTheme={() => { const nextMode = !darkMode; setDarkMode(nextMode); localStorage.setItem('cnss-dark-mode', String(nextMode)) }} />
        <div className="page-content">
          {notice && <Notice message={notice} onClose={() => setNotice('')} />}
          {isLoading && <div className="notice">Loading saved records from PostgreSQL...</div>}
          {(() => {
            const visibleCustomers = filterByBranch(customers, selectedBranch)
            const visibleOrders = filterByBranch(orders, selectedBranch)
            const visibleMaterials = filterByBranch(materials, selectedBranch)
            const visibleLorries = filterByBranch(deliveryData.lorries, selectedBranch)
            const visibleDeliveries = filterByBranch(deliveryData.deliveries, selectedBranch)
            const visibleTeams = filterByBranch(deliveryData.teams, selectedBranch)
            const visibleInstallations = filterByBranch(deliveryData.installations, selectedBranch)

            return activeView === 'Overview' ? (
              <Overview
                orders={visibleOrders}
                user={user}
                onCustomer={() => setShowCustomerForm(true)}
                onOrder={() => setShowOrderForm(true)}
                onNavigate={showView}
              />
            ) : activeView === 'Customers' ? (
              <ModulePage title="Customers" description="Central customer records for both branches." onOverview={() => showView('Overview')}>
                <CustomersComponent customers={visibleCustomers} archivedCustomers={filterByBranch(archivedCustomers, selectedBranch)} onCreate={() => { setEditingCustomer(null); setShowCustomerForm(true) }} onEdit={(customer) => { setEditingCustomer(customer); setShowCustomerForm(true) }} onArchive={archiveCustomer} canManage={['ADMIN', 'ORDER_MANAGER'].includes(user.role)} />
              </ModulePage>
            ) : activeView === 'Orders' ? (
              <ModulePage title="Orders" description="Track every request from registration to completion." onOverview={() => showView('Overview')}>
                <OrdersComponent orders={visibleOrders} onCreate={() => { setEditingOrder(null); setShowOrderForm(true) }} onEdit={(order) => { setEditingOrder(order); setShowOrderForm(true) }} onDelete={deleteOrder} />
              </ModulePage>
            ) : activeView === 'Materials' ? (
              <ModulePage title="Materials" description="Check availability and manage stock used in production." onOverview={() => showView('Overview')}>
                <MaterialsComponent materials={visibleMaterials} onCreate={() => { setEditingMaterial(null); setShowMaterialForm(true) }} onEdit={(material) => { setEditingMaterial(material); setShowMaterialForm(true) }} onDelete={deleteMaterial} />
              </ModulePage>
            ) : activeView === 'Quotations' ? (
              <ModulePage title="Quotations" description="Create and manage customer quotations." onOverview={() => showView('Overview')}>
                <QuotationsComponent quotations={filterByBranch(quotations, selectedBranch)} materials={materials} onCreate={() => { setEditingQuotation(null); setShowQuotationForm(true) }} onEdit={(quotation) => { setEditingQuotation(quotation); setShowQuotationForm(true) }} onDelete={deleteQuotation} />
              </ModulePage>
            ) : activeView === 'Site inspections' ? (
              <ModulePage title="Site inspections" description="Schedule visits and confirm measurements before quotation approval." onOverview={() => showView('Overview')}>
                <SiteInspectionsComponent inspections={filterByBranch(siteInspections, selectedBranch)} orders={visibleOrders} materials={materials} branch={selectedBranch} onCreate={(record) => setInspectionModal({ record })} onEdit={(record) => setInspectionModal({ record })} />
              </ModulePage>
            ) : activeView === 'Delivery & installation' ? (
              <ModulePage title="Delivery & installation" description="Coordinate deliveries, lorry assignments and handovers." onOverview={() => showView('Overview')}>
                <DeliveryComponent orders={visibleOrders} lorries={visibleLorries} deliveries={visibleDeliveries} teams={visibleTeams} installations={visibleInstallations} onCreate={(type) => setOperationModal({ type, record: null })} onEdit={(type, record) => setOperationModal({ type, record })} onDelete={deleteOperation} />
              </ModulePage>
            ) : activeView === 'Production' ? (
              <ModulePage title="Production" description="Manage accepted orders through fabrication and hand them to delivery." onOverview={() => showView('Overview')}>
                <ProductionComponent jobs={productionJobs.filter((job) => selectedBranch === 'All branches' || job.branch === selectedBranch)} orders={visibleOrders} onCreate={() => setProductionModal({ type: 'job', record: null })} onEdit={(record) => setProductionModal({ type: 'job', record })} onAllocate={(record) => setProductionModal({ type: 'materials', record })} />
              </ModulePage>
            ) : (
              <ModuleView
                view={activeView}
                customers={visibleCustomers}
                orders={visibleOrders}
                users={users}
                onCustomer={() => setShowCustomerForm(true)}
                onOrder={() => setShowOrderForm(true)}
                onEditOrder={(order) => { setEditingOrder(order); setShowOrderForm(true) }}
                onDeleteOrder={deleteOrder}
                onTransitionOrder={transitionOrder}
                role={user.role}
                onUser={() => {
                  setEditingUser(null)
                  setShowUserForm(true)
                }}
                onEditUser={(userAccount) => {
                  setEditingUser(userAccount)
                  setShowUserForm(true)
                }}
                onDeleteUser={deleteUser}
                onOverview={() => showView('Overview')}
              />
            )
          })()}
        </div>
      </main>

      {showCustomerForm && (
        <CustomerModal
          branch={selectedBranch}
          customer={editingCustomer}
          onClose={() => { setShowCustomerForm(false); setEditingCustomer(null) }}
          onSubmit={addCustomer}
        />
      )}
      {showOrderForm && (
        <OrderModal
          branch={selectedBranch}
          order={editingOrder}
          customers={filterByBranch(customers, selectedBranch)}
          materials={filterByBranch(materials, selectedBranch)}
          onClose={() => { setShowOrderForm(false); setEditingOrder(null) }}
          onSubmit={addOrder}
        />
      )}
      {showMaterialForm && (
        <MaterialModal
          branch={selectedBranch}
          materials={materials}
          material={editingMaterial}
          onClose={() => { setShowMaterialForm(false); setEditingMaterial(null) }}
          onSubmit={saveMaterial}
        />
      )}
      {showQuotationForm && <QuotationModal branch={selectedBranch} quotation={editingQuotation} orders={filterByBranch(orders, selectedBranch)} materials={filterByBranch(materials, selectedBranch)} onClose={() => { setShowQuotationForm(false); setEditingQuotation(null) }} onSubmit={saveQuotation} />}
      {inspectionModal && <SiteInspectionModal inspection={inspectionModal.record} orders={filterByBranch(orders, selectedBranch)} materials={materials} branch={selectedBranch} onClose={() => setInspectionModal(null)} onSubmit={(payload) => saveInspection(inspectionModal.record, payload)} />}
      {operationModal && <OperationModal {...operationModal} branch={selectedBranch} orders={filterByBranch(orders, selectedBranch)} deliveries={filterByBranch(deliveryData.deliveries, selectedBranch)} lorries={filterByBranch(deliveryData.lorries, selectedBranch)} teams={filterByBranch(deliveryData.teams, selectedBranch)} onClose={() => setOperationModal(null)} onSubmit={saveOperation} />}
      {productionModal?.type === 'job' && <ProductionModal job={productionModal.record} eligibleOrders={filterByBranch(productionOrders, selectedBranch)} onClose={() => setProductionModal(null)} onSubmit={(payload) => saveProductionJob(productionModal.record, payload)} />}
      {productionModal?.type === 'materials' && <MaterialAllocationModal job={productionModal.record} materials={materials} onClose={() => setProductionModal(null)} onSubmit={(payload) => allocateProductionMaterial(productionModal.record, payload)} />}
      {showUserForm && (
        <UserModal
          onClose={() => {
            setShowUserForm(false)
            setEditingUser(null)
          }}
          onSubmit={addUser}
          user={editingUser}
        />
      )}
    </div>
  )
}

function ModulePage({ title, description, onOverview, children }) {
  return (
    <>
      <PageHeading eyebrow="" title={title} description={description}>
        <button className="button secondary" onClick={onOverview}>Back to overview</button>
      </PageHeading>
      {children}
    </>
  )
}

function filterByBranch(records, branch) {
  return branch === 'All branches' ? records : records.filter((record) => record.branch === branch)
}

function dateInputValue(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function Sidebar({ user, activeView, selectedBranch, onBranchChange, onNavigate, onLogout, isOpen }) {
  const visibleWorkspaceItems = workspaceItems.filter((item) => roleAccess[user.role]?.includes(item.label))
  const visibleOperationItems = operationItems.filter((item) => roleAccess[user.role]?.includes(item.label))

  return (
    <aside className="sidebar" aria-hidden={!isOpen}>
      <div className="brand">
        <span className="brand-mark">C</span>
        <span>
          <strong>CNSS</strong>
          <small>Operations hub</small>
        </span>
      </div>

      <div className="branch-switcher">
        <span className="status-dot" />
        <span>
          <small>Active branch</small>
          <select
            className="branch-select"
            value={selectedBranch}
            onChange={(event) => onBranchChange(event.target.value)}
            disabled={user.branch !== 'All branches' && !['ORDER_MANAGER', 'SITE_INSPECTOR', 'DELIVERY_INSTALLATION_STAFF'].includes(user.role)}
            aria-label="Filter by branch"
          >
            {branchOptions.map((branch) => (
              <option key={branch} value={branch}>{branch}</option>
            ))}
          </select>
        </span>
        <span className="chevron">v</span>
      </div>

      <nav>
        <p className="nav-label">Workspace</p>
        <NavigationItems items={visibleWorkspaceItems} activeView={activeView} onNavigate={onNavigate} />
        {visibleOperationItems.length > 0 && <p className="nav-label operations-label">Operations</p>}
        <NavigationItems items={visibleOperationItems} activeView={activeView} onNavigate={onNavigate} />
      </nav>

      <div className="sidebar-footer">
        <div className="user-avatar">WT</div>
        <div>
          <strong>{user.displayName}</strong>
          <small>{formatRole(user.role)}</small>
        </div>
        <button className="more logout-button" onClick={onLogout} title="Log out">Sign out</button>
      </div>
    </aside>
  )
}

function formatRole(role) {
  return role.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function NavigationItems({ items, activeView, onNavigate }) {
  return items.map((item) => (
    <button
      className={activeView === item.label ? 'nav-item active' : 'nav-item'}
      key={item.label}
      onClick={() => onNavigate(item.label)}
    >
      <span className="nav-icon">{item.icon}</span>
      {item.label}
    </button>
  ))
}

function Topbar({ activeView, onToggleSidebar, sidebarOpen, darkMode, onToggleTheme }) {
  return (
    <header className="topbar">
      <div className="topbar-context">
        <button className="sidebar-toggle" onClick={onToggleSidebar} title={sidebarOpen ? 'Hide sidebar' : 'Show sidebar'} aria-label={sidebarOpen ? 'Hide sidebar' : 'Show sidebar'}>
          {sidebarOpen ? '<' : '>'}
        </button>
        <div className="breadcrumb">
          <span>CNSS / CONTROL DESK</span>
          <b>/</b>
          <strong>{activeView}</strong>
        </div>
      </div>
      <div className="top-actions">
        <div className="system-health"><i /> System live</div>
        <button className="theme-toggle" onClick={onToggleTheme} title={darkMode ? 'Switch to light mode' : 'Switch to dark mode'} aria-label={darkMode ? 'Switch to light mode' : 'Switch to dark mode'}>{darkMode ? '☀' : '☾'}</button>
        <button className="icon-button" title="Search">/</button>
        <button className="icon-button notification" title="Notifications">!</button>
        <div className="date-chip">14 Sep 2026 <span>v</span></div>
      </div>
    </header>
  )
}

function Overview({ orders, user, onCustomer, onOrder, onNavigate }) {
  const stats = [
    { label: 'Active orders', value: orders.length, change: 'Current branch filter', tone: 'green', icon: '##' },
    { label: 'Site inspections', value: countOrdersByStatus(orders, 'Inspection'), change: 'In this branch', tone: 'blue', icon: '[]' },
    { label: 'fabrication', value: countOrdersByStatus(orders, 'Fabrication'), change: 'In this branch', tone: 'orange', icon: '>>' },
    { label: 'Deliveries this week', value: countOrdersByStatus(orders, 'Delivery'), change: 'In this branch', tone: 'purple', icon: '->' },
  ]

  return (
    <>
      <PageHeading
        eyebrow="MONDAY, 14 SEPTEMBER 2026"
        title={`Good morning, ${user?.displayName || user?.username || 'there'}.`}
        description="Here is what is happening across Homagama and Kotte today."
      >
        <button className="button secondary" onClick={onCustomer}>+ Customer</button>
        <button className="button primary" onClick={onOrder}>+ New order</button>
      </PageHeading>

      <section className="stat-grid">
        {stats.map((stat) => <Stat key={stat.label} {...stat} />)}
      </section>

      <section className="content-grid">
        <div className="panel pipeline-panel">
          <PanelHeading title="Order pipeline" description="Current work by stage">
            <TextButton onClick={() => onNavigate('Orders')}>View all</TextButton>
          </PanelHeading>
          <div className="pipeline">
            {getPipelineStages(orders).map((stage) => <PipelineStage key={stage.title} {...stage} />)}
          </div>
        </div>

        <div className="panel activity-panel">
          <PanelHeading title="Today's activity" description="Recent updates from both branches">
            <button className="more-button">...</button>
          </PanelHeading>
          {activities.map((activity) => (
            <Activity key={`${activity.name}-${activity.time}`} {...activity} />
          ))}
        </div>
      </section>

      <section className="panel orders-panel">
        <PanelHeading title="Recent orders" description="Latest customer work across the business">
          <TextButton onClick={() => onNavigate('Orders')}>View all</TextButton>
        </PanelHeading>
        <OrderTable orders={orders} />
      </section>
    </>
  )
}

function countOrdersByStatus(orders, status) {
  return orders.filter((order) => order.status === status).length
}

function getPipelineStages(orders) {
  return pipelineStages.map((stage) => {
    const stageOrders = orders.filter((order) => order.status === stage.title)
    return {
      ...stage,
      count: stageOrders.length,
      items: stageOrders.slice(0, 2).map((order) => order.id),
    }
  })
}

function PageHeading({ eyebrow, title, description, children }) {
  return (
    <section className="welcome-row">
      <div>
        <p className="eyebrow">{eyebrow}</p>
        <h1>{title}</h1>
        <p className="muted">{description}</p>
      </div>
      <div className="header-actions">{children}</div>
    </section>
  )
}

function PanelHeading({ title, description, children }) {
  return (
    <div className="panel-heading">
      <div>
        <h2>{title}</h2>
        <p className="muted">{description}</p>
      </div>
      {children}
    </div>
  )
}

function TextButton({ onClick, children }) {
  return <button className="text-button" onClick={onClick}>{children} <span>{'->'}</span></button>
}

function Stat({ label, value, change, tone, icon }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${tone}`}>{icon}</div>
      <div>
        <p className="muted">{label}</p>
        <strong className="stat-value">{value}</strong>
        <p className={`stat-change ${tone}`}>{change}</p>
      </div>
    </div>
  )
}

function PipelineStage({ title, count, color, items }) {
  return (
    <div className="pipeline-stage">
      <div className="stage-title">
        <span className={`stage-dot ${color}`} />
        <strong>{title}</strong>
        <span className="stage-count">{count}</span>
      </div>
      {items.map((item) => (
        <div className="pipeline-item" key={item}>
          <span>{item}</span>
          <span className="item-arrow">{'->'}</span>
        </div>
      ))}
      <button className="stage-add">+ Add work</button>
    </div>
  )
}

function Activity({ initials, name, text, time, color }) {
  return (
    <div className="activity-item">
      <span className={`activity-avatar ${color}`}>{initials}</span>
      <div>
        <p><strong>{name}</strong> {text}</p>
        <small>{time}</small>
      </div>
    </div>
  )
}

function OrderTable({ orders, onEdit, onDelete }) {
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
              {onEdit && <td className="row-actions"><button className="button secondary" onClick={() => onEdit(order)}>Edit</button><button className="button danger" onClick={() => onDelete(order.dbId)}>Delete</button></td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function ModuleView({ view, customers, orders, users, onCustomer, onOrder, onEditOrder, onDeleteOrder, onTransitionOrder, role, onUser, onEditUser, onDeleteUser, onOverview }) {
  const [title, description, action] = moduleCopy[view] || [view, 'Sprint 1 operations workspace.', 'Add record']

  return (
    <>
      <PageHeading eyebrow="" title={title} description={description}>
        <button className="button secondary" onClick={onOverview}>Back to overview</button>
        <button className="button primary" onClick={view === 'Customers' ? onCustomer : view === 'User accounts' ? onUser : onOrder}>+ {action}</button>
      </PageHeading>

      {view === 'Customers' ? (
        <section className="panel orders-panel">
          <PanelHeading title="Customer directory" description={`${customers.length} records in the shared system`} />
          <div className="customer-grid">
            {customers.map((customer) => <CustomerCard customer={customer} key={customer.id} />)}
          </div>
        </section>
      ) : view === 'User accounts' ? (
        <UserManagementPanel users={users} onCreateUser={onUser} onEditUser={onEditUser} onDeleteUser={onDeleteUser} />
      ) : view === 'Quotations' || view === 'Site inspections' || view === 'Production' ? (
        <section className="panel orders-panel">
          <PanelHeading title={`${view} queue`} description={`${view} records currently in the system`} />
          <WorkflowQueue view={view} orders={orders} role={role} onTransition={onTransitionOrder} onEdit={role === 'ADMIN' || role === 'ORDER_MANAGER' ? onEditOrder : undefined} onDelete={role === 'ADMIN' || role === 'ORDER_MANAGER' ? onDeleteOrder : undefined} />
        </section>
      ) : (
        <section className="panel orders-panel"><PanelHeading title={`${view} queue`} description="This module will track its own records in the next build step." /><OrderTable orders={orders} /></section>
      )}
    </>
  )
}

function WorkflowQueue({ view, orders, role, onTransition, onEdit, onDelete }) {
  const config = {
    Quotations: { status: 'Quotation', next: 'Inspection', action: 'Send for inspection', role: 'SITE_INSPECTOR' },
    'Site inspections': { status: 'Inspection', next: 'Fabrication', action: 'Approve for fabrication', role: 'SITE_INSPECTOR' },
    Production: { status: 'Fabrication', next: 'Delivery', action: 'Ready for delivery', role: 'PRODUCTION_STAFF' },
  }[view]
  const canAdvance = role === 'ADMIN' || role === config.role
  const queue = orders.filter((order) => order.status === config.status)
  return <div className="table-wrap"><table><thead><tr><th>Order</th><th>Customer</th><th>Due date</th><th>Value</th>{(canAdvance || onEdit) && <th>Actions</th>}</tr></thead><tbody>{queue.map((order) => <tr key={order.id}><td><strong>{order.id}</strong><small>{order.type}</small></td><td>{order.customer}</td><td>{order.due}</td><td>{order.value}</td>{(canAdvance || onEdit) && <td className="row-actions">{canAdvance && <button className="button primary" onClick={() => onTransition(order.dbId, config.next)}>{config.action}</button>}{onEdit && <button className="button secondary" onClick={() => onEdit(order)}>Edit</button>}{onDelete && <button className="button danger" onClick={() => onDelete(order.dbId)}>Delete</button>}</td>}</tr>)}</tbody></table></div>
}

function UserManagementPanel({ users, onCreateUser, onEditUser, onDeleteUser }) {
  return (
    <section className="panel orders-panel">
      <PanelHeading title="Staff access" description="Create accounts for CNSS team members" />
      <div className="user-access-grid">
        <div className="access-item"><strong>Order Manager</strong><span>Customers, orders and quotations</span></div>
        <div className="access-item"><strong>Site Inspector</strong><span>Site visits and measurements</span></div>
        <div className="access-item"><strong>Production Staff</strong><span>Production and materials</span></div>
        <div className="access-item"><strong>Delivery Staff</strong><span>Delivery and installation</span></div>
      </div>
      <div className="panel-heading user-list-heading">
        <div>
          <h2>Created accounts</h2>
          <p className="muted">{users.length} accounts saved in PostgreSQL</p>
        </div>
      </div>
      <div className="user-list">
        {users.map((account) => (
          <div className="user-account-row" key={account.id}>
            <div className="customer-avatar">{account.displayName.split(' ').map((part) => part[0]).join('')}</div>
            <div className="user-account-details">
              <strong>{account.displayName}</strong>
              <span>@{account.username}</span>
            </div>
            <span className="user-role">{formatRole(account.role)}</span>
            <span className="user-branch">{account.branch}</span>
            <button className="action-button edit-action" onClick={() => onEditUser(account)} title={`Edit ${account.displayName}`}>
              Edit
            </button>
            <button className="action-button delete-action" onClick={() => onDeleteUser(account.id)} disabled={account.username === 'admin'} title={account.username === 'admin' ? 'The main admin account is protected' : `Delete ${account.displayName}`}>
              {account.username === 'admin' ? 'Protected' : 'Delete'}
            </button>
          </div>
        ))}
      </div>
      <button className="button primary" onClick={onCreateUser}>+ Create user account</button>
    </section>
  )
}

function CustomerCard({ customer }) {
  const initials = customer.name.split(' ').map((part) => part[0]).join('')

  return (
    <div className="customer-card">
      <div className="customer-avatar">{initials}</div>
      <div>
        <strong>{customer.name}</strong>
        <p>{customer.phone}</p>
        <small>{customer.id} / {customer.branch} / {customer.orders} orders</small>
      </div>
    </div>
  )
}

function Notice({ message, onClose }) {
  return <div className="notice"><span>OK</span>{message}<button onClick={onClose}>x</button></div>
}

function CustomerModal({ branch, customer, onClose, onSubmit }) {
  const isEditing = Boolean(customer)
  return (
    <Modal title={isEditing ? 'Edit customer' : 'Create customer record'} onClose={onClose}>
      <form onSubmit={onSubmit}>
        <label>Customer name<input name="name" required defaultValue={customer?.name || ''} placeholder="e.g. Nimal Perera" /></label>
        <label>Phone number<input name="phone" type="tel" inputMode="tel" maxLength={20} pattern="[0-9+() .-]+" title="Enter a phone number using no more than 10 digits." onInput={(event) => event.currentTarget.setCustomValidity(event.currentTarget.value.replace(/\D/g, '').length > 10 ? 'Phone number cannot exceed 10 digits.' : '')} required defaultValue={customer?.phone || ''} placeholder="077 000 0000" /></label>
        <label>Email<input name="email" type="email" defaultValue={customer?.email || ''} placeholder="customer@example.com" /></label>
        <label>Site address<input name="address" defaultValue={customer?.address || ''} placeholder="Installation address" /></label>
        <BranchField value={branch} />
        <FormActions onCancel={onClose} submitLabel={isEditing ? 'Save changes' : 'Save customer'} />
      </form>
    </Modal>
  )
}

function OrderModal({ branch, order, customers, materials, onClose, onSubmit }) {
  const isEditing = Boolean(order)
  const [selectedCustomerId, setSelectedCustomerId] = useState(String(order?.customerId || ''))
  const selectedCustomer = customers.find((customer) => String(customer.dbId) === selectedCustomerId)
  const orderBranch = selectedCustomer?.branch || order?.branch || (branch === 'All branches' ? 'Homagama' : branch)
  const branchMaterials = materials.filter((material) => material.branch === orderBranch)

  return (
    <Modal title={isEditing ? 'Edit order' : 'Register new order'} onClose={onClose}>
      <form onSubmit={onSubmit}>
        <label>Customer<select name="customerId" required value={selectedCustomerId} onChange={(event) => setSelectedCustomerId(event.target.value)}><option value="" disabled>Select a customer</option>{customers.map((customer) => <option value={customer.dbId} key={customer.dbId}>{customer.name}</option>)}</select></label>
        <label>Product / material<select key={orderBranch} name="materialId" required defaultValue={orderBranch === order?.branch ? order?.materialId || '' : ''}><option value="" disabled>Select material</option>{branchMaterials.map((material) => <option key={material.id} value={material.id}>{material.name} — {material.availableQuantity ?? material.quantity} {material.unit} available</option>)}</select></label>
        <div className="form-row">
          <label>Branch<input value={orderBranch} readOnly /><input type="hidden" name="branch" value={orderBranch} /></label>
          <label>Required by<input name="due" type="date" required defaultValue={dateInputValue(order?.due)} /></label>
        </div>
        <label>Measurements<select name="measurementMode" defaultValue={order?.measurementMode || 'Provided'}><option value="Provided">Customer provided measurements</option><option value="Inspection required">Request site inspection</option></select></label>
        <label>Measurement details<textarea name="measurements" defaultValue={order?.measurements || ''} placeholder="Enter measurements if already known" /></label>
        <FormActions onCancel={onClose} submitLabel={isEditing ? 'Save changes' : 'Create order'} />
      </form>
    </Modal>
  )
}

function MaterialModal({ branch, materials, material, onClose, onSubmit }) {
  const isEditing = Boolean(material)
  const previewNumber = (materials || []).reduce((highest, item) => {
    const match = String(item.materialCode || '').match(/(\d+)$/)
    return match ? Math.max(highest, Number(match[1])) : highest
  }, 0) + 1
  const [materialCode, setMaterialCode] = useState(material?.materialCode || `MAT - ID - ${previewNumber}`)
  useEffect(() => {
    if (isEditing) return
    let active = true
    apiFetch('/materials/next-id').then(async (response) => {
      const result = await response.json()
      if (active && response.ok) setMaterialCode(result.materialCode)
    }).catch(() => {})
    return () => { active = false }
  }, [isEditing])
  return <Modal title={isEditing ? 'Update material stock' : 'Add material stock'} onClose={onClose}><form onSubmit={onSubmit}>
    <div className="form-row"><label>Material ID<input name="materialCode" value={materialCode} readOnly placeholder="Generating material ID..." /></label><label>Unit<select name="unit" required defaultValue={material?.unit || ''}><option value="" disabled>Select unit</option><option value="kg">kg</option><option value="pieces">pieces</option><option value="sheets">sheets</option></select></label></div>
    <label>Material name<input name="name" required defaultValue={material?.name || ''} placeholder="e.g. Stainless steel sheet" /></label>
    <label>Unit price<input name="price" type="number" min="0" step="0.01" required defaultValue={material?.price ?? ''} /></label>
    <label>Quantity in stock<input name="quantity" type="number" min={isEditing ? '0' : '30'} step="0.01" required defaultValue={material?.quantity ?? ''} />{!isEditing && <small>Initial stock must be at least 30.</small>}</label>
    <label>Supplier<input name="supplier" defaultValue={material?.supplier || ''} placeholder="Supplier name" /></label>
    <BranchField value={material?.branch || branch} />
    <FormActions onCancel={onClose} submitLabel={isEditing ? 'Save stock update' : 'Add to inventory'} />
  </form></Modal>
}

function QuotationModal({ branch, quotation, orders, materials, onClose, onSubmit }) {
  const isEditing = Boolean(quotation)
  const [orderId, setOrderId] = useState(String(quotation?.orderId || ''))
  const quotationOrders = orders.filter((order) => (order.status === 'Inspection' || (['Quotation', 'Fabrication'].includes(order.status) && order.measurementMode !== 'Inspection required')) || order.dbId === quotation?.orderId)
  const pendingInspections = orders.filter((order) => order.status === 'Quotation' && order.measurementMode === 'Inspection required').length
  const selectedOrder = orders.find((order) => String(order.dbId) === orderId)
  const material = materials.find((item) => item.id === (selectedOrder?.materialId || quotation?.materialId))
  const quantity = Number(quotation?.quantity || 0)
  const [requestedQuantity, setRequestedQuantity] = useState(quantity)
  const [labourCost, setLabourCost] = useState(Number(quotation?.labourCost || 0))
  const unitPrice = Number(material?.price ?? quotation?.unitPrice ?? 0)
  const availableQuantity = Number(material?.availableQuantity ?? material?.quantity ?? 0)
  const notEnoughStock = Boolean(material) && requestedQuantity > availableQuantity
  return <Modal title={isEditing ? 'Edit quotation' : 'Create quotation'} onClose={onClose}><form onSubmit={onSubmit}>
    <label>Order<select name="orderId" required value={orderId} onChange={(event) => { const nextId = event.target.value; const nextOrder = orders.find((order) => String(order.dbId) === nextId); setOrderId(nextId); setRequestedQuantity(Number(nextOrder?.requestedQuantity || 0)) }}><option value="">{quotationOrders.length ? 'Select order' : 'No quotation-ready orders in this branch'}</option>{quotationOrders.map((order) => <option key={order.dbId} value={order.dbId}>{order.id} - {order.customer}</option>)}</select>{!quotationOrders.length && <small>{pendingInspections ? `${pendingInspections} order${pendingInspections === 1 ? '' : 's'} waiting for site inspection. Switch to the order branch or complete its inspection before creating a quotation.` : `Switch to the order's branch or check that it is in a quotation-ready stage.`}</small>}</label>
    <label>Customer<input value={selectedOrder?.customer || ''} readOnly placeholder="Selected automatically from the order" /></label>
    <label>Product / material<input value={material?.name || selectedOrder?.type || ''} readOnly placeholder="Select an order first" /></label>
    <input type="hidden" name="materialId" value={material?.id || ''} />
    <label>Requested quantity<input name="quantity" type="number" min="0.01" step="0.01" required value={requestedQuantity || ''} readOnly={selectedOrder?.requestedQuantity != null} onChange={(event) => setRequestedQuantity(Number(event.target.value))} /><small>{selectedOrder?.requestedQuantity != null ? 'Quantity confirmed during site inspection. ' : ''}Available stock: {material ? `${availableQuantity} ${material.unit}` : 'Select an order'}</small>{notEnoughStock && <small className="form-error">Not enough stock for this quantity.</small>}</label>
    <div className="form-row"><label>Quotation date<input name="quotationDate" type="date" required defaultValue={dateInputValue(quotation?.quotationDate)} /></label><label>Valid until<input name="validUntil" type="date" required defaultValue={dateInputValue(quotation?.validUntil)} /></label></div>
    <div className="form-row"><label>Unit price<input value={unitPrice} readOnly /></label><label>Labour cost<input name="labourCost" type="number" min="0" step="0.01" value={labourCost} onChange={(event) => setLabourCost(Number(event.target.value))} /></label></div>
    <label>Total amount<input name="amount" value={(requestedQuantity * unitPrice + labourCost).toFixed(2)} readOnly /></label>
    <StatusField name="status" value={quotation?.status} options={[ 'Accepted','Rejected']} />
    <BranchField value={selectedOrder?.branch || quotation?.branch || branch} /><FormActions onCancel={onClose} submitLabel={isEditing ? 'Save changes' : 'Create quotation'} disabled={notEnoughStock || !material} />
  </form></Modal>
}

function OperationModal({ type, record, branch, orders, deliveries, lorries, teams, onClose, onSubmit }) {
  const title = `${record ? 'Edit' : 'Create'} ${type === 'team' ? 'installation team' : type}`
  const deliveryOrders = orders.filter((order) => order.status === 'Delivery' || order.dbId === record?.orderId)
  const [selectedDeliveryOrderId, setSelectedDeliveryOrderId] = useState(String(record?.orderId || ''))
  const selectedDeliveryOrder = deliveryOrders.find((order) => String(order.dbId) === selectedDeliveryOrderId)
  const operationBranch = type === 'delivery'
    ? selectedDeliveryOrder?.branch || record?.branch || (branch === 'All branches' ? 'Homagama' : branch)
    : record?.branch || branch
  const submit = (event) => {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const common = { branch: form.get('branch') }
    const payload = type === 'lorry' ? { ...common, registrationNo: form.get('registrationNo'), lorryType: form.get('lorryType'), availabilityStatus: form.get('availabilityStatus') }
      : type === 'team' ? { ...common, teamName: form.get('teamName'), teamLeader: form.get('teamLeader'), contactNo: form.get('contactNo'), availabilityStatus: form.get('availabilityStatus') }
        : type === 'delivery' ? { ...common, orderId: Number(form.get('orderId')), deliveryDate: form.get('deliveryDate'), timeSlot: form.get('timeSlot'), deliveryLocation: form.get('deliveryLocation'), lorryId: Number(form.get('lorryId')), status: form.get('status'), notes: form.get('notes'), failureReason: form.get('failureReason') }
          : { ...common, deliveryId: Number(form.get('deliveryId')), teamId: Number(form.get('teamId')), installationDate: form.get('installationDate'), progress: Number(form.get('progress')), completionStatus: form.get('completionStatus'), customerConfirmation: form.get('customerConfirmation') }
    onSubmit(type, record, payload)
  }
  return <Modal title={title} onClose={onClose}><form onSubmit={submit}>
    {type === 'lorry' && <><label>Registration number<input name="registrationNo" required defaultValue={record?.registrationNo || ''} placeholder="e.g. CAB-1234" /></label><label>Lorry type<input name="lorryType" required defaultValue={record?.lorryType || ''} placeholder="e.g. Flatbed lorry" /></label><StatusField name="availabilityStatus" value={record?.availabilityStatus} options={['Available', 'Unavailable', 'On delivery']} /></>}
    {type === 'team' && <><label>Team name<input name="teamName" required defaultValue={record?.teamName || ''} /></label><label>Team leader<input name="teamLeader" required defaultValue={record?.teamLeader || ''} /></label><label>Contact number<input name="contactNo" defaultValue={record?.contactNo || ''} /></label><StatusField name="availabilityStatus" value={record?.availabilityStatus} options={['Available', 'Unavailable', 'Assigned']} /></>}
    {type === 'delivery' && <><label>Order<select name="orderId" required value={selectedDeliveryOrderId} onChange={(event) => setSelectedDeliveryOrderId(event.target.value)}><option value="" disabled>{deliveryOrders.length ? 'Select delivery-stage order' : 'No production jobs ready for delivery in this branch'}</option>{deliveryOrders.map((order) => <option key={order.dbId} value={order.dbId}>{order.id} — {order.customer}</option>)}</select>{!deliveryOrders.length && <small>Orders appear here after their production job is marked Fabrication or Completed. Check the active branch selection.</small>}</label><div className="form-row"><label>Delivery date<input name="deliveryDate" type="date" required defaultValue={dateInputValue(record?.deliveryDate)} /></label><label>Time slot<input name="timeSlot" required defaultValue={record?.timeSlot || ''} placeholder="09:00 - 11:00" /></label></div><label>Delivery location<input name="deliveryLocation" required defaultValue={record?.deliveryLocation || ''} /></label><label>Lorry<select name="lorryId" required defaultValue={record?.lorryId || ''}><option value="" disabled>Select lorry</option>{lorries.filter((lorry) => lorry.branch === operationBranch).map((lorry) => <option key={lorry.id} value={lorry.id}>{lorry.registrationNo} — {lorry.lorryType}</option>)}</select></label><StatusField name="status" value={record?.status} options={['Scheduled', 'Loaded', 'In Transit', 'Delivered', 'Failed']} /><label>Notes<textarea name="notes" defaultValue={record?.notes || ''} /></label><label>Failure reason<textarea name="failureReason" defaultValue={record?.failureReason || ''} placeholder="Required when status is Failed" /></label></>}
    {type === 'installation' && <><label>Delivered job<select name="deliveryId" required defaultValue={record?.deliveryId || ''}><option value="" disabled>Select delivered job</option>{deliveries.filter((delivery) => delivery.status === 'Delivered').map((delivery) => <option key={delivery.id} value={delivery.id}>DEL-{delivery.id} — {delivery.deliveryLocation}</option>)}</select></label><label>Installation team<select name="teamId" required defaultValue={record?.teamId || ''}><option value="" disabled>Select team</option>{teams.map((team) => <option key={team.id} value={team.id}>{team.teamName}</option>)}</select></label><label>Installation date<input name="installationDate" type="date" required defaultValue={dateInputValue(record?.installationDate)} /></label><label>Progress (%)<input name="progress" required type="number" min="0" max="100" defaultValue={record?.progress ?? 0} /></label><StatusField name="completionStatus" value={record?.completionStatus} options={['Pending', 'In progress', 'Completed']} /><StatusField name="customerConfirmation" value={record?.customerConfirmation} options={['Pending', 'Confirmed']} /></>}
    <BranchField value={operationBranch} /><FormActions onCancel={onClose} submitLabel={record ? 'Save changes' : 'Create'} />
  </form></Modal>
}

function StatusField({ name, value, options }) { return <label>{name.replace(/([A-Z])/g, ' $1').replace(/^./, (letter) => letter.toUpperCase())}<select name={name} defaultValue={value || options[0]}>{options.map((option) => <option key={option}>{option}</option>)}</select></label> }

function UserModal({ onClose, onSubmit, user }) {
  const isEditing = Boolean(user)

  return (
    <Modal title={isEditing ? 'Edit user account' : 'Create user account'} onClose={onClose}>
      <form onSubmit={onSubmit}>
        <label>Display name<input name="displayName" required defaultValue={user?.displayName || ''} placeholder="e.g. Kasun Perera" /></label>
        <label>Username<input name="username" required defaultValue={user?.username || ''} placeholder="e.g. kasun" autoComplete="off" /></label>
        <label>Password<input name="password" type="password" minLength="6" required={!isEditing} placeholder={isEditing ? 'Leave blank to keep current password' : 'Minimum 6 characters'} autoComplete="new-password" /></label>
        <label>Role
          <select name="role" defaultValue={user?.role || 'ORDER_MANAGER'}>
            <option value="ORDER_MANAGER">Order Manager</option>
            <option value="SITE_INSPECTOR">Site Inspector</option>
            <option value="PRODUCTION_STAFF">Production Staff</option>
            <option value="DELIVERY_INSTALLATION_STAFF">Delivery & Installation Staff</option>
            <option value="ADMIN">Admin</option>
          </select>
        </label>
        <label>Branch
          <select name="branch" defaultValue={user?.branch || 'Homagama'}>
            <option>All branches</option>
            <option>Homagama</option>
            <option>Kotte</option>
          </select>
        </label>
        <FormActions onCancel={onClose} submitLabel={isEditing ? 'Save changes' : 'Create account'} />
      </form>
    </Modal>
  )
}

function BranchField({ value }) {
  const isFixedBranch = value !== 'All branches'
  const [selectedBranch, setSelectedBranch] = useState(value === 'All branches' ? 'Homagama' : value)

  useEffect(() => {
    setSelectedBranch(value === 'All branches' ? 'Homagama' : value)
  }, [value])

  return (
    <label>
      Branch
      <select name="branch" value={isFixedBranch ? value : selectedBranch} onChange={(event) => setSelectedBranch(event.target.value)} disabled={isFixedBranch}>
        {branchOptions.slice(1).map((branchOption) => (
          <option key={branchOption}>{branchOption}</option>
        ))}
      </select>
      {isFixedBranch && <input type="hidden" name="branch" value={value} />}
    </label>
  )
}

function FormActions({ onCancel, submitLabel, disabled = false }) {
  return (
    <div className="form-actions">
      <button type="button" className="button secondary" onClick={onCancel}>Cancel</button>
      <button className="button primary" disabled={disabled}>{submitLabel}</button>
    </div>
  )
}

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div className="modal" onMouseDown={(event) => event.stopPropagation()}>
        <div className="modal-heading">
          <h2>{title}</h2>
          <button className="close-button" onClick={onClose}>x</button>
        </div>
        {children}
      </div>
    </div>
  )
}

export default App
