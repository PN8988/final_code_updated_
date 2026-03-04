import React, { useState, useEffect } from "react";
import {
  Paper,
  Stepper,
  Step,
  StepLabel,
  Box,
  Button,
  Snackbar,
  Alert,
  Typography,
  Grid,
  Card,
  CardContent,
  Avatar,
  CircularProgress,
  Stack,
  IconButton
} from "@mui/material";
import {
  CheckCircle,
  Person,
  Home,
  AccountBalance,
  Visibility,
  VisibilityOff,
  ChevronRight,
  ChevronLeft,
  Storage,
  Download,
  Edit
} from "@mui/icons-material";
import axios from "axios";

import PersonalInfo from "./PersonalInfo";
import AddressComponent from "./AddressComponent";
import IncomeCredentialsForm from "./IncomeCredentialsForm";
import { useNavigate } from "react-router-dom";
import { useClientKyc } from "../Context/ClientKycContext";
import { useContext } from "react";
import { UserContext } from "../Context/UserContext";

/* ============================
   API CONFIG (NEW)
============================ */
const API_BASE = "http://localhost:8080/api/kyc-stepper";

// you can make this dynamic later
//const FINANCIAL_YEAR = "2024-2025";



 

/* ============================
   REUSABLE DETAIL ROW COMPONENT
============================ */
const DetailRow = ({ label, value, isMasked, showMasked, onToggle }) => (
  <Box
    sx={{
      display: "flex",
      justifyContent: "space-between",
      py: 1.2,
      borderBottom: "1px solid #f5f5f5",
      alignItems: "center"
    }}
  >
    <Typography variant="body2" color="text.secondary" fontWeight="500">
      {label}
    </Typography>
    <Box sx={{ display: "flex", alignItems: "center" }}>
      <Typography variant="body2" fontWeight="600" sx={{ mr: 1 }}>
        {isMasked && !showMasked ? "••••••••••••" : value || "—"}
      </Typography>
      {isMasked && (
        <IconButton size="small" onClick={onToggle}>
          {showMasked ? <VisibilityOff fontSize="inherit" /> : <Visibility fontSize="inherit" />}
        </IconButton>
      )}
    </Box>
  </Box>
);

export default function KycStepperForm({  financialYearId }) {
  const { client: clientData, setClient } = useClientKyc();

  const [activeStep, setActiveStep] = useState(0);
  const [resumeStep, setResumeStep] = useState(0);
  //const [kycData, setKycData] = useState(null);

  const [finalSubmitted, setFinalSubmitted] = useState(false);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: "", severity: "success" });
  const [hasSavedData, setHasSavedData] = useState(false);
  const navigate = useNavigate();
const [completedSteps, setCompletedSteps] = useState({
  0: false,
  1: false,
  2: false
});

// after useState
const [kycData, setKycData] = useState({
  basicInfo: null,
  address: null,
  income: null,
  basicInfoCompleted: false,
  addressCompleted: false,
  incomeCompleted: false
});

  const KYC_DRAFT_KEY = "kyc_draft_data";
 const axiosInstance = axios.create({
  baseURL: API_BASE
});

const CREATE_CLIENT_API = "http://localhost:8080/api/kyc-stepper/create-client/pan";
// always send latest financial year
axiosInstance.interceptors.request.use((config) => {
  if (financialYearId) {
    config.headers["X-FINANCIAL-YEAR"] = financialYearId;
  }
  return config;
});

const { user } = useContext(UserContext);
const userId = user?.userId;

  /* UI STATES */
  const [viewMode, setViewMode] = useState(false);
  const [showIncomePassword, setShowIncomePassword] = useState(false);

  const steps = [
    { label: "Personal Info", icon: <Person /> },
    { label: "Address", icon: <Home /> },
    { label: "Income", icon: <AccountBalance /> },
    { label: "Preview", icon: <Visibility /> }
  ];


 const isStepCompleted = (step) => {
  if (!kycData) return false;
  return completedSteps[step] || 
         (step === 0 && kycData?.basicInfoCompleted) ||
         (step === 1 && kycData?.addressCompleted) ||
         (step === 2 && kycData?.incomeCompleted);
};

  const STEP_MAP = { 0: "BASIC", 1: "ADDRESS", 2: "INCOME" };

