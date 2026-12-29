import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { createBooking } from "../services/bookingService";

function BookingSummary() {
  const location = useLocation();
  const navigate = useNavigate();

  const { movie, showtime, selectedSeats, totalPrice } = location.state || {};

  const [customerName, setCustomerName] = useState("");
  const [customerEmail, setCustomerEmail] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  if (!movie || !showtime || !selectedSeats?.length) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-white flex flex-col items-center justify-center gap-4">
        <p>Booking information is missing.</p>

        <button
          onClick={() => navigate("/movies")}
          className="text-purple-400 hover:text-purple-300"
        >
          Browse Movies
        </button>
      </div>
    );
  }

  const handleCreateBooking = async () => {
    if (!customerName.trim() || !customerEmail.trim()) {
      setError("Please enter your name and email.");
      return;
    }

    try {
      setLoading(true);
      setError("");

      const booking = await createBooking({
        customerName: customerName.trim(),
        customerEmail: customerEmail.trim(),
        showTimeId: showtime.id,
        showSeatIds: selectedSeats.map((seat) => seat.id),
      });

      navigate("/payment", {
        state: {
          booking,
          customerEmail: customerEmail.trim(),
        },
      });
      
    } catch (err) {
      setError(
        err.response?.data?.message ||
          err.response?.data?.detail ||
          "Failed to create booking. Please try again.",
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-6 py-12">
      <div className="max-w-3xl mx-auto">
        <button
          onClick={() => navigate(-1)}
          className="text-purple-400 hover:text-purple-300 mb-8"
        >
          ← Back to Seats
        </button>

        <h1 className="text-3xl font-bold mb-8">Booking Summary</h1>

        {/* Movie and Show Details */}
        <div className="bg-[#111A2E] border border-[#252D45] rounded-2xl p-6 space-y-5">
          <div>
            <p className="text-gray-400 text-sm">Movie</p>
            <h2 className="text-2xl font-semibold">{movie.title}</h2>
          </div>

          <div>
            <p className="text-gray-400 text-sm">Cinema</p>
            <p>{showtime.cinemaName}</p>
            <p className="text-gray-400">{showtime.screenName}</p>
          </div>

          <div>
            <p className="text-gray-400 text-sm">Date and Time</p>
            <p>
              {showtime.showDate} · {showtime.startTime}
            </p>
          </div>

          <div>
            <p className="text-gray-400 text-sm">Selected Seats</p>
            <p>{selectedSeats.map((seat) => seat.seatName).join(", ")}</p>
          </div>

          <div>
            <p className="text-gray-400 text-sm">Tickets</p>
            <p>{selectedSeats.length}</p>
          </div>

          <div className="border-t border-gray-700 pt-5 flex justify-between">
            <span className="font-semibold">Total Amount</span>

            <span className="text-2xl font-bold text-yellow-400">
              ₹{Number(totalPrice).toFixed(2)}
            </span>
          </div>
        </div>

        {/* Customer Details */}
        <div className="mt-8 bg-[#111A2E] border border-[#252D45] rounded-2xl p-6">
          <h2 className="text-xl font-semibold mb-5">Customer Details</h2>

          <div className="space-y-5">
            <div>
              <label className="block text-sm text-gray-400 mb-2">
                Full Name
              </label>

              <input
                type="text"
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
                placeholder="Enter your full name"
                className="w-full rounded-lg bg-[#080F1E] border border-gray-700 px-4 py-3 text-white outline-none focus:border-purple-500"
              />
            </div>

            <div>
              <label className="block text-sm text-gray-400 mb-2">
                Email Address
              </label>

              <input
                type="email"
                value={customerEmail}
                onChange={(e) => setCustomerEmail(e.target.value)}
                placeholder="Enter your email"
                className="w-full rounded-lg bg-[#080F1E] border border-gray-700 px-4 py-3 text-white outline-none focus:border-purple-500"
              />
            </div>
          </div>

          {error && <p className="mt-5 text-yellow-400 text-sm">{error}</p>}

          <button
            onClick={handleCreateBooking}
            disabled={loading}
            className="w-full mt-7 py-4 rounded-xl bg-gradient-to-r from-purple-600 to-purple-800 hover:from-purple-500 hover:to-purple-700 disabled:opacity-50 disabled:cursor-not-allowed font-semibold transition"
          >
            {loading
              ? "Creating Booking..."
              : `Create Booking · ₹${Number(totalPrice).toFixed(2)}`}
          </button>
        </div>
      </div>
    </div>
  );
}

export default BookingSummary;
