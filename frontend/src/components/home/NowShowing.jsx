
import MovieCard from '../movie/MovieCard';
import ViewAllLink from '../movie/ViewAllLink';

function NowShowing({ movies = [] }) {

    const nowShowingMovies = movies.filter(movie =>
        movie.releaseDate &&
        new Date(movie.releaseDate) <= new Date()
    );

    return (
        <section className="px-6 md:px-12 py-12 bg-[#080F1E]">

             {/* Section Heading */}
            <div className="flex justify-between items-center mb-7">
                <div>
                    <h2 className="text-2xl md:text-3xl font-bold text-white">
                        Now Showing
                    </h2>
                    <p className="text-gray-400 mt-2">
                        Discover movies currently playing
                    </p>
                </div>

                <ViewAllLink to="/movies?category=now-showing" />
            </div>

            {/* Movie Cards */}

            {nowShowingMovies.length === 0 ? (
                <p className="text-gray-400">No movies available.</p>
            ) : (
                <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-6">
                    {nowShowingMovies.map(movie => (
                        <MovieCard key={movie.id} movie={movie} />
                    ))}
                </div>
            )}

        </section>
    );
}

export default NowShowing;
