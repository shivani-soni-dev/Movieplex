
import React from "react";
import MovieCard from "../movie/MovieCard";
import ViewAllLink from "../movie/ViewAllLink";

function ComingSoon({ movies = [] }) {

  // Show only 10 upcoming movies on the homepage.
  const comingSoonMovies = movies
    .filter(
      (movie) =>
        movie.releaseDate &&
        new Date(movie.releaseDate) > new Date()
    )
    .slice(0, 10);

  return (
    <section className="w-full py-8 bg-[#080F1E]">

      {/* Section Heading */}
      <div className="flex items-center justify-between
        gap-4 mb-7">

        <div>
          <h2 className="text-2xl md:text-3xl
            font-bold text-white">
            Coming Soon
          </h2>

          <p className="text-gray-400 mt-2 text-sm md:text-base">
            Get ready for upcoming movies
          </p>
        </div>

        <ViewAllLink to="/movies?category=coming-soon" />

      </div>

      {/* Independent Horizontal Scroll */}
      {comingSoonMovies.length === 0 ? (

        <div className="py-12 text-center">
          <p className="text-gray-400">
            No upcoming movies available.
          </p>
        </div>

      ) : (

        <div className="w-full overflow-x-auto
          overflow-y-hidden pb-4
          scrollbar-thin scrollbar-thumb-purple-500
          scrollbar-track-transparent">

          <div className="flex flex-nowrap gap-5">

            {comingSoonMovies.map((movie) => (

              <div
                key={movie.id}
                className="w-[160px] sm:w-[190px]
                  md:w-[210px] flex-shrink-0"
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

export default ComingSoon;
