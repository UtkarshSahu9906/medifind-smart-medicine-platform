import { useEffect, useState } from "react";
import api from "../services/api";

const tabs = ["Pharmacies", "Medicines", "Prescriptions", "Orders"];

const orderStatuses = [
    "CONFIRMED",
    "PROCESSING",
    "READY_FOR_PICKUP",
    "OUT_FOR_DELIVERY",
    "DELIVERED",
    "CANCELLED",
];

const emptyMedicine = {
    name: "",
    genericName: "",
    brand: "",
    manufacturer: "",
    category: "",
    strength: "",
    dosageForm: "",
    prescriptionRequired: false,
};

export default function AdminDashboard() {
    const [activeTab, setActiveTab] = useState("Pharmacies");

    const [pharmacies, setPharmacies] = useState([]);
    const [medicines, setMedicines] = useState([]);
    const [prescriptions, setPrescriptions] = useState([]);

    const [medicineForm, setMedicineForm] = useState(emptyMedicine);
    const [editingMedicineId, setEditingMedicineId] = useState(null);

    const [orderId, setOrderId] = useState("");
    const [orderStatus, setOrderStatus] = useState("CONFIRMED");

    const [remarks, setRemarks] = useState("");

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const getError = (err) =>
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Something went wrong. Please try again.";

    const loadPharmacies = async () => {
        const response = await api.get("/admin/pharmacies/pending");
        setPharmacies(response.data);
    };

    const loadMedicines = async () => {
        const response = await api.get("/admin/medicines");
        setMedicines(response.data);
    };

    const loadPrescriptions = async () => {
        const response = await api.get("/admin/prescriptions/pending");
        setPrescriptions(response.data);
    };

    useEffect(() => {
        const controller = new AbortController();
        const sources = {
            Pharmacies: ["/admin/pharmacies/pending", setPharmacies],
            Medicines: ["/admin/medicines", setMedicines],
            Prescriptions: ["/admin/prescriptions/pending", setPrescriptions],
        };
        if (!sources[activeTab]) return;
        const [path, update] = sources[activeTab];
        const { signal } = controller;
        api.get(path, { signal })
            .then(({ data }) => {
                if (!signal.aborted) update(data);
            })
            .catch(err => {
                if (!signal.aborted) setError(getError(err));
            })
            .finally(() => {
                if (!signal.aborted) setLoading(false);
            });
        return () => controller.abort();
    }, [activeTab]);

    const changeTab = (tab) => {
        if (tab === activeTab) return;
        setLoading(tab !== "Orders");
        setActiveTab(tab);
        setError("");
        setSuccess("");
    };

    const handlePharmacyAction = async (pharmacyId, action) => {
        setSaving(true);
        setError("");
        setSuccess("");

        try {
            await api.patch(`/admin/pharmacies/${pharmacyId}/${action}`);
            setSuccess(`Pharmacy ${action === "verify" ? "approved" : "rejected"}.`);
            await loadPharmacies();
        } catch (err) {
            setError(getError(err));
        } finally {
            setSaving(false);
        }
    };

    const handleMedicineChange = (e) => {
        const { name, value, type, checked } = e.target;

        setMedicineForm((previous) => ({
            ...previous,
            [name]: type === "checkbox" ? checked : value,
        }));
    };

    const resetMedicineForm = () => {
        setMedicineForm(emptyMedicine);
        setEditingMedicineId(null);
    };

    const handleMedicineSubmit = async (e) => {
        e.preventDefault();

        setSaving(true);
        setError("");
        setSuccess("");

        try {
            if (editingMedicineId) {
                await api.put(
                    `/admin/medicines/${editingMedicineId}`,
                    medicineForm
                );
                setSuccess("Medicine updated successfully.");
            } else {
                await api.post("/admin/medicines", medicineForm);
                setSuccess("Medicine added successfully.");
            }

            resetMedicineForm();
            await loadMedicines();
        } catch (err) {
            setError(getError(err));
        } finally {
            setSaving(false);
        }
    };

    const editMedicine = (medicine) => {
        setEditingMedicineId(medicine.id);

        setMedicineForm({
            name: medicine.name || "",
            genericName: medicine.genericName || "",
            brand: medicine.brand || "",
            manufacturer: medicine.manufacturer || "",
            category: medicine.category || "",
            strength: medicine.strength || "",
            dosageForm: medicine.dosageForm || "",
            prescriptionRequired: medicine.prescriptionRequired || false,
        });

        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    const toggleMedicineStatus = async (medicine) => {
        setSaving(true);
        setError("");
        setSuccess("");

        try {
            const action = medicine.active ? "deactivate" : "activate";

            await api.patch(`/admin/medicines/${medicine.id}/${action}`);

            setSuccess("Medicine status updated.");
            await loadMedicines();
        } catch (err) {
            setError(getError(err));
        } finally {
            setSaving(false);
        }
    };

    const reviewPrescription = async (prescriptionId, status) => {
        setSaving(true);
        setError("");
        setSuccess("");

        try {
            await api.patch(
                `/admin/prescriptions/${prescriptionId}/review`,
                {
                    status,
                    adminRemarks: remarks,
                }
            );

            setRemarks("");
            setSuccess(`Prescription ${status.toLowerCase()}.`);
            await loadPrescriptions();
        } catch (err) {
            setError(getError(err));
        } finally {
            setSaving(false);
        }
    };

    const viewPrescriptionFile = async (prescriptionId) => {
        setError("");

        try {
            const response = await api.get(
                `/admin/prescriptions/${prescriptionId}/file`,
                { responseType: "blob" }
            );

            const fileUrl = URL.createObjectURL(response.data);
            const newWindow = window.open(fileUrl, "_blank");

            if (!newWindow) {
                URL.revokeObjectURL(fileUrl);
                setError("Allow pop-ups to view the prescription document.");
                return;
            }

            newWindow.addEventListener("beforeunload", () => {
                URL.revokeObjectURL(fileUrl);
            });
        } catch (err) {
            setError(getError(err));
        }
    };

    const updateOrder = async (e) => {
        e.preventDefault();

        if (!orderId || Number(orderId) <= 0) {
            setError("Enter a valid order ID.");
            return;
        }

        setSaving(true);
        setError("");
        setSuccess("");

        try {
            const response = await api.patch(
                `/admin/orders/${orderId}/status`,
                { status: orderStatus }
            );

            setSuccess(`Order status updated: ${response.data}`);
            setOrderId("");
        } catch (err) {
            setError(getError(err));
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <div className="mx-auto max-w-7xl px-6 py-10">

                <div className="mb-8">
                    <p className="font-semibold text-blue-600">
                        MEDIFIND MANAGEMENT
                    </p>

                    <h1 className="mt-2 text-3xl font-bold text-slate-900">
                        Admin Dashboard
                    </h1>

                    <p className="mt-2 text-slate-500">
                        Manage pharmacies, medicines, prescriptions and orders.
                    </p>
                </div>

                <div className="mb-8 flex flex-wrap gap-3">
                    {tabs.map((tab) => (
                        <button
                            key={tab}
                            onClick={() => changeTab(tab)}
                            className={`rounded-lg px-5 py-3 font-semibold ${
                                activeTab === tab
                                    ? "bg-blue-600 text-white"
                                    : "bg-white text-slate-600 shadow-sm hover:bg-blue-50"
                            }`}
                        >
                            {tab}
                        </button>
                    ))}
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

                {loading && (
                    <p className="py-8 text-center text-slate-500">
                        Loading...
                    </p>
                )}

                {!loading && activeTab === "Pharmacies" && (
                    <section className="rounded-2xl bg-white p-6 shadow-sm">
                        <h2 className="mb-6 text-xl font-bold">
                            Pending Pharmacy Registrations
                        </h2>

                        {pharmacies.length === 0 ? (
                            <p className="py-8 text-center text-slate-500">
                                No pending pharmacy registrations.
                            </p>
                        ) : (
                            <div className="grid gap-5 md:grid-cols-2">
                                {pharmacies.map((pharmacy) => (
                                    <div
                                        key={pharmacy.id}
                                        className="rounded-xl border p-5"
                                    >
                                        <h3 className="text-lg font-bold">
                                            {pharmacy.pharmacyName}
                                        </h3>

                                        <p className="mt-2 text-sm text-slate-600">
                                            {pharmacy.address}, {pharmacy.city}
                                        </p>

                                        <p className="mt-1 text-sm text-slate-500">
                                            {pharmacy.state} - {pharmacy.postalCode}
                                        </p>

                                        <p className="mt-2 text-sm text-slate-600">
                                            Phone: {pharmacy.phone}
                                        </p>

                                        <p className="mt-1 text-sm text-slate-600">
                                            Owner ID: {pharmacy.ownerId}
                                        </p>

                                        <div className="mt-5 flex gap-3">
                                            <button
                                                disabled={saving}
                                                onClick={() =>
                                                    handlePharmacyAction(pharmacy.id, "verify")
                                                }
                                                className="rounded-lg bg-green-600 px-4 py-2 text-white disabled:opacity-50"
                                            >
                                                Approve
                                            </button>

                                            <button
                                                disabled={saving}
                                                onClick={() =>
                                                    handlePharmacyAction(pharmacy.id, "reject")
                                                }
                                                className="rounded-lg bg-red-600 px-4 py-2 text-white disabled:opacity-50"
                                            >
                                                Reject
                                            </button>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        )}
                    </section>
                )}

                {!loading && activeTab === "Medicines" && (
                    <section>
                        <div className="mb-8 rounded-2xl bg-white p-6 shadow-sm">
                            <h2 className="mb-5 text-xl font-bold">
                                {editingMedicineId ? "Edit Medicine" : "Add New Medicine"}
                            </h2>

                            <form
                                onSubmit={handleMedicineSubmit}
                                className="grid gap-4 md:grid-cols-2"
                            >
                                {[
                                    ["name", "Medicine Name", true],
                                    ["genericName", "Generic Name"],
                                    ["brand", "Brand"],
                                    ["manufacturer", "Manufacturer"],
                                    ["category", "Category"],
                                    ["strength", "Strength"],
                                    ["dosageForm", "Dosage Form"],
                                ].map(([name, label, required]) => (
                                    <div key={name}>
                                        <label className="mb-2 block text-sm font-medium">
                                            {label}
                                        </label>

                                        <input
                                            name={name}
                                            value={medicineForm[name]}
                                            onChange={handleMedicineChange}
                                            required={Boolean(required)}
                                            className="w-full rounded-lg border p-3"
                                            placeholder={label}
                                        />
                                    </div>
                                ))}

                                <label className="flex items-center gap-3">
                                    <input
                                        type="checkbox"
                                        name="prescriptionRequired"
                                        checked={medicineForm.prescriptionRequired}
                                        onChange={handleMedicineChange}
                                        className="h-4 w-4"
                                    />
                                    Prescription required
                                </label>

                                <div className="flex flex-wrap gap-3 md:col-span-2">
                                    <button
                                        disabled={saving}
                                        className="rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white disabled:opacity-50"
                                    >
                                        {saving
                                            ? "Saving..."
                                            : editingMedicineId
                                                ? "Update Medicine"
                                                : "Add Medicine"}
                                    </button>

                                    {editingMedicineId && (
                                        <button
                                            type="button"
                                            onClick={resetMedicineForm}
                                            className="rounded-lg border px-6 py-3"
                                        >
                                            Cancel
                                        </button>
                                    )}
                                </div>
                            </form>
                        </div>

                        <div className="rounded-2xl bg-white p-6 shadow-sm">
                            <h2 className="mb-5 text-xl font-bold">
                                Medicine Catalog
                            </h2>

                            {medicines.length === 0 ? (
                                <p className="py-8 text-center text-slate-500">
                                    No medicines found.
                                </p>
                            ) : (
                                <div className="overflow-x-auto">
                                    <table className="w-full min-w-[750px] text-left">
                                        <thead className="bg-slate-50 text-sm text-slate-600">
                                        <tr>
                                            <th className="p-4">Medicine</th>
                                            <th className="p-4">Generic Name</th>
                                            <th className="p-4">Strength</th>
                                            <th className="p-4">Status</th>
                                            <th className="p-4">Actions</th>
                                        </tr>
                                        </thead>

                                        <tbody>
                                        {medicines.map((medicine) => (
                                            <tr key={medicine.id} className="border-b">
                                                <td className="p-4 font-semibold">
                                                    {medicine.name}
                                                </td>

                                                <td className="p-4">
                                                    {medicine.genericName || "-"}
                                                </td>

                                                <td className="p-4">
                                                    {medicine.strength || "-"}
                                                </td>

                                                <td className="p-4">
                                                    {medicine.active ? "Active" : "Inactive"}
                                                </td>

                                                <td className="p-4">
                                                    <div className="flex gap-2">
                                                        <button
                                                            onClick={() => editMedicine(medicine)}
                                                            className="rounded-lg bg-blue-50 px-3 py-2 text-sm text-blue-700"
                                                        >
                                                            Edit
                                                        </button>

                                                        <button
                                                            disabled={saving}
                                                            onClick={() =>
                                                                toggleMedicineStatus(medicine)
                                                            }
                                                            className="rounded-lg bg-slate-100 px-3 py-2 text-sm"
                                                        >
                                                            {medicine.active ? "Deactivate" : "Activate"}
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
                    </section>
                )}

                {!loading && activeTab === "Prescriptions" && (
                    <section className="rounded-2xl bg-white p-6 shadow-sm">
                        <h2 className="mb-6 text-xl font-bold">
                            Pending Prescription Reviews
                        </h2>

                        {prescriptions.length === 0 ? (
                            <p className="py-8 text-center text-slate-500">
                                No pending prescriptions.
                            </p>
                        ) : (
                            <div className="grid gap-5 md:grid-cols-2">
                                {prescriptions.map((prescription) => (
                                    <div
                                        key={prescription.id}
                                        className="rounded-xl border p-5"
                                    >
                                        <h3 className="text-lg font-bold">
                                            {prescription.medicineName}
                                        </h3>

                                        <p className="mt-2 text-sm text-slate-600">
                                            Prescription ID: {prescription.id}
                                        </p>

                                        <p className="mt-1 text-sm text-slate-600">
                                            Customer ID: {prescription.customerId ?? "Not provided"}
                                        </p>

                                        <p className="mt-1 text-sm text-slate-600">
                                            Status: {prescription.status}
                                        </p>

                                        <button
                                            onClick={() =>
                                                viewPrescriptionFile(prescription.id)
                                            }
                                            className="mt-4 rounded-lg bg-blue-50 px-4 py-2 text-sm font-semibold text-blue-700"
                                        >
                                            View Document
                                        </button>

                                        <textarea
                                            value={remarks}
                                            onChange={(e) => setRemarks(e.target.value)}
                                            maxLength={500}
                                            placeholder="Admin remarks (optional)"
                                            className="mt-4 w-full rounded-lg border p-3"
                                            rows={2}
                                        />

                                        <div className="mt-4 flex gap-3">
                                            <button
                                                disabled={saving}
                                                onClick={() =>
                                                    reviewPrescription(prescription.id, "APPROVED")
                                                }
                                                className="rounded-lg bg-green-600 px-4 py-2 text-white disabled:opacity-50"
                                            >
                                                Approve
                                            </button>

                                            <button
                                                disabled={saving}
                                                onClick={() =>
                                                    reviewPrescription(prescription.id, "REJECTED")
                                                }
                                                className="rounded-lg bg-red-600 px-4 py-2 text-white disabled:opacity-50"
                                            >
                                                Reject
                                            </button>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        )}
                    </section>
                )}

                {!loading && activeTab === "Orders" && (
                    <section className="max-w-2xl rounded-2xl bg-white p-6 shadow-sm">
                        <h2 className="mb-3 text-xl font-bold">
                            Update Order Status
                        </h2>

                        <p className="mb-6 text-sm text-slate-500">
                            Enter an existing order ID and select its next valid status.
                        </p>

                        <form onSubmit={updateOrder} className="space-y-5">
                            <div>
                                <label className="mb-2 block text-sm font-medium">
                                    Order ID
                                </label>

                                <input
                                    type="number"
                                    min="1"
                                    required
                                    value={orderId}
                                    onChange={(e) => setOrderId(e.target.value)}
                                    placeholder="Enter order ID"
                                    className="w-full rounded-lg border p-3"
                                />
                            </div>

                            <div>
                                <label className="mb-2 block text-sm font-medium">
                                    New Status
                                </label>

                                <select
                                    value={orderStatus}
                                    onChange={(e) => setOrderStatus(e.target.value)}
                                    className="w-full rounded-lg border p-3"
                                >
                                    {orderStatuses.map((status) => (
                                        <option key={status} value={status}>
                                            {status.replaceAll("_", " ")}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <button
                                disabled={saving}
                                className="rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white disabled:opacity-50"
                            >
                                {saving ? "Updating..." : "Update Order"}
                            </button>
                        </form>
                    </section>
                )}
            </div>
        </div>
    );
}