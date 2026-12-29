import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { getShowTimesByMovie } from "../services/ShowTimeService";

function ShowTime() {
  const location = useLocation();
  const navigate = useNavigate();

  const movie = location.state?.movie;

  const [showTimes, setShowTimes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!movie?.id) {
      setError("Please select a movie first.");
      setLoading(false);
      return;
    }

    const fetchShowTimes = async () => {
      try {
        const data = await getShowTimesByMovie(movie.id);
        setShowTimes(data);
      } catch (err) {
        setError(err.message || "Failed to load showtimes.");
      } finally {
        setLoading(false);
      }
    };

    fetchShowTimes();
  }, [movie?.id]);

  if (!movie) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-white flex items-center justify-center">
        Please select a movie first.
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-6 md:px-12 py-10">
      <button
        onClick={() => navigate(`/movies/${movie.id}`)}
        className="mb-8 text-purple-300 hover:text-white"
      >
        ← Back to Movie
      </button>

      <h1 className="text-3xl md:text-4xl font-bold">Select Showtime</h1>

      <p className="mt-2 text-gray-400">{movie.title}</p>

      {loading && <p className="mt-10 text-gray-400">Loading showtimes...</p>}

      {error && <p className="mt-10 text-yellow-400">{error}</p>}

      {!loading && !error && showTimes.length === 0 && (
        <p className="mt-10 text-gray-400">
          No showtimes available for this movie.
        </p>
      )}

      {!loading && !error && showTimes.length > 0 && (
        <div className="grid gap-5 mt-8">
          {showTimes.map((show) => (
            <div
              key={show.id}
              className="rounded-xl border border-[#252D45] bg-[#111A2E] p-5"
            >
              <h2 className="text-xl font-semibold">{show.cinemaName}</h2>

              <p className="mt-2 text-gray-400">{show.screenName}</p>

              <p className="mt-2 text-gray-300">
                {show.showDate} · {show.startTime}
              </p>

              <p className="mt-2 text-yellow-400">₹{show.ticketPrice}</p>

              <button
                onClick={() =>
                  navigate("/seat-selection", {
                    state: {
                      movie,
                      showtime: show,
                    },
                  })
                }
                className="mt-5 rounded-lg bg-purple-600 px-6 py-3 font-semibold hover:bg-purple-700"
              >
                Select Seats
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default ShowTime;
