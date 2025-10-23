import React, { useState } from "react";
import axios from "axios";

export default function Transactions() {
  const [accountNumber, setAccountNumber] = useState("");
  const [transactions, setTransactions] = useState([]);

  const fetchTransactions = async () => {
    try {
      if (!accountNumber || accountNumber.trim() === "") {
        alert('Please enter an account number');
        return;
      }
      const res = await axios.get(`http://localhost:8080/transactions/${accountNumber}`);
      setTransactions(res.data);
    } catch {
      alert("Error fetching transactions");
    }
  };

  return (
    <div className="card p-4 shadow-lg">
      <h3>Transaction History</h3>
      <div className="input-group mb-3">
        <input
          type="text"
          placeholder="Enter Account Number"
          className="form-control"
          value={accountNumber}
          onChange={(e) => setAccountNumber(e.target.value)}
        />
        <button className="btn btn-outline-secondary" onClick={fetchTransactions}>
          Get Transactions
        </button>
      </div>

      <table className="table table-striped">
        <thead>
          <tr>
            <th>ID</th>
            <th>Sender</th>
            <th>Receiver</th>
            <th>Amount</th>
            <th>Date</th>
          </tr>
        </thead>
        <tbody>
          {transactions.map((t) => (
            <tr key={t.transactionId}>
              <td>{t.transactionId}</td>
              <td>{t.transactionType === "WITHDRAWAL" ? "You" : t.receiverBy}</td>
              <td>{t.transactionType === "DEPOSIT" ? "You" : t.receiverBy}</td>
              <td>₹{t.transactionAmount}</td>
              <td>{t.dateOfTransaction}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
