
import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { getMoviesById } from "../services/movieService";

function MovieDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [movie, setMovie] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchMovie = async () => {
      try {
        setLoading(true);
        setError("");

        const data = await getMoviesById(id);
        setMovie(data);
      } catch (err) {
        setError(err.message || "Unable to load movie.");
      } finally {
        setLoading(false);
      }
    };

    fetchMovie();
  }, [id]);

  if (loading) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-white flex items-center justify-center">
        Loading movie...
      </div>
    );
  }

  if (error || !movie) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-yellow-400 flex items-center justify-center">
        {error || "Movie not found"}
      </div>
    );
  }

  // Compare calendar dates consistently without timezone shifts.
  const today = new Date();
  const todayDate = new Date(
    today.getFullYear(),
    today.getMonth(),
    today.getDate()
  );

  const releaseDate = movie.releaseDate
    ? new Date(`${movie.releaseDate}T00:00:00`)
    : null;

  const isReleased =
    releaseDate && !Number.isNaN(releaseDate.getTime())
      ? releaseDate <= todayDate
      : false;

  return (
    <div className="relative min-h-screen overflow-hidden bg-[#080F1E] text-white">

      {/* Back Button */}
      <button
        onClick={() => navigate("/movies")}
        className="absolute top-8 left-6 md:left-12 z-20 inline-flex items-center gap-2 px-5 py-2.5 rounded-full bg-[#111A2E]/80 border border-purple-500/30 text-gray-300 hover:text-white hover:bg-purple-600/20 hover:border-purple-400 transition-all duration-300 shadow-lg shadow-purple-900/10 group"
      >
        <span className="text-lg transition-transform duration-300 group-hover:-translate-x-1">
          ←
        </span>
        <span className="font-medium text-sm">Back to Movies</span>
      </button>

      {/* Cinematic Background */}
      <img
        src={movie.posterUrl}
        alt=""
        className="absolute inset-0 w-full h-full object-cover scale-110 blur-2xl opacity-30"
      />

      <div className="absolute inset-0 bg-gradient-to-r from-[#080F1E]/95 via-[#080F1E]/85 to-[#080F1E]/65" />

      <div className="absolute inset-0 bg-gradient-to-t from-[#080F1E] via-transparent to-[#080F1E]/40" />

      {/* Movie Content */}
      <div className="relative z-10 min-h-screen flex items-center px-6 md:px-12 lg:px-20 py-20 md:py-16">
        <div className="max-w-7xl w-full mx-auto grid grid-cols-1 md:grid-cols-[280px_1fr] lg:grid-cols-[340px_1fr] gap-8 md:gap-10 lg:gap-16 items-center">

          {/* Poster */}
          <div className="flex justify-center">
            <img
              src={movie.posterUrl}
              alt={movie.title}
              className="w-full max-w-[340px] aspect-[2/3] object-cover rounded-2xl border border-white/10 shadow-2xl shadow-purple-900/40"
            />
          </div>

          {/* Movie Details */}
          <div className="max-w-3xl">

            <p className="text-purple-400 font-semibold tracking-wider mb-3">
              {isReleased
                ? "NOW SHOWING ON MOVIPLEX"
                : "COMING SOON ON MOVIPLEX"}
            </p>

            <h1 className="text-4xl md:text-5xl lg:text-6xl font-bold mb-6">
              {movie.title}
            </h1>

            <div className="flex flex-wrap gap-5 items-center text-sm mb-8">

              {isReleased && (
                <span className="text-yellow-400 font-semibold">
                  ★ {movie.rating}
                </span>
              )}

              <span className="text-gray-300">{movie.genre}</span>

              <span className="text-gray-300">{movie.language}</span>

              {movie.certification && (
                <span className="border border-gray-500 px-3 py-1 rounded-md">
                  {movie.certification}
                </span>
              )}

              {movie.durationMinutes && (
                <span className="text-gray-300">
                  {movie.durationMinutes} min
                </span>
              )}
            </div>

            <h2 className="text-xl font-semibold mb-3">
              About the Movie
            </h2>

            <p className="text-gray-300 leading-8 text-base md:text-lg">
              {movie.description}
            </p>

            {releaseDate && !Number.isNaN(releaseDate.getTime()) && (
              <p className="mt-5 text-gray-400">
                Release Date:{" "}
                <span className="text-white font-medium">
                  {releaseDate.toLocaleDateString("en-IN", {
                    day: "numeric",
                    month: "long",
                    year: "numeric",
                  })}
                </span>
              </p>
            )}

            {/* Book Tickets */}
            {isReleased && (
              <button
                onClick={() =>
                  navigate("/showtime", {
                    state: { movie },
                  })
                }
                className="mt-9 px-9 py-4 rounded-xl bg-gradient-to-r from-purple-600 to-purple-800 hover:from-purple-500 hover:to-purple-700 text-white font-semibold shadow-lg shadow-purple-900/40 transition-all duration-300 hover:-translate-y-1"
              >
                Book Tickets →
              </button>
            )}

          </div>
        </div>
      </div>
    </div>
  );
}

export default MovieDetails;
