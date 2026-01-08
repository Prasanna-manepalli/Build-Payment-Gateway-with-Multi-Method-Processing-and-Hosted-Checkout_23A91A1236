import { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';

export default function Transactions() {
  const navigate = useNavigate();
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const email = localStorage.getItem('merchantEmail');
    if (!email) {
      navigate('/login');
      return;
    }

    const apiKey = 'key_test_abc123';
    const apiSecret = 'secret_test_xyz789';

    const fetchPayments = async () => {
      try {
        setLoading(true);

        // Adjust this URL to your real list endpoint if needed
        const res = await fetch(
          'http://localhost:8000/api/v1/payments',
          {
            headers: {
              'X-Api-Key': apiKey,
              'X-Api-Secret': apiSecret,
            },
          }
        );

        if (!res.ok) {
          // if list endpoint not implemented yet, keep empty list
          setPayments([]);
          return;
        }

        const data = await res.json();
        // assume data is an array; if your API returns {items: [...]}, change accordingly
        setPayments(Array.isArray(data) ? data : data.items || []);
      } catch {
        setPayments([]);
      } finally {
        setLoading(false);
      }
    };

    fetchPayments();
  }, [navigate]);

  const formatAmount = (paise) => {
    const rupees = paise / 100;
    return rupees.toLocaleString('en-IN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });
  };

  return (
    <div className="min-h-screen flex bg-gray-100">
      {/* Sidebar */}
      <aside className="w-64 bg-white shadow-md">
        <div className="p-4 font-bold text-lg border-b">Payment Gateway</div>
        <nav className="p-4 space-y-2">
          <Link
            to="/dashboard"
            className="block px-3 py-2 rounded hover:bg-gray-100"
          >
            Dashboard
          </Link>
          <Link
            to="/dashboard/transactions"
            className="block px-3 py-2 rounded bg-blue-100 text-blue-800"
          >
            Transactions
          </Link>
        </nav>
      </aside>

      {/* Main */}
      <main className="flex-1 p-6">
        <h2 className="text-lg font-semibold mb-4">Transactions</h2>

        <div
          className="bg-white p-4 rounded shadow"
          data-test-id="transactions-table"
        >
          {loading ? (
            <p>Loading...</p>
          ) : payments.length === 0 ? (
            <p>No transactions yet.</p>
          ) : (
            <table className="w-full text-left border-collapse">
              <thead>
                <tr>
                  <th className="border-b p-2">Payment ID</th>
                  <th className="border-b p-2">Order ID</th>
                  <th className="border-b p-2">Amount</th>
                  <th className="border-b p-2">Method</th>
                  <th className="border-b p-2">Status</th>
                  <th className="border-b p-2">Created</th>
                </tr>
              </thead>
              <tbody>
                {payments.map((p) => (
                  <tr
                    key={p.id}
                    data-test-id="transaction-row"
                    data-payment-id={p.id}
                  >
                    <td className="border-b p-2" data-test-id="payment-id">
                      {p.id}
                    </td>
                    <td className="border-b p-2" data-test-id="order-id">
                      {p.order_id}
                    </td>
                    <td className="border-b p-2" data-test-id="amount">
                      {p.amount}
                    </td>
                    <td className="border-b p-2" data-test-id="method">
                      {p.method}
                    </td>
                    <td className="border-b p-2" data-test-id="status">
                      {p.status}
                    </td>
                    <td className="border-b p-2" data-test-id="created-at">
                      {p.created_at}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </main>
    </div>
  );
}
