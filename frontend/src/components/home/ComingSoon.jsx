
import MovieCard from '../movie/MovieCard';
import ViewAllLink from '../movie/ViewAllLink';

function ComingSoon({ movies = [] }) {

    const comingSoonMovies = movies.filter(
        movie =>
            movie.releaseDate &&
            new Date(movie.releaseDate) > new Date()
    );

    return (
        <section className="px-6 md:px-12 py-12 bg-[#080F1E]">

            <div className="mb-7">
                <h2 className="text-2xl md:text-3xl font-bold text-white">
                    Coming Soon
                </h2>

                <p className="text-gray-400 mt-2">
                    Get ready for upcoming movies
                </p>
            </div>

            <ViewAllLink to="/movies?category=coming-soon" />

            {comingSoonMovies.length === 0 ? (
                <p className="text-gray-400">
                    No upcoming movies available.
                </p>
            ) : (
                <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-6">
                    {comingSoonMovies.map(movie => (
                        <MovieCard key={movie.id} movie={movie} />
                    ))}
                </div>
            )}

        </section>
    );
}

export default ComingSoon;
