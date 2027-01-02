
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { ChevronLeft, ChevronRight, Play } from "lucide-react";

function Carousel({ movies = [] }) {

  const [currentIndex, setCurrentIndex] = useState(0);
  const navigate = useNavigate();

  if (!movies.length) {
    return null;
  }

  const currentMovie = movies[currentIndex];

  const nextSlide = () => {
    setCurrentIndex((prev) =>
      prev === movies.length - 1 ? 0 : prev + 1
    );
  };

  const previousSlide = () => {
    setCurrentIndex((prev) =>
      prev === 0 ? movies.length - 1 : prev - 1
    );
  };

  const formatDuration = (minutes) => {
    if (!minutes) return "";

    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;

    return `${hours}h ${remainingMinutes}m`;
  };

  return (
    <section className="w-full flex justify-center
      px-4 sm:px-6 lg:px-8 py-5 ">

      {/* Centered Carousel */}
      <div className="relative w-full max-w-[1450px]
        h-[430px] md:h-[500px]
        overflow-hidden rounded-2xl
        bg-[#111C30] ">

        {/* Background Poster */}
        {currentMovie.posterUrl && (
          <img
            key={currentMovie.id}
            src={currentMovie.posterUrl}
            alt=""
            className="absolute inset-0 w-full h-full
              object-cover object-[center_20%] scale-105
              blur-[1px] opacity-50
              transition-opacity duration-500"
          />
        )}

        {/* Softer Dark Overlay */}
        <div className="absolute inset-0
          bg-gradient-to-r
          from-[#080F1E]/70
          via-[#080F1E]/50
          to-[#080F1E]/25"
        />

        {/* Additional Bottom Gradient */}
        <div className="absolute inset-0
          bg-gradient-to-t
          from-[#080F1E]/45
          via-transparent
          to-transparent"
        />

        {/* Centered Content */}
        <div className="relative z-10 h-full
          max-w-6xl mx-auto
          flex items-center justify-between
          gap-8 px-6 md:px-12 lg:px-16">

          {/* Movie Information */}
          <div className="flex-1 max-w-2xl">

            <span className="inline-block mb-5
              px-4 py-2 rounded-full
              bg-purple-500/25
              border border-purple-300/20
              text-purple-200 text-xs
              font-semibold uppercase tracking-widest">

              Featured Movie

            </span>

            <h1 className="text-3xl sm:text-4xl
              md:text-6xl font-bold text-white
              drop-shadow-lg">

              {currentMovie.title}

            </h1>

            <div className="flex flex-wrap gap-3
              mt-5 text-sm text-gray-200">

              {currentMovie.genre && (
                <span>{currentMovie.genre}</span>
              )}

              {currentMovie.language && (
                <span>• {currentMovie.language}</span>
              )}

              {currentMovie.durationMinutes && (
                <span>
                  • {formatDuration(currentMovie.durationMinutes)}
                </span>
              )}

            </div>

            <p className="mt-5 text-gray-200
              leading-7 line-clamp-3 max-w-xl">

              {currentMovie.description}

            </p>

            {/* Buttons */}
            <div className="flex flex-wrap gap-4 mt-8">

              <button
                onClick={() =>
                  navigate(`/movies/${currentMovie.id}`)
                }
                className="flex items-center gap-2
                  px-6 py-3 rounded-xl
                  bg-purple-600 hover:bg-purple-500
                  text-white font-semibold
                  shadow-lg shadow-purple-900/30
                  transition-all duration-300"
              >

                <Play size={18} />
                Book Tickets

              </button>

              <button
                onClick={nextSlide}
                className="px-6 py-3 rounded-xl
                  border border-white/30
                  bg-white/5 text-white
                  hover:bg-white/15
                  transition-all duration-300"
              >

                Explore Movies

              </button>

            </div>

          </div>

          {/* Featured Movie Poster */}
          {currentMovie.posterUrl && (
            <div className="hidden md:flex
              justify-center items-center
              shrink-0">

              <img
                key={currentMovie.id}
                src={currentMovie.posterUrl}
                alt={currentMovie.title}
                className="w-56 lg:w-64
                  h-72 lg:h-80
                  object-cover rounded-2xl
                  shadow-2xl
                  border border-white/20
                  transition-all duration-500"
              />

            </div>
          )}

        </div>

        {/* Carousel Controls */}
        <div className="absolute bottom-6
          left-6 md:left-12 lg:left-16
          z-20 flex items-center gap-4">

          <button
            onClick={previousSlide}
            aria-label="Previous movie"
            className="p-2.5 rounded-full
              bg-white/15 text-white
              hover:bg-purple-600
              transition"
          >
            <ChevronLeft size={22} />
          </button>

          {movies.map((movie, index) => (
            <button
              key={movie.id}
              onClick={() => setCurrentIndex(index)}
              aria-label={`Show ${movie.title}`}
              className={`h-2 rounded-full
                transition-all duration-300 ${
                  currentIndex === index
                    ? "w-8 bg-[#D6AD60]"
                    : "w-2 bg-white/60 hover:bg-white"
                }`}
            />
          ))}

          <button
            onClick={nextSlide}
            aria-label="Next movie"
            className="p-2.5 rounded-full
              bg-white/15 text-white
              hover:bg-purple-600
              transition"
          >
            <ChevronRight size={22} />
          </button>

        </div>

      </div>

    </section>
  );
}

export default Carousel;
