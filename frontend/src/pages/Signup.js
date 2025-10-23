import React, { useState } from "react";
import axios from "axios";

export default function Signup() {
  const [form, setForm] = useState({
    username: "",
    password: "",
    email: "",
    phoneNumber: "",
    aadharNumber: "",
    dob: "",
    age: "",
    gender: "",
    fatherName: "",
    motherName: "",
    permanentAddress: "",
    city: "",
    state: "",
    country: "",
    pin: "",
    status: "ACTIVE"
  });
  const [message, setMessage] = useState(null);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axios.post("http://localhost:8080/customers/create", form);
      // show success inline
      setMessage({ type: "success", text: "Account created successfully!" });
    } catch (err) {
      const serverMsg = err.response?.data || err.message;
      setMessage({ type: "error", text: `Error creating account: ${serverMsg}` });
    }
  };

  return (
    <div className="container py-4">
      <div className="card mx-auto" style={{maxWidth: '900px'}}>
        <div className="card-body">
          <h3>Create Customer Account</h3>
          {message && (
            <div className={`alert ${message.type === 'error' ? 'alert-danger' : 'alert-success'}`}>
              {message.text}
            </div>
          )}
          <form onSubmit={handleSubmit}>
            <div className="row">
              {[
                { name: 'username', placeholder: 'Your name' },
                { name: 'email', placeholder: 'you@example.com', type: 'email' },
                { name: 'phoneNumber', placeholder: '10 digits', pattern: "\\d{10}" },
                { name: 'aadharNumber', placeholder: '12 digits', pattern: "\\d{12}" },
                { name: 'password', placeholder: 'min 6 chars', type: 'password' },
                { name: 'pin', placeholder: '4-digit PIN', type: 'password', pattern: "\\d{4}" },
              ].map((field) => (
                <div className="col-md-6 mb-3" key={field.name}>
                  <label className="form-label">{field.name.toUpperCase()}</label>
                  <input
                    type={field.type || (field.name === 'password' || field.name === 'pin' ? 'password' : 'text')}
                    className="form-control"
                    name={field.name}
                    value={form[field.name]}
                    onChange={handleChange}
                    required
                    placeholder={field.placeholder}
                    pattern={field.pattern}
                    title={field.pattern ? `Must match: ${field.pattern}` : undefined}
                  />
                </div>
              ))}
            </div>
            <button type="submit" className="btn btn-success">Create</button>
          </form>
        </div>
      </div>
    </div>
  );
}
