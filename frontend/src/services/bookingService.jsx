
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/v1/bookings';



export const createBooking = async (bookingData) => {
    try {
        const response = await axios.post(API_URL, bookingData);
        return response.data;
    } catch (error) {
        console.error('Error creating booking:', error);
        throw error;
    }
};


export const getBookingHistory = async (customerEmail, status) => {
    try {
        const response = await axios.get(`${API_URL}/history`, {
            params: {
                customerEmail,
                ...(status && status !== 'ALL' && { status })
            }
        });

        return response.data;

    } catch (error) {
        console.error('Error fetching booking history:', error);
        throw error;
    }
};

export const getBookingByReference = async (bookingReference) => {
    try {
        const response = await axios.get(
            `${API_URL}/${bookingReference}`
        );

        return response.data;

    } catch (error) {
        console.error('Error fetching booking details:', error);
        throw error;
    }
};

export const downloadBookingTicket = async (bookingReference) => {
    try {
        const response = await axios.get(
            `${API_URL}/${bookingReference}/ticket`,
            {
                responseType: 'blob'
            }
        );

        return response.data;
    } catch (error) {
        console.error('Error downloading booking ticket:', error);
        throw error;
    }
};
