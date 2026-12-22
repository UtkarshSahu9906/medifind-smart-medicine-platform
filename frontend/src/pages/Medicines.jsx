import { useState } from "react";
import api from "../services/api";
import { ShoppingCart, Plus, Minus, Trash2 } from "lucide-react";

export default function Medicines() {
  const [keyword, setKeyword] = useState("");
  const [medicines, setMedicines] = useState([]);
  const [cart, setCart] = useState([]);
  const [loading, setLoading] = useState(false);
  const [checkingOut, setCheckingOut] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [deliveryAddress, setDeliveryAddress] = useState("");
  const [latitude, setLatitude] = useState("12.9116");
  const [longitude, setLongitude] = useState("77.6389");

  const searchMedicines = async (e) => {
    e.preventDefault();
    if (!keyword.trim()) return;

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      const response = await api.get("/medicines/search", {
        params: { keyword: keyword.trim() },
      });
      setMedicines(response.data);
    } catch (err) {
      setError(err.response?.data?.message || "Unable to search medicines.");
    } finally {
      setLoading(false);
    }
  };

  const addToCart = (item) => {
    setCart((previous) => {
      const existing = previous.find(
          (cartItem) => cartItem.medicineId === item.medicineId
      );

      if (existing) {
        return previous.map((cartItem) =>
            cartItem.medicineId === item.medicineId
                ? {
                  ...cartItem,
                  quantity: Math.min(
                      cartItem.quantity + 1,
                      item.availableQuantity
                  ),
                }
                : cartItem
        );
      }

      return [
        ...previous,
        {
          medicineId: item.medicineId,
          medicineName: item.medicineName,
          price: Number(item.price),
          availableQuantity: item.availableQuantity,
          quantity: 1,
          prescriptionRequired: item.prescriptionRequired,
        },
      ];
    });
  };

  const updateQuantity = (medicineId, change) => {
    setCart((previous) =>
        previous
            .map((item) =>
                item.medicineId === medicineId
                    ? {
                      ...item,
                      quantity: Math.min(
                          item.availableQuantity,
                          item.quantity + change
                      ),
                    }
                    : item
            )
            .filter((item) => item.quantity > 0)
    );
  };

  const removeFromCart = (medicineId) => {
    setCart((previous) =>
        previous.filter((item) => item.medicineId !== medicineId)
    );
  };

  const total = cart.reduce(
      (sum, item) => sum + item.price * item.quantity,
      0
  );

  const checkout = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

    if (cart.length === 0) {
      setError("Your cart is empty.");
      return;
    }

    if (cart.some((item) => item.prescriptionRequired)) {
      setError(
          "This cart contains prescription-required medicine. Complete the prescription verification workflow first."
      );
      return;
    }

    if (!localStorage.getItem("accessToken")) {
      setError("Please log in as a customer before checkout.");
      return;
    }

    setCheckingOut(true);

    try {
      const payload = {
        medicines: cart.map((item) => ({
          medicineId: item.medicineId,
          quantity: item.quantity,
        })),
        deliveryAddress,
        deliveryLatitude: Number(latitude),
        deliveryLongitude: Number(longitude),
      };

      const response = await api.post("/orders", payload);

      setSuccess(
          `Demo order created successfully! Order ID: ${response.data.id ?? response.data.orderId ?? "Created"}`
      );
      setCart([]);
      setDeliveryAddress("");
    } catch (err) {
      setError(
          err.response?.data?.message ||
          "Order creation failed. Please check your login and delivery details."
      );
    } finally {
      setCheckingOut(false);
    }
  };

  return (
      <div className="min-h-screen bg-slate-50 px-6 py-12">
        <div className="mx-auto max-w-6xl">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              <h1 className="text-3xl font-bold text-slate-900">
                Find Medicines
              </h1>
              <p className="mt-2 text-slate-500">
                Search medicine availability across pharmacies.
              </p>
            </div>

            <div className="flex items-center gap-2 rounded-lg bg-blue-100 px-4 py-3 font-semibold text-blue-700">
              <ShoppingCart size={20} />
              Cart ({cart.length})
            </div>
          </div>

          <form onSubmit={searchMedicines} className="mt-8 flex gap-3">
            <input
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
                placeholder="Enter medicine name..."
                className="min-w-0 flex-1 rounded-lg border border-slate-300 bg-white px-4 py-3 outline-none focus:border-blue-500"
            />
            <button
                type="submit"
                disabled={loading}
                className="rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white disabled:opacity-50"
            >
              {loading ? "Searching..." : "Search"}
            </button>
          </form>

          {error && (
              <p className="mt-5 rounded-lg bg-red-50 p-3 text-red-700">
                {error}
              </p>
          )}

          {success && (
              <p className="mt-5 rounded-lg bg-green-50 p-3 text-green-700">
                {success}
              </p>
          )}

          <div className="mt-8 grid gap-6 lg:grid-cols-3">
            <div className="lg:col-span-2">
              <div className="grid gap-5 md:grid-cols-2">
                {medicines.map((item, index) => {
                  const cartItem = cart.find(
                      (c) => c.medicineId === item.medicineId
                  );

                  return (
                      <div
                          key={`${item.medicineId}-${item.pharmacyId}-${index}`}
                          className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
                      >
                        <h2 className="text-xl font-bold text-slate-900">
                          {item.medicineName}
                        </h2>

                        <p className="mt-1 text-sm text-slate-500">
                          {item.genericName || "Generic name unavailable"}
                        </p>

                        {item.prescriptionRequired && (
                            <span className="mt-3 inline-block rounded-full bg-amber-100 px-3 py-1 text-xs text-amber-700">
                        Prescription required
                      </span>
                        )}

                        <div className="mt-4 space-y-2 text-sm text-slate-600">
                          <p>Brand: {item.brand || "N/A"}</p>
                          <p>Strength: {item.strength || "N/A"}</p>
                          <p>Form: {item.dosageForm || "N/A"}</p>
                        </div>

                        <hr className="my-4 border-slate-100" />

                        <h3 className="font-semibold text-slate-800">
                          {item.pharmacyName}
                        </h3>

                        <p className="mt-1 text-sm text-slate-500">
                          {item.address}, {item.city}
                        </p>

                        <div className="mt-4 flex justify-between">
                      <span className="text-sm text-slate-600">
                        Stock: {item.availableQuantity}
                      </span>
                          <span className="text-xl font-bold text-blue-600">
                        ₹{Number(item.price).toFixed(2)}
                      </span>
                        </div>

                        <button
                            onClick={() => addToCart(item)}
                            disabled={
                                item.availableQuantity < 1 ||
                                (cartItem &&
                                    cartItem.quantity >= item.availableQuantity)
                            }
                            className="mt-5 w-full rounded-lg bg-blue-600 py-2.5 font-semibold text-white disabled:opacity-50"
                        >
                      <span className="inline-flex items-center gap-2">
                        <Plus size={18} />
                        Add to Cart
                      </span>
                        </button>
                      </div>
                  );
                })}
              </div>

              {!loading && medicines.length === 0 && (
                  <p className="mt-8 text-slate-500">
                    Search for a medicine to see available pharmacies.
                  </p>
              )}
            </div>

            <aside className="h-fit rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
              <h2 className="flex items-center gap-2 text-xl font-bold">
                <ShoppingCart size={21} />
                Your Cart
              </h2>

              {cart.length === 0 ? (
                  <p className="mt-5 text-sm text-slate-500">
                    Your cart is empty.
                  </p>
              ) : (
                  <>
                    <div className="mt-5 space-y-4">
                      {cart.map((item) => (
                          <div
                              key={item.medicineId}
                              className="border-b border-slate-100 pb-4"
                          >
                            <p className="font-semibold text-slate-800">
                              {item.medicineName}
                            </p>

                            <div className="mt-2 flex items-center justify-between">
                              <div className="flex items-center gap-2">
                                <button
                                    onClick={() =>
                                        updateQuantity(item.medicineId, -1)
                                    }
                                    className="rounded bg-slate-100 p-1"
                                >
                                  <Minus size={15} />
                                </button>

                                {item.quantity}

                                <button
                                    onClick={() =>
                                        updateQuantity(item.medicineId, 1)
                                    }
                                    disabled={
                                        item.quantity >= item.availableQuantity
                                    }
                                    className="rounded bg-slate-100 p-1 disabled:opacity-40"
                                >
                                  <Plus size={15} />
                                </button>
                              </div>

                              <button
                                  onClick={() => removeFromCart(item.medicineId)}
                                  className="text-red-500"
                              >
                                <Trash2 size={17} />
                              </button>
                            </div>

                            <p className="mt-2 text-sm font-semibold text-blue-600">
                              ₹{(item.price * item.quantity).toFixed(2)}
                            </p>
                          </div>
                      ))}
                    </div>

                    <div className="mt-5 flex justify-between text-lg font-bold">
                      <span>Estimated total</span>
                      <span>₹{total.toFixed(2)}</span>
                    </div>

                    <form onSubmit={checkout} className="mt-6 space-y-3">
                      <h3 className="font-semibold text-slate-800">
                        Demo delivery details
                      </h3>

                      <input
                          required
                          value={deliveryAddress}
                          onChange={(e) => setDeliveryAddress(e.target.value)}
                          placeholder="Delivery address"
                          className="w-full rounded-lg border border-slate-300 px-3 py-2"
                      />

                      <input
                          required
                          type="number"
                          step="any"
                          value={latitude}
                          onChange={(e) => setLatitude(e.target.value)}
                          placeholder="Latitude"
                          className="w-full rounded-lg border border-slate-300 px-3 py-2"
                      />

                      <input
                          required
                          type="number"
                          step="any"
                          value={longitude}
                          onChange={(e) => setLongitude(e.target.value)}
                          placeholder="Longitude"
                          className="w-full rounded-lg border border-slate-300 px-3 py-2"
                      />

                      <button
                          type="submit"
                          disabled={checkingOut}
                          className="w-full rounded-lg bg-green-600 py-3 font-semibold text-white hover:bg-green-700 disabled:opacity-50"
                      >
                        {checkingOut ? "Creating Order..." : "Create Demo Order"}
                      </button>
                    </form>
                  </>
              )}
            </aside>
          </div>
        </div>
      </div>
  );
}