import React, { useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";

const API_BASE_URL = "http://localhost:8080"; 

const Login = () => {
  const [email, setEmail] = useState("");
  const [pin, setPin] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");

    try {
     
      const response = await axios.post(`${API_BASE_URL}/customers/login`, {
        email,
        pin,
      });

      
      if (response.status === 200 && response.data) {
        localStorage.setItem("customer", JSON.stringify(response.data));
        navigate("/dashboard");
      } else {
        setError("Invalid email or PIN");
      }
    } catch (err) {
      console.error("Login failed", err);
      if (err.response && err.response.status === 401) {
        setError("Invalid email or PIN");
      } else {
        setError("Unable to connect to server");
      }
    }
  };

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center bg-light">
      <div className="card shadow-sm" style={{width: '360px'}}>
        <div className="card-body">
          <h2 className="h5 text-center mb-3">Customer Login</h2>

          <form onSubmit={handleLogin}>
            <div className="mb-3">
              <input type="email" placeholder="Email" className="form-control" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>

            <div className="mb-3">
              <input type="password" placeholder="4-digit PIN" className="form-control" value={pin} onChange={(e) => setPin(e.target.value)} required />
            </div>

            {error && <div className="text-danger small mb-2">{error}</div>}

            <button type="submit" className="btn btn-primary w-100">Login</button>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Login;
