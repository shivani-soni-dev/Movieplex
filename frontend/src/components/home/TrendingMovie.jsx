
import MovieCard from '../movie/MovieCard';
import ViewAllLink from '../movie/ViewAllLink';

function TrendingMovie({ movies = [] }) {

    const trendingMovies = movies.filter(
        movie => movie.trending === true
    );

    return (
        <section className="px-6 md:px-12 py-12 bg-[#080F1E]">

            <div className="mb-7">
                <h2 className="text-2xl md:text-3xl font-bold text-white">
                    Trending Movies
                </h2>

                <p className="text-gray-400 mt-2">
                    The movies everyone is talking about
                </p>
                
            </div>

            <ViewAllLink to="/movies?category=trending" />

            {trendingMovies.length === 0 ? (
                <p className="text-gray-400">
                    No trending movies available.
                </p>
            ) : (
                <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-6">
                    {trendingMovies.map(movie => (
                        <MovieCard key={movie.id} movie={movie} />
                    ))}
                </div>
            )}

        </section>
    );
}

export default TrendingMovie;
