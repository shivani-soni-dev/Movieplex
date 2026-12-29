
const BASE_URL = "http://localhost:8080/api/v1/showtimes";

// Get all showtimes
export const getAllShowTimes = async () => {
  const response = await fetch(BASE_URL);

  if (!response.ok) {
    throw new Error("Failed to fetch showtimes");
  }

  return response.json();
};

// Get showtimes by movie
export const getShowTimesByMovie = async (movieId) => {
  const response = await fetch(`${BASE_URL}/movie/${movieId}`);

  if (!response.ok) {
    throw new Error("Failed to fetch movie showtimes");
  }

  return response.json();
};

// Get showtimes by movie and date
export const getShowTimesByMovieAndDate = async (movieId, showDate) => {
  const response = await fetch(
    `${BASE_URL}/movie/${movieId}/date/${showDate}`
  );

  if (!response.ok) {
    throw new Error("Failed to fetch showtimes for this date");
  }

  return response.json();
};

// Get showtimes by movie, cinema and date
export const getShowTimesByMovieCinemaAndDate = async (
  movieId,
  cinemaId,
  showDate
) => {
  const response = await fetch(
    `${BASE_URL}/movie/${movieId}/cinema/${cinemaId}/date/${showDate}`
  );

  if (!response.ok) {
    throw new Error("Failed to fetch cinema showtimes");
  }

  return response.json();
};
