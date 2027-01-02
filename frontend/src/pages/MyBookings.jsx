import { useEffect, useState } from "react";
import {
  Ticket,
  MapPin,
  Armchair,
  CalendarDays,
  Search,
  X,
} from "lucide-react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { getBookingHistory } from "../services/bookingService";

function MyBookings() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [activeFilter, setActiveFilter] = useState("ALL");
  const [bookings, setBookings] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const customerEmail = location.state?.customerEmail || "customer@example.com";

  const filters = [
    "ALL",
    "PENDING",
    "FAILED",
    "CONFIRMED",
    "CANCELLED",
    "EXPIRED",
  ];

  useEffect(() => {
  if (!user?.email) {
    navigate("/login", { replace: true });
    return;
  }

  const fetchBookings = async () => {
    try {
      setLoading(true);
      setError("");

      const data = await getBookingHistory(user.email, activeFilter);
      setBookings(data);
    } catch (error) {
      setError("Unable to load your bookings.");
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  fetchBookings();
}, [activeFilter, user?.email, navigate]);

  const filteredBookings = bookings.filter((booking) =>
    booking.bookingReference
      ?.toLowerCase()
      .includes(searchTerm.trim().toLowerCase()),
  );

  const getPaymentStyle = (status) => {
    switch (status) {
      case "SUCCESS":
        return "bg-green-500/10 text-green-400 border-green-500/20";
      case "FAILED":
        return "bg-red-500/10 text-red-400 border-red-500/20";
      case "REFUNDED":
        return "bg-purple-500/10 text-purple-400 border-purple-500/20";
      case "PENDING":
        return "bg-yellow-500/10 text-yellow-400 border-yellow-500/20";
      default:
        return "bg-gray-500/10 text-gray-400 border-gray-500/20";
    }
  };

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-4 sm:px-6 py-10">
      <div className="max-w-6xl mx-auto">
        {/* Header */}
        <div className="mb-9">
          <div className="flex items-center gap-3 mb-2">
            <Ticket className="text-[#D6AD60]" size={30} />
            <h1 className="text-3xl font-bold tracking-tight">My Bookings</h1>
          </div>

          <p className="text-gray-400 text-sm">
            Your movie tickets and booking history.
          </p>
        </div>

        {/* Filters */}
        <div className="flex flex-wrap gap-2 mb-7">
          {filters.map((filter) => (
            <button
              key={filter}
              onClick={() => setActiveFilter(filter)}
              className={`px-5 py-2.5 rounded-full text-sm font-medium transition-all duration-200 ${
                activeFilter === filter
                  ? "bg-purple-600 text-white shadow-lg shadow-purple-900/20"
                  : "bg-[#111C30] text-gray-400 border border-white/5 hover:text-white hover:border-purple-500/40"
              }`}
            >
              {filter === "ALL"
                ? "All Bookings"
                : filter.charAt(0) + filter.slice(1).toLowerCase()}
            </button>
          ))}
        </div>

        {/* Search */}
        <div className="relative mb-8">
          <Search
            size={19}
            className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-500"
          />

          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search by booking reference..."
            className="w-full bg-[#111C30] border border-white/10 rounded-xl pl-11 pr-12 py-3.5 text-sm text-white placeholder:text-gray-500 outline-none focus:border-purple-500/60 transition"
          />

          {searchTerm && (
            <button
              onClick={() => setSearchTerm("")}
              className="absolute right-4 top-1/2 -translate-y-1/2 text-gray-400 hover:text-white"
              aria-label="Clear search"
            >
              <X size={19} />
            </button>
          )}
        </div>

        {/* Loading */}
        {loading && (
          <p className="text-center text-gray-400 py-12">
            Loading your bookings...
          </p>
        )}

        {/* Error */}
        {!loading && error && (
          <p className="text-center text-red-400 py-12">{error}</p>
        )}

        {/* Empty State */}
        {!loading && !error && filteredBookings.length === 0 && (
          <div className="bg-[#111C30] border border-white/5 rounded-2xl p-12 text-center">
            <Ticket size={50} className="mx-auto text-[#D6AD60] mb-5" />

            <h2 className="text-xl font-semibold mb-2">
              {searchTerm ? "No Matching Bookings" : "No Bookings Found"}
            </h2>

            <p className="text-gray-400 text-sm">
              {searchTerm
                ? "Try another booking reference."
                : "Your movie bookings will appear here."}
            </p>
          </div>
        )}

        {/* Booking Cards */}
        {!loading && !error && filteredBookings.length > 0 && (
          <div className="space-y-5">
            {filteredBookings.map((booking) => (
              <div
                key={booking.id}
                className="group bg-[#111C30] border border-white/5 rounded-2xl p-4 sm:p-5 hover:border-purple-500/30 transition-all duration-300"
              >
                <div className="flex flex-col sm:flex-row gap-5">
                  {/* Movie Poster */}
                  <div className="w-28 h-40 sm:w-32 sm:h-44 flex-shrink-0">
                    <img
                      src={booking.moviePosterUrl}
                      alt={booking.movieTitle}
                      className="w-full h-full object-cover rounded-xl shadow-lg"
                    />
                  </div>

                  {/* Booking Details */}
                  <div className="flex-1 min-w-0">
                    {/* Movie Header and Status */}
                    <div className="flex flex-col lg:flex-row lg:items-start lg:justify-between gap-3 mb-5">
                      <div>
                        <h2 className="text-xl font-bold text-white">
                          {booking.movieTitle}
                        </h2>

                        <p className="text-gray-500 text-xs mt-1 tracking-wide">
                          {booking.bookingReference}
                        </p>
                      </div>

                      {/* Status Badges */}
                      <div className="flex flex-wrap items-center gap-2">
                        <span
                          className={`px-3 py-1.5 rounded-full text-[11px] font-semibold tracking-wide border ${
                            booking.status === "CONFIRMED"
                              ? "bg-green-500/10 text-green-400 border-green-500/20"
                              : booking.status === "PENDING"
                                ? "bg-yellow-500/10 text-yellow-400 border-yellow-500/20"
                                : booking.status === "FAILED"
                                  ? "bg-red-500/10 text-red-400 border-red-500/20"
                                  : booking.status === "CANCELLED"
                                    ? "bg-red-500/10 text-red-400 border-red-500/20"
                                    : booking.status === "EXPIRED"
                                      ? "bg-gray-500/10 text-gray-400 border-gray-500/20"
                                      : "bg-gray-500/10 text-gray-400 border-gray-500/20"
                          }`}
                        >
                          BOOKING {booking.status}
                        </span>

                        <span
                          className={`px-3 py-1.5 rounded-full text-[11px] font-semibold tracking-wide border ${getPaymentStyle(
                            booking.paymentStatus,
                          )}`}
                        >
                          PAYMENT {booking.paymentStatus || "NOT INITIATED"}
                        </span>
                      </div>
                    </div>

                    {/* Movie Information */}
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-8 gap-y-4 text-sm">
                      <div className="flex items-center gap-3 min-w-0">
                        <MapPin
                          size={17}
                          className="text-[#D6AD60] flex-shrink-0"
                        />
                        <span className="text-gray-300 truncate">
                          {booking.cinemaName}
                        </span>
                      </div>

                      <div className="flex items-center gap-3">
                        <Ticket
                          size={17}
                          className="text-[#D6AD60] flex-shrink-0"
                        />
                        <span className="text-gray-300">
                          {booking.screenName}
                        </span>
                      </div>

                      <div className="flex items-center gap-3">
                        <Armchair
                          size={17}
                          className="text-[#D6AD60] flex-shrink-0"
                        />
                        <span className="text-gray-300">
                          {booking.selectedSeats?.join(", ") || "N/A"}
                        </span>
                      </div>

                      <div className="flex items-center gap-3">
                        <CalendarDays
                          size={17}
                          className="text-[#D6AD60] flex-shrink-0"
                        />
                        <span className="text-gray-300">
                          {booking.showDate
                            ? new Date(
                                `${booking.showDate}T00:00:00`,
                              ).toLocaleDateString()
                            : "Date unavailable"}
                        </span>
                      </div>

                      <div className="flex items-center gap-3">
                        <CalendarDays
                          size={17}
                          className="text-[#D6AD60] flex-shrink-0"
                        />
                        <span className="text-gray-300">
                          {booking.startTime && booking.endTime
                            ? `${booking.startTime.slice(0, 5)} - ${booking.endTime.slice(0, 5)}`
                            : "Time unavailable"}
                        </span>
                      </div>
                    </div>
                  </div>
                </div>

                {/* Footer */}
                <div className="border-t border-white/10 mt-5 pt-4 flex flex-wrap items-center justify-between gap-4">
                  <div className="flex items-center gap-6">
                    <div>
                      <p className="text-gray-500 text-xs mb-1">TOTAL SEATS</p>
                      <p className="text-gray-300 text-sm font-medium">
                        {booking.totalSeats} Seats
                      </p>
                    </div>

                    <div>
                      <p className="text-gray-500 text-xs mb-1">TOTAL AMOUNT</p>
                      <p className="text-[#D6AD60] text-xl font-bold">
                        ₹{booking.totalAmount}
                      </p>
                    </div>
                  </div>

                  <button
                    onClick={() =>
                      navigate(`/booking/${booking.bookingReference}`)
                    }
                    className="flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-purple-600 hover:bg-purple-700 text-white font-semibold text-sm transition-all duration-200 shadow-lg shadow-purple-900/20"
                  >
                    <Ticket size={17} />
                    View Ticket
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default MyBookings;
