
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";

import {
  Search,
  Menu,
  X,
  MapPin,
  ChevronDown,
  Home,
  Film,
  Flame,
  CalendarDays,
  Ticket,
  LogOut,
} from "lucide-react";

import { useCity } from "../../context/CityContext";
import { useAuth } from "../../context/AuthContext";
import { getAllMovies } from "../../services/movieService";

export default function Navbar1() {
  const navigate = useNavigate();

  const { cities, selectedCity, selectCity } = useCity();
  const { user, logout } = useAuth();

  const [movies, setMovies] = useState([]);
  const [query, setQuery] = useState("");
  const [showResults, setShowResults] = useState(false);
  const [showCities, setShowCities] = useState(false);
  const [showMenu, setShowMenu] = useState(false);
  const [cityQuery, setCityQuery] = useState("");

  // Logout
  const handleLogout = () => {
    logout();
    setShowMenu(false);
    navigate("/");
  };

  // Fetch movies
  useEffect(() => {
    getAllMovies()
      .then(setMovies)
      .catch((err) =>
        console.error("Movie search error:", err)
      );
  }, []);

  // Movie search results
  const results = movies
    .filter((m) =>
      m.title?.toLowerCase().includes(query.trim().toLowerCase())
    )
    .slice(0, 6);

  // Filter cities
  const filteredCities = cities.filter((c) =>
    c.toLowerCase().includes(cityQuery.toLowerCase())
  );

  // Open movie details
  const openMovie = (movie) => {
    navigate(`/movies/${movie.id}`);
    setQuery("");
    setShowResults(false);
  };

  // Menu items
  const menuItems = [
    { name: "Home", icon: Home, path: "/" },
    { name: "All Movies", icon: Film, path: "/movies" },
    {
      name: "Now Showing",
      icon: Film,
      path: "/movies?category=now-showing",
    },
    {
      name: "Trending",
      icon: Flame,
      path: "/movies?category=trending",
    },
    {
      name: "Coming Soon",
      icon: CalendarDays,
      path: "/movies?category=coming-soon",
    },
    {
      name: "My Bookings",
      icon: Ticket,
      path: "/my-bookings",
    },
  ];

  // Select city
  const chooseCity = (city) => {
    selectCity(city);
    localStorage.setItem("selectedCity", city);
    window.dispatchEvent(new Event("cityChanged"));

    setShowCities(false);
    setCityQuery("");
  };

  return (
    <header
      className="relative z-50 w-full bg-[#080F1E]
        border-b border-[#151E2D]
        px-4 sm:px-8 lg:px-12 py-4
        flex items-center gap-4"
    >

      {/* Logo */}
      <Link to="/" className="flex items-center gap-2 shrink-0">
        <span className="text-3xl">🎬</span>

        <span
          className="text-2xl font-bold text-white
            hover:text-purple-300 transition"
        >
          Moviplex
        </span>
      </Link>

      {/* Search */}
      <div className="relative flex-1 max-w-md">
        <div
          className="flex items-center gap-2 rounded-xl
            bg-[#C5D0DE] px-3"
        >
          <Search size={20} color="#080F1E" />

          <input
            value={query}
            onChange={(e) => {
              setQuery(e.target.value);
              setShowResults(true);
            }}
            onFocus={() =>
              query.trim() && setShowResults(true)
            }
            onKeyDown={(e) => {
              if (e.key === "Enter" && results.length) {
                openMovie(results[0]);
              }

              if (e.key === "Escape") {
                setShowResults(false);
              }
            }}
            placeholder="Search Movies..."
            className="w-full py-2.5 bg-transparent
              text-sm text-[#080F1E] outline-none"
          />
        </div>

        {showResults && query.trim() && (
          <div
            className="absolute top-full mt-2 w-full
              rounded-xl bg-[#111C2E]
              border border-[#28354A]
              shadow-xl overflow-hidden z-[100]"
          >
            {results.length ? (
              results.map((movie) => (
                <button
                  key={movie.id}
                  onClick={() => openMovie(movie)}
                  className="w-full flex items-center gap-3
                    p-3 text-left hover:bg-purple-500/10"
                >
                  <img
                    src={movie.posterUrl}
                    alt=""
                    className="w-10 h-14 object-cover rounded"
                  />

                  <div>
                    <p className="text-white text-sm font-semibold">
                      {movie.title}
                    </p>

                    <p className="text-gray-400 text-xs">
                      {movie.genre || "Movie"}
                    </p>
                  </div>
                </button>
              ))
            ) : (
              <p className="p-4 text-sm text-gray-400">
                No movies found.
              </p>
            )}
          </div>
        )}
      </div>

      {/* City Selector */}
      <div className="relative ml-auto">
        <button
          onClick={() => {
            setShowCities(!showCities);
            setShowMenu(false);
          }}
          className="flex items-center gap-2
            text-white hover:text-purple-300"
        >
          <MapPin size={20} className="text-purple-400" />

          <span className="hidden sm:block text-sm">
            {selectedCity || "Select City"}
          </span>

          <ChevronDown size={16} />
        </button>

        {showCities && (
          <div
            className="absolute right-0 top-10 w-64 p-3
              rounded-xl bg-[#111C2E]
              border border-[#28354A]
              shadow-xl z-[100]"
          >
            <input
              value={cityQuery}
              onChange={(e) => setCityQuery(e.target.value)}
              placeholder="Search city..."
              className="w-full p-2 rounded-lg
                bg-[#080F1E] border border-[#28354A]
                text-white outline-none"
            />

            <div className="mt-2 max-h-56 overflow-y-auto">
              {filteredCities.map((city) => (
                <button
                  key={city}
                  onClick={() => chooseCity(city)}
                  className="block w-full text-left p-2
                    rounded-lg text-sm text-white
                    hover:bg-purple-500/10"
                >
                  {city}
                </button>
              ))}

              {!filteredCities.length && (
                <p className="p-2 text-sm text-gray-400">
                  No cities found
                </p>
              )}
            </div>
          </div>
        )}
      </div>

      {/* Sign In - Only when logged out */}
      {!user && (
        <button
          onClick={() => navigate("/login")}
          className="hidden sm:block rounded-xl
            bg-[#A78BFA] px-4 py-2 text-sm
            font-semibold text-[#080F1E]
            hover:bg-purple-300 transition"
        >
          Sign in
        </button>
      )}

      {/* Menu */}
      <div className="relative">
        <button
          onClick={() => {
            setShowMenu(!showMenu);
            setShowCities(false);
            setShowResults(false);
          }}
          aria-label="Toggle menu"
          className="text-white hover:text-purple-300"
        >
          {showMenu ? <X size={27} /> : <Menu size={27} />}
        </button>

        {showMenu && (
          <div
            className="absolute right-0 top-12 w-56 p-2
              rounded-xl bg-[#111C2E]
              border border-[#28354A]
              shadow-xl z-[100]"
          >

            {/* Navigation Links */}
            {menuItems.map(({ name, icon: Icon, path }) => (
              <Link
                key={name}
                to={path}
                onClick={() => setShowMenu(false)}
                className="flex items-center gap-3 p-3
                  rounded-lg text-sm text-gray-300
                  hover:text-purple-300
                  hover:bg-purple-500/10"
              >
                <Icon size={18} />
                {name}
              </Link>
            ))}

            {/* Authentication Menu */}
            <div className="border-t border-[#28354A] mt-2 pt-2">

              {user ? (
                <button
                  onClick={handleLogout}
                  className="w-full flex items-center gap-3
                    p-3 rounded-lg text-sm text-gray-300
                    hover:text-purple-300
                    hover:bg-purple-500/10"
                >
                  <LogOut size={18} />
                  Logout
                </button>
              ) : (
                <>
                  <Link
                    to="/login"
                    onClick={() => setShowMenu(false)}
                    className="flex items-center gap-3
                      p-3 rounded-lg text-sm text-gray-300
                      hover:text-purple-300
                      hover:bg-purple-500/10"
                  >
                    Sign In
                  </Link>

                  <Link
                    to="/register"
                    onClick={() => setShowMenu(false)}
                    className="flex items-center gap-3
                      p-3 rounded-lg text-sm text-gray-300
                      hover:text-purple-300
                      hover:bg-purple-500/10"
                  >
                    Sign Up
                  </Link>
                </>
              )}

            </div>
          </div>
        )}
      </div>

    </header>
  );
}
