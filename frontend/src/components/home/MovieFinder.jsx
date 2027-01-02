
import React, { useState } from "react";
import { Sparkles, Film, ArrowRight } from "lucide-react";

function MovieFinder() {

  const [mood, setMood] = useState("");

  const handleFindMovie = () => {
    if (!mood.trim()) return;

    console.log("Movie preference:", mood);
  };

  return (
    <section className="relative w-full overflow-hidden
      px-5 sm:px-8 lg:px-12 py-14 md:py-16
      bg-[#080F1E]">

      {/* Background Glow */}
      <div className="absolute -top-32 left-1/2
        -translate-x-1/2 w-[500px] h-[300px]
        bg-purple-700/20 blur-[120px]
        rounded-full pointer-events-none" />

      <div className="relative max-w-5xl mx-auto">
        

        {/* Heading */}
        <div className="text-center mb-9">

          <div className="inline-flex items-center
            gap-2 px-4 py-2 mb-4 rounded-full
            border border-purple-400/20
            bg-purple-500/10 text-[#C4B5FD]">

            <Sparkles size={15} />
            <span className="text-xs font-semibold
              tracking-[0.18em] uppercase">
              Your Personal Movie Assistant
            </span>

          </div>

          <h2 className="text-3xl md:text-4xl
            font-extrabold text-white
            tracking-tight">

            Find Your Next
            <span className="text-[#C4B5FD]">
              {" "}Favourite Movie
            </span>

          </h2>

          <p className="text-gray-400 mt-4
            text-sm md:text-base max-w-xl mx-auto
            leading-relaxed">
            Tell us your mood, describe what you love,
            and discover a movie worth watching.
          </p>

        </div>

        {/* Search Card */}
        <div className="relative max-w-4xl mx-auto
          p-2 sm:p-3 rounded-2xl
          bg-[#141B30]/90
          border border-purple-400/20
          shadow-[0_15px_50px_rgba(88,28,135,0.18)]">

          <div className="flex flex-col sm:flex-row
            items-stretch sm:items-center gap-2">

            {/* Input */}
            <div className="flex flex-1 items-center
              gap-3 px-4 min-w-0">

              <Film size={22}
                className="text-[#A78BFA] shrink-0" />

              <input
                type="text"
                value={mood}
                onChange={(e) => setMood(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === "Enter") handleFindMovie();
                }}
                placeholder="Example: A thrilling sci-fi movie..."
                className="w-full min-w-0 py-4
                  bg-transparent text-white
                  outline-none text-sm md:text-base
                  placeholder:text-gray-500"
              />

            </div>

            {/* Button */}
            <button
              onClick={handleFindMovie}
              disabled={!mood.trim()}
              className="flex items-center
                justify-center gap-2
                px-7 py-4 rounded-xl
                text-white font-semibold
                bg-gradient-to-r from-[#7026C9]
                to-[#9B55E8]
                hover:brightness-110
                disabled:opacity-40
                disabled:cursor-not-allowed
                transition-all duration-300
                shadow-lg shadow-purple-900/30"
            >

              <Sparkles size={18} />
              Find My Movie
              <ArrowRight size={17} />

            </button>

          </div>

        </div>

        {/* Example moods */}
        <div className="flex flex-wrap
          justify-center items-center gap-3 mt-6">

          <span className="text-gray-500 text-xs">
            Try:
          </span>

          {["Something thrilling", "Romantic evening",
            "Mind-bending sci-fi"].map((item) => (

            <button
              key={item}
              onClick={() => setMood(item)}
              className="px-3 py-2 rounded-full
                text-xs text-purple-200
                bg-white/5 border border-white/10
                hover:bg-purple-500/15
                hover:border-purple-400/40
                transition-all"
            >
              {item}
            </button>

          ))}

        </div>

      </div>

    </section>
  );
}

export default MovieFinder;
