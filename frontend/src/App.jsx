import { BrowserRouter, Routes, Route } from "react-router-dom";
import Home from "./pages/Home";
import Movies from "./pages/Movies";
import MovieDetails from "./pages/MovieDetails";
import ShowTimeSelection from "./components/booking/ShowTimeSelection";
import SeatSelection from "./pages/SeatSelection";
import MyBookings from "./pages/MyBookings";
import BookingDetails from "./pages/BookingDetails";
import BookingSummary from "./pages/BookingSummary";
import Payment from "./pages/Payment";

function App() {
  return (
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
        
      </Routes>
    </BrowserRouter>
  );
}

export default App;
