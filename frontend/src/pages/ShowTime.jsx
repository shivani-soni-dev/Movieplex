
import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { getShowTimesByMovie } from "../services/ShowTimeService";
import { useCity } from "../context/CityContext";

function ShowTime() {
  const location = useLocation();
  const navigate = useNavigate();

  const movie = location.state?.movie;

  const { selectedCity } = useCity();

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
        setLoading(true);
        setError("");

        const data = await getShowTimesByMovie(movie.id);

        if (!Array.isArray(data)) {
          throw new Error("Invalid showtime response from server.");
        }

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

  // Today's date in YYYY-MM-DD format.
  const now = new Date();

  const today = [
    now.getFullYear(),
    String(now.getMonth() + 1).padStart(2, "0"),
    String(now.getDate()).padStart(2, "0"),
  ].join("-");

  // Filter by movie, selected city and upcoming dates.
  const upcomingShowTimes = showTimes
    .filter(
      (show) =>
        Number(show.movieId) === Number(movie.id) &&
        show.cinemaCity?.toLowerCase() === selectedCity?.toLowerCase() &&
        show.showDate &&
        show.showDate >= today
    )
    .sort((a, b) => {
      const dateCompare = a.showDate.localeCompare(b.showDate);

      if (dateCompare !== 0) return dateCompare;

      return a.startTime.localeCompare(b.startTime);
    });

  // Group showtimes by date.
  const groupedShowTimes = upcomingShowTimes.reduce((groups, show) => {
    if (!groups[show.showDate]) {
      groups[show.showDate] = [];
    }

    groups[show.showDate].push(show);

    return groups;
  }, {});

  const formatDate = (date) => {
    const [year, month, day] = date.split("-");

    return new Date(
      Number(year),
      Number(month) - 1,
      Number(day)
    ).toLocaleDateString("en-IN", {
      weekday: "long",
      day: "numeric",
      month: "long",
      year: "numeric",
    });
  };

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-6 md:px-12 py-10">

      <button
        onClick={() => navigate(`/movies/${movie.id}`)}
        className="mb-8 text-purple-300 hover:text-white transition"
      >
        ← Back to Movie
      </button>

      <h1 className="text-3xl md:text-4xl font-bold">
        Select Date & Showtime
      </h1>

      <p className="mt-2 text-gray-400">
        {movie.title}
      </p>

      {/* Selected city */}
      <div className="mt-4 flex items-center gap-2 text-purple-300">
        <span>📍</span>
        <span>{selectedCity || "No city selected"}</span>
      </div>

      {loading && (
        <p className="mt-10 text-gray-400">
          Loading showtimes...
        </p>
      )}

      {error && (
        <p className="mt-10 text-yellow-400">
          {error}
        </p>
      )}

      {!loading && !error && !selectedCity && (
        <div className="mt-10 rounded-xl border border-[#252D45] bg-[#111A2E] p-6">
          Please select your city from the Navbar first.
        </div>
      )}

      {!loading && !error && selectedCity &&
        upcomingShowTimes.length === 0 && (
        <div className="mt-10 rounded-xl border border-[#252D45] bg-[#111A2E] p-6">
          <p className="text-gray-300">
            No upcoming showtimes available for {movie.title} in {selectedCity}.
          </p>

          <p className="text-sm text-gray-500 mt-2">
            Try selecting another city from the Navbar.
          </p>
        </div>
      )}

      {!loading && !error && upcomingShowTimes.length > 0 && (
        <div className="mt-8 space-y-8">

          {Object.entries(groupedShowTimes).map(([date, shows]) => (
            <section
              key={date}
              className="rounded-2xl border border-[#252D45] bg-[#111A2E] p-5 md:p-7"
            >
              <h2 className="text-xl font-semibold text-purple-300 mb-6">
                {formatDate(date)}
              </h2>

              <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">

                {shows.map((show) => (
                  <div
                    key={show.id}
                    className="rounded-xl border border-[#303B58] bg-[#080F1E] p-5 hover:border-purple-500 transition"
                  >
                    <h3 className="text-lg font-semibold">
                      {show.cinemaName}
                    </h3>

                    <p className="text-sm text-gray-400 mt-2">
                      📍 {show.cinemaCity}
                    </p>

                    <p className="text-purple-300 mt-3">
                      {show.screenName}
                    </p>

                    <p className="text-sm text-gray-400 mt-2">
                      Showtime: {show.startTime}
                    </p>

                    {show.endTime && (
                      <p className="text-sm text-gray-400 mt-1">
                        Ends: {show.endTime}
                      </p>
                    )}

                    <p className="mt-3 text-yellow-400 font-semibold">
                      ₹{show.ticketPrice}
                    </p>

                    <button
                      onClick={() =>
                        navigate("/seat-selection", {
                          state: {
                            movie,
                            showtime: show,
                            screen: {
                              id: show.screenId,
                              screenName: show.screenName,
                            },
                            cinema: {
                              cinemaName: show.cinemaName,
                            },
                            date: show.showDate,
                          },
                        })
                      }
                      className="w-full mt-5 rounded-lg bg-purple-600 px-5 py-3 font-semibold hover:bg-purple-700 transition"
                    >
                      Select Seats →
                    </button>
                  </div>
                ))}

              </div>
            </section>
          ))}

        </div>
      )}
    </div>
  );
}

export default ShowTime;