const handleViewSavedData = async () => {
  try {
    setLoading(true);

    const { data } = await axiosInstance.get(`/preview/user/${userId}`);

    // merge with completion flags from stepper
    const { data: stepper } = await axiosInstance.get(`/stepper/${userId}`);

    setKycData({
  basicInfo: {
    fullName: data.fullName,
    panNumber: data.panNumber,
    aadhaarNumber: data.aadhaarNumber,
    dateOfBirth: data.dateOfBirth
  },
  address: {
    addressLine1: data.addressLine1,
    city: data.city,
    state: data.state,
    pincode: data.pincode
  },
  income: {
    incomeCredentialId: data.incomeCredentialId,
    incomeCredentialPassword: data.incomeCredentialPassword
  },
  basicInfoCompleted: data.basicInfoCompleted,
  addressCompleted: data.addressCompleted,
  incomeCompleted: data.incomeCompleted,
  finalSubmitted: data.finalSubmitted,
  profileStatus: data.profileStatus,
  kycStatus: data.kycStatus
});
console.log("Preview Data:", data);
    setViewMode(true);
    setActiveStep(3);

  } catch (error) {
    setSnackbar({
      open: true,
      message: "Failed to load saved KYC data",
      severity: "error"
    });
  } finally {
    setLoading(false);
  }
};

useEffect(() => {
  if (!user?.userId) return;
  loadKyc();
}, [user?.userId, financialYearId]);

  /* ============================
       LOAD & RESUME KYC
  ============================ */
const loadKyc = async () => {
  if (!userId) return;

  try {
    setLoading(true);

    const { data } = await axiosInstance.get(`/preview/user/${userId}`);

    const mergedData = {
      basicInfo: {
        fullName: data.fullName,
        panNumber: data.panNumber,
        aadhaarNumber: data.aadhaarNumber,
        dateOfBirth: data.dateOfBirth
      },
      address: {
        address1: data.address1,
        address2: data.address2,
        city: data.city,
        district: data.district,
        state: data.state,
        pincode: data.pincode
      },
      income: {
        incomeCredentialId: data.incomeCredentialId,
        incomeCredentialPassword: data.incomeCredentialPassword
      },

      basicInfoCompleted: data.basicInfoCompleted,
      addressCompleted: data.addressCompleted,
      incomeCompleted: data.incomeCompleted,
      finalSubmitted: data.finalSubmitted,
      currentStep: data.currentStep
    };

    setKycData(mergedData);

    // STEP CONTROL
    if (data.finalSubmitted) {
      setFinalSubmitted(true);
      setViewMode(true);
      setActiveStep(3);
    } else {
      setActiveStep(data.currentStep || 0);
    }

  } catch (err) {
    setSnackbar({
      open: true,
      message: "Failed to load KYC data",
      severity: "error"
    });
  } finally {
    setLoading(false);
  }
};

// ✅ sync backend completed steps to local state
useEffect(() => {
  if (!kycData) return;

  setCompletedSteps({
    0: kycData?.basicInfoCompleted || false,
    1: kycData?.addressCompleted || false,
    2: kycData?.incomeCompleted || false
  });

}, [kycData]);

useEffect(() => {
  if (!user?.userId) return;
  loadKyc();
}, [user?.userId, financialYearId]);

  useEffect(() => {
    if (kycData && Object.keys(kycData).length > 0) {
      localStorage.setItem(
        `${KYC_DRAFT_KEY}_${userId}`,
        JSON.stringify({ kycData, activeStep, resumeStep, finalSubmitted })
      );
    }
  }, [kycData, activeStep, resumeStep, finalSubmitted, userId]);

  /* ============================
       HANDLERS
  ============================ */
