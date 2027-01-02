
import React from "react";
import MovieCard from "../movie/MovieCard";
import ViewAllLink from "../movie/ViewAllLink";

function NowShowing({ movies = [] }) {

  // Only show movies that have already been released.
  const nowShowingMovies = movies
    .filter(
      (movie) =>
        movie.releaseDate &&
        new Date(movie.releaseDate) <= new Date()
    )
    .slice(0, 10);

  return (
    <section className="w-full py-8 bg-[#080F1E]">

      {/* Section Heading */}
      <div className="flex items-center justify-between gap-4 mb-7">

        <div>
          <h2 className="text-2xl md:text-3xl font-bold text-white">
            Now Showing
          </h2>

          <p className="text-gray-400 mt-2 text-sm md:text-base">
            Discover movies currently playing
          </p>
        </div>

        <ViewAllLink to="/movies?category=now-showing" />

      </div>

      {/* Independent Horizontal Scroll */}
      {nowShowingMovies.length === 0 ? (

        <p className="text-gray-400 py-8">
          No movies available.
        </p>

      ) : (

        <div className="w-full overflow-x-auto overflow-y-hidden pb-4
          scrollbar-thin scrollbar-thumb-purple-500
          scrollbar-track-transparent">

          <div className="flex flex-nowrap gap-5">

            {nowShowingMovies.map((movie) => (

              <div
                key={movie.id}
                className="w-[160px] sm:w-[190px] md:w-[210px]
                  flex-shrink-0"
              >
                <MovieCard movie={movie} />
              </div>

            ))}

          </div>

        </div>

      )}

    </section>
  );
}

export default NowShowing;
