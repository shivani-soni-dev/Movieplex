import React, { useEffect, useState } from "react";

import Navbar1 from "../components/layout/Navbar1";
import Navbar2 from "../components/layout/Navbar2";

import NowShowing from "../components/home/NowShowing";
import TrendingMovie from "../components/home/TrendingMovie";
import ComingSoon from "../components/home/ComingSoon";

import { getAllMovies } from "../services/movieService";
import Carousel from "../components/home/Carousel";

function Home() {
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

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

  return (
    <div className="min-h-screen bg-[#080F1E] text-white">
      <Navbar1 />
      <Navbar2 />
      {!loading && !error && <Carousel movies={movies.slice(0, 5)} />}

      {loading && <p className="text-center py-8">Loading movies...</p>}

      {error && <p className="text-center text-red-400 py-8">{error}</p>}

      {!loading && !error && (
        <>
          <NowShowing movies={movies} />
          <TrendingMovie movies={movies} />
          <ComingSoon movies={movies} />
        </>
      )}
    </div>
  );
}

export default Home;
