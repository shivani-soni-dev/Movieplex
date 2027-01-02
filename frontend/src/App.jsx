
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";

import Home from "./pages/Home";
import Movies from "./pages/Movies";
import MovieDetails from "./pages/MovieDetails";
import ShowTimeSelection from "./components/booking/ShowTimeSelection";
import SeatSelection from "./pages/SeatSelection";
import MyBookings from "./pages/MyBookings";
import BookingDetails from "./pages/BookingDetails";
import BookingSummary from "./pages/BookingSummary";
import Payment from "./pages/Payment";
import Login from "./pages/auth/Login";
import Register from "./pages/auth/Register";

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/movies" element={<Movies />} />
          <Route path="/movies/:id" element={<MovieDetails />} />
          <Route path="/showtime" element={<ShowTimeSelection />} />
          <Route path="/seat-selection" element={<SeatSelection />} />
          <Route path="/my-bookings" element={<MyBookings />} />
          <Route path="/booking/:bookingReference" element={<BookingDetails />} />
          <Route path="/booking-summary" element={<BookingSummary />} />
          <Route path="/payment" element={<Payment />} />
          <Route path="/register" element={<Register />} />
          <Route path="/login" element={<Login />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
