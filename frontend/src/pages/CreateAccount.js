import React, { useState } from "react";
import API from "../api";
import { useNavigate } from "react-router-dom";

function CreateAccount() {
  const customer = JSON.parse(localStorage.getItem("customer"));
  const [accountType, setAccountType] = useState("Savings");
  const [branch, setBranch] = useState("");
  const [bankName] = useState("State Bank of India");
  const [message, setMessage] = useState("");
  const navigate = useNavigate();
  const [accountNumber, setAccountNumber] = useState("");
  const [ifscCode, setIfscCode] = useState("");
  const [balance, setBalance] = useState(0.0);
  const [savingAmount, setSavingAmount] = useState(0.0);
  const [nameOnAccount, setNameOnAccount] = useState(customer?.username || "");
  const [phoneLinked, setPhoneLinked] = useState(customer?.phoneNumber || "");
  const [status, setStatus] = useState("ACTIVE");

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      
      const generateAccountNumber = (len = 12) => {
        let s = '';
        while (s.length < len) s += Math.floor(Math.random() * 10);
        return s.slice(0, len);
      };


      const generateIfsc = () => {
        const bankCode = (bankName || 'BANK').toUpperCase().replace(/[^A-Z]/g, 'X').slice(0,4).padEnd(4,'X');
        const digits = ('000000' + Math.floor(Math.random() * 1000000)).slice(-6);
        return `${bankCode}0${digits}`;
      };

      const payload = {
        customerId: customer.customerId,
        accountType,
        bankName,
        branch,
        nameOnAccount: nameOnAccount || customer.username || 'Account Holder',
        phoneLinkedWithBank: phoneLinked || customer.phoneNumber || '',
        status,
        accountNumber: accountNumber || generateAccountNumber(12),
        ifscCode: ifscCode || generateIfsc(),
        balance: parseFloat(balance) || 0.0,
        savingAmount: parseFloat(savingAmount) || 0.0,
      };

  const res = await API.post(`/accounts/create`, payload);
      setMessage(" Account created successfully!");
      console.log("Account Created:", res.data);

      
      navigate('/my-accounts');
    } catch (error) {
      console.error(error);
    
      const serverMsg = error.response?.data || error.message || "Failed to create account";
      setMessage(` ${serverMsg}`);
    }
  };

  
  const validateIfsc = (val) => /^[A-Z]{4}0[A-Z0-9]{6}$/.test(val);
  const validateAccountNumber = (val) => /^\d{10,16}$/.test(val);
  const validatePhone = (val) => /^\d{10}$/.test(val);
  const isFormValid = () => {
    if (!nameOnAccount || nameOnAccount.trim().length === 0) return false;
    if (!validatePhone(phoneLinked)) return false;
    if (accountNumber && !validateAccountNumber(accountNumber)) return false;
    if (ifscCode && !validateIfsc(ifscCode)) return false;
    return true;
  };

  return (
    <div className="container py-5">
      <div className="card mx-auto" style={{maxWidth: '900px'}}>
        <div className="card-body">
          <h2 className="h3 text-primary text-center mb-4">Open a New Account</h2>

          <form onSubmit={handleSubmit} className="row g-3">
          {/* Account type */}
          <div className="col-12 col-md-6">
            <label className="form-label">Account Type</label>
            <select value={accountType} onChange={(e) => setAccountType(e.target.value)} className="form-select">
              <option value="Savings">Savings</option>
              <option value="Current">Current</option>
              <option value="Salary">Salary</option>
            </select>
          </div>

          {/* Branch */}
          <div className="col-12 col-md-6">
            <label className="form-label">Branch</label>
            <input type="text" placeholder="Branch Name" value={branch} onChange={(e) => setBranch(e.target.value)} className="form-control" required />
          </div>

          {/* Account Number */}
          <div className="col-12 col-md-6">
            <label className="form-label">Account Number</label>
            <input type="text" placeholder="10-16 digits" value={accountNumber} onChange={(e) => setAccountNumber(e.target.value)} className="form-control" />
            {accountNumber && !/^\d{10,16}$/.test(accountNumber) && (
              <div className="form-text text-danger">Account number must be 10–16 digits</div>
            )}
          </div>

          {/* IFSC */}
          <div className="col-12 col-md-6">
            <label className="form-label">IFSC Code</label>
            <input type="text" placeholder="eg. SBIN0123456" value={ifscCode} onChange={(e) => setIfscCode(e.target.value)} className="form-control" />
            {ifscCode && !/^[A-Z]{4}0[A-Z0-9]{6}$/.test(ifscCode) && (
              <div className="form-text text-danger">IFSC must be 4 uppercase letters + '0' + 6 alphanumeric characters (e.g. SBIN0123456)</div>
            )}
          </div>

          {/* Balance */}
          <div className="col-12 col-md-6">
            <label className="form-label">Initial Balance</label>
            <input type="number" placeholder="0.00" value={balance} onChange={(e) => setBalance(e.target.value)} className="form-control" min="0" />
          </div>

          {/* Saving Amount */}
          <div className="col-12 col-md-6">
            <label className="form-label">Saving Amount</label>
            <input type="number" placeholder="0.00" value={savingAmount} onChange={(e) => setSavingAmount(e.target.value)} className="form-control" min="0" />
          </div>

          {/* Name on Account */}
          <div className="col-12 col-md-6">
            <label className="form-label">Name on Account</label>
            <input type="text" placeholder="Full name" value={nameOnAccount} onChange={(e) => setNameOnAccount(e.target.value)} className="form-control" required />
          </div>

          {/* Phone linked */}
          <div className="col-12 col-md-6">
            <label className="form-label">Phone Number</label>
            <input type="text" placeholder="10 digits" value={phoneLinked} onChange={(e) => setPhoneLinked(e.target.value)} className="form-control" required />
            {phoneLinked && !/^\d{10}$/.test(phoneLinked) && (
              <div className="form-text text-danger">Phone must be exactly 10 digits</div>
            )}
          </div>

          {/* Status */}
          <div className="col-12 col-md-6">
            <label className="form-label">Status</label>
            <select value={status} onChange={(e) => setStatus(e.target.value)} className="form-select">
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
          </div>

          {/* Full width submit */}
          <div className="col-12">
            <button type="submit" disabled={!isFormValid()} className={`btn ${isFormValid() ? 'btn-primary' : 'btn-secondary disabled w-100'}`}>Create Account</button>
            {message && <p className="mt-3 text-center">{message}</p>}
          </div>
        </form>
        </div>
      </div>
    </div>
  );
}

export default CreateAccount;
