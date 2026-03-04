import React, { useState, useEffect } from "react";
import axios from "axios";
import { useNavigate,useParams } from "react-router-dom";
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  TextField,
  Button,
  Divider,
  Alert
} from "@mui/material";
import { useClientKyc } from "../Context/ClientKycContext";

export default function DematForm({ data }) {   // ✅ accept data prop
  const navigate = useNavigate();
  const { client: kycClient } = useClientKyc();
  const { panNumber } = useParams(); // or props

  const [client, setClient] = useState(null);

  const [form, setForm] = useState({
    panNumber: "",
    dematAccountNo: "",
    d_AccountHolderName: "",
    dpId: "",
    dematId: "",
    depository: "",
    brokerName: "",
    website: "",
    loginId: "",
    password: "",
    supportNo: "",
    registeredMobileNo: "",
    openingDate: "",
    nomineeDetails: "",
  });

  const [errors, setErrors] = useState({});

  /* =========================================================
     ✅ LOAD PAN FROM CLIENT PROFILE (PROP → CONTEXT FALLBACK)
     ========================================================= */
  useEffect(() => {
    const source = data || kycClient;

    console.log("client =", client);
console.log("client.panNumber =", client?.panNumber);
console.log("panNumber (route/prop) =", panNumber);

    if (source?.panNumber) {
      setForm(prev => ({
        ...prev,
        panNumber: source.panNumber,
        d_AccountHolderName: source.fullName || prev.d_AccountHolderName,
        registeredMobileNo: source.mobileNumber || prev.registeredMobileNo
      }));
    }

    if (source?.profileId) {
      setClient({
        profileId: source.profileId,
        clientName: source.fullName,
        mobileNumber: source.mobileNumber,
        emailId: source.email
      });
    }
  }, [data, kycClient]);

  /* ========================================================= */

  const fetchDematMaster = async (dpid) => {
    try {
      const res = await axios.get(
        `http://localhost:8080/api/dematmaster/getByDpid/${dpid}`
      );

      if (res.data) {
        setForm(prev => ({
          ...prev,
          dematId: res.data.dematId,
          depository: res.data.depository || "",
          brokerName: res.data.brokerName || "",
          website: res.data.website || "",
          supportNo: res.data.supportNumber || "",
          openingDate: res.data.openingDate || "",
          nomineeDetails: res.data.nomineeDetails || "",
          loginId: res.data.loginId || "",
          password: res.data.password || "",
        }));
      }
    } catch {}
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));

    if (name === "dpId" && value.length >= 6) {
      fetchDematMaster(value);
    }
  };

  const validate = () => {
    const errs = {};
    if (!form.panNumber) errs.panNumber = "Required";
    if (!form.dematAccountNo) errs.dematAccountNo = "Required";
    if (!form.d_AccountHolderName) errs.d_AccountHolderName = "Required";
    if (!form.dpId) errs.dpId = "Required";
    if (!form.loginId) errs.loginId = "Required";
    if (!form.password) errs.password = "Required";
    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

const handleSubmit = async (e) => {
  e.preventDefault();

  const panNumber = form.panNumber; // ✅ FIXED

  if (!panNumber) {
    alert("PAN number not available");
    return;
  }

  const payload = {
    dpid: form.dpId,                // ✅ dpId (not dpid typo)
    dematAccountNo: form.dematAccountNo,
    accountHolderName: form.d_AccountHolderName,
    nomineeDetails: form.nomineeDetails
  };

  try {
    await axios.post(
      `http://localhost:8080/api/demat/add/${panNumber}`,
      payload
    );
    alert("Demat Saved Successfully!");
  } catch (err) {
    console.error(err);
    alert(err?.response?.data || "Failed to save demat");
  }
};



  return (
    <Box maxWidth="lg" mx="auto" mt={4}>
      <Card>
        <CardContent>

          <Typography variant="h5">Add Demat Account</Typography>
          <Divider sx={{ my: 2 }} />

          {/* ✅ PAN DISPLAY */}
          <TextField
            label="PAN Number"
            value={form.panNumber}
            fullWidth
            margin="normal"
            InputProps={{ readOnly: true }}
            error={!form.panNumber}
            helperText={!form.panNumber ? "PAN will appear after KYC" : ""}
          />

          {/* {client && (
            <Alert severity="info" sx={{ my: 2 }}>
              <strong>{client.clientName}</strong><br />
              {client.emailId} | {client.mobileNumber}
            </Alert>
          )} */}

         


          {/* Client Info */}
          {client && (
            <Alert severity="info" sx={{ my: 2 }}>
              <strong>{client.clientName}</strong><br />
              {client.emailId} | {client.mobileNumber}<br />
              Profile ID: {client.profileId}
            </Alert>
          )}

          <Grid container spacing={2}>
            <Grid item xs={12} md={6}>
              <TextField
                label="Demat Account No"
                name="dematAccountNo"
                value={form.dematAccountNo}
                onChange={handleChange}
                error={!!errors.dematAccountNo}
                helperText={errors.dematAccountNo}
                fullWidth
              />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField
                label="Account Holder Name"
                name="d_AccountHolderName"
                value={form.d_AccountHolderName}
                onChange={handleChange}
                fullWidth
              />
            </Grid>

            <Grid item xs={12} md={4}>
              <TextField
                label="DP ID"
                name="dpId"
                value={form.dpId}
                onChange={handleChange}
                error={!!errors.dpId}
                helperText={errors.dpId}
                fullWidth
              />
            </Grid>

            <Grid item xs={12} md={4}>
              <TextField label="Broker Name" value={form.brokerName} fullWidth InputProps={{ readOnly: true }} />
            </Grid>

            <Grid item xs={12} md={4}>
              <TextField label="Depository" value={form.depository} fullWidth InputProps={{ readOnly: true }} />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField label="Website" value={form.website} fullWidth InputProps={{ readOnly: true }} />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField label="Support Number" value={form.supportNo} fullWidth InputProps={{ readOnly: true }} />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField label="Opening Date" type="date" value={form.openingDate} fullWidth InputLabelProps={{ shrink: true }} InputProps={{ readOnly: true }} />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField label="Registered Mobile No" value={form.registeredMobileNo} fullWidth InputLabelProps= {{readOnly: true}}/>
            </Grid>

            <Grid item xs={12}>
              <TextField
                label="Nominee Details"
                name="nomineeDetails"
                value={form.nomineeDetails}
                onChange={handleChange}
                multiline
                rows={3}
                fullWidth
              />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField
                label="Login ID"
                name="loginId"
                value={form.loginId}
                onChange={handleChange}
                error={!!errors.loginId}
                helperText={errors.loginId}
                fullWidth
              />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField
                label="Password"
                type="password"
                name="password"
                value={form.password}
                onChange={handleChange}
                error={!!errors.password}
                helperText={errors.password}
                fullWidth
              />
            </Grid>
          </Grid>

          <Box mt={4} textAlign="right">
            <Button variant="contained" size="large" onClick={handleSubmit}>
              Save Demat
            </Button>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}
