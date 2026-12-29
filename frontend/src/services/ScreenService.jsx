
const BASE_URL = "http://localhost:8080/api/v1/screens";

// Get all screens
export const getAllScreens = async () => {
  const response = await fetch(BASE_URL);

  if (!response.ok) {
    throw new Error("Failed to fetch screens");
  }

  return response.json();
};
