
import React, { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [form, setForm] = useState({
    email: "",
    password: "",
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    try {
      setLoading(true);
      await login(form);
      navigate("/", { replace: true });
    } catch (err) {
      setError(err.message || "Invalid email or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#080F1E] px-4 py-10">
      <div className="w-full max-w-md bg-[#111A2D] border border-purple-500/20 rounded-2xl p-8 shadow-xl">

        <Link to="/" className="block text-center text-3xl font-bold text-white mb-2">
          MOVI<span className="text-purple-400">PLEX</span>
        </Link>

        <h2 className="text-2xl font-semibold text-white text-center mt-6">
          Welcome Back
        </h2>

        <p className="text-gray-400 text-center text-sm mt-2 mb-7">
          Login to continue your movie experience.
        </p>

        {location.state?.registered && (
          <p className="text-green-400 text-sm mb-4 text-center">
            Registration successful! Please login.
          </p>
        )}

        <form onSubmit={handleSubmit} className="space-y-5">
          <div>
            <label className="block text-sm text-gray-300 mb-2">
              Email Address
            </label>
            <input
              type="email"
              name="email"
              value={form.email}
              onChange={handleChange}
              required
              className="w-full bg-[#080F1E] border border-gray-700 rounded-lg px-4 py-3 text-white outline-none focus:border-purple-400"
              placeholder="Enter your email"
            />
          </div>

          <div>
            <label className="block text-sm text-gray-300 mb-2">
              Password
            </label>
            <input
              type="password"
              name="password"
              value={form.password}
              onChange={handleChange}
              required
              className="w-full bg-[#080F1E] border border-gray-700 rounded-lg px-4 py-3 text-white outline-none focus:border-purple-400"
              placeholder="Enter your password"
            />
          </div>

          {error && (
            <p className="text-red-400 text-sm">{error}</p>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-purple-600 hover:bg-purple-500 text-white font-semibold py-3 rounded-lg transition disabled:opacity-50"
          >
            {loading ? "Logging in..." : "Login"}
          </button>
        </form>

        <p className="text-gray-400 text-sm text-center mt-6">
          Don't have an account?{" "}
          <Link to="/register" className="text-purple-400 hover:text-purple-300 font-medium">
            Sign Up
          </Link>
        </p>

      </div>
    </div>
  );
}

export default Login;
