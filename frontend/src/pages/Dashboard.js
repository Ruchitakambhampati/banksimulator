import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import API from "../api";

function Dashboard() {
  const navigate = useNavigate();
  const [accountsCount, setAccountsCount] = useState(0);
  const [totalBalance, setTotalBalance] = useState(0);


  useEffect(() => {
    const fetchStats = async () => {
      try {
        const res = await API.get('/accounts/getAll');
        const all = res.data || [];
        const customer = JSON.parse(localStorage.getItem('customer'));
        const mine = all.filter(a => a.customerId === (customer && customer.customerId));
        setAccountsCount(mine.length);
        const total = mine.reduce((s, a) => s + (parseFloat(a.balance) || 0), 0);
        setTotalBalance(total);
      } catch (e) {
        
      }
    };
    fetchStats();
  }, []);

  const customer = JSON.parse(localStorage.getItem('customer')) || {};
  const handleLogout = () => { localStorage.removeItem('customer'); window.location.href = '/'; };

  return (
    <div className="container-fluid">
      <div className="row">
        {/* Sidebar */}
        <aside className="col-12 col-md-3 col-lg-2 bg-white vh-100 border-end">
          <div className="p-4 border-bottom d-flex align-items-center">
            <img src="https://img.icons8.com/fluency/48/000000/bank.png" alt="logo" />
            <div className="ms-3">
              <div className="fw-bold">Bank Simulator</div>
              <div className="small text-muted">Demo Account</div>
            </div>
          </div>
          <nav className="p-3 d-flex flex-column gap-2">
            <button onClick={() => navigate('/dashboard')} className="btn btn-primary w-100 text-start">Dashboard</button>
            <button onClick={() => navigate('/my-accounts')} className="btn btn-light w-100 text-start">Accounts</button>
            <button onClick={() => navigate('/create-account')} className="btn btn-light w-100 text-start">Add Account</button>
            <button onClick={() => navigate('/transfer')} className="btn btn-light w-100 text-start">Transfer</button>
            <button onClick={() => navigate('/transactions')} className="btn btn-light w-100 text-start">Transaction History</button>
          </nav>
        </aside>

        {/* Main content */}
        <main className="col-12 col-md-9 col-lg-10 p-4">
          <header className="d-flex justify-content-between align-items-center mb-4">
            <div>
              <h2>Dashboard</h2>
              <p className="small text-muted">Welcome back, {customer.username || 'User'}</p>
            </div>
            <div className="d-flex align-items-center gap-3">
              <div className="small">Hello, <strong>{customer.username || 'User'}</strong></div>
              <button onClick={handleLogout} className="btn btn-outline-secondary btn-sm">Logout</button>
            </div>
          </header>

          <div className="row g-3 mb-4">
            <div className="col-12 col-md-4">
              <div className="card">
                <div className="card-body">
                  <p className="mb-1 text-muted">Total Balance</p>
                  <div className="d-flex justify-content-between align-items-center">
                    <div className="h4 mb-0">₹{totalBalance}</div>
                    <div className="display-6 text-muted">₹</div>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-12 col-md-4">
              <div className="card">
                <div className="card-body">
                  <p className="mb-1 text-muted">Total Accounts</p>
                  <div className="h4 text-success">{accountsCount}</div>
                </div>
              </div>
            </div>
            <div className="col-12 col-md-4">
              <div className="card">
                <div className="card-body">
                  <p className="mb-1 text-muted">Notifications</p>
                  <div className="h4 text-danger">0</div>
                </div>
              </div>
            </div>
          </div>

          <div className="row">
            <div className="col-12 col-lg-8">
              {/* Recent notifications removed */}
            </div>
            <div className="col-12 col-lg-4">
              {/* Quick actions removed */}
            </div>
          </div>
        </main>
      </div>
    </div>
  );
}

export default Dashboard;

