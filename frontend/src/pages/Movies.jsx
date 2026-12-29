import { useEffect, useState } from "react";
import { getAllMovies } from "../services/movieService";
import MovieCard from "../components/movie/MovieCard";
import { useSearchParams } from "react-router-dom";

function Movies() {
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [selectedGenre, setSelectedGenre] = useState("All");

  const [searchParams] = useSearchParams();
  const category = searchParams.get("category") || "all";

  useEffect(() => {
    const fetchMovies = async () => {
      try {
        const data = await getAllMovies();
        setMovies(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchMovies();
  }, []);

  const genres = [
    "All",
    ...new Set(movies.map((movie) => movie.genre).filter(Boolean)),
  ];

  const filteredMovies = movies.filter((movie) => {
    const matchesSearch = movie.title
      .toLowerCase()
      .includes(search.toLowerCase());

    const matchesGenre =
      selectedGenre === "All" || movie.genre === selectedGenre;

    const today = new Date();

    const matchesCategory =
      category === "all" ||
      (category === "trending" && movie.trending === true) ||
      (category === "now-showing" &&
        movie.releaseDate &&
        new Date(movie.releaseDate) <= today) ||
      (category === "coming-soon" &&
        movie.releaseDate &&
        new Date(movie.releaseDate) > today);

    return matchesSearch && matchesGenre && matchesCategory;
  });

  return (
    <div className="min-h-screen bg-[#080F1E] px-6 md:px-12 py-10">
      <h1 className="text-3xl md:text-4xl font-bold text-white">
        {category === "trending"
          ? "Trending Movies"
          : category === "now-showing"
            ? "Now Showing"
            : category === "coming-soon"
              ? "Coming Soon"
              : "Explore Movies"}
      </h1>

      <p className="text-gray-400 mt-2 mb-8">
        {category === "trending"
          ? "Discover the movies everyone is talking about"
          : category === "now-showing"
            ? "Explore movies currently playing"
            : category === "coming-soon"
              ? "Get ready for upcoming releases"
              : "Discover your next favourite movie"}
      </p>

      <div className="flex flex-col md:flex-row gap-4 mb-8">
        <input
          type="text"
          placeholder="Search movies..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="flex-1 bg-[#111A2E] border border-[#252D45] rounded-lg px-4 py-3 text-white outline-none focus:border-purple-500"
        />

        <select
          value={selectedGenre}
          onChange={(e) => setSelectedGenre(e.target.value)}
          className="bg-[#111A2E] border border-[#252D45] rounded-lg px-4 py-3 text-white outline-none focus:border-purple-500"
        >
          {genres.map((genre) => (
            <option key={genre} value={genre}>
              {genre}
            </option>
          ))}
        </select>
      </div>

      {loading && <p className="text-gray-400">Loading movies...</p>}

      {error && <p className="text-yellow-400">{error}</p>}

      {!loading && !error && (
        <>
          <p className="text-gray-400 mb-5">
            {filteredMovies.length} movies found
          </p>

          {filteredMovies.length === 0 ? (
            <p className="text-gray-400">No movies match your search.</p>
          ) : (
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-6">
              {filteredMovies.map((movie) => (
                <MovieCard key={movie.id} movie={movie} />
              ))}
            </div>
          )}
        </>
      )}
    </div>
  );
}

export default Movies;
