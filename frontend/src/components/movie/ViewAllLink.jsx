
import { Link } from 'react-router-dom';

function ViewAllLink({ to }) {
    return (
        <Link
            to={to}
            className="text-purple-400 hover:text-yellow-400 font-semibold transition-colors duration-300 whitespace-nowrap"
        >
            View All →
        </Link>
    );
}

export default ViewAllLink;
