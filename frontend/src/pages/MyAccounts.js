import React, { useEffect, useState } from "react";
import API from "../api";

function MyAccounts() {
  const customer = JSON.parse(localStorage.getItem("customer"));
  const [accounts, setAccounts] = useState([]);

  useEffect(() => {
    if (!customer || !customer.customerId) return;
    const fetchAccounts = async () => {
      try {
        // call the existing working endpoint and filter client-side
        const res = await API.get(`/accounts/getAll`);
        const all = res.data || [];
        const mine = all.filter(a => a.customerId === customer.customerId);
        setAccounts(mine);
      } catch (err) {
        console.error("Error fetching accounts:", err);
      }
    };
    fetchAccounts();
  }, [customer]);

  return (
    <div className="container py-4">
      <h2 className="h3 text-center text-primary mb-4">My Accounts</h2>
      {accounts.length === 0 ? (
        <p className="text-muted text-center">No accounts found.</p>
      ) : (
        <div className="row g-4">
          {accounts.map((acc) => (
            <div key={acc.accountNumber} className="col-12 col-md-6 col-lg-4">
              <div className="card h-100 border-0 shadow-sm">
                <div className="card-body d-flex flex-column">
                  <div className="d-flex align-items-center mb-3">
                    <span className="text-primary fs-3 me-3">🏦</span>
                    <span className="fw-bold">{acc.accountType} Account</span>
                  </div>
                  <div className="mb-2"><strong>Account Number:</strong> {acc.accountNumber}</div>
                  <div className="mb-2"><strong>Bank:</strong> {acc.bankName}</div>
                  <div className="mb-2"><strong>Branch:</strong> {acc.branch}</div>
                  <div className="mb-2"><strong>Balance:</strong> <span className="fw-semibold text-success">₹{acc.balance}</span></div>
                  <div className="mt-auto mb-0"><strong>Status:</strong> <span className={acc.status === 'ACTIVE' ? 'text-primary fw-semibold' : 'text-muted'}>{acc.status}</span></div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default MyAccounts;
