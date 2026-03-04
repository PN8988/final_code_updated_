import React, { useState, useEffect } from "react";
import {
  Paper,
  Grid,
  TextField,
  Button,
  Typography,
  Snackbar,
  Alert,
  Box
} from "@mui/material";
import axios from "axios";
import { useClientKyc } from "../Context/ClientKycContext";

export default function PersonalInfo({ userId, initialData, onSuccess }) {
  const { setClient, setPanNumber } = useClientKyc();
  const [alreadyCompleted, setAlreadyCompleted] = useState(false);
  //const alreadyCompleted = Boolean(initialData?.basicInfoCompleted);

  const [saving, setSaving] = useState(false);
  const [snackbar, setSnackbar] = useState({
    open: false,
    message: "",
    severity: "success"
  });

  const [form, setForm] = useState({
    fullName: initialData?.fullName || "",
    panNumber: initialData?.panNumber || "",
    aadhaarNumber: initialData?.aadhaarNumber || "",
    dateOfBirth: initialData?.dateOfBirth || ""
  });

  const financialYearId = 1;

  useEffect(() => {
  fetchBasicKyc();
}, [userId]);
  /* ============================
       SAVE BASIC KYC
  ============================ */
 const saveBasicKyc = async () => {
  if (!form.fullName || !form.panNumber || !form.aadhaarNumber || !form.dateOfBirth) {
    setSnackbar({
      open: true,
      message: "Please fill all required fields",
      severity: "error"
    });
    return false;
  }

  try {
    setSaving(true);

    const payload = {
      userId,
      financialYearId,
      fullName: form.fullName,
      panNumber: form.panNumber,
      aadhaarNumber: form.aadhaarNumber,
      dateOfBirth: form.dateOfBirth,
      basicInfoCompleted: true
    };

    const response = await axios.post(
      "http://localhost:8080/api/kyc",
      payload
    );

    // ✅ Use backend message
    const backendMessage = response.data?.message || "KYC saved successfully";

    setPanNumber(form.panNumber);
    setClient(prev => ({
      ...prev,
      userId,
      kycStatus: "BASIC_KYC_DONE",
      profileStatus: "INCOMPLETE_PROFILE"
    }));

    setSnackbar({
      open: true,
      message: backendMessage,
      severity: "success"
    });


    await fetchBasicKyc();
    // ✅ Trigger stepper success
    onSuccess({ ...form, basicInfoCompleted: true });
    return true;

  } catch (err) {
    console.log(err);

    // ⭐ Use backend message if available
    const errorMessage = err.response?.data?.message;

    setSnackbar({
      open: true,
      message: errorMessage || "Error saving KYC",
      severity: errorMessage?.includes("exists") ? "info" : "error"
    });

    // Optional: still trigger stepper if already exists
    if (errorMessage?.includes("exists")) {
      onSuccess({ ...form, basicInfoCompleted: true });
      return true;
    }

    return false;
  } finally {
    setSaving(false);
  }
};

/* ============================
   FETCH SAVED KYC DATA
============================ */
const fetchBasicKyc = async () => {
  if (!userId) return;

  try {
    const res = await axios.get(
      `http://localhost:8080/api/kyc/user/${userId}`
    );

    const data = res.data?.data;

    if (data) {
      setForm({
        fullName: data.fullName || "",
        panNumber: data.panNumber || "",
        aadhaarNumber: data.aadhaarNumber || "",
        dateOfBirth: data.dateOfBirth || ""
      });

      setAlreadyCompleted(data.basicInfoCompleted);

      setPanNumber(data.panNumber);

      setClient(prev => ({
        ...prev,
        userId,
        kycStatus: data.basicInfoCompleted
          ? "BASIC_KYC_DONE"
          : "PENDING"
      }));
    }

  } catch (err) {
    console.log("Fetch error:", err);
  }
};
  /* ============================
       NEXT BUTTON CLICK
  ============================ */
  // const handleNextClick = async () => {
  //   // If already completed, skip save
  //   if (alreadyCompleted) {
  //     onSuccess({ ...form, basicInfoCompleted: true });
  //     return;
  //   }

  //   // Otherwise, save first
  //   await saveBasicKyc();
  // };

  /* ============================
       UI
  ============================ */
  return (
    <Paper sx={{ p: 4 }}>
      <Typography variant="h6" mb={2}>
        Basic KYC
      </Typography>

      {alreadyCompleted && (
        <Alert severity="info" sx={{ mb: 3 }}>
          Basic KYC already completed. You can proceed.
        </Alert>
      )}

      <Grid container spacing={2}>
        <Grid item xs={6}>
          <TextField
            fullWidth
            label="Full Name"
            value={form.fullName}
            disabled={alreadyCompleted}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
          />
        </Grid>

        <Grid item xs={6}>
          <TextField
            fullWidth
            label="PAN Number"
            value={form.panNumber}
            disabled={alreadyCompleted}
            onChange={(e) => setForm({ ...form, panNumber: e.target.value.toUpperCase() })}
          />
        </Grid>

        <Grid item xs={6}>
          <TextField
            fullWidth
            label="Aadhaar Number"
            value={form.aadhaarNumber}
            disabled={alreadyCompleted}
            onChange={(e) => setForm({ ...form, aadhaarNumber: e.target.value })}
          />
        </Grid>

        <Grid item xs={6}>
          <TextField
            type="date"
            label="Date of Birth"
            fullWidth
            disabled={alreadyCompleted}
            InputLabelProps={{ shrink: true }}
            value={form.dateOfBirth}
            onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })}
          />
        </Grid>

        {/* Buttons */}
        <Grid item xs={12}>
          <Box sx={{ display: "flex", justifyContent: "space-between", mt: 3 }}>
            {!alreadyCompleted && (
              <Button variant="outlined" onClick={saveBasicKyc} disabled={saving}>
                {saving ? "Saving..." : "Save"}
              </Button>
            )}

            {/* Always show Next */}
            {/* <Button
              variant="contained"
              onClick={handleNextClick}
              disabled={saving}
            >
              Next
            </Button> */}
          </Box>
        </Grid>
      </Grid>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={3000}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
      >
        <Alert severity={snackbar.severity}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Paper>
  );
}