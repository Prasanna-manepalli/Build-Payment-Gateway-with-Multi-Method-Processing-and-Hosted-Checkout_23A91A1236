import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

export default function Login() {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!email) {
      setError('Email is required');
      return;
    }

    setLoading(true);

    // For now, just check against the test merchant email
    // Later you can hit backend /api/v1/test/merchant or similar
    if (email === 'test@example.com') {
      // store email in localStorage (simple auth)
      localStorage.setItem('merchantEmail', email);
      setLoading(false);
      navigate('/dashboard');
    } else {
      setLoading(false);
      setError('Invalid email');
    }
  };

  return (
    <div
      className="min-h-screen flex items-center justify-center bg-gray-100"
      data-test-id="login-page"
    >
      <form
        onSubmit={handleSubmit}
        className="bg-white p-6 rounded shadow-md w-full max-w-sm"
        data-test-id="login-form"
      >
        <h1 className="text-xl font-semibold mb-4">Merchant Login</h1>

        <div className="mb-4" data-test-id="login-email-field">
          <label className="block mb-1">Email</label>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full border px-3 py-2 rounded"
            placeholder="test@example.com"
          />
        </div>

        {error && (
          <div
            className="mb-3 text-red-600 text-sm"
            data-test-id="login-error"
          >
            {error}
          </div>
        )}

        <button
          type="submit"
          disabled={loading}
          className="w-full bg-blue-600 text-white py-2 rounded disabled:opacity-60"
          data-test-id="login-submit-button"
        >
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  );
}
