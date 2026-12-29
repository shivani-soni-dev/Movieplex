import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { initiatePayment, simulatePayment } from "../services/PaymentService";

import {
  ShieldCheck,
  CreditCard,
  ArrowLeft,
  Ticket,
  CheckCircle,
  XCircle,
} from "lucide-react";

function Payment() {
  const location = useLocation();
  const navigate = useNavigate();

  const booking = location.state?.booking;

  const [paymentMethod, setPaymentMethod] = useState("UPI");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [payment, setPayment] = useState(null);

  if (!booking) {
    return (
      <div className="min-h-screen bg-[#080F1E] text-white flex flex-col items-center justify-center gap-4">
        <h2 className="text-2xl font-bold">Booking information not found</h2>

        <button
          onClick={() => navigate("/movies")}
          className="text-purple-400 hover:text-purple-300"
        >
          Browse Movies
        </button>
      </div>
    );
  }

  // Initiate Payment
  const handlePayment = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await initiatePayment({
        bookingReference: booking.bookingReference,
        paymentMethod: paymentMethod,
      });

      setPayment(response);
    } catch (err) {
      setError(err.message || "Unable to initiate payment.");
    } finally {
      setLoading(false);
    }
  };

  // Simulate Payment Success or Failure
  const handleSimulation = async (outcome) => {
    try {
      setLoading(true);
      setError("");

      const response = await simulatePayment(payment.transactionId, outcome);

      setPayment(response);
    } catch (err) {
      setError(err.message || "Payment simulation failed.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#080F1E] text-white px-6 py-12">
      <div className="max-w-3xl mx-auto">
        <button
          onClick={() => navigate(-1)}
          className="flex items-center gap-2 text-purple-400 hover:text-purple-300 mb-8"
        >
          <ArrowLeft size={18} />
          Back
        </button>

        <h1 className="text-3xl font-bold mb-2">Complete Your Payment</h1>

        <p className="text-gray-400 mb-8">
          Almost there! Complete your movie booking.
        </p>

        {/* Booking Summary */}
        <div className="bg-[#111A2E] border border-[#252D45] rounded-2xl p-6 mb-8">
          <div className="flex items-center gap-3 mb-5">
            <Ticket className="text-[#D6AD60]" size={25} />

            <h2 className="text-xl font-semibold">Booking Summary</h2>
          </div>

          <div className="space-y-4">
            <div className="flex justify-between gap-4">
              <span className="text-gray-400">Booking Reference</span>

              <span className="font-medium">{booking.bookingReference}</span>
            </div>

            <div className="flex justify-between">
              <span className="text-gray-400">Customer</span>

              <span>{booking.customerName}</span>
            </div>

            <div className="flex justify-between">
              <span className="text-gray-400">Total Seats</span>

              <span>{booking.totalSeats}</span>
            </div>

            <div className="border-t border-gray-700 pt-5 flex justify-between items-center">
              <span className="font-semibold">Total Amount</span>

              <span className="text-2xl font-bold text-[#D6AD60]">
                ₹{Number(booking.totalAmount).toFixed(2)}
              </span>
            </div>
          </div>
        </div>

        {/* Payment Methods */}
        {!payment && (
          <div className="bg-[#111A2E] border border-[#252D45] rounded-2xl p-6">
            <h2 className="text-xl font-semibold mb-6">
              Select Payment Method
            </h2>

            <div className="space-y-4">
              {[
                {
                  value: "UPI",
                  label: "UPI",
                  description: "Pay using UPI",
                },
                {
                  value: "CARD",
                  label: "Credit / Debit Card",
                  description: "Pay using your card",
                },
                {
                  value: "NET_BANKING",
                  label: "Net Banking",
                  description: "Pay through your bank",
                },
              ].map((method) => (
                <button
                  key={method.value}
                  type="button"
                  onClick={() => setPaymentMethod(method.value)}
                  className={`w-full flex items-center gap-4 p-4 rounded-xl border text-left transition ${
                    paymentMethod === method.value
                      ? "border-purple-500 bg-purple-500/10"
                      : "border-gray-700 bg-[#080F1E] hover:border-gray-500"
                  }`}
                >
                  <CreditCard className="text-[#D6AD60]" size={24} />

                  <div className="flex-1">
                    <p className="font-semibold">{method.label}</p>

                    <p className="text-sm text-gray-400">
                      {method.description}
                    </p>
                  </div>

                  <div
                    className={`w-5 h-5 rounded-full border-2 flex items-center justify-center ${
                      paymentMethod === method.value
                        ? "border-purple-500"
                        : "border-gray-500"
                    }`}
                  >
                    {paymentMethod === method.value && (
                      <div className="w-2.5 h-2.5 rounded-full bg-purple-500" />
                    )}
                  </div>
                </button>
              ))}
            </div>

            {error && <p className="text-red-400 text-sm mt-5">{error}</p>}

            <button
              onClick={handlePayment}
              disabled={loading}
              className="w-full mt-8 py-4 rounded-xl bg-gradient-to-r from-purple-600 to-purple-800 hover:from-purple-500 hover:to-purple-700 disabled:opacity-50 font-semibold transition"
            >
              {loading
                ? "Processing..."
                : `Continue · ₹${Number(booking.totalAmount).toFixed(2)}`}
            </button>

            <div className="flex items-center justify-center gap-2 text-gray-400 text-sm mt-5">
              <ShieldCheck size={17} className="text-green-400" />
              Local development payment simulation
            </div>
          </div>
        )}

        {/* Payment Initiated */}
        {payment && (
          <div className="bg-[#111A2E] border border-purple-500/30 rounded-2xl p-8">
            <div className="text-center mb-6">
              {payment.status === "SUCCESS" ? (
                <CheckCircle
                  size={55}
                  className="mx-auto text-green-400 mb-5"
                />
              ) : payment.status === "FAILED" ? (
                <XCircle size={55} className="mx-auto text-red-400 mb-5" />
              ) : (
                <ShieldCheck
                  size={55}
                  className="mx-auto text-purple-400 mb-5"
                />
              )}

              <h2 className="text-2xl font-bold mb-3">
                {payment.status === "SUCCESS"
                  ? "Payment Successful!"
                  : payment.status === "FAILED"
                    ? "Payment Failed"
                    : "Payment Initiated"}
              </h2>

              <p className="text-gray-400">
                {payment.status === "SUCCESS"
                  ? "Your booking has been confirmed."
                  : payment.status === "FAILED"
                    ? "Payment failed. Your held seats have been released."
                    : "Choose an outcome to test the payment simulator."}
              </p>
            </div>

            {/* Transaction Details */}
            <div className="bg-[#080F1E] rounded-xl p-5 space-y-3">
              <div className="flex justify-between gap-3">
                <span className="text-gray-400">Transaction ID</span>

                <span className="text-sm">{payment.transactionId}</span>
              </div>

              <div className="flex justify-between">
                <span className="text-gray-400">Amount</span>

                <span>₹{Number(payment.amount).toFixed(2)}</span>
              </div>

              <div className="flex justify-between">
                <span className="text-gray-400">Status</span>

                <span
                  className={`font-semibold ${
                    payment.status === "SUCCESS"
                      ? "text-green-400"
                      : payment.status === "FAILED"
                        ? "text-red-400"
                        : "text-yellow-400"
                  }`}
                >
                  {payment.status}
                </span>
              </div>
            </div>

            {/* Simulation Buttons */}
            {payment.status === "PENDING" && (
              <div className="mt-7 space-y-4">
                <p className="text-center text-sm text-gray-400">
                  Development mode: Select a simulated result.
                </p>

                <button
                  onClick={() => handleSimulation("SUCCESS")}
                  disabled={loading}
                  className="w-full py-4 rounded-xl bg-green-600 hover:bg-green-500 disabled:opacity-50 font-semibold transition"
                >
                  {loading ? "Processing..." : "Simulate Successful Payment"}
                </button>

                <button
                  onClick={() => handleSimulation("FAILED")}
                  disabled={loading}
                  className="w-full py-4 rounded-xl border border-red-500 text-red-400 hover:bg-red-500/10 disabled:opacity-50 font-semibold transition"
                >
                  Simulate Failed Payment
                </button>
              </div>
            )}

            {error && (
              <p className="text-red-400 text-sm mt-5 text-center">{error}</p>
            )}

            {payment.status !== "PENDING" && (
              <button
                className="w-full mt-7 py-4 rounded-xl bg-gradient-to-r from-purple-600 to-purple-800 hover:from-purple-500 hover:to-purple-700 font-semibold transition"
                onClick={() =>
                  navigate("/my-bookings", {
                    state: {
                      customerEmail: booking.customerEmail,
                    },
                  })
                }
              >
                View My Bookings
              </button>
            )}

            <p className="text-xs text-gray-500 text-center mt-5">
              This is a development simulator. No real money is transferred.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}

export default Payment;
