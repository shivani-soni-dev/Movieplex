
const BASE_URL = "http://localhost:8080/api/v1/auth";

export const registerUser = async (userData) => {
  return apiRequest("/register", "POST", userData);
};

export const loginUser = async (credentials) => {
  const response = await apiRequest("/login", "POST", credentials);

  localStorage.setItem("token", response.token);
  localStorage.setItem("user", JSON.stringify(response));

  return response;
};

export const logoutUser = () => {
  localStorage.removeItem("token");
  localStorage.removeItem("user");
};

export const getCurrentUser = async () => {
  return apiRequest("/me");
};

const apiRequest = async (endpoint, method = "GET", body = null) => {
  const token = localStorage.getItem("token");

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    ...(body && { body: JSON.stringify(body) }),
  });

  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(
      data.message || data.error || "Something went wrong"
    );
  }

  return data;
};
