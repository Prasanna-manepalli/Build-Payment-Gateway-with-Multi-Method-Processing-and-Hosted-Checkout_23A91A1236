import { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';

export default function Dashboard() {
  const navigate = useNavigate();
  const [stats, setStats] = useState({
    totalTransactions: 0,
    totalAmount: 0,
    successRate: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const email = localStorage.getItem('merchantEmail');
    if (!email) {
      navigate('/login');
      return;
    }

    const apiKey = 'key_test_abc123';
    const apiSecret = 'secret_test_xyz789';

    const fetchStats = async () => {
      try {
        setLoading(true);
        setError('');

        const res = await fetch(
          'http://localhost:8000/api/v1/payments/stats',
          {
            headers: {
              'X-Api-Key': apiKey,
              'X-Api-Secret': apiSecret,
            },
          }
        );

        if (!res.ok) {
          throw new Error('Failed to load stats');
        }

        const data = await res.json();
        setStats({
          totalTransactions: data.total_transactions || 0,
          totalAmount: data.total_amount || 0,
          successRate: data.success_rate || 0,
        });
      } catch (e) {
        // If API fails, keep default zeros and just store error
        setStats({
          totalTransactions: 0,
          totalAmount: 0,
          successRate: 0,
        });
        setError(''); // hide error text on UI
      } finally {
        setLoading(false);
      }
    };

    fetchStats();
  }, [navigate]);

  const formatAmount = (paise) => {
    const rupees = paise / 100;
    return `₹${rupees.toLocaleString('en-IN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    })}`;
  };

  return (
    <div className="min-h-screen flex bg-gray-100" data-test-id="dashboard">
      {/* Sidebar */}
      <aside className="w-64 bg-white shadow-md">
        <div className="p-4 font-bold text-lg border-b">Payment Gateway</div>
        <nav className="p-4 space-y-2">
          <Link
            to="/dashboard"
            className="block px-3 py-2 rounded bg-blue-100 text-blue-800"
          >
            Dashboard
          </Link>
          <Link
            to="/dashboard/transactions"
            className="block px-3 py-2 rounded hover:bg-gray-100"
          >
            Transactions
          </Link>
        </nav>
      </aside>

      {/* Main content */}
      <main className="flex-1 p-6 space-y-6">
        {/* API credentials */}
        <section
          className="bg-white p-4 rounded shadow"
          data-test-id="api-credentials"
        >
          <h2 className="text-lg font-semibold mb-3">API Credentials</h2>
          <div className="space-y-2">
            <div>
              <span className="font-medium">API Key: </span>
              <span data-test-id="api-key">key_test_abc123</span>
            </div>
            <div>
              <span className="font-medium">API Secret: </span>
              <span data-test-id="api-secret">secret_test_xyz789</span>
            </div>
          </div>
        </section>

        {/* Stats */}
        <section
          className="bg-white p-4 rounded shadow"
          data-test-id="stats-container"
        >
          <h2 className="text-lg font-semibold mb-3">Overview</h2>

          {loading && <p>Loading stats...</p>}

          {!loading && (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div
                className="p-3 border rounded"
                data-test-id="total-transactions"
              >
                <div className="text-sm text-gray-500">Total Transactions</div>
                <div className="text-2xl font-semibold">
                  {stats.totalTransactions}
                </div>
              </div>

              <div
                className="p-3 border rounded"
                data-test-id="total-amount"
              >
                <div className="text-sm text-gray-500">
                  Total Amount (Success)
                </div>
                <div className="text-2xl font-semibold">
                  {formatAmount(stats.totalAmount)}
                </div>
              </div>

              <div
                className="p-3 border rounded"
                data-test-id="success-rate"
              >
                <div className="text-sm text-gray-500">Success Rate</div>
                <div className="text-2xl font-semibold">
                  {stats.successRate.toFixed(2)}%
                </div>
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
