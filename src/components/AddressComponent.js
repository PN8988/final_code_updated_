import React, { useEffect, useState } from "react";
import {
  Box,
  Button,
  TextField,
  Grid,
  Typography,
  Snackbar,
  Alert
} from "@mui/material";
import axios from "axios";

const API_BASE = "http://localhost:8080/api/address";

export default function AddressComponent({ userId, onSuccess }) {
  const [form, setForm] = useState({
    address1: "",
    address2: "",
    city: "",
    district: "",
    state: "",
    pincode: ""
  });

  const [loading, setLoading] = useState(false);
  const [isUpdate, setIsUpdate] = useState(false);
  const [message, setMessage] = useState("");
  const [open, setOpen] = useState(false);

  // ================= LOAD ADDRESS =================
  useEffect(() => {
    if (!userId) return;

    axios
      .get(`${API_BASE}/${userId}`)
      .then((res) => {
        if (res.data && res.data.length > 0) {
          const data = res.data[0];

          setForm({
            address1: data.address1 || "",
            address2: data.address2 || "",
            city: data.city || "",
            district: data.district || "",
            state: data.state || "",
            pincode: data.pincode || ""
          });

          setIsUpdate(true);
        }
      })
      .catch(() => {
        setIsUpdate(false);
      });
  }, [userId]);

  // ================= HANDLE CHANGE =================
  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  // ================= SAVE / UPDATE =================
  const handleSubmit = async () => {
    try {
      setLoading(true);

      const payload = { userId, ...form };
      let res;

      if (isUpdate) {
        res = await axios.put(`${API_BASE}/update/${userId}`, payload);
        setMessage("Address already saved. Moving to next step...");
      } else {
        res = await axios.post(`${API_BASE}/save`, payload);
        setMessage("Address saved successfully!");
      }

      setOpen(true);

      // wait 1 sec then move next step
      setTimeout(() => {
        onSuccess({
          ...res.data,
          addressCompleted: true
        });
      }, 1000);

    } catch (err) {
      console.error("Address save failed:", err);
      setMessage("Failed to save address");
      setOpen(true);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box>
      <Typography variant="h6" mb={2}>
        Address Details
      </Typography>

      <Grid container spacing={2}>
        <Grid item xs={12}>
          <TextField fullWidth label="Street Address 1" name="address1" value={form.address1} onChange={handleChange} />
        </Grid>

        <Grid item xs={12}>
          <TextField fullWidth label="Street Address 2" name="address2" value={form.address2} onChange={handleChange} />
        </Grid>

        <Grid item xs={6}>
          <TextField fullWidth label="City" name="city" value={form.city} onChange={handleChange} />
        </Grid>

        <Grid item xs={6}>
          <TextField fullWidth label="District" name="district" value={form.district} onChange={handleChange} />
        </Grid>

        <Grid item xs={6}>
          <TextField fullWidth label="State" name="state" value={form.state} onChange={handleChange} />
        </Grid>

        <Grid item xs={6}>
          <TextField fullWidth label="Pincode" name="pincode" value={form.pincode} onChange={handleChange} />
        </Grid>
      </Grid>

      <Button variant="contained" sx={{ mt: 3 }} onClick={handleSubmit} disabled={loading}>
        {loading ? "Saving..." : "Save & Continue"}
      </Button>

      {/* SUCCESS MESSAGE */}
      <Snackbar open={open} autoHideDuration={2000} onClose={() => setOpen(false)}>
        <Alert severity="success">{message}</Alert>
      </Snackbar>
    </Box>
  );
}