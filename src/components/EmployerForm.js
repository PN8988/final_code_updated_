import React, { useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import "./EmployerForm.css";

const EmployerForm = () => {
  const navigate = useNavigate();

  // 🔹 REQUIRED backend fields
  const [profileId, setProfileId] = useState(1); // ⚠️ set dynamically if needed
  const [tanNumber, setTanNumber] = useState("");
  const [employerName, setEmployerName] = useState("");
  const [panNumber, setPanNumber] = useState("");
  const [designation, setDesignation] = useState("");
  const [fromDate, setFromDate] = useState("");
  const [toDate, setToDate] = useState("");

  const [tanNotFound, setTanNotFound] = useState(false);
  const [suggestions, setSuggestions] = useState([]);

  // 🔹 Fetch employer master on blur
  const handleTanBlur = async () => {
    if (!tanNumber) return;

    try {
      const res = await axios.get(
        `http://localhost:8080/api/employer-master/${tanNumber}`
      );

      if (res.data) {
        setEmployerName(res.data.employerName || "");
        setPanNumber(res.data.panNumber || "");
        setTanNotFound(false);
      } else {
        setEmployerName("");
        setPanNumber("");
        setTanNotFound(true);
      }
    } catch (err) {
      setEmployerName("");
      setPanNumber("");
      setTanNotFound(true);
    }
  };

  // 🔹 Autosuggestions
  const handleTanChange = async (value) => {
    setTanNumber(value);

    if (value.length >= 2) {
      try {
        const res = await axios.get(
          `http://localhost:8080/api/employer/search?tan=${value}`
        );
        setSuggestions(res.data || []);
      } catch {
        setSuggestions([]);
      }
    } else {
      setSuggestions([]);
    }
  };

  // 🔹 Select suggestion
  const handleSelectSuggestion = (tan, empName, pan) => {
    setTanNumber(tan);
    setEmployerName(empName || "");
    setPanNumber(pan || "");
    setSuggestions([]);
    setTanNotFound(false);
  };

  // 🔹 SUBMIT (JSON payload)
  const handleSubmit = async (e) => {
    e.preventDefault();

    const payload = {
      profileId,          // ✅ REQUIRED
      tanNumber,
      employerName,
      panNumber,
      designation,
      fromDate,
      toDate
    };

    try {
      await axios.post(
        "http://localhost:8080/api/employer/employerForm",
        payload,
        { headers: { "Content-Type": "application/json" } }
      );

      alert("Employer saved successfully");
      navigate("/employerlist");

    } catch (err) {
      console.error(err);
      alert(err.response?.data || "Failed to save employer");
    }
  };

  return (
    <div className="employer-form-container">
      <h2>Employer Form</h2>

      <form onSubmit={handleSubmit}>
        <div className="employer-form-row">
          <div className="employer-form-group">
            <label>TAN Number</label>
            <div className="tan-input-container">
              <input
                type="text"
                value={tanNumber}
                onChange={(e) => handleTanChange(e.target.value)}
                onBlur={handleTanBlur}
                required
              />
              {tanNotFound && (
                <button
                  type="button"
                  className="btn-add"
                  onClick={() => navigate("/employermasterform")}
                >
                  +
                </button>
              )}
            </div>

            {suggestions.length > 0 && (
              <ul className="suggestions-list">
                {suggestions.map((s, i) => (
                  <li
                    key={i}
                    onClick={() =>
                      handleSelectSuggestion(
                        s.tanNumber,
                        s.employerName,
                        s.panNumber
                      )
                    }
                  >
                    {s.tanNumber} - {s.employerName}
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="employer-form-group">
            <label>Employer Name</label>
            <input type="text" value={employerName} readOnly />
          </div>
        </div>

        <div className="employer-form-row">
          <div className="employer-form-group">
            <label>Employer PAN</label>
            <input type="text" value={panNumber} readOnly />
          </div>

          <div className="employer-form-group">
            <label>Designation</label>
            <input
              type="text"
              value={designation}
              onChange={(e) => setDesignation(e.target.value)}
              required
            />
          </div>
        </div>

        <div className="employer-form-row">
          <div className="employer-form-group">
            <label>From Date</label>
            <input
              type="date"
              value={fromDate}
              onChange={(e) => setFromDate(e.target.value)}
              required
            />
          </div>

          <div className="employer-form-group">
            <label>To Date</label>
            <input
              type="date"
              value={toDate}
              onChange={(e) => setToDate(e.target.value)}
              required
            />
          </div>
        </div>

        <div className="btns-groupp2">
          <button type="submit" className="submit-btns">
            Save
          </button>
          <button
            type="button"
            className="display-btn"
            onClick={() => navigate("/employerlist")}
          >
            View
          </button>
        </div>
      </form>
    </div>
  );
};

export default EmployerForm;
