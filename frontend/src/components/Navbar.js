import React from "react";
import { Link } from "react-router-dom";

function Navbar() {
  return (
    <nav className="bg-blue-700 text-white p-4 flex justify-center gap-8">
      <Link to="/" className="hover:text-gray-200">Signup</Link>
      <Link to="/create-account" className="hover:text-gray-200">Create Account</Link>
      <Link to="/my-accounts" className="hover:text-gray-200">My Accounts</Link>
      <Link to="/transfer" className="hover:text-gray-200">Transfer</Link>
      <Link to="/transactions" className="hover:text-gray-200">Transactions</Link>
    </nav>
  );
}

export default Navbar;
