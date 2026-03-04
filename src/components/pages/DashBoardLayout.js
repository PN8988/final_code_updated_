// import React, { useEffect, useState } from "react";
// import { Box, Drawer, AppBar, Toolbar, Typography, CircularProgress, List, ListItem, ListItemText, ListItemIcon } from "@mui/material";
// import { Outlet, useNavigate } from "react-router-dom";
// import AccountBalanceIcon from '@mui/icons-material/AccountBalance';
// import PersonIcon from '@mui/icons-material/Person';
// import { bootstrapUser } from "../../hooks/useBootstrapUser"; // Fix this path if needed!

// const drawerWidth = 240;

// export default function DashBoardLayout() {
//   const [loading, setLoading] = useState(true);
//   const navigate = useNavigate();

//   useEffect(() => {
//     const initializeClient = async () => {
//       try {
//         const user = JSON.parse(localStorage.getItem("authenticatedUser"));
//         if (!user) {
//           navigate("/login");
//           return;
//         }

//         // Run the background creation logic here
//         await bootstrapUser(user.userId);
        
//         // Done! Reveal the Profile/Content
//         setLoading(false);
//       } catch (err) {
//         console.error("Init Error", err);
//         // If it fails, maybe the session expired
//         navigate("/login");
//       }
//     };

//     initializeClient();
//   }, [navigate]);

//   return (
//     <Box sx={{ display: 'flex' }}>
//       {/* <AppBar position="fixed" sx={{ zIndex: (theme) => theme.zIndex.drawer + 1 }}>
//         <Toolbar>
//           <Typography variant="h6">Investment Management Portal</Typography>
//         </Toolbar>
//       </AppBar> */}

//       <Drawer
//         variant="permanent"
//         sx={{
//           width: drawerWidth,
//           [`& .MuiDrawer-paper`]: { width: drawerWidth, boxSizing: 'border-box' },
//         }}
//       >
//         <Toolbar />
//         <List sx={{ mt: 2 }}>
//           <ListItem button>
//             <ListItemIcon><AccountBalanceIcon /></ListItemIcon>
//             <ListItemText primary="Portfolio" />
//           </ListItem>
//           <ListItem button>
//             <ListItemIcon><PersonIcon /></ListItemIcon>
//             <ListItemText primary="Profile" />
//           </ListItem>
//         </List>
//       </Drawer>

//       <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
//         <Toolbar />
//         {loading ? (
//           <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', mt: 10 }}>
//             <CircularProgress size={50} />
//             <Typography sx={{ mt: 2 }}>Preparing your investment dashboard...</Typography>
//           </Box>
//         ) : (
//           <Outlet /> /* This is where the profile page appears */
//         )}
//       </Box>
//     </Box>
//   );
// }
import React, { useEffect, useState } from "react";
import { 
  Box, Stepper, Step, StepLabel, Typography, Paper, 
  Button, TextField, CircularProgress, Divider, Grid, Alert 
} from "@mui/material";
import { useNavigate, Outlet } from "react-router-dom";
import axios from "axios";

// Step labels matching your backend flow
const steps = ["KYC Details", "Client Master", "Investment Profile"];

export default function DashboardLayout() {
  const navigate = useNavigate();
  const [activeStep, setActiveStep] = useState(0);
  const [loading, setLoading] = useState(true);
  const [user, setUser] = useState(null);
  const [isFullyOnboarded, setIsFullyOnboarded] = useState(false);

  // Form state for all phases
  const [formData, setFormData] = useState({
    panNumber: "", aadharNumber: "", address: "", 
    income: "", riskAppetite: "", fullName: ""
  });

  useEffect(() => {
    const checkOnboardingStatus = async () => {
      try {
        const storedUser = JSON.parse(localStorage.getItem("authenticatedUser"));
        if (!storedUser) return navigate("/login");
        setUser(storedUser);

        // Fetch current state from backend
        const res = await axios.get(`http://localhost:8080/api/clients/status/${storedUser.userId}`);
        const { kycDone, clientMasterDone, profileDone } = res.data;

        // Determine current UI step based on backend flags
        if (!kycDone) setActiveStep(0);
        else if (!clientMasterDone) setActiveStep(1);
        else if (!profileDone) setActiveStep(2);
        else setIsFullyOnboarded(true);

      } catch (err) {
        console.error("Status check failed", err);
      } finally {
        setLoading(false);
      }
    };
    checkOnboardingStatus();
  }, [navigate]);

  const handleNextStep = async () => {
    setLoading(true);
    try {
      // Endpoint changes based on current activeStep
      const endpoints = ["/api/kyc/update", "/api/clients/master", "/api/client-profiles/finalize"];
      await axios.post(`http://localhost:8080${endpoints[activeStep]}`, {
        userId: user.userId,
        ...formData
      });

      if (activeStep === steps.length - 1) {
        setIsFullyOnboarded(true);
      } else {
        setActiveStep((prev) => prev + 1);
      }
    } catch (err) {
      alert("Error saving data. Please check your inputs.");
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <Box sx={{ display: 'flex', justifyContent: 'center', mt: 10 }}><CircularProgress /></Box>;

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: '#f8f9fa' }}>
      {/* Conditionally Render Onboarding vs Dashboard */}
      {!isFullyOnboarded ? (
        <Box sx={{ width: '100%', p: 5 }}>
          <Paper elevation={0} sx={{ p: 4, maxWidth: 800, mx: 'auto', borderRadius: 4, border: '1px solid #e0e0e0' }}>
            <Typography variant="h5" fontWeight="bold" textAlign="center" gutterBottom>
              Complete Your Investor Journey
            </Typography>
            
            <Stepper activeStep={activeStep} alternativeLabel sx={{ my: 4 }}>
              {steps.map((label) => (
                <Step key={label}><StepLabel>{label}</StepLabel></Step>
              ))}
            </Stepper>

            <Divider sx={{ mb: 4 }} />

            {/* Step 1: KYC */}
            {activeStep === 0 && (
              <Grid container spacing={3}>
                <Grid item xs={12}><Typography variant="h6">Step 1: Identity Verification</Typography></Grid>
                <Grid item xs={6}><TextField fullWidth label="PAN Number" onChange={(e) => setFormData({...formData, panNumber: e.target.value})} /></Grid>
                <Grid item xs={6}><TextField fullWidth label="Aadhar Number" onChange={(e) => setFormData({...formData, aadharNumber: e.target.value})} /></Grid>
              </Grid>
            )}

            {/* Step 2: Client Master */}
            {activeStep === 1 && (
              <Grid container spacing={3}>
                <Grid item xs={12}><Typography variant="h6">Step 2: Client Master Creation</Typography></Grid>
                <Grid item xs={12}><TextField fullWidth label="Permanent Address" multiline rows={2} onChange={(e) => setFormData({...formData, address: e.target.value})} /></Grid>
              </Grid>
            )}

            {/* Step 3: Profile Details */}
            {activeStep === 2 && (
              <Grid container spacing={3}>
                <Grid item xs={12}><Typography variant="h6">Step 3: Investment Preferences</Typography></Grid>
                <Grid item xs={6}><TextField fullWidth label="Annual Income" onChange={(e) => setFormData({...formData, income: e.target.value})} /></Grid>
                <Grid item xs={6}><TextField fullWidth label="Risk Appetite" onChange={(e) => setFormData({...formData, riskAppetite: e.target.value})} /></Grid>
              </Grid>
            )}

            <Box sx={{ mt: 5, display: 'flex', justifyContent: 'flex-end' }}>
              <Button variant="contained" size="large" sx={{ bgcolor: '#1a4332' }} onClick={handleNextStep}>
                {activeStep === steps.length - 1 ? "Finish Setup" : "Continue"}
              </Button>
            </Box>
          </Paper>
        </Box>
      ) : (
        /* The Full Dashboard UI (Sidebar + Outlet) shows only after onboarding */
        <Box sx={{ display: 'flex', width: '100%' }}>
            {/* Sidebar code here */}
            <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
                <Outlet />
            </Box>
        </Box>
      )}
    </Box>
  );
}