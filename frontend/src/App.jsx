
import { BrowserRouter, Routes, Route, Navigate, Link } from "react-router-dom";
import { AuthProvider, useAuth } from "./context/AuthContext";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Medicines from "./pages/Medicines";
import MyOrders from "./pages/MyOrders";

function Home() {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-screen bg-slate-50">
      <nav className="flex flex-wrap items-center justify-between gap-4 bg-white px-8 py-5 shadow-sm">
        <Link to="/" className="text-2xl font-bold text-blue-600">
          MediFind
        </Link>

        <div className="flex flex-wrap items-center gap-4">
          <Link to="/medicines" className="text-slate-600 hover:text-blue-600">
            Medicines
          </Link>

          {user && user.role === "CUSTOMER" && (
            <Link to="/my-orders" className="text-slate-600 hover:text-blue-600">
              My Orders
            </Link>
          )}

          {user ? (
            <>
              <span className="text-sm text-slate-600">
                Hello, {user.fullName}
              </span>
              <button
                onClick={logout}
                className="rounded-lg border border-slate-300 px-4 py-2"
              >
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="text-slate-600 hover:text-blue-600">
                Login
              </Link>
              <Link
                to="/register"
                className="rounded-lg bg-blue-600 px-5 py-2 text-white hover:bg-blue-700"
              >
                Register
              </Link>
            </>
          )}
        </div>
      </nav>

      <main className="mx-auto max-w-6xl px-6 py-24 text-center">
        <p className="mb-4 font-semibold text-blue-600">
          SMART MEDICINE FINDER
        </p>

        <h1 className="text-5xl font-bold leading-tight text-slate-900">
          Find Medicines.
          <br />
          Compare Pharmacies.
          <br />
          Get Them Delivered.
        </h1>

        <p className="mx-auto mt-6 max-w-2xl text-lg text-slate-500">
          Search medicines across multiple pharmacies and compare availability,
          distance and price.
        </p>

        <Link
          to="/medicines"
          className="mt-8 inline-block rounded-lg bg-blue-600 px-8 py-3 font-semibold text-white hover:bg-blue-700"
        >
          Explore Medicines
        </Link>
      </main>
    </div>
  );
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/medicines" element={<Medicines />} />
      <Route path="/my-orders" element={<MyOrders />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}
