
import { useEffect, useMemo, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { useCity } from "../../context/CityContext";

import {
  CalendarDays,
  Clapperboard,
  Clock,
  ChevronLeft,
  ChevronRight,
  MapPin,
  Ticket,
} from "lucide-react";

import { getShowTimesByMovie } from "../../services/ShowTimeService";

import Navbar1 from "../layout/Navbar1";
import Navbar2 from "../layout/Navbar2";

function ShowTimeSelection() {
  const navigate = useNavigate();
  const location = useLocation();

  // Global selected city
  const { selectedCity } = useCity();

  const selectedMovie = location.state?.movie;

  // States
  const [showtimes, setShowtimes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [startIndex, setStartIndex] = useState(0);
  const [selectedDate, setSelectedDate] = useState(null);
  const [selectedScreenId, setSelectedScreenId] = useState(null);
  const [selectedShowtime, setSelectedShowtime] = useState(null);

  // Fetch showtimes for selected movie
  useEffect(() => {
    const fetchBookingData = async () => {
      try {
        if (!selectedMovie?.id) {
          throw new Error("No movie selected");
        }

        setLoading(true);
        setError("");

        const showtimeData = await getShowTimesByMovie(selectedMovie.id);

        setShowtimes(showtimeData);
      } catch (err) {
        setError(err.message || "Unable to load booking details");
      } finally {
        setLoading(false);
      }
    };

    fetchBookingData();
  }, [selectedMovie?.id]);

  // Reset selections whenever selected city changes
  useEffect(() => {
    setSelectedDate(null);
    setSelectedScreenId(null);
    setSelectedShowtime(null);
    setStartIndex(0);
  }, [selectedCity]);

  // Filter showtimes using globally selected city
  const bookingData = useMemo(() => {
    if (!selectedCity) return [];

    return showtimes
      .filter((showtime) =>
        showtime.cinemaCity?.trim().toLowerCase() ===
        selectedCity.trim().toLowerCase()
      )
      .map((showtime) => ({
        ...showtime,
        city: showtime.cinemaCity,
        cinemaName: showtime.cinemaName,
        screenName: showtime.screenName,
      }));
  }, [showtimes, selectedCity]);

  // Unique available dates for selected city
  const dates = useMemo(() => {
    const uniqueDates = [
      ...new Set(bookingData.map((item) => item.showDate)),
    ];

    return uniqueDates.sort();
  }, [bookingData]);

  // Set initial date when filtered data loads
  useEffect(() => {
    if (dates.length > 0 && !selectedDate) {
      setSelectedDate(dates[0]);
    }
  }, [dates, selectedDate]);

  // Filter showtimes by selected date
  const dateShowtimes = useMemo(() => {
    return bookingData.filter(
      (item) => item.showDate === selectedDate
    );
  }, [bookingData, selectedDate]);

  // Unique screens for selected date and city
  const cinemas = useMemo(() => {
    const cinemaMap = new Map();

    dateShowtimes.forEach((item) => {
      const key = item.screenId;

      if (!cinemaMap.has(key)) {
        cinemaMap.set(key, {
          screenId: item.screenId,
          screenName: item.screenName,
          cinemaName: item.cinemaName,
          city: item.cinemaCity,
          screenNumber: item.screenNumber,
          screenType: item.screenType,
        });
      }
    });

    return [...cinemaMap.values()];
  }, [dateShowtimes]);

  // Reset selected screen when date changes
  useEffect(() => {
    setSelectedScreenId(null);
    setSelectedShowtime(null);
  }, [selectedDate]);

  // Selected screen details
  const selectedScreen = cinemas.find(
    (item) => item.screenId === selectedScreenId
  );

  // Showtimes for selected screen
  const availableShowtimes = dateShowtimes.filter(
    (item) => item.screenId === selectedScreenId
  );

  // Date formatting
  const formatDate = (dateString) => {
    const date = new Date(`${dateString}T00:00:00`);

    return {
      day: date.toLocaleDateString("en-IN", {
        weekday: "short",
      }),
      date: date.getDate(),
      month: date.toLocaleDateString("en-IN", {
        month: "short",
      }),
    };
  };

  // Time formatting
  const formatTime = (time) => {
    return new Date(`1970-01-01T${time}`).toLocaleTimeString("en-IN", {
      hour: "2-digit",
      minute: "2-digit",
      hour12: true,
    });
  };

  // Continue to seat selection
  const handleContinue = () => {
    if (!selectedDate || !selectedScreen || !selectedShowtime) {
      return;
    }

    navigate("/seat-selection", {
      state: {
        movie: selectedMovie,
        date: selectedDate,
        cinema: selectedScreen,
        screen: selectedScreen,
        showtime: selectedShowtime,
        selectedCity,
      },
    });
  };

  // Loading
  if (loading) {
    return (
      <div className="min-h-screen bg-[#080F1E] flex items-center justify-center text-white">
        <div className="text-center">
          <div className="mx-auto mb-4 h-10 w-10 animate-spin rounded-full border-4 border-purple-500 border-t-transparent" />
          <p className="text-gray-300">Loading showtimes...</p>
        </div>
      </div>
    );
  }

  // Error
  if (error) {
    return (
      <div className="min-h-screen bg-[#080F1E] flex flex-col items-center justify-center px-5 text-white">
        <h2 className="mb-3 text-2xl font-bold">
          Unable to Load Showtimes
        </h2>

        <p className="mb-6 text-center text-gray-400">{error}</p>

        <button
          onClick={() => navigate("/movies")}
          className="rounded-xl bg-purple-600 px-6 py-3 font-semibold hover:bg-purple-500"
        >
          Explore Movies
        </button>
      </div>
    );
  }

  // No movie selected
  if (!selectedMovie) {
    return (
      <div className="min-h-screen bg-[#080F1E] flex flex-col items-center justify-center text-white">
        <h2 className="mb-3 text-2xl font-bold">No Movie Selected</h2>

        <button
          onClick={() => navigate("/movies")}
          className="rounded-xl bg-purple-600 px-6 py-3"
        >
          Explore Movies
        </button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#080F1E] text-white">

      <Navbar1 />
      <Navbar2 />

      {/* Movie Header */}
      <section className="mx-auto mt-6 max-w-[1400px] px-4 sm:px-6 lg:px-10">

        <button
          onClick={() => navigate(-1)}
          className="mb-6 flex items-center gap-2 text-sm text-gray-400 hover:text-white"
        >
          <ChevronLeft size={18} />
          Back to Movies
        </button>

        <div className="rounded-2xl border border-purple-500/20 bg-gradient-to-r from-purple-900/40 to-[#111B32] p-6">

          <div className="flex flex-wrap items-center gap-3">
            <h1 className="text-3xl font-bold sm:text-4xl">
              {selectedMovie.title}
            </h1>

            <span className="rounded-full border border-purple-400/40 px-3 py-1 text-sm text-purple-300">
              {selectedMovie.certification || selectedMovie.certificate || ""}
            </span>
          </div>

          <div className="mt-3 flex flex-wrap items-center gap-3 text-sm text-gray-300">

            <span className="text-yellow-400">
              ★ {selectedMovie.rating}
            </span>

            <span>•</span>

            <span>
              {Array.isArray(selectedMovie.genres)
                ? selectedMovie.genres.join(" • ")
                : selectedMovie.genre || ""}
            </span>

            <span>•</span>

            <span>
              {selectedMovie.duration ||
                (selectedMovie.DurationMinutes
                  ? `${selectedMovie.DurationMinutes} min`
                  : selectedMovie.durationMinutes
                    ? `${selectedMovie.durationMinutes} min`
                    : "")}
            </span>

          </div>

        </div>
      </section>

      {/* Main Booking Section */}
      <section className="mx-auto mt-8 flex max-w-[1400px] flex-col gap-7 px-4 pb-10 sm:px-6 lg:flex-row lg:px-10">

        {/* Movie Poster */}
        <div className="flex justify-center lg:block">
          <img
            src={selectedMovie.poster || selectedMovie.posterUrl}
            alt={selectedMovie.title}
            className="h-fit w-48 rounded-2xl object-cover shadow-xl shadow-purple-900/30 sm:w-60 lg:w-72"
          />
        </div>

        {/* Booking Panel */}
        <div className="min-w-0 flex-1 rounded-3xl border border-purple-500/30 bg-[#111B32] p-5 sm:p-7">

          {/* Select Date */}
          <div className="mb-9">

            <div className="mb-5 flex items-center gap-3">
              <CalendarDays className="text-purple-400" size={23} />

              <h2 className="text-xl font-semibold">
                Select Date
              </h2>
            </div>

            {!selectedCity ? (
              <p className="text-gray-400">
                Please select a city first.
              </p>
            ) : dates.length === 0 ? (
              <p className="text-gray-400">
                No showtimes available for {selectedCity}.
              </p>
            ) : (
              <div className="flex items-center gap-2">

                <button
                  disabled={startIndex === 0}
                  onClick={() => setStartIndex(Math.max(0, startIndex - 1))}
                  className="rounded-full bg-[#202B43] p-2 hover:bg-purple-700 disabled:opacity-30"
                >
                  <ChevronLeft size={20} />
                </button>

                <div className="flex min-w-0 flex-1 gap-3 overflow-hidden">

                  {dates.slice(startIndex, startIndex + 5).map((date) => {
                    const formatted = formatDate(date);

                    return (
                      <button
                        key={date}
                        onClick={() => {
                          setSelectedDate(date);
                          setStartIndex(
                            Math.max(0, dates.indexOf(date) - 2)
                          );
                        }}
                        className={`flex min-w-0 flex-1 flex-col items-center rounded-xl px-2 py-3 transition ${
                          selectedDate === date
                            ? "bg-purple-600 text-white shadow-lg shadow-purple-900/40"
                            : "bg-[#202B43] text-gray-300 hover:bg-purple-800"
                        }`}
                      >
                        <span className="text-xs">{formatted.day}</span>

                        <span className="my-1 text-xl font-bold">
                          {formatted.date}
                        </span>

                        <span className="text-xs">{formatted.month}</span>
                      </button>
                    );
                  })}

                </div>

                <button
                  disabled={startIndex >= Math.max(0, dates.length - 5)}
                  onClick={() =>
                    setStartIndex(
                      Math.min(dates.length - 5, startIndex + 1)
                    )
                  }
                  className="rounded-full bg-[#202B43] p-2 hover:bg-purple-700 disabled:opacity-30"
                >
                  <ChevronRight size={20} />
                </button>

              </div>
            )}

          </div>

          {/* Select Cinema / Screen */}
          <div className="mb-9">

            <div className="mb-5 flex items-center gap-3">
              <Clapperboard className="text-purple-400" size={23} />

              <h2 className="text-xl font-semibold">
                Select Cinema & Screen
              </h2>
            </div>

            {cinemas.length === 0 ? (
              <p className="text-gray-400">
                No screens available in {selectedCity || "the selected city"} on this date.
              </p>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2">

                {cinemas.map((cinema) => (
                  <button
                    key={cinema.screenId}
                    onClick={() => {
                      setSelectedScreenId(cinema.screenId);
                      setSelectedShowtime(null);
                    }}
                    className={`rounded-xl border p-4 text-left transition ${
                      selectedScreenId === cinema.screenId
                        ? "border-purple-400 bg-purple-600/20"
                        : "border-white/10 bg-[#202B43] hover:border-purple-500/60"
                    }`}
                  >

                    <div className="font-semibold">
                      {cinema.cinemaName}
                    </div>

                    <div className="mt-2 flex items-center gap-2 text-xs text-gray-400">
                      <MapPin size={14} />
                      {cinema.city}
                    </div>

                    <div className="mt-2 text-sm text-purple-300">
                      {cinema.screenName} • {cinema.screenType}
                    </div>

                  </button>
                ))}

              </div>
            )}

          </div>

          {/* Select Showtime */}
          <div>

            <div className="mb-5 flex items-center gap-3">
              <Clock className="text-purple-400" size={23} />

              <h2 className="text-xl font-semibold">
                Select Showtime
              </h2>
            </div>

            {!selectedScreenId ? (
              <p className="text-sm text-gray-400">
                Select a cinema and screen first.
              </p>
            ) : availableShowtimes.length === 0 ? (
              <p className="text-sm text-gray-400">
                No showtimes available.
              </p>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">

                {availableShowtimes.map((time) => (
                  <button
                    key={time.id}
                    onClick={() => setSelectedShowtime(time)}
                    className={`rounded-xl border p-4 text-left transition ${
                      selectedShowtime?.id === time.id
                        ? "border-purple-400 bg-purple-600/20"
                        : "border-white/10 bg-[#202B43] hover:border-purple-500/60"
                    }`}
                  >

                    <div className="flex items-center gap-2 font-semibold">
                      <Clock size={16} className="text-purple-400" />
                      {formatTime(time.startTime)}
                    </div>

                    <div className="mt-2 text-xs text-gray-400">
                      Ends at {formatTime(time.endTime)}
                    </div>

                    <div className="mt-3 flex items-center gap-2 text-sm text-yellow-400">
                      <Ticket size={16} />
                      ₹{time.ticketPrice}
                    </div>

                  </button>
                ))}

              </div>
            )}

          </div>

        </div>

      </section>

      {/* Booking Summary */}
      <section className="mx-auto mb-10 flex max-w-[1400px] flex-col gap-4 rounded-2xl border border-purple-500/30 bg-[#171F35] p-5 sm:flex-row sm:items-center sm:justify-between sm:rounded-full sm:px-8">

        <div>
          <p className="font-semibold">
            {selectedMovie.title}
          </p>

          <p className="mt-1 text-sm text-gray-400">
            {selectedDate || "Select date"}
            {" • "}
            {selectedScreen?.cinemaName || "Select cinema"}
            {" • "}
            {selectedShowtime
              ? formatTime(selectedShowtime.startTime)
              : "Select showtime"}
          </p>

          {selectedShowtime && (
            <p className="mt-1 text-sm text-yellow-400">
              Ticket price: ₹{selectedShowtime.ticketPrice}
            </p>
          )}
        </div>

        <button
          disabled={!selectedDate || !selectedScreen || !selectedShowtime}
          onClick={handleContinue}
          className="rounded-full bg-gradient-to-r from-purple-500 to-purple-700 px-9 py-3 font-semibold text-white transition hover:from-purple-400 hover:to-purple-600 disabled:cursor-not-allowed disabled:opacity-40"
        >
          Select Seats →
        </button>

      </section>

    </div>
  );
}

export default ShowTimeSelection;