const handleStepSuccess = async (stepIndex, newData) => {
  // ✅ Skip if already completed
  if (completedSteps[stepIndex]) {
    // just move to next step
    if (stepIndex < 2) setActiveStep(stepIndex + 1);
    else setActiveStep(3);
    return;
  }

  try {
    await axiosInstance.put(`/step/${userId}`, null, {
      params: { step: STEP_MAP[stepIndex] }
    });

    setSnackbar({
      open: true,
      message: "Step saved successfully ✅",
      severity: "success"
    });

    setCompletedSteps(prev => ({
      ...prev,
      [stepIndex]: true
    }));

    setKycData(prev => ({
      ...prev,
      ...newData,
      [`${STEP_MAP[stepIndex].toLowerCase()}Completed`]: true
    }));

    if (stepIndex < 2) setActiveStep(stepIndex + 1);
    else setActiveStep(3);

  } catch (err) {
    if (err.response?.status === 409) {
      // treat as success
      setCompletedSteps(prev => ({
        ...prev,
        [stepIndex]: true
      }));

      setKycData(prev => ({
        ...prev,
        [`${STEP_MAP[stepIndex].toLowerCase()}Completed`]: true
      }));

      if (stepIndex < 2) setActiveStep(stepIndex + 1);
      else setActiveStep(3);

      setSnackbar({
        open: true,
        message: "Step already exists. Moving to next step...",
        severity: "info"
      });

      return;
    }

    setSnackbar({
      open: true,
      message: "Failed to save step",
      severity: "error"
    });
  }
};

  const handleEditStep = (stepIndex) => {
    if (!finalSubmitted) {
      setActiveStep(stepIndex);
      setViewMode(false);
    }
  };

/* ============================
   CREATE CLIENT FROM KYC
============================ */
const handleCreateClient = async () => {
  try {
    setSubmitting(true);

    const panId = kycData?.basicInfo?.panNumber;

    if (!panId) {
      throw new Error("PAN number not found");
    }

    await axios.post(`${CREATE_CLIENT_API}/${panId}`);

    setSnackbar({
      open: true,
      message: "Client created successfully ✅",
      severity: "success"
    });

    navigate("/client-list", { state: { refresh: true } });

  } catch (err) {
    setSnackbar({
      open: true,
      message: err.response?.data || "Failed to create client",
      severity: "error"
    });
  } finally {
    setSubmitting(false);
  }
};

const handleFinalSubmit = async () => {
  try {
    setSubmitting(true);

    // 1️⃣ Validate completion from backend
    const { data: preview } = await axiosInstance.get(`/preview/${userId}`)

    if (!preview.basicInfoCompleted || !preview.addressCompleted || !preview.incomeCompleted) {
      throw new Error("KYC_INCOMPLETE");
    }

    // 2️⃣ Final submit (NO payload change)
   await axiosInstance.post(`/final-submit/${userId}`);


    // 3️⃣ Reload preview
    await loadKyc();

    // 4️⃣ Lock UI in preview mode
    setFinalSubmitted(true);
    setViewMode(true);
    setActiveStep(3);
console.log("Full Preview Response:", preview);
    // 5️⃣ Success message
    setSnackbar({
      open: true,
      message: "KYC submitted successfully ✅",
      severity: "success"
    });

  } catch (err) {
    let msg = "Final submission failed";

    if (err.message === "KYC_INCOMPLETE") {
      msg = "Please complete all KYC steps before final submit";
    } else if (err.response?.status === 409) {
  msg = "KYC already submitted";

  // ⭐ IMPORTANT FIX
  setFinalSubmitted(true);
  setViewMode(true);
  setActiveStep(3);
}

    setSnackbar({ open: true, message: msg, severity: "error" });
  } finally {
    setSubmitting(false); // ✅ FIXED
  }
};



const handleBack = () => {
  if (activeStep > 0) setActiveStep(prev => prev - 1);
};

const handleNext = () => {
  if (activeStep < 3) setActiveStep(prev => prev + 1);
};

 if (!user)
  return (
    <Box sx={{ display: "flex", justifyContent: "center", mt: 6 }}>
      <CircularProgress />
    </Box>
  );

