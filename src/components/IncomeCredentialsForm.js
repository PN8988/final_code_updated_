import React, { useEffect, useState } from "react";
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  IconButton,
  InputAdornment,
  Snackbar,
  Alert,
  Divider,
  Stack
} from "@mui/material";
import {
  Visibility,
  VisibilityOff,
  Lock,
  Badge,
  Delete
} from "@mui/icons-material";
import axios from "axios";
import { useClientKyc } from "../Context/ClientKycContext";

const API_BASE = "http://localhost:8080/api/income-credentials";

const panRegex = /^[A-Z]{5}[0-9]{4}[A-Z]{1}$/;

export default function IncomeCredentialsForm({ onSave }) {
  const { client } = useClientKyc();

  const panNumber = client?.panNumber || "";

  // ================= STATE =================
  const [form, setForm] = useState({
    incomeId: null,
    incomeCredentialId: panNumber,
    incomeCredentialPassword: ""
  });

  const [alreadySaved, setAlreadySaved] = useState(false);
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState({});

  const [snackbar, setSnackbar] = useState({
    open: false,
    message: "",
    severity: "success"
  });

  // ================= AUTO FILL PAN =================
  useEffect(() => {
    if (panNumber) {
      setForm((prev) => ({
        ...prev,
        incomeCredentialId: panNumber
      }));
    }
  }, [panNumber]);

  // ================= FETCH EXISTING (GET BY PAN) =================
  useEffect(() => {
    if (!panNumber) return;

    axios
      .get(`${API_BASE}/pan/${panNumber}`)
      .then((res) => {
        if (res.data?.data) {
          const data = res.data.data;

          setForm({
            incomeId: data.incomeId,
            incomeCredentialId: data.incomeCredentialId,
            incomeCredentialPassword: data.incomeCredentialPassword || ""
          });

          setAlreadySaved(true);
        }
      })
      .catch(() => setAlreadySaved(false));
  }, [panNumber]);

  // ================= VALIDATION =================
  const validate = () => {
    const newErrors = {};

    if (!panRegex.test(form.incomeCredentialId)) {
      newErrors.incomeCredentialId = "Invalid PAN format";
    }

    if (!form.incomeCredentialPassword) {
      newErrors.incomeCredentialPassword = "Password required";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  // ================= CREATE / UPDATE =================
  const handleSaveOrUpdate = async () => {
    if (!validate()) return;

    const payload = {
      incomeCredentialId: form.incomeCredentialId,
      incomeCredentialPassword: form.incomeCredentialPassword
    };

    try {
      setLoading(true);

      // ===== UPDATE =====
      if (alreadySaved && form.incomeId) {
        await axios.put(`${API_BASE}/${form.incomeId}`, payload);

        setSnackbar({
          open: true,
          message: "Income credentials updated successfully",
          severity: "success"
        });
      }

      // ===== CREATE =====
      else {
        const res = await axios.post(API_BASE, payload);

        if (res.data?.data) {
          setForm((prev) => ({
            ...prev,
            incomeId: res.data.data.incomeId
          }));
        }

        setAlreadySaved(true);

        setSnackbar({
          open: true,
          message: "Income credentials saved successfully",
          severity: "success"
        });
      }

      // move stepper next
      setTimeout(() => {
        onSave?.({ incomeCompleted: true, moveNext: true });
      }, 800);

    } catch (err) {
      console.log("ERROR →", err.response?.data);

      setSnackbar({
        open: true,
        message: err.response?.data?.message || "Operation failed",
        severity: "error"
      });
    } finally {
      setLoading(false);
    }
  };

  // ================= DELETE (BY PAN) =================
  const handleDelete = async () => {
    if (!panNumber) return;

    try {
      setLoading(true);

      await axios.delete(`${API_BASE}/pan/${panNumber}`);

      setForm({
        incomeId: null,
        incomeCredentialId: panNumber,
        incomeCredentialPassword: ""
      });

      setAlreadySaved(false);

      setSnackbar({
        open: true,
        message: "Income credentials deleted successfully",
        severity: "success"
      });

    } catch {
      setSnackbar({
        open: true,
        message: "Delete failed",
        severity: "error"
      });
    } finally {
      setLoading(false);
    }
  };

  // ================= UI =================
  return (
    <Box display="flex" justifyContent="center" mt={5}>
      <Card sx={{ width: 420, borderRadius: 3, boxShadow: 4 }}>
        <CardContent>
          <Typography variant="h6" fontWeight={600}>
            Income Credentials
          </Typography>

          <Typography variant="body2" color="text.secondary" mb={2}>
            Enter Income Tax login details
          </Typography>

          {alreadySaved && (
            <>
              <Alert severity="success" sx={{ mb: 2 }}>
                Income credentials already added
              </Alert>
              <Divider sx={{ mb: 2 }} />
            </>
          )}

          {/* PAN */}
          <TextField
            fullWidth
            label="Income ID (PAN)"
            value={form.incomeCredentialId}
            margin="normal"
            InputProps={{
              readOnly: true,
              startAdornment: (
                <InputAdornment position="start">
                  <Badge fontSize="small" />
                </InputAdornment>
              )
            }}
          />

          {/* PASSWORD */}
          <TextField
            fullWidth
            label="Password"
            type={showPassword ? "text" : "password"}
            value={form.incomeCredentialPassword}
            onChange={(e) =>
              setForm({
                ...form,
                incomeCredentialPassword: e.target.value
              })
            }
            error={!!errors.incomeCredentialPassword}
            helperText={errors.incomeCredentialPassword}
            margin="normal"
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Lock fontSize="small" />
                </InputAdornment>
              ),
              endAdornment: (
                <InputAdornment position="end">
                  <IconButton onClick={() => setShowPassword(!showPassword)}>
                    {showPassword ? <VisibilityOff /> : <Visibility />}
                  </IconButton>
                </InputAdornment>
              )
            }}
          />

          <Stack direction="row" spacing={2} mt={3}>
            <Button
              fullWidth
              variant="contained"
              onClick={handleSaveOrUpdate}
              disabled={loading}
            >
              {loading
                ? "Processing..."
                : alreadySaved
                ? "Update & Continue"
                : "Save & Continue"}
            </Button>

            {alreadySaved && (
              <Button
                color="error"
                variant="outlined"
                onClick={handleDelete}
                disabled={loading}
                startIcon={<Delete />}
              >
                Delete
              </Button>
            )}
          </Stack>
        </CardContent>
      </Card>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={2500}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
      >
        <Alert severity={snackbar.severity}>{snackbar.message}</Alert>
      </Snackbar>
    </Box>
  );
}