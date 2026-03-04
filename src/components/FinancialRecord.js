import React, { useEffect, useState } from "react";
import axios from "axios";

export default function FinancialRecord() {
  const [financialYearId, setFinancialYearId] = useState("");
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!financialYearId) return;
    fetchClients();
  }, [financialYearId]);

  const fetchClients = async () => {
    setLoading(true);
    try {
      const res = await axios.get(
        `http://localhost:8080/api/clientprofile/by-financial-year/${financialYearId}`
      );
      setClients(res.data || []);
    } catch (err) {
      console.error("Failed to fetch clients", err);
      setClients([]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100 p-6">
      
      {/* Header */}
      <div className="max-w-7xl mx-auto bg-white rounded-xl shadow p-6 mb-6">
        <h1 className="text-2xl font-bold text-gray-800">
          Client Financial Overview
        </h1>
        <p className="text-sm text-gray-500 mt-1">
          View all client details based on Financial Year
        </p>

        {/* Financial Year Selector */}
        <div className="mt-4">
          <select
            value={financialYearId}
            onChange={(e) => setFinancialYearId(e.target.value)}
            className="border rounded-lg px-4 py-2 w-64 focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
            <option value="">Select Financial Year</option>
              <option value="3">2020 - 21</option>
                <option value="3">2021 - 22</option>
                  <option value="3">2022 - 23</option>    
            <option value="1">2023 - 24</option>
            <option value="2">2024 - 25</option>
            <option value="3">2025 - 26</option>
          </select>
        </div>
      </div>

      {/* Content */}
      <div className="max-w-7xl mx-auto">
        {loading && (
          <div className="text-center py-20 text-gray-500">
            Loading client data...
          </div>
        )}

        {!loading && clients.length === 0 && financialYearId && (
          <div className="text-center py-20 text-gray-400">
            No records found for this Financial Year
          </div>
        )}

        {!loading && clients.length > 0 && (
          <div className="overflow-x-auto bg-white rounded-xl shadow">
            <table className="min-w-full border-collapse">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-sm font-semibold text-gray-600">
                    Client
                  </th>
                  <th className="px-6 py-3 text-left text-sm font-semibold text-gray-600">
                    PAN
                  </th>
                  <th className="px-6 py-3 text-right text-sm font-semibold text-gray-600">
                    Income
                  </th>
                  <th className="px-6 py-3 text-right text-sm font-semibold text-gray-600">
                    Tax Saved
                  </th>
                  <th className="px-6 py-3 text-center text-sm font-semibold text-gray-600">
                    KYC
                  </th>
                </tr>
              </thead>

              <tbody className="divide-y">
                {clients.map((c) => (
                  <tr key={c.profileId} className="hover:bg-gray-50">
                    <td className="px-6 py-4">
                      <div className="font-medium text-gray-800">
                        {c.fullName}
                      </div>
                      <div className="text-sm text-gray-500">
                        {c.email}
                      </div>
                    </td>

                    <td className="px-6 py-4 text-sm">
                      {c.panNumber || "-"}
                    </td>

                    <td className="px-6 py-4 text-right font-medium">
                      ₹{Number(c.annualIncome || 0).toLocaleString()}
                    </td>

                    <td className="px-6 py-4 text-right font-medium text-green-600">
                      ₹{Number(c.taxSaved || 0).toLocaleString()}
                    </td>

                    <td className="px-6 py-4 text-center">
                      <span
                        className={`px-3 py-1 rounded-full text-xs font-semibold
                          ${
                            c.kycStatus === "COMPLETED"
                              ? "bg-green-100 text-green-700"
                              : "bg-yellow-100 text-yellow-700"
                          }`}
                      >
                        {c.kycStatus}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
