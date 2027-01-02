
import { createContext, useContext, useEffect, useState } from "react";

const CityContext = createContext(null);

export const CityProvider = ({ children }) => {
  const [cities, setCities] = useState([]);
  const [selectedCity, setSelectedCity] = useState(
    localStorage.getItem("selectedCity") || ""
  );

  useEffect(() => {
    const fetchCities = async () => {
      try {
        const response = await fetch(
          "http://localhost:8080/api/v1/cinemas/cities"
        );

        if (!response.ok) {
          throw new Error("Failed to fetch cities");
        }

        const data = await response.json();
        setCities(data);

        // Clear an outdated saved city if it no longer exists.
        if (selectedCity && !data.includes(selectedCity)) {
          setSelectedCity("");
          localStorage.removeItem("selectedCity");
        }
      } catch (error) {
        console.error("Error fetching cities:", error);
      }
    };

    fetchCities();
  }, []);

  const selectCity = (city) => {
    setSelectedCity(city);
    localStorage.setItem("selectedCity", city);
  };

  return (
    <CityContext.Provider
      value={{ cities, selectedCity, selectCity }}
    >
      {children}
    </CityContext.Provider>
  );
};

export const useCity = () => {
  const context = useContext(CityContext);

  if (!context) {
    throw new Error("useCity must be used inside CityProvider");
  }

  return context;
};
