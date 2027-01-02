
import React from "react";
import { TrendingUp, Flame } from "lucide-react";
import ViewAllLink from "../movie/ViewAllLink";

function TrendingMovie({ movies = [] }) {

  const trendingMovies = movies
    .filter((movie) => movie.trending === true)
    .slice(0, 10);

  return (
    <section className="w-full mt-8 py-12
      bg-gradient-to-b from-[#10152A]
      via-[#0B1020] to-[#080F1E]">

      <div className="max-w-[1440px] mx-auto
        px-5 sm:px-8 lg:px-12 xl:px-16">

        {/* Heading */}
        <div className="flex items-center
          justify-between gap-4 mb-9">

          <div>
            <div className="flex items-center gap-2 mb-2">
              <Flame size={17} className="text-[#F5B942]" />
              <span className="text-xs font-bold
                tracking-[0.22em] text-[#F5B942] uppercase">
                Popular right now
              </span>
            </div>

            <h2 className="text-2xl md:text-3xl
              font-bold flex items-center gap-3
              text-white">
              <TrendingUp
                size={29}
                className="text-[#A78BFA]"
              />
              Trending Movies
            </h2>

            <p className="text-gray-400 text-sm mt-2">
              The movies everyone's watching and talking about.
            </p>
          </div>

          <ViewAllLink to="/movies?category=trending" />

        </div>

        {/* Trending Movies */}
        {trendingMovies.length === 0 ? (

          <p className="text-gray-400 py-8">
            No trending movies available.
          </p>

        ) : (

          <div className="overflow-x-auto overflow-y-hidden
            pb-6 scrollbar-thin scrollbar-thumb-[#6D28D9]
            scrollbar-track-transparent">

            <div className="flex gap-6 md:gap-7">

              {trendingMovies.map((movie, index) => (

                <div
                  key={movie.id}
                  className="w-[175px] sm:w-[195px]
                    md:w-[210px] lg:w-[220px]
                    flex-shrink-0 group cursor-pointer"
                >

                  {/* Poster */}
                  <div className="relative aspect-[2/3]
                    rounded-2xl overflow-hidden
                    bg-[#171D30]
                    border border-white/10
                    shadow-xl shadow-black/30
                    transition-all duration-300
                    group-hover:-translate-y-2
                    group-hover:border-purple-400/60
                    group-hover:shadow-[0_15px_35px_rgba(124,58,237,0.25)]">

                    <img
                      src={movie.posterUrl}
                      alt={movie.title}
                      loading="lazy"
                      className="w-full h-full object-cover
                        transition-transform duration-700
                        group-hover:scale-110"
                    />

                    {/* Cinematic overlay */}
                    <div className="absolute inset-0
                      bg-gradient-to-t
                      from-black/80 via-transparent
                      to-black/20"
                    />

                    {/* Ranking */}
                    <div className="absolute top-3 left-3
                      w-9 h-9 rounded-full
                      flex items-center justify-center
                      bg-black/70 backdrop-blur-md
                      border border-white/20
                      text-white font-bold text-sm">
                      {index + 1}
                    </div>

                    {/* Trending badge */}
                    <div className="absolute top-3 right-3
                      flex items-center gap-1
                      px-2.5 py-1 rounded-full
                      bg-[#F5B942] text-[#171321]
                      text-[10px] font-extrabold
                      tracking-wide shadow-lg">
                      <Flame size={12} />
                      TRENDING
                    </div>

                    {/* Bottom poster title */}
                    <div className="absolute bottom-0
                      left-0 right-0 p-3">
                      <p className="text-white text-sm
                        font-bold line-clamp-2">
                        {movie.title}
                      </p>
                    </div>

                  </div>

                  {/* Movie Details */}
                  <div className="pt-3 px-1">

                    <p className="text-white font-semibold
                      text-sm md:text-base truncate
                      group-hover:text-[#C4B5FD]
                      transition-colors">
                      {movie.title}
                    </p>

                    <p className="text-gray-400
                      text-xs md:text-sm mt-1 truncate">
                      {movie.genre || "Movie"}
                    </p>

                  </div>

                </div>

              ))}

            </div>

          </div>

        )}

      </div>

    </section>
  );
}

export default TrendingMovie;
