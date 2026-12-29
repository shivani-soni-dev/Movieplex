const BASE_URL = "http://localhost:8080/api/v1/movies"



//Get all movies
export const getAllMovies = async() => {
    const response = await fetch(BASE_URL);
    if (!response.ok) {
        throw new Error("Failed to fetch movies");
    }
    return response.json();
}

// Get movies By id
export const getMoviesById = async (id) => {
    const url = `${BASE_URL}/${id}`;

    console.log("Fetching movie:", url);

    const response = await fetch(url);

    console.log("Response status:", response.status);

    if (!response.ok) {
        const errorText = await response.text();
        console.error("Backend error:", errorText);

        throw new Error(`Failed to fetch movie: ${response.status}`);
    }

    return response.json();
};

