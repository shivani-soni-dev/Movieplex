import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
  Ticket,
  MapPin,
  Armchair,
  CalendarDays,
  Clock,
  ArrowLeft,
} from "lucide-react";
import {
  getBookingByReference,
  downloadBookingTicket,
} from "../services/bookingService";

function BookingDetails() {
  const { bookingReference } = useParams();

  const [booking, setBooking] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchBooking = async () => {
      try {
        setLoading(true);

        const data = await getBookingByReference(bookingReference);
        setBooking(data);
      } catch (error) {
        console.error(error);
        setError("Unable to load ticket details.");
      } finally {
        setLoading(false);
      }
    };

    fetchBooking();
  }, [bookingReference]);


// download ticket
  const handleDownloadTicket = async () => {
    console.log("Download button clicked!");

    try {
        const pdfBlob = await downloadBookingTicket(bookingReference);

        console.log("PDF received:", pdfBlob);

        const url = window.URL.createObjectURL(
            new Blob([pdfBlob], { type: "application/pdf" })
        );

        const link = document.createElement("a");
        link.href = url;
        link.download = `Moviplex-Ticket-${bookingReference}.pdf`;

        document.body.appendChild(link);
        link.click();
        link.remove();

        window.URL.revokeObjectURL(url);

    } catch (error) {
        console.error("Ticket download failed:", error);
        alert("Unable to download ticket. Please try again.");
    }
};

  if (loading) {
    return (
      <div className="min-h-screen bg-[#080F1E] flex items-center justify-center text-gray-400">
        Loading your ticket...
      </div>
    );
  }

  if (error || !booking) {
    return (
      <div className="min-h-screen bg-[#080F1E] flex flex-col items-center justify-center text-white">
        <p className="text-red-400 mb-5">{error || "Booking not found."}</p>

        <button
          onClick={() => window.history.back()}
          className="text-[#D6AD60] hover:underline"
        >
          Go Back
        </button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-5 py-10">
      <div className="max-w-3xl mx-auto">
        <button
          onClick={() => window.history.back()}
          className="flex items-center gap-2 text-gray-400 hover:text-white mb-8"
        >
          <ArrowLeft size={18} />
          Back
        </button>

        <div className="bg-[#111C30] border border-white/10 rounded-3xl overflow-hidden">
          {/* Header */}
          <div className="bg-purple-600/15 border-b border-white/10 p-6 text-center">
            <Ticket size={38} className="mx-auto text-[#D6AD60] mb-3" />

            <h1 className="text-2xl font-bold">Your Movie Ticket</h1>

            <p className="text-gray-400 text-sm mt-2">
              Moviplex Booking Confirmation
            </p>
          </div>

          {/* Movie */}
          <div className="p-6 flex flex-col sm:flex-row gap-6">
            <img
              src={booking.moviePosterUrl}
              alt={booking.movieTitle}
              className="w-full sm:w-36 h-52 object-cover rounded-xl"
            />

            <div className="flex-1">
              <h2 className="text-2xl font-bold mb-3">{booking.movieTitle}</h2>

              <p className="text-[#D6AD60] text-sm mb-5">
                {booking.bookingReference}
              </p>

              <p className="text-gray-400 text-sm">Booking Status</p>

              <span className="inline-block mt-2 px-4 py-2 rounded-full bg-purple-500/10 text-purple-400 text-sm font-semibold">
                {booking.status}
              </span>
            </div>
          </div>

          <div className="border-t border-dashed border-white/20 mx-6" />

          {/* Ticket Information */}
          <div className="p-6 grid sm:grid-cols-2 gap-7">
            <div>
              <p className="text-gray-500 text-sm mb-2">
                <MapPin size={16} className="inline mr-2 text-[#D6AD60]" />
                Cinema
              </p>
              <p className="font-semibold">{booking.cinemaName}</p>
            </div>

            <div>
              <p className="text-gray-500 text-sm mb-2">Screen</p>
              <p className="font-semibold">{booking.screenName}</p>
            </div>

            <div>
              <p className="text-gray-500 text-sm mb-2">
                <CalendarDays
                  size={16}
                  className="inline mr-2 text-[#D6AD60]"
                />
                Show Date
              </p>
              <p className="font-semibold">
                {booking.showDate
                  ? new Date(
                      `${booking.showDate}T00:00:00`,
                    ).toLocaleDateString()
                  : "Unavailable"}
              </p>
            </div>

            <div>
              <p className="text-gray-500 text-sm mb-2">
                <Clock size={16} className="inline mr-2 text-[#D6AD60]" />
                Show Time
              </p>
              <p className="font-semibold">
                {booking.startTime && booking.endTime
                  ? `${booking.startTime.slice(0, 5)} - ${booking.endTime.slice(0, 5)}`
                  : "Unavailable"}
              </p>
            </div>

            <div className="sm:col-span-2">
              <p className="text-gray-500 text-sm mb-2">
                <Armchair size={16} className="inline mr-2 text-[#D6AD60]" />
                Selected Seats
              </p>
              <p className="font-semibold text-[#D6AD60]">
                {booking.selectedSeats?.join(", ")}
              </p>
            </div>
          </div>

          {/* Footer */}
          <div className="border-t border-white/10 p-6 flex justify-between items-center">
            <div>
              <p className="text-gray-400 text-sm">Total Amount</p>
              <p className="text-2xl font-bold text-[#D6AD60] mt-1">
                ₹{booking.totalAmount}
              </p>
            </div>

            <div className="text-right">
              <p className="text-gray-400 text-sm">Total Seats</p>
              <p className="text-xl font-bold mt-1">{booking.totalSeats}</p>
            </div>
          </div>

          <div className="px-6 pb-6">
            <button
              onClick={handleDownloadTicket}
              className="w-full flex items-center justify-center gap-2 px-6 py-3 rounded-xl bg-purple-600 hover:bg-purple-700 text-white font-semibold transition-all"
            >
              <Ticket size={18} />
              Download Ticket (PDF)
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

export default BookingDetails;
