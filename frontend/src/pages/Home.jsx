
import React, { useEffect, useState } from "react";

import Navbar1 from "../components/layout/Navbar1";
import Navbar2 from "../components/layout/Navbar2";

import NowShowing from "../components/home/NowShowing";
import TrendingMovie from "../components/home/TrendingMovie";
import ComingSoon from "../components/home/ComingSoon";
import Carousel from "../components/home/Carousel";

import { getAllMovies } from "../services/movieService";

import { Headphones } from "lucide-react";
import MovieFinder from "../components/home/MovieFinder";

function Home() {
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // Fetch all movies
  useEffect(() => {
    const fetchMovies = async () => {
      try {
        const data = await getAllMovies();
        setMovies(data);
      } catch (err) {
        setError(err.message || "Unable to load movies.");
      } finally {
        setLoading(false);
      }
    };

    fetchMovies();
  }, []);

  return (
    <div className="min-h-screen w-full bg-[#080F1E]
      text-white overflow-x-hidden">

      <style>{`
        html {
          scroll-behavior: smooth;
        }

        @keyframes fadeUp {
          from {
            opacity: 0;
            transform: translateY(22px);
          }
          to {
            opacity: 1;
            transform: translateY(0);
          }
        }

        .fade-up {
          animation: fadeUp 0.8s ease-out both;
        }

        .movie-section {
          scroll-margin-top: 110px;
        }
      `}</style>

      {/* Navigation */}
      <Navbar1 />
      <Navbar2 />

      {/* Hero Carousel */}
      <div id="home" className="fade-up">
        {!loading && !error && (
          <Carousel movies={movies.slice(0, 5)} />
        )}
      </div>
      <MovieFinder />

      {/* Main Content - Full Width */}
      <main className="w-full px-3 sm:px-5 lg:px-8
        py-8">

        {/* Loading */}
        {loading && (
          <div className="flex flex-col items-center
            justify-center py-24">

            <div className="h-10 w-10 animate-spin
              rounded-full border-4
              border-purple-500/20
              border-t-purple-400" />

            <p className="mt-5 text-gray-400 text-sm">
              Preparing your movie experience...
            </p>

          </div>
        )}

        {/* Error */}
        {error && (
          <div className="rounded-2xl
            border border-red-500/20
            bg-red-500/10 p-8 text-center">

            <p className="text-red-400">
              {error}
            </p>

            <button
              onClick={() => window.location.reload()}
              className="mt-4 rounded-lg
                bg-purple-600 px-5 py-2
                text-sm hover:bg-purple-500 transition"
            >
              Try Again
            </button>

          </div>
        )}

        {/* Movie Sections */}
        {!loading && !error && (
          <div className="w-full space-y-12">

            {/* Now Showing */}
            <section
              id="now-showing"
              className="movie-section fade-up"
            >
              <NowShowing movies={movies} />
            </section>

            {/* Trending Movies */}
            <section
              id="trending"
              className="movie-section fade-up"
              style={{ animationDelay: "150ms" }}
            >
              <TrendingMovie movies={movies} />
            </section>

            {/* Coming Soon */}
            <section
              id="coming-soon"
              className="movie-section fade-up"
              style={{ animationDelay: "300ms" }}
            >
              <ComingSoon movies={movies} />
            </section>

          </div>
        )}

      </main>

      {/* Footer */}
      <footer className="border-t border-white/10
        bg-[#060B16] mt-12">

        <div className="w-full px-5 sm:px-8 lg:px-12
          py-12">

          <div className="grid grid-cols-1 sm:grid-cols-2
            lg:grid-cols-4 gap-10">

            {/* Brand */}
            <div>

              <h2 className="text-2xl font-bold tracking-wide">
                MOVI<span className="text-purple-400">PLEX</span>
              </h2>

              <p className="mt-4 text-sm leading-7
                text-gray-400 max-w-xs">
                Your destination for discovering movies and enjoying
                unforgettable cinema experiences.
              </p>

              <div className="flex gap-5 mt-6
                text-sm text-gray-400">

                <a
                  href="#"
                  className="hover:text-purple-400 transition"
                >
                  Instagram
                </a>

                <a
                  href="#"
                  className="hover:text-purple-400 transition"
                >
                  Facebook
                </a>

                <a
                  href="#"
                  className="hover:text-purple-400 transition"
                >
                  YouTube
                </a>

              </div>

            </div>

            {/* Explore */}
            <div>

              <h3 className="font-semibold text-white mb-5">
                Explore
              </h3>

              <div className="space-y-3 text-sm text-gray-400">

                <a
                  href="#home"
                  className="block hover:text-purple-300 transition"
                >
                  Home
                </a>

                <a
                  href="#now-showing"
                  className="block hover:text-purple-300 transition"
                >
                  Now Showing
                </a>

                <a
                  href="#trending"
                  className="block hover:text-purple-300 transition"
                >
                  Trending Movies
                </a>

                <a
                  href="#coming-soon"
                  className="block hover:text-purple-300 transition"
                >
                  Coming Soon
                </a>

              </div>

            </div>

            {/* Discover */}
            <div>

              <h3 className="font-semibold text-white mb-5">
                Discover Moviplex
              </h3>

              <div className="space-y-3 text-sm text-gray-400">
                <p>Movie discovery</p>
                <p>Online ticket booking</p>
                <p>Seat selection</p>
                <p>Digital movie tickets</p>
              </div>

            </div>

            {/* Support */}
            <div>

              <h3 className="font-semibold text-white mb-5">
                Need Help?
              </h3>

              <div className="flex items-center gap-3
                text-sm text-gray-400">

                <Headphones
                  size={19}
                  className="text-purple-400"
                />

                <span>We're here to help.</span>

              </div>

              <p className="text-xs text-gray-500
                mt-4 leading-6">
                For booking assistance or other queries,
                contact our support team.
              </p>

            </div>

          </div>

          {/* Copyright */}
          <div className="border-t border-white/10
            mt-12 pt-6 flex flex-col sm:flex-row
            justify-between gap-3 text-xs text-gray-500">

            <p>
              © {new Date().getFullYear()} Moviplex.
              All rights reserved.
            </p>

            <p>Made for movie lovers.</p>

          </div>

        </div>

      </footer>

    </div>
  );
}

export default Home;
