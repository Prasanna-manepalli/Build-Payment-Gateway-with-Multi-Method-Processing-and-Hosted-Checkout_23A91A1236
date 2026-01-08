import { useSearchParams } from 'react-router-dom';
import { useEffect, useState } from 'react';

export default function Checkout() {
  const [searchParams] = useSearchParams();
  const orderId = searchParams.get('order_id');

  const [order, setOrder] = useState(null);
  const [loadingOrder, setLoadingOrder] = useState(true);
  const [activeTab, setActiveTab] = useState('upi'); // 'upi' or 'card'

  const [processing, setProcessing] = useState(false);
  const [paymentStatus, setPaymentStatus] = useState(null); // 'processing' | 'success' | 'failed'
  const [paymentId, setPaymentId] = useState(null);
  const [errorMessage, setErrorMessage] = useState('');

  // -------- Fetch order details from public API --------
  useEffect(() => {
    if (!orderId) return;

    const fetchOrder = async () => {
      try {
        setLoadingOrder(true);

        // TODO: ensure this endpoint exists in your backend
        const res = await fetch(
          `http://localhost:8000/api/v1/orders/${orderId}/public`
        );

        if (!res.ok) {
          setOrder(null);
          return;
        }

        const data = await res.json();
        setOrder({
          id: data.id,
          amount: data.amount,
          currency: data.currency || 'INR',
          status: data.status,
        });
      } catch (e) {
        setOrder(null);
      } finally {
        setLoadingOrder(false);
      }
    };

    fetchOrder();
  }, [orderId]);

  if (!orderId) {
    return (
      <div
        className="min-h-screen flex items-center justify-center"
        data-test-id="checkout-page"
      >
        <p>Missing order_id in URL.</p>
      </div>
    );
  }

  // -------- Poll payment status --------
  const pollPaymentStatus = (id) => {
    setPaymentStatus('processing');

    const interval = setInterval(async () => {
      try {
        const res = await fetch(
          `http://localhost:8000/api/v1/payments/${id}`
        );

        if (!res.ok) {
          return;
        }

        const data = await res.json();

        if (data.status === 'success' || data.status === 'failed') {
          clearInterval(interval);
          setPaymentStatus(data.status);
          setProcessing(false);
        }
      } catch {
        // ignore, continue polling
      }
    }, 2000);
  };

  // -------- UPI submit handler --------
  const handleUpiSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');

    if (!order) return;

    const vpa = e.target.elements.vpa.value.trim();
    if (!vpa) {
      setErrorMessage('Please enter UPI ID');
      return;
    }

    setProcessing(true);
    setPaymentStatus(null);

    try {
      const res = await fetch(
        'http://localhost:8000/api/v1/payments/public',
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            order_id: order.id,
            method: 'upi',
            vpa,
          }),
        }
      );

      const data = await res.json();

      if (!res.ok) {
        setProcessing(false);
        setErrorMessage(
          data?.error?.description || 'Payment failed to start'
        );
        return;
      }

      setPaymentId(data.id);
      pollPaymentStatus(data.id);
    } catch {
      setProcessing(false);
      setErrorMessage('Network error while starting payment');
    }
  };

  // -------- Card submit handler --------
  const handleCardSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');

    if (!order) return;

    const number = e.target.elements.cardNumber.value.trim();
    const expiry = e.target.elements.expiry.value.trim();
    const cvv = e.target.elements.cvv.value.trim();
    const holder = e.target.elements.holder.value.trim();

    if (!number || !expiry || !cvv || !holder) {
      setErrorMessage('Please fill all card fields');
      return;
    }

    const [expiryMonth, expiryYear] = expiry.split('/').map((s) => s.trim());

    setProcessing(true);
    setPaymentStatus(null);

    try {
      const res = await fetch(
        'http://localhost:8000/api/v1/payments/public',
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            order_id: order.id,
            method: 'card',
            card: {
              number,
              expiry_month: expiryMonth,
              expiry_year: expiryYear,
              cvv,
              holder_name: holder,
            },
          }),
        }
      );

      const data = await res.json();

      if (!res.ok) {
        setProcessing(false);
        setErrorMessage(
          data?.error?.description || 'Payment failed to start'
        );
        return;
      }

      setPaymentId(data.id);
      pollPaymentStatus(data.id);
    } catch {
      setProcessing(false);
      setErrorMessage('Network error while starting payment');
    }
  };

  return (
    <div
      className="min-h-screen flex items-center justify-center bg-gray-100"
      data-test-id="checkout-page"
    >
      <div
        className="bg-white p-6 rounded shadow-md w-full max-w-md space-y-4"
        data-test-id="checkout-container"
      >
        {/* Order summary */}
        <div data-test-id="order-summary">
          <h1 className="text-xl font-semibold mb-2">
            Complete your payment
          </h1>
          {loadingOrder ? (
            <p>Loading order...</p>
          ) : !order ? (
            <p>Order not found.</p>
          ) : (
            <div className="space-y-1">
              <p>
                Order ID:{' '}
                <span data-test-id="order-id">{order.id}</span>
              </p>
              <p>
                Amount:{' '}
                <span data-test-id="order-amount">
                  {(order.amount / 100).toLocaleString('en-IN', {
                    style: 'currency',
                    currency: 'INR',
                    minimumFractionDigits: 2,
                  })}
                </span>
              </p>
            </div>
          )}
        </div>

        {/* Tabs */}
        <div className="border-b flex" data-test-id="payment-tabs">
          <button
            type="button"
            className={`flex-1 py-2 ${
              activeTab === 'upi'
                ? 'border-b-2 border-blue-600 font-semibold'
                : ''
            }`}
            onClick={() => setActiveTab('upi')}
            data-test-id="upi-tab"
          >
            UPI
          </button>
          <button
            type="button"
            className={`flex-1 py-2 ${
              activeTab === 'card'
                ? 'border-b-2 border-blue-600 font-semibold'
                : ''
            }`}
            onClick={() => setActiveTab('card')}
            data-test-id="card-tab"
          >
            Card
          </button>
        </div>

        {/* Forms */}
        {activeTab === 'upi' ? (
          <form
            data-test-id="upi-form"
            className="space-y-3"
            onSubmit={handleUpiSubmit}
          >
            <div>
              <label className="block mb-1">UPI ID (VPA)</label>
              <input
                type="text"
                name="vpa"
                className="w-full border px-3 py-2 rounded"
                placeholder="user@upi"
                data-test-id="vpa-input"
              />
            </div>
            <button
              type="submit"
              className="w-full bg-blue-600 text-white py-2 rounded"
              data-test-id="pay-button"
              disabled={processing}
            >
              {processing ? 'Processing...' : 'Pay with UPI'}
            </button>
          </form>
        ) : (
          <form
            data-test-id="card-form"
            className="space-y-3"
            onSubmit={handleCardSubmit}
          >
            <div>
              <label className="block mb-1">Card Number</label>
              <input
                type="text"
                name="cardNumber"
                className="w-full border px-3 py-2 rounded"
                placeholder="4111 1111 1111 1111"
                data-test-id="card-number-input"
              />
            </div>
            <div className="flex gap-2">
              <div className="flex-1">
                <label className="block mb-1">Expiry (MM/YY)</label>
                <input
                  type="text"
                  name="expiry"
                  className="w-full border px-3 py-2 rounded"
                  placeholder="12/26"
                  data-test-id="expiry-input"
                />
              </div>
              <div className="flex-1">
                <label className="block mb-1">CVV</label>
                <input
                  type="password"
                  name="cvv"
                  className="w-full border px-3 py-2 rounded"
                  placeholder="123"
                  data-test-id="cvv-input"
                />
              </div>
            </div>
            <div>
              <label className="block mb-1">Name on Card</label>
              <input
                type="text"
                name="holder"
                className="w-full border px-3 py-2 rounded"
                placeholder="John Doe"
                data-test-id="cardholder-name-input"
              />
            </div>
            <button
              type="submit"
              className="w-full bg-blue-600 text-white py-2 rounded"
              data-test-id="pay-button"
              disabled={processing}
            >
              {processing ? 'Processing...' : 'Pay with Card'}
            </button>
          </form>
        )}

        {/* Status blocks */}
        {processing && (
          <div data-test-id="processing-state">
            <p data-test-id="processing-message">
              Processing payment...
            </p>
          </div>
        )}

        {paymentStatus === 'success' && (
          <div
            data-test-id="success-state"
            className="text-green-700"
          >
            <p>Payment Successful!</p>
            <p>
              Payment ID:{' '}
              <span data-test-id="payment-id">{paymentId}</span>
            </p>
            <p data-test-id="success-message">
              Your payment has been processed successfully
            </p>
          </div>
        )}

        {paymentStatus === 'failed' && (
          <div
            data-test-id="error-state"
            className="text-red-700"
          >
            <p>Payment Failed</p>
            <p data-test-id="error-message">
              {errorMessage || 'Payment could not be processed'}
            </p>
            <button
              type="button"
              data-test-id="retry-button"
              className="mt-2 px-3 py-1 border rounded"
              onClick={() => {
                setPaymentStatus(null);
                setErrorMessage('');
              }}
            >
              Try Again
            </button>
          </div>
        )}

        {!processing && errorMessage && !paymentStatus && (
          <p className="text-red-600 text-sm mt-2">{errorMessage}</p>
        )}
      </div>
    </div>
  );
}
