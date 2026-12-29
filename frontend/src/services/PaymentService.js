
const API_BASE_URL = 'http://localhost:8080/api/v1/payments';

// 1. Initiate Payment
export const initiatePayment = async (requestData) => {
    try {
        const response = await fetch(`${API_BASE_URL}/initiate`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(requestData),
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || 'Payment initiation failed');
        }

        return data;

    } catch (error) {
        console.error('Payment Initiation Error:', error);
        throw error;
    }
};


// 2. Confirm Payment
export const confirmPayment = async (transactionId, gatewayPaymentId) => {
    try {
        const params = new URLSearchParams({
            gatewayPaymentId: gatewayPaymentId,
        });

        const response = await fetch(
            `${API_BASE_URL}/${transactionId}/success?${params}`,
            {
                method: 'POST',
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || 'Payment confirmation failed');
        }

        return data;

    } catch (error) {
        console.error('Payment Confirmation Error:', error);
        throw error;
    }
};


// 3. Fail Payment
export const failPayment = async (transactionId) => {
    try {
        const response = await fetch(
            `${API_BASE_URL}/${transactionId}/fail`,
            {
                method: 'POST',
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || 'Payment failure request failed');
        }

        return data;

    } catch (error) {
        console.error('Payment Failure Error:', error);
        throw error;
    }
};



export const simulatePayment = async (transactionId, outcome) => {
    const response = await fetch(
        `${API_BASE_URL}/simulation/${transactionId}`,
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify({ outcome }),
        }
    );

    const data = await response.json();

    if (!response.ok) {
        throw new Error(data.message || "Payment simulation failed");
    }

    return data;
};
