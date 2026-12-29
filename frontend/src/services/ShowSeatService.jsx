
const BASE_URL = "http://localhost:8080/api/v1/show-seats";

export const getSeatsByShowTime = async (showTimeId) => {
  const response = await fetch(`${BASE_URL}/showtime/${showTimeId}`);

  if (!response.ok) {
    throw new Error("Failed to fetch seats for this showtime");
  }

  return response.json();
};
