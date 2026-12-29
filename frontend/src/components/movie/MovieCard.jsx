import { Link } from "react-router-dom";

function MovieCard({ movie }) {
  return (
    <Link to={`/movies/${movie.id}`}>
      <div className="group min-w-0 overflow-hidden rounded-xl bg-[#111A2E] border border-[#252D45] hover:border-purple-500/60 transition-all duration-300 hover:-translate-y-1">
        <div className="overflow-hidden">
          <img
            src={movie.posterUrl}
            alt={movie.title}
            className="w-full aspect-[2/3] object-cover group-hover:scale-105 transition-transform duration-500"
          />
        </div>

        <div className="p-3">
          <h3 className="font-semibold text-white truncate">{movie.title}</h3>

          <p className="mt-2 text-sm text-gray-400">{movie.genre}</p>

          {movie.releaseDate && new Date(movie.releaseDate) <= new Date() && (
            <p className="mt-2 text-sm text-yellow-400">★ {movie.rating}</p>
          )}
        </div>
      </div>
    </Link>
  );
}

export default MovieCard;
