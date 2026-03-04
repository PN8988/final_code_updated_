import React, { useState } from "react";
import { Stepper, Step, StepLabel, Box, Paper, Typography, TextField, Button, Grid } from "@mui/material";

const steps = ["Permanent Client Info", "KYC & Documents", "Investment Profile"];

export default function ClientOnboarding() {
  const [activeStep, setActiveStep] = useState(0);

  const handleNext = () => setActiveStep((prev) => prev + 1);
  const handleBack = () => setActiveStep((prev) => prev - 1);

  return (
    <Box sx={{ width: "90%", mx: "auto", mt: 4 }}>
      <Typography variant="h5" fontWeight="bold" gutterBottom>
        Complete Your Investor Account
      </Typography>
      
      <Stepper activeStep={activeStep} alternativeLabel sx={{ mb: 4 }}>
        {steps.map((label) => (
          <Step key={label}>
            <StepLabel>{label}</StepLabel>
          </Step>
        ))}
      </Stepper>

      <Paper elevation={2} sx={{ p: 4, borderRadius: 3 }}>
        {activeStep === 0 && (
          <Grid container spacing={3}>
            <Grid item xs={12}><Typography variant="h6">Permanent Information</Typography></Grid>
            <Grid item xs={6}><TextField fullWidth label="Full Name (as per PAN)" /></Grid>
            <Grid item xs={6}><TextField fullWidth label="PAN Number" /></Grid>
            <Grid item xs={12}><TextField fullWidth label="Permanent Address" multiline rows={2} /></Grid>
            <Grid item xs={6}><TextField fullWidth label="Aadhar Number" /></Grid>
          </Grid>
        )}

        {activeStep === 1 && (
          <Grid container spacing={3}>
            <Grid item xs={12}><Typography variant="h6">KYC Verification</Typography></Grid>
            <Grid item xs={12}>
              <Button variant="outlined" component="label">
                Upload PAN Copy
                <input type="file" hidden />
              </Button>
            </Grid>
            <Grid item xs={12}>
              <Button variant="outlined" component="label">
                Upload Aadhar Front/Back
                <input type="file" hidden />
              </Button>
            </Grid>
          </Grid>
        )}

        <Box sx={{ display: "flex", justifyContent: "space-between", mt: 5 }}>
          <Button disabled={activeStep === 0} onClick={handleBack}>
            Back
          </Button>
          <Button variant="contained" color="primary" onClick={handleNext}>
            {activeStep === steps.length - 1 ? "Submit Profile" : "Next"}
          </Button>
        </Box>
      </Paper>
    </Box>
  );
}