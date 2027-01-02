
import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    confirmPassword: "",
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match");
      return;
    }

    try {
      setLoading(true);

      await register({
        name: form.name,
        email: form.email,
        password: form.password,
      });

      navigate("/login", {
        state: { registered: true },
      });
    } catch (err) {
      setError(err.message || "Registration failed");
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
          Create Account
        </h2>

        <p className="text-gray-400 text-center text-sm mt-2 mb-7">
          Join Moviplex and enjoy your movie experience.
        </p>

        <form onSubmit={handleSubmit} className="space-y-5">

          {[
            { name: "name", label: "Full Name", type: "text" },
            { name: "email", label: "Email Address", type: "email" },
            { name: "password", label: "Password", type: "password" },
            { name: "confirmPassword", label: "Confirm Password", type: "password" },
          ].map((field) => (
            <div key={field.name}>
              <label className="block text-sm text-gray-300 mb-2">
                {field.label}
              </label>

              <input
                type={field.type}
                name={field.name}
                value={form[field.name]}
                onChange={handleChange}
                required
                className="w-full bg-[#080F1E] border border-gray-700 rounded-lg px-4 py-3 text-white outline-none focus:border-purple-400"
                placeholder={`Enter ${field.label.toLowerCase()}`}
              />
            </div>
          ))}

          {error && (
            <p className="text-red-400 text-sm">{error}</p>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-purple-600 hover:bg-purple-500 text-white font-semibold py-3 rounded-lg transition disabled:opacity-50"
          >
            {loading ? "Creating Account..." : "Create Account"}
          </button>
        </form>

        <p className="text-gray-400 text-sm text-center mt-6">
          Already have an account?{" "}
          <Link to="/login" className="text-purple-400 hover:text-purple-300 font-medium">
            Login
          </Link>
        </p>

      </div>
    </div>
  );
}

export default Register;
