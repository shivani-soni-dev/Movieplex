
import React from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

function Navbar2() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const links = [
    { name: "Movies", path: "/movies" },
    { name: "Cinemas", path: "/cinemas" },
    { name: "Offers", path: "/offers" },
    { name: "Food", path: "/food" },
  ];

  return (
    <nav className="w-full bg-[#111A2D] border-b border-white/5">
      <div className="flex items-center justify-center gap-6 md:gap-12 px-4 py-3 overflow-x-auto">

        {links.map((item) => (
          <Link
            key={item.name}
            to={item.path}
            className="shrink-0 text-sm font-medium text-[#C5D0DE]
              hover:text-[#A78BFA] transition-colors"
          >
            {item.name}
          </Link>
        ))}

        {user ? (
          <Link
            to="/my-bookings"
            className="shrink-0 text-sm font-semibold text-[#C5D0DE]
              hover:text-[#A78BFA] transition-colors"
          >
            My Bookings
          </Link>
        ) : (
          <button
            onClick={() => navigate("/login")}
            className="shrink-0 text-sm font-semibold text-[#C5D0DE]
              hover:text-[#A78BFA] transition-colors"
          >
            Sign In
          </button>
        )}

      </div>
    </nav>
  );
}

export default Navbar2;
