import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Layout from './components/layout/Layout';
import Dashboard from './pages/Dashboard';
import CustomerList from './pages/customers/CustomerList';
import CustomerDetails from './pages/customers/CustomerDetails';
import CreateCustomer from './pages/customers/CreateCustomer';
import PixTransfer from './pages/pix/PixTransfer';
import './App.css';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Layout />}>
          <Route index element={<Dashboard />} />
          <Route path="customers" element={<CustomerList />} />
          <Route path="customers/create" element={<CreateCustomer />} />
          <Route path="customers/:id" element={<CustomerDetails />} />
          <Route path="pix" element={<PixTransfer />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
