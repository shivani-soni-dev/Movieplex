import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { getSeatsByShowTime } from "../services/ShowSeatService";

function SeatSelection() {
  const location = useLocation();
  const navigate = useNavigate();

  const { movie, showtime, cinema, screen, date } = location.state || {};

  const [seats, setSeats] = useState([]);
  const [selectedSeats, setSelectedSeats] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchSeats = async () => {
      try {
        if (!showtime?.id) {
          throw new Error("Showtime information is missing.");
        }

        const data = await getSeatsByShowTime(showtime.id);
        setSeats(data);
        console.log("Selected Showtime ID:", showtime.id);
        console.log("Total seats received:", data.length);
        console.log("Seat data:", data);
        console.log("Selected Showtime:", showtime);
        console.log("Selected Screen:", screen);
      } catch (err) {
        setError(err.message || "Unable to load seats.");
      } finally {
        setLoading(false);
      }
    };

    fetchSeats();
  }, [showtime?.id]);

  const toggleSeat = (seat) => {
    if (seat.booked) return;

    setSelectedSeats((previous) =>
      previous.some((item) => item.id === seat.id)
        ? previous.filter((item) => item.id !== seat.id)
        : [...previous, seat],
    );
  };

  const totalPrice = selectedSeats.length * Number(showtime?.ticketPrice || 0);

  const groupedSeats = seats.reduce((groups, seat) => {
    const row = seat.rowLabel || "Other";

    if (!groups[row]) groups[row] = [];
    groups[row].push(seat);

    return groups;
  }, {});

  if (!showtime) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-white flex items-center justify-center">
        Showtime information is missing. Please select a showtime again.
      </div>
    );
  }

  if (loading) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-white flex items-center justify-center">
        Loading seats...
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-red-400 flex items-center justify-center">
        {error}
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-4 py-8">
      <div className="max-w-6xl mx-auto">
        <button
          onClick={() => navigate(-1)}
          className="text-purple-400 hover:text-purple-300 mb-6"
        >
          ← Back to showtimes
        </button>

        <div className="mb-8">
          <h1 className="text-3xl font-bold">Select Your Seats</h1>

          <p className="text-gray-400 mt-2">
            {movie?.title} · {cinema?.cinemaName}
          </p>

          <p className="text-gray-400 text-sm">
            {date} · {showtime.startTime}
          </p>

          <p className="text-gray-400 text-sm">
            {screen?.screenName} · {screen?.screenType}
          </p>
        </div>

        {/* Seat Legend */}
        <div className="flex flex-wrap justify-center gap-6 mb-10 text-sm">
          <div className="flex items-center gap-2">
            <span className="w-4 h-4 rounded bg-slate-600" />
            Available
          </div>

          <div className="flex items-center gap-2">
            <span className="w-4 h-4 rounded bg-purple-600" />
            Selected
          </div>

          <div className="flex items-center gap-2">
            <span className="w-4 h-4 rounded bg-gray-800 border border-gray-600" />
            Booked
          </div>
        </div>

        {/* Cinema Screen */}
        <div className="max-w-2xl mx-auto mb-14 text-center">
          <div className="h-2 w-full rounded-full bg-gradient-to-r from-transparent via-purple-400 to-transparent shadow-[0_0_20px_#a855f7]" />

          <p className="text-gray-400 text-xs tracking-[0.4em] mt-4">
            SCREEN THIS WAY
          </p>
        </div>

        {/* Seats */}
        <div className="space-y-5 overflow-x-auto pb-6">
          {Object.entries(groupedSeats).map(([row, rowSeats]) => (
            <div
              key={row}
              className="flex items-center justify-center gap-3 min-w-max"
            >
              <span className="w-6 text-gray-400 font-semibold">{row}</span>

              {rowSeats
                .sort((a, b) => a.seatNumber - b.seatNumber)
                .map((seat) => {
                  const isSelected = selectedSeats.some(
                    (item) => item.id === seat.id,
                  );

                  return (
                    <button
                      key={seat.id}
                      disabled={seat.booked}
                      onClick={() => toggleSeat(seat)}
                      title={`${seat.seatName} - ${seat.seatType}`}
                      className={`w-9 h-9 rounded-t-lg rounded-b-md text-xs font-semibold transition
                        ${
                          seat.booked
                            ? "bg-gray-800 text-gray-500 cursor-not-allowed"
                            : isSelected
                              ? "bg-purple-600 text-white shadow-[0_0_12px_#9333ea]"
                              : "bg-slate-600 text-gray-200 hover:bg-purple-500"
                        }`}
                    >
                      {seat.seatNumber}
                    </button>
                  );
                })}

              <span className="w-6 text-gray-400 font-semibold">{row}</span>
            </div>
          ))}
        </div>

        {/* Booking Summary */}
        <div className="mt-12 max-w-2xl mx-auto bg-[#111B30] border border-purple-900/50 rounded-2xl p-6">
          <h2 className="text-xl font-semibold mb-5">Booking Summary</h2>

          <div className="flex justify-between text-gray-400 mb-3">
            <span>Selected Seats</span>
            <span>
              {selectedSeats.map((seat) => seat.seatName).join(", ") || "None"}
            </span>
          </div>

          <div className="flex justify-between text-gray-400 mb-4">
            <span>Tickets</span>
            <span>{selectedSeats.length}</span>
          </div>

          <div className="border-t border-gray-700 pt-4 flex justify-between items-center">
            <span className="font-semibold">Total Amount</span>

            <span className="text-2xl font-bold text-yellow-400">
              ₹{totalPrice.toFixed(2)}
            </span>
          </div>

          <button
            disabled={selectedSeats.length === 0}
            onClick={() =>
              navigate("/booking-summary", {
                state: {
                  movie,
                  showtime,
                  selectedSeats,
                  totalPrice,
                },
              })
            }
            className="w-full mt-6 py-3 rounded-xl font-semibold bg-gradient-to-r from-purple-600 to-purple-800 hover:from-purple-500 hover:to-purple-700 disabled:opacity-40 disabled:cursor-not-allowed transition"
          >
            Continue · ₹{totalPrice.toFixed(2)}
          </button>
        </div>
      </div>
    </div>
  );
}

export default SeatSelection;
