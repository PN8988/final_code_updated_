import React, { useEffect, useState } from "react";
import axios from "axios";
import { Box, CircularProgress, Typography } from "@mui/material";
import { useNavigate } from "react-router-dom";

export default function AppInitializer() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);

  const API = "http://localhost:8080/api";

  useEffect(() => {
    initializeUser();
  }, []);

  const initializeUser = async () => {
    try {
      /* ---------- GET LOGGED USER ---------- */
      const userRes = await axios.get(`${API}/users/me`, {
        withCredentials: true
      });

      const user = userRes.data;

      if (!user) throw new Error("User not found");

      console.log("Logged user:", user);

      /* =====================================================
         ⭐ NORMALIZE ROLE (handles CLIENT + ROLE_CLIENT both)
      ====================================================== */

      const role = user.role?.replace("ROLE_", "");

      console.log("Normalized role:", role);

      /* =====================================================
         ⭐ ROLE BASED FLOW
      ====================================================== */

      /* ---------- ADMIN FLOW ---------- */
      if (role === "ADMIN") {
        navigate("/admin/dashboard", { replace: true });
        return;
      }

      /* ---------- EMPLOYEE FLOW ---------- */
      if (role === "EMPLOYEE") {
        navigate("/employee/dashboard", { replace: true });
        return;
      }

      /* ---------- CLIENT FLOW ---------- */
      if (role === "CLIENT") {

        /* ---------- ENSURE CLIENT ---------- */
        try {
          await axios.get(`${API}/clients/by-user/${user.userId}`, {
            withCredentials: true
          });
        } catch (err) {
          if (err.response?.status === 404) {
            await axios.post(
              `${API}/clients`,
              { userId: user.userId },
              { withCredentials: true }
            );
            console.log("Client created");
          } else {
            throw err;
          }
        }

        /* ---------- ENSURE PROFILE ---------- */
        try {
          await axios.get(`${API}/client-profiles/by-user/${user.userId}`, {
            withCredentials: true
          });
        } catch (err) {
          if (err.response?.status === 404) {
            await axios.post(
              `${API}/client-profiles`,
              { userId: user.userId },
              { withCredentials: true }
            );
            console.log("Profile created");
          } else {
            throw err;
          }
        }

        navigate("/view-client-profile", { replace: true });
        return;
      }

      /* ---------- UNKNOWN ROLE ---------- */
      console.error("Unknown role:", user.role);
      navigate("/unauthorized");

    } catch (err) {
      console.error("Initialization error:", err);

      // Only redirect to login if unauthorized
      if (err.response?.status === 401 || err.response?.status === 403) {
        navigate("/login");
      } else {
        navigate("/error");
      }

    } finally {
      setLoading(false);
    }
  };

  /* ---------- LOADING SCREEN ---------- */
  return (
    <Box
      sx={{
        height: "100vh",
        display: "flex",
        flexDirection: "column",
        justifyContent: "center",
        alignItems: "center"
      }}
    >
      <CircularProgress />
      <Typography mt={2}>
        Initializing user... please wait
      </Typography>
    </Box>
  );
}