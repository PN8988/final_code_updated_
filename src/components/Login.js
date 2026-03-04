import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import {
  Container, Box, TextField, Button, Typography,
  CircularProgress, Paper, InputAdornment, IconButton,
  Snackbar, Alert, Avatar
} from "@mui/material";
import { Visibility, VisibilityOff, Lock, Email } from "@mui/icons-material";
import { MenuItem } from "@mui/material";

export default function Login() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    email: "",
    password: "",
    role: ""
  });

  const [showPassword, setShowPassword] = useState(false);
  const [popup, setPopup] = useState({ show: false, message: "", type: "" });
  const [loading, setLoading] = useState(false);
  const [profilePhoto, setProfilePhoto] = useState(null);

  const handleChange = (e) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  /* ---------------- LOGIN ---------------- */
  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);

    if (!form.role) {
      setPopup({ show: true, message: "Please select a role", type: "error" });
      setLoading(false);
      return;
    }

    try {
      // ✅ Login API
      const res = await axios.post(
        `http://localhost:8080/api/v1/auth/login`,
        {
          email: form.email,
          password: form.password,
          role: form.role
        },
        { withCredentials: true } // ⭐ session cookie stored in browser
      );

      const { user } = res.data;
      if (!user) throw new Error("Invalid login response");

      // ❌ REMOVED localStorage (secure approach)

      /* ---------------- ROLE BASED NAVIGATION ---------------- */
      if (user.role === "CLIENT") {
        try {
          // check KYC status from backend
          const statusRes = await axios.get(
            "http://localhost:8080/api/client/status",
            { withCredentials: true }
          );

          // ✅ pass user to next page via route state
          if (statusRes.data.kycCompleted) {
            navigate("/view-client-profile", {
              state: { user },
              replace: true
            });
          } else {
            navigate("/kyc-form", {
              state: { user },
              replace: true
            });
          }
        } catch (err) {
          console.error("Status check failed:", err);

          // fallback → go to profile
          navigate("/view-client-profile", {
            state: { user },
            replace: true
          });
        }
      }

      else if (user.role === "ADMIN") {
        navigate("/admin-dashboard", {
          state: { user },
          replace: true
        });
      }

      else if (user.role === "EMPLOYEE") {
        navigate("/employee-dashboard", {
          state: { user },
          replace: true
        });
      }

    } catch (err) {
      console.error("Login error:", err);
      setPopup({
        show: true,
        message: err.response?.data?.message || "Login failed.",
        type: "error"
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container maxWidth="sm" className="vh-100 d-flex justify-content-center align-items-center">
      <Paper elevation={4} sx={{ p: 4, borderRadius: 4, width: "100%" }}>

        {/* Avatar */}
        <Box display="flex" justifyContent="center" mb={2}>
          <Avatar src={profilePhoto || ""} sx={{ width: 80, height: 80 }} />
        </Box>

        <Typography textAlign="center" variant="h5" fontWeight="bold">
          Login
        </Typography>

        <form onSubmit={handleLogin}>

          {/* Email */}
          <TextField
            fullWidth
            label="Email"
            name="email"
            value={form.email}
            onChange={handleChange}
            margin="normal"
            required
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Email />
                </InputAdornment>
              )
            }}
          />

          {/* Password */}
          <TextField
            fullWidth
            label="Password"
            name="password"
            type={showPassword ? "text" : "password"}
            value={form.password}
            onChange={handleChange}
            margin="normal"
            required
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Lock />
                </InputAdornment>
              ),
              endAdornment: (
                <IconButton onClick={() => setShowPassword(!showPassword)}>
                  {showPassword ? <VisibilityOff /> : <Visibility />}
                </IconButton>
              )
            }}
          />

          {/* Role */}
          <TextField
            fullWidth
            select
            label="Role"
            name="role"
            value={form.role}
            onChange={handleChange}
            margin="normal"
            required
          >
            <MenuItem value="CLIENT">Client</MenuItem>
            <MenuItem value="EMPLOYEE">Employee</MenuItem>
            <MenuItem value="ADMIN">Admin</MenuItem>
          </TextField>

          <Button fullWidth variant="contained" type="submit" sx={{ mt: 3 }}>
            {loading ? <CircularProgress size={24} /> : "Login"}
          </Button>
        </form>

        {/* Register + Forgot */}
        <Box textAlign="center" mt={3}>
          <Typography variant="body2">
            Don’t have an account?{" "}
            <span
              style={{
                color: "#1976d2",
                fontWeight: "bold",
                cursor: "pointer"
              }}
              onClick={() => navigate("/register")}
            >
              Register here
            </span>
          </Typography>

          <Typography
            variant="body2"
            sx={{
              mt: 1,
              cursor: "pointer",
              color: "primary.main",
              textDecoration: "underline"
            }}
            onClick={() => navigate("/forgot-password")}
          >
            Forgot Password?
          </Typography>
        </Box>

        <Snackbar
          open={popup.show}
          autoHideDuration={3000}
          onClose={() => setPopup({ ...popup, show: false })}
        >
          <Alert severity={popup.type}>{popup.message}</Alert>
        </Snackbar>
      </Paper>
    </Container>
  );
}