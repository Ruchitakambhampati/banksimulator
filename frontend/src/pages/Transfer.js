import React, { useState } from "react";
import axios from "axios";

export default function Transfer() {
  const [form, setForm] = useState({
    senderAccountNumber: "",
    receiverAccountNumber: "",
    amount: "",
    pin: ""
  });

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await axios.post("http://localhost:8080/transactions/transfer", form);
      alert("Transaction successful! UTR: " + (res.data?.utrNumber || res.data?.utr || 'N/A'));
    } catch (err) {
      const msg = err.response?.data?.error || err.response?.data || err.message;
      alert("Transaction failed: " + msg);
    }
  };

  return (
    <div className="card p-4 shadow-lg">
      <h3>Initiate Transfer</h3>
      <form onSubmit={handleSubmit}>
        {["senderAccountNumber", "receiverAccountNumber", "amount", "pin"].map((f) => (
          <div className="mb-3" key={f}>
            <label>{f.toUpperCase()}</label>
            <input
              type={f === "pin" ? "password" : "text"}
              className="form-control"
              name={f}
              value={form[f]}
              onChange={handleChange}
              required
            />
          </div>
        ))}
        <button type="submit" className="btn btn-primary">Transfer</button>
      </form>
    </div>
  );
}
