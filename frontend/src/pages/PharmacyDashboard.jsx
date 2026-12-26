import { useEffect, useState } from "react";
import api from "../services/api";

export default function PharmacyDashboard() {
    const [inventory, setInventory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [editingId, setEditingId] = useState(null);

    const [form, setForm] = useState({
        medicineId: "",
        availableQuantity: "",
        price: "",
    });

    const loadInventory = async () => {
        try {
            setLoading(true);
            const response = await api.get("/inventory/my");
            setInventory(response.data);
            setError("");
        } catch (err) {
            setError(
                err.response?.data?.message || "Unable to load inventory."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const controller = new AbortController();
        const { signal } = controller;
        api.get("/inventory/my", { signal })
            .then(({ data }) => {
                if (!signal.aborted) setInventory(data);
            })
            .catch(err => {
                if (!signal.aborted) setError(err.response?.data?.message || "Unable to load inventory.");
            })
            .finally(() => {
                if (!signal.aborted) setLoading(false);
            });
        return () => controller.abort();
    }, []);

    const handleChange = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value,
        });
    };

    const resetForm = () => {
        setForm({
            medicineId: "",
            availableQuantity: "",
            price: "",
        });
        setEditingId(null);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        setSaving(true);
        setError("");
        setSuccess("");

        const payload = {
            medicineId: Number(form.medicineId),
            availableQuantity: Number(form.availableQuantity),
            price: Number(form.price),
        };

        try {
            if (editingId) {
                await api.put(`/inventory/${editingId}`, payload);
                setSuccess("Inventory updated successfully.");
            } else {
                await api.post("/inventory", payload);
                setSuccess("Medicine added to inventory successfully.");
            }

            resetForm();
            await loadInventory();
        } catch (err) {
            setError(
                err.response?.data?.message || "Unable to save inventory."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleEdit = (item) => {
        setEditingId(item.id);

        setForm({
            medicineId: String(item.medicineId),
            availableQuantity: String(item.availableQuantity),
            price: String(item.price),
        });

        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    const handleStatus = async (item) => {
        setError("");
        setSuccess("");

        try {
            const action = item.active ? "deactivate" : "activate";

            await api.patch(`/inventory/${item.id}/${action}`);

            setSuccess(
                item.active
                    ? "Inventory deactivated."
                    : "Inventory activated."
            );

            await loadInventory();
        } catch (err) {
            setError(
                err.response?.data?.message || "Unable to update status."
            );
        }
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <div className="mx-auto max-w-7xl px-6 py-10">
                <div className="mb-8">
                    <p className="font-semibold text-blue-600">
                        PHARMACY MANAGEMENT
                    </p>

                    <h1 className="mt-2 text-3xl font-bold text-slate-900">
                        Pharmacy Dashboard
                    </h1>

                    <p className="mt-2 text-slate-500">
                        Manage your medicine stock and pricing.
                    </p>
                </div>

                {error && (
                    <div className="mb-5 rounded-lg bg-red-100 p-4 text-red-700">
                        {error}
                    </div>
                )}

                {success && (
                    <div className="mb-5 rounded-lg bg-green-100 p-4 text-green-700">
                        {success}
                    </div>
                )}

                <div className="mb-10 rounded-2xl bg-white p-6 shadow-sm">
                    <h2 className="mb-5 text-xl font-bold text-slate-800">
                        {editingId ? "Update Inventory" : "Add Medicine"}
                    </h2>

                    <form
                        onSubmit={handleSubmit}
                        className="grid gap-5 md:grid-cols-3"
                    >
                        <div>
                            <label className="mb-2 block text-sm font-medium">
                                Medicine ID
                            </label>

                            <input
                                type="number"
                                name="medicineId"
                                min="1"
                                required
                                disabled={Boolean(editingId)}
                                value={form.medicineId}
                                onChange={handleChange}
                                placeholder="Enter medicine ID"
                                className="w-full rounded-lg border p-3 disabled:bg-slate-100"
                            />
                        </div>

                        <div>
                            <label className="mb-2 block text-sm font-medium">
                                Available Quantity
                            </label>

                            <input
                                type="number"
                                name="availableQuantity"
                                min="0"
                                required
                                value={form.availableQuantity}
                                onChange={handleChange}
                                placeholder="Enter quantity"
                                className="w-full rounded-lg border p-3"
                            />
                        </div>

                        <div>
                            <label className="mb-2 block text-sm font-medium">
                                Price (₹)
                            </label>

                            <input
                                type="number"
                                name="price"
                                min="0.01"
                                step="0.01"
                                required
                                value={form.price}
                                onChange={handleChange}
                                placeholder="Enter price"
                                className="w-full rounded-lg border p-3"
                            />
                        </div>

                        <div className="flex flex-wrap gap-3 md:col-span-3">
                            <button
                                type="submit"
                                disabled={saving}
                                className="rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
                            >
                                {saving
                                    ? "Saving..."
                                    : editingId
                                        ? "Update Inventory"
                                        : "Add to Inventory"}
                            </button>

                            {editingId && (
                                <button
                                    type="button"
                                    onClick={resetForm}
                                    className="rounded-lg border px-6 py-3"
                                >
                                    Cancel
                                </button>
                            )}
                        </div>
                    </form>
                </div>

                <div className="rounded-2xl bg-white p-6 shadow-sm">
                    <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
                        <h2 className="text-xl font-bold text-slate-800">
                            My Inventory
                        </h2>

                        <button
                            onClick={loadInventory}
                            className="rounded-lg border px-4 py-2 text-sm hover:bg-slate-50"
                        >
                            Refresh
                        </button>
                    </div>

                    {loading ? (
                        <p className="py-8 text-center text-slate-500">
                            Loading inventory...
                        </p>
                    ) : inventory.length === 0 ? (
                        <p className="py-8 text-center text-slate-500">
                            No inventory found. Add your first medicine above.
                        </p>
                    ) : (
                        <div className="overflow-x-auto">
                            <table className="w-full min-w-[750px] text-left">
                                <thead>
                                <tr className="border-b bg-slate-50 text-sm text-slate-600">
                                    <th className="p-4">Medicine</th>
                                    <th className="p-4">Medicine ID</th>
                                    <th className="p-4">Quantity</th>
                                    <th className="p-4">Price</th>
                                    <th className="p-4">Status</th>
                                    <th className="p-4">Actions</th>
                                </tr>
                                </thead>

                                <tbody>
                                {inventory.map((item) => (
                                    <tr key={item.id} className="border-b">
                                        <td className="p-4">
                                            <p className="font-semibold text-slate-800">
                                                {item.medicineName}
                                            </p>

                                            <p className="text-sm text-slate-500">
                                                {item.strength} {item.dosageForm}
                                            </p>
                                        </td>

                                        <td className="p-4">{item.medicineId}</td>

                                        <td className="p-4">
                                            {item.availableQuantity}
                                        </td>

                                        <td className="p-4">
                                            ₹{Number(item.price).toFixed(2)}
                                        </td>

                                        <td className="p-4">
                        <span
                            className={`rounded-full px-3 py-1 text-xs font-semibold ${
                                item.active
                                    ? "bg-green-100 text-green-700"
                                    : "bg-red-100 text-red-700"
                            }`}
                        >
                          {item.active ? "Active" : "Inactive"}
                        </span>
                                        </td>

                                        <td className="p-4">
                                            <div className="flex gap-2">
                                                <button
                                                    onClick={() => handleEdit(item)}
                                                    className="rounded-lg bg-blue-50 px-3 py-2 text-sm text-blue-700"
                                                >
                                                    Edit
                                                </button>

                                                <button
                                                    onClick={() => handleStatus(item)}
                                                    className="rounded-lg bg-slate-100 px-3 py-2 text-sm text-slate-700"
                                                >
                                                    {item.active ? "Deactivate" : "Activate"}
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}