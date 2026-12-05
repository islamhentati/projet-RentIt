import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import Home from './pages/Home'
import Catalog from './pages/Catalog'
import ItemDetail from './pages/ItemDetail'
import ItemForm from './pages/ItemForm'
import Dashboard from './pages/Dashboard'
import Profile from './pages/Profile'
import NotFound from './pages/NotFound'
import { Login, Register } from './pages/Auth'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="catalogue" element={<Catalog />} />
        <Route path="objets/:id" element={<ItemDetail />} />
        <Route path="connexion" element={<Login />} />
        <Route path="inscription" element={<Register />} />
        <Route element={<ProtectedRoute />}>
          <Route path="objets/nouveau" element={<ItemForm />} />
          <Route path="objets/:id/modifier" element={<ItemForm />} />
          <Route path="tableau-de-bord" element={<Dashboard />} />
          <Route path="profil" element={<Profile />} />
        </Route>
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  )
}
