
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Play } from 'lucide-react';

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
        if (!minutes) return '';

        const hours = Math.floor(minutes / 60);
        const remainingMinutes = minutes % 60;

        return `${hours}h ${remainingMinutes}m`;
    };

    return (
        <section className="relative mx-auto my-6 max-w-[1500px] px-4">

            <div className="relative h-[430px] md:h-[500px] overflow-hidden rounded-2xl bg-[#111C30]">

                {/* Background poster */}
                {currentMovie.posterUrl && (
                    <img
                        src={currentMovie.posterUrl}
                        alt=""
                        className="absolute inset-0 w-full h-full object-cover blur-sm scale-105 opacity-30"
                    />
                )}

                {/* Dark overlay */}
                <div className="absolute inset-0 bg-gradient-to-r from-[#080F1E] via-[#080F1E]/90 to-[#080F1E]/40" />

                <div className="relative z-10 h-full flex items-center justify-between px-6 md:px-16">

                    {/* Movie information */}
                    <div className="max-w-xl">

                        <span className="inline-block mb-5 px-4 py-2 rounded-full bg-purple-500/20 text-purple-300 text-xs font-semibold uppercase tracking-widest">
                            Featured Movie
                        </span>

                        <h1 className="text-3xl md:text-6xl font-bold text-white">
                            {currentMovie.title}
                        </h1>

                        <div className="flex flex-wrap gap-3 mt-5 text-sm text-gray-300">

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

                        <p className="mt-5 text-gray-300 leading-7 line-clamp-3">
                            {currentMovie.description}
                        </p>

                        <div className="flex gap-4 mt-8">

                            <button
                                onClick={() => navigate(`/movies/${currentMovie.id}`)}
                                className="flex items-center gap-2 px-6 py-3 rounded-xl bg-purple-600 hover:bg-purple-700 text-white font-semibold transition"
                            >
                                <Play size={18} />
                                Book Tickets
                            </button>

                            <button
                                onClick={nextSlide}
                                className="px-6 py-3 rounded-xl border border-white/20 text-white hover:bg-white/10 transition"
                            >
                                Explore Movies
                            </button>

                        </div>

                    </div>

                    {/* Movie poster */}
                    {currentMovie.posterUrl && (
                        <img
                            src={currentMovie.posterUrl}
                            alt={currentMovie.title}
                            className="hidden md:block w-64 h-80 object-cover rounded-2xl shadow-2xl border border-white/10"
                        />
                    )}

                </div>

                {/* Carousel controls */}
                <div className="absolute bottom-6 left-6 md:left-16 z-20 flex items-center gap-4">

                    <button
                        onClick={previousSlide}
                        aria-label="Previous movie"
                        className="p-2 rounded-full bg-white/10 text-white hover:bg-purple-600 transition"
                    >
                        <ChevronLeft size={22} />
                    </button>

                    {movies.map((movie, index) => (
                        <button
                            key={movie.id}
                            onClick={() => setCurrentIndex(index)}
                            aria-label={`Show ${movie.title}`}
                            className={`h-2 rounded-full transition-all ${
                                currentIndex === index
                                    ? 'w-8 bg-[#D6AD60]'
                                    : 'w-2 bg-white/40'
                            }`}
                        />
                    ))}

                    <button
                        onClick={nextSlide}
                        aria-label="Next movie"
                        className="p-2 rounded-full bg-white/10 text-white hover:bg-purple-600 transition"
                    >
                        <ChevronRight size={22} />
                    </button>

                </div>

            </div>

        </section>
    );
}

export default Carousel;
