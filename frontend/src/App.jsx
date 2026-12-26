import Walkthrough from "./pages/Walkthrough";
import {
    BrowserRouter,
    Routes,
    Route,
    Navigate,
    Link,
} from "react-router-dom";

import { useAuth } from "./context/useAuth";
import { AuthProvider } from "./context/AuthContext";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Medicines from "./pages/Medicines";
import MyOrders from "./pages/MyOrders";
import PharmacyDashboard from "./pages/PharmacyDashboard";
import AdminDashboard from "./pages/AdminDashboard";

function Home() {
    const { user, logout } = useAuth();

    return (
        <div className="min-h-screen bg-slate-50">
            <nav className="flex flex-wrap items-center justify-between gap-4 bg-white px-8 py-5 shadow-sm">
                <Link to="/" className="text-2xl font-bold text-blue-600">
                    MediFind
                </Link>

                <div className="flex flex-wrap items-center gap-4">
                    {user?.role === "CUSTOMER" && (
                        <>
                            <Link to="/medicines">Medicines</Link>
                            <Link to="/my-orders">My Orders</Link>
                        </>
                    )}

                    {user?.role === "PHARMACY_OWNER" && (
                        <Link to="/pharmacy-dashboard">
                            Pharmacy Dashboard
                        </Link>
                    )}

                    {user?.role === "ADMIN" && (
                        <Link to="/admin-dashboard">
                            Admin Dashboard
                        </Link>
                    )}

                    {import.meta.env.VITE_PUBLIC_DEMO === "true" ? (
                        <>
                            <a href="/swagger-ui/index.html">Swagger UI</a>
                            <a href="https://github.com/UtkarshSahu9906/medifind-smart-medicine-platform">GitHub</a>
                        </>
                    ) : !user && (
                        <>
                            <Link to="/medicines">Medicines</Link>
                            <Link to="/login">Login</Link>
                            <Link to="/register">Register</Link>
                        </>
                    )}

                    {user && (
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
                    )}
                </div>
            </nav>

            <main className="mx-auto max-w-6xl px-5 py-10">
                <h1 className="text-3xl font-bold text-slate-900">How a medicine order works</h1>
                <p className="mt-2 mb-6 text-slate-600">Follow a sample order from pharmacy stock to pickup, or search the connected API.</p>
                <Walkthrough />
            </main>
        </div>
    );
}

function ProtectedRoute({ allowedRole, children }) {
    const { user } = useAuth();

    if (!user) {
        return <Navigate to="/login" replace />;
    }

    if (user.role !== allowedRole) {
        return <Navigate to="/" replace />;
    }

    return children;
}

function AppRoutes() {
    return (
        <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            <Route path="/medicines" element={<Medicines />} />

            <Route
                path="/my-orders"
                element={
                    <ProtectedRoute allowedRole="CUSTOMER">
                        <MyOrders />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/pharmacy-dashboard"
                element={
                    <ProtectedRoute allowedRole="PHARMACY_OWNER">
                        <PharmacyDashboard />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/admin-dashboard"
                element={
                    <ProtectedRoute allowedRole="ADMIN">
                        <AdminDashboard />
                    </ProtectedRoute>
                }
            />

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