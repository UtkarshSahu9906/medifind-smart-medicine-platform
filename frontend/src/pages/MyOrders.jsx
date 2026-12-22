
import { useEffect, useState } from "react";
import api from "../services/api";

const statusStyles = {
  PENDING: "bg-yellow-100 text-yellow-700",
  CONFIRMED: "bg-blue-100 text-blue-700",
  PROCESSING: "bg-indigo-100 text-indigo-700",
  READY_FOR_PICKUP: "bg-purple-100 text-purple-700",
  OUT_FOR_DELIVERY: "bg-orange-100 text-orange-700",
  DELIVERED: "bg-green-100 text-green-700",
  CANCELLED: "bg-red-100 text-red-700",
};

export default function MyOrders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchOrders = async () => {
      try {
        const response = await api.get("/orders/my");
        setOrders(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message || "Unable to load your orders."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchOrders();
  }, []);

  if (loading) {
    return (
      <div className="p-10 text-center text-slate-500">
        Loading orders...
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50 px-6 py-12">
      <div className="mx-auto max-w-5xl">
        <h1 className="text-3xl font-bold text-slate-900">
          My Orders
        </h1>
        <p className="mt-2 text-slate-500">
          View your order history and pharmacy allocations.
        </p>

        {error && (
          <p className="mt-6 rounded-lg bg-red-50 p-4 text-red-700">
            {error}
          </p>
        )}

        {!error && orders.length === 0 && (
          <div className="mt-8 rounded-xl bg-white p-10 text-center shadow-sm">
            <p className="text-slate-500">You haven't placed any orders yet.</p>
          </div>
        )}

        <div className="mt-8 space-y-6">
          {orders.map((order) => (
            <div
              key={order.orderId}
              className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
            >
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <h2 className="text-xl font-bold text-slate-900">
                    Order #{order.orderId}
                  </h2>
                  <p className="mt-1 text-sm text-slate-500">
                    {order.createdAt
                      ? new Date(order.createdAt).toLocaleString()
                      : ""}
                  </p>
                </div>

                <span
                  className={`rounded-full px-3 py-1 text-sm font-semibold ${
                    statusStyles[order.status] ||
                    "bg-slate-100 text-slate-700"
                  }`}
                >
                  {order.status?.replaceAll("_", " ")}
                </span>
              </div>

              <div className="mt-5 rounded-lg bg-slate-50 p-4">
                <p className="text-sm text-slate-500">Delivery address</p>
                <p className="mt-1 font-medium text-slate-800">
                  {order.deliveryAddress}
                </p>
              </div>

              <h3 className="mt-6 font-bold text-slate-800">
                Pharmacy allocations
              </h3>

              <div className="mt-3 space-y-4">
                {order.pharmacies?.map((pharmacy) => (
                  <div
                    key={pharmacy.pharmacyId}
                    className="rounded-lg border border-slate-200 p-4"
                  >
                    <div className="flex flex-wrap justify-between gap-2">
                      <h4 className="font-semibold text-slate-800">
                        {pharmacy.pharmacyName}
                      </h4>
                      <span className="font-semibold text-blue-600">
                        ₹{Number(pharmacy.subtotal).toFixed(2)}
                      </span>
                    </div>

                    <div className="mt-3 space-y-2">
                      {pharmacy.medicines?.map((medicine) => (
                        <div
                          key={medicine.medicineId}
                          className="flex justify-between gap-3 text-sm text-slate-600"
                        >
                          <span>
                            {medicine.medicineName} ×{" "}
                            {medicine.allocatedQuantity}
                          </span>
                          <span>
                            ₹{Number(medicine.subtotal).toFixed(2)}
                          </span>
                        </div>
                      ))}
                    </div>
                  </div>
                ))}
              </div>

              <div className="mt-6 flex justify-between border-t border-slate-100 pt-4">
                <span className="font-bold text-slate-800">
                  Order total
                </span>
                <span className="text-xl font-bold text-blue-600">
                  ₹{Number(order.totalAmount).toFixed(2)}
                </span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