if (loading)
  return (
    <Box sx={{ display: "flex", justifyContent: "center", mt: 6 }}>
      <CircularProgress />
    </Box>
  );
   
  const isAllStepsCompleted =
  kycData?.basicInfoCompleted && kycData?.addressCompleted && kycData?.incomeCompleted;

  return (
    <Box sx={{ maxWidth: 1100, mx: "auto", mt: 4, px: 2, pb: 8 }}>

      {/* ⭐ USER PROFILE HEADER */}
{user && (
  <Paper
    elevation={0}
    sx={{
      p: 3,
      mb: 4,
      borderRadius: 4,
      background: "linear-gradient(135deg,#1976d2,#42a5f5)",
      color: "white",
      display: "flex",
      alignItems: "center",
      gap: 3,
    }}
  >
    <Avatar
      sx={{
        width: 60,
        height: 60,
        bgcolor: "white",
        color: "#1976d2",
        fontWeight: 700,
        fontSize: 24,
      }}
    >
      {user.fullName?.charAt(0)}
    </Avatar>

    <Box>
     
      <Typography variant="h6" fontWeight={700}>
        {user.fullName}
      </Typography>

      <Typography variant="body2" sx={{ opacity: 0.9 }}>
        {user.email}
      </Typography>

      <Typography variant="body2" sx={{ opacity: 0.9 }}>
        {user.mobileNumber}
      </Typography>
    </Box>
  </Paper>
  
)}
    
   
      <Grid container spacing={4}>
        <Grid item xs={12} md={4} className="no-print">
          <Typography variant="h5" fontWeight={800} mb={3}>
            Verification Progress
          </Typography>

          <Button
            variant="outlined"
            fullWidth
            disabled={!hasSavedData}
            startIcon={viewMode ? <ChevronLeft /> : <Storage />}
           onClick={() => {
  if (!viewMode) {
    handleViewSavedData();
  } else {
    setViewMode(false);
  }
}}
            sx={{ mb: 4, borderRadius: 2, textTransform: "none", fontWeight: 600 }}
          >
            {viewMode ? "Back to Form" : "View Saved Data"}
          </Button>

       <Stepper activeStep={viewMode ? 3 : activeStep} orientation="vertical">
  {steps.map((s, idx) => {
    const isCompleted =
      finalSubmitted ||
      (idx === 0 && kycData?.basicInfoCompleted) ||
      (idx === 1 && kycData.addressCompleted) ||
      (idx === 2 && kycData.incomeCompleted);

    return (
      <Step key={s.label} completed={isCompleted}>
        <StepLabel
          StepIconComponent={() => (
            <Avatar
              sx={{
                width: 32,
                height: 32,
                bgcolor: isCompleted
                  ? "success.main"
                  : activeStep === idx
                  ? "primary.main"
                  : "grey.300"
              }}
            >
              {isCompleted ? <CheckCircle fontSize="small" /> : s.icon}
            </Avatar>
          )}
        >
          <Typography
            onClick={() =>
              !finalSubmitted && isCompleted && setActiveStep(idx)
            }
            sx={{
              cursor: !finalSubmitted && isCompleted ? "pointer" : "default"
            }}
          >
            {s.label}
          </Typography>
        </StepLabel>
      </Step>
    );
  })}
</Stepper>

        </Grid>

        <Grid item xs={12} md={8}>
         <Paper id="kyc-print-section" sx={{ p: 4, borderRadius: 4 }}>
          {/* ✅ SHOW AFTER FINAL SUBMIT */}


          {/* ===========================
   PREVIEW MODE
=========================== */}
{viewMode && (
  <Box>

    <Typography variant="h6" fontWeight={700} mb={3}>
      KYC Details Preview
    </Typography>

    {/* Personal Info */}
    <Card sx={{ mb: 3, borderRadius: 3 }}>
      <CardContent>
        <Typography fontWeight={700} mb={2}>Personal Information</Typography>

        <DetailRow label="Full Name" value={kycData?.basicInfo?.fullName} />
        <DetailRow label="PAN Number" value={kycData?.basicInfo?.panNumber} />
        <DetailRow 
          label="Aadhaar Number" 
          value={kycData?.basicInfo?.aadhaarNumber}
          
        />
        <DetailRow label="Date of Birth" value={kycData?.basicInfo?.dateOfBirth} />

        {!finalSubmitted && (
          <Button size="small" startIcon={<Edit />} onClick={() => handleEditStep(0)}>
            Edit
          </Button>
        )}
      </CardContent>
    </Card>

    {/* Address */}
    <Card sx={{ mb: 3, borderRadius: 3 }}>
      <CardContent>
        <Typography fontWeight={700} mb={2}>Address Details</Typography>

        <DetailRow label="Address Line 1" value={kycData?.address?.address1} />
         <DetailRow label="Address Line 2" value={kycData?.address?.address2} />
        <DetailRow label="City" value={kycData?.address?.city} />
         <DetailRow label="District" value={kycData?.address?.district} />
        <DetailRow label="State" value={kycData?.address?.state} />
        <DetailRow label="Pincode" value={kycData?.address?.pincode} />

        {!finalSubmitted && (
          <Button size="small" startIcon={<Edit />} onClick={() => handleEditStep(1)}>
            Edit
          </Button>
        )}
      </CardContent>
    </Card>

    {/* Income */}
    <Card sx={{ mb: 3, borderRadius: 3 }}>
      <CardContent>
        <Typography fontWeight={700} mb={2}>Income Details</Typography>

        <DetailRow label="Income Credential Id" value={kycData?.income?.incomeCredentialId} />
        {/* <DetailRow label="Annual Income" value={kycData?.income?.annualIncome} /> */}
        <DetailRow 
          label="Income Password"
         value={kycData?.income?.incomeCredentialPassword}
          isMasked
          showMasked={showIncomePassword}
          onToggle={() => setShowIncomePassword(!showIncomePassword)}
        />

        {!finalSubmitted && (
          <Button size="small" startIcon={<Edit />} onClick={() => handleEditStep(2)}>
            Edit
          </Button>
        )}
      </CardContent>
    </Card>

    {!finalSubmitted && (
      <Box textAlign="center" mt={3}>
        <Button
          variant="contained"
          color="primary"
          size="large"
          onClick={handleFinalSubmit}
          disabled={!isAllStepsCompleted || submitting}
        >
          Final Submit
        </Button>
      </Box>
    )}
  </Box>
)}

{/* ===========================
   FORM MODE
=========================== */}

{finalSubmitted && (
  <Box sx={{ textAlign: "center", mb: 3 }}>
    <Typography variant="h6" color="success.main" fontWeight={700} mb={2}>
      KYC Submitted Successfully
    </Typography>

    <Button
      variant="contained"
      color="success"
      size="large"
      onClick={handleCreateClient}
      disabled={submitting}
    >
      {submitting ? "Creating Client..." : "Create Client"}
    </Button>
  </Box>
)}
  {!viewMode && !finalSubmitted && (



    <>
  {activeStep === 0 && (
  <PersonalInfo
    userId={userId}
    initialData={kycData.basicInfo}
    onSuccess={(d) => handleStepSuccess(0, d)}
  />
)}

{activeStep === 1 && (
  <AddressComponent
    userId={userId}
    initialData={kycData.address}
    onSuccess={(d) => handleStepSuccess(1, d)}
  />
)}

{activeStep === 2 && (
  <IncomeCredentialsForm
    userId={userId}
    initialData={kycData.income}
    onSave={(d) => handleStepSuccess(2, d)}
  />
)}

      {/* Navigation Buttons */}
      <Box sx={{ mt: 4, display: "flex", justifyContent: "space-between" }} className="no-print">
        <Button
          variant="outlined"
          startIcon={<ChevronLeft />}
          onClick={handleBack}
          disabled={activeStep === 0}
        >
          Previous
        </Button>

        {/* <Button
          variant="contained"
          endIcon={<ChevronRight />}
          onClick={() => {
            // ✅ Only allow Next if current step is saved
            if (isStepCompleted(activeStep)) {
              handleNext();
            } else {
              setSnackbar({
                open: true,
                message: "Please save the current step before proceeding",
                severity: "warning",
              });
            }
          }}
        >
          Next
        </Button> */}

  <Button
  variant="contained"
  endIcon={<ChevronRight />}
  onClick={() => {
    if (!isStepCompleted(activeStep)) {
      setSnackbar({
        open: true,
        message: "You haven't saved this step yet",
        severity: "warning",
      });
    }
    handleNext(); // still move to next step
  }}
>
  Next
</Button>
      </Box>
    </>
  )}
</Paper>
        </Grid>
      </Grid>

      <style>
        {`
          @media print {
            .no-print { display: none !important; }
            #kyc-print-section { box-shadow: none !important; border: none !important; width: 100% !important; padding: 0 !important; }
            body { background: white !important; }
          }
        `}
      </style>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={4000}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
      >
        <Alert severity={snackbar.severity} variant="filled" sx={{ width: "100%", borderRadius: 2, fontWeight: 600 }}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
}
