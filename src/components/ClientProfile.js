// import React, { useState, useEffect, useMemo } from "react";
// import { useLocation } from "react-router-dom";
// import axios from "axios";
// import {
//   Box, Card, CardContent, Typography, Stepper, Step,
//   StepLabel, Button, Snackbar, Alert, Tabs, Tab,
//   Fade, Avatar, useTheme, Menu, MenuItem, ListItemIcon, ListItemText, Paper
// } from "@mui/material";

// // Icons
// import BusinessIcon from "@mui/icons-material/Business"; 
// import DirectionsCarIcon from "@mui/icons-material/DirectionsCar"; 
// import ShowChartIcon from "@mui/icons-material/ShowChart"; 
// import CurrencyBitcoinIcon from "@mui/icons-material/CurrencyBitcoin"; 
// import PersonIcon from "@mui/icons-material/Person";
// import AccountBalanceIcon from "@mui/icons-material/AccountBalance";
// import AccountBalanceWalletIcon from "@mui/icons-material/AccountBalanceWallet";
// import WorkIcon from "@mui/icons-material/Work";
// import HomeIcon from "@mui/icons-material/Home";
// import DescriptionIcon from "@mui/icons-material/Description";
// import MenuBookIcon from "@mui/icons-material/MenuBook";
// import CheckCircleIcon from "@mui/icons-material/CheckCircle";
// import CalendarMonthIcon from "@mui/icons-material/CalendarMonth";

// // Components
// import WelcomeCard from "../components/pages/WelcomeCard";
// import KycStepperForm from "./KycStepperForm";
// import BankForm from "./BankForm";
// import DematForm from "./DematForm";
// import EmployerForm from "./EmployerForm";
// import ResidentialPropAdd from "./ResidentialPropAdd";
// import FinancialRecord from "./FinancialRecord";
// import FinancialYearSelector from "../components/ViewFinancial/FinancialYearSelector";
// import { useClientKyc } from "../Context/ClientKycContext";

// const steps = [
//   "KYC Details", "Bank Accounts", "Demat Accounts",
//   "Employment Info", "Investments",
//   "Financial Records"
// ];





// const stepIcons = [
//   <PersonIcon />, <AccountBalanceIcon />, <AccountBalanceWalletIcon />,
//   <WorkIcon />, <HomeIcon />, <DescriptionIcon />
// ];

// const CustomStepIcon = (props) => {
//   const { completed, icon } = props;
//   return completed ? <CheckCircleIcon sx={{ color: "green" }} /> : icon;
// };

// export default function ClientProfile() {
//   const { client: clientData, setClient } = useClientKyc();
//   const location = useLocation();
//   const theme = useTheme();
//   const [mode, setMode] = useState("CREATE"); 


//   const loginUser = location.state?.user;
//   const loginProfile = location.state?.profile;

//   // --- STATE ---
//   const [financialYearId, setFinancialYearId] = useState(null);
//   const [profileId, setProfileId] = useState(loginProfile?.profileId || null);
//   const [activeStep, setActiveStep] = useState(0);
//   const [completedSteps, setCompletedSteps] = useState({});
//   const [popup, setPopup] = useState({ show: false, message: "", type: "" });
//   const [photoUrl, setPhotoUrl] = useState("");
//   const [showFullProfile, setShowFullProfile] = useState(false);
//   const [anchorEl, setAnchorEl] = useState(null);
//   const [investmentSubStep, setInvestmentSubStep] = useState(0);
//   const [user, setUser] = useState(loginUser || null);


//   // ✅ ALWAYS send Financial Year header to backend
// useEffect(() => {
//   const interceptor = axios.interceptors.request.use((config) => {
//     if (financialYearId) {
//       config.headers["X-FINANCIAL-YEAR"] = financialYearId;
//     }
//     return config;
//   });

//   return () => axios.interceptors.request.eject(interceptor);
// }, [financialYearId]);

//   // --- FETCH CLIENT DATA ---
//   useEffect(() => {
//     if (!clientData?.userId || clientData?.panNumber) return;
//     axios
//      .get(`http://localhost:8080/api/client-profiles/by-user/${clientData.userId}`)
//       .then(res => {
//         setClient(prev => ({
//           ...prev,
//           profileId: res.data.profileId,
//           fullName: res.data.fullName,
//           email: res.data.email,
//           mobileNumber: res.data.mobile,
//           panNumber: res.data.panId,
//           profileStatus: res.data.kycStatus,
//         }));
//         if(res.data.profileId) setProfileId(res.data.profileId);
//       })
//       .catch(console.error);
//   }, [clientData?.userId]);

  

//   useEffect(() => {
//     if (loginUser?.role === "CLIENT") {
//       setClient(prev => ({
//         ...prev,
//         ...loginProfile,
//         userId: loginUser.userId,
//         email: loginUser.email,
//         fullName: loginUser.fullName,
//         mobileNumber: loginUser.mobileNumber,
//         gender: loginUser.gender,
//         panNumber: prev.panNumber || loginProfile?.panNumber || "",
//         profileStatus: loginProfile?.profileStatus || "INCOMPLETE",
//       }));
//     } else {
//       fetch("http://localhost:8080/api/users/me", { credentials: "include" })
//         .then(res => res.json())
//         .then(data => {
//           setClient(prev => ({
//             ...prev,
//             userId: data.userId,
//             email: data.email,
//             fullName: data.fullName,
//             mobileNumber: data.mobileNumber,
//             gender: data.gender,
//             profileStatus: "INCOMPLETE",
//           }));
//           setUser(data);
//         })
//         .catch(err => {
//   if (err.response?.status === 404) {
//     setProfileId(null);
//     setMode("CREATE");
//   } else {
//     console.error(err);
//   }
// });

//     }
//   }, []);

//   useEffect(() => {
//     if (!clientData?.email) return;
//     axios
//       .get(`http://localhost:8080/api/register/photo/${clientData.email}`, { responseType: "blob" })
//       .then((res) => setPhotoUrl(URL.createObjectURL(res.data)))
//       .catch(() => { });
//   }, [clientData?.email]);

// // FETCH PROFILE + DATA WHEN YEAR CHANGES
// useEffect(() => {
//   if (!financialYearId || !clientData?.userId) return;

//   axios
//     .get(`http://localhost:8080/api/clientprofile/by-user-and-year`, {
//       params: {
//         userId: clientData.userId,
//         financialYearId
//       }
//     })
//     .then(res => {
//       if (res.data) {
//         setProfileId(res.data.profileId);
//         setMode("VIEW"); // ← important

//         setClient(prev => ({
//           ...prev,
//           profileId: res.data.profileId,
//           profileStatus: res.data.profileStatus
//         }));

//         setPopup({
//           show: true,
//           message: "Financial year data loaded",
//           type: "success"
//         });
//       }
//     })
//     .catch(() => {
//       setProfileId(null);
//       setMode("CREATE");
//     });

// }, [financialYearId, clientData?.userId]);



//   // --- HANDLERS ---
//   const markStepCompleted = (stepIndex) => {
//     setCompletedSteps((prev) => ({ ...prev, [stepIndex]: true }));
//   };

//  const handleSave = (savedData) => {
//   setClient((prev) => ({ ...prev, ...savedData }));

//   // ✅ force step completion
//   setCompletedSteps((prev) => ({
//     ...prev,
//     [activeStep]: true,
//   }));

//   setPopup({
//     show: true,
//     message: "Saved successfully",
//     type: "success",
//   });
// };

//   const canGoNext = () => {
//     return completedSteps[activeStep] === true;
//   };

//   const handleTabClick = (event, val) => {
//     setActiveStep(val);
//     if (val === 4) setAnchorEl(event.currentTarget);
//   };

//   const handleSubMenuClose = (subIdx) => {
//     setAnchorEl(null);
//     if (typeof subIdx === 'number') {
//       setInvestmentSubStep(subIdx);
//       setActiveStep(4);
//     }
//   };

//   const avatarInitials = useMemo(() => {
//     const name = clientData?.fullName || "";
//     return name ? name.split(" ").map((n) => n[0]).slice(0, 2).join("").toUpperCase() : "CL";
//   }, [clientData]);

//   // --- RENDER LOGIC ---
//   const renderStepContent = (step) => {
//     // If not on KYC (step 0), a Financial Year MUST be selected
//    if (step > 0 && !financialYearId) {
 
//       return (
//         <Box sx={{ p: 4, textAlign: 'center' }}>
//           <CalendarMonthIcon sx={{ fontSize: 60, color: 'text.secondary', mb: 2 }} />
//           <Typography variant="h6" color="error">Please select a Financial Year from the top to proceed.</Typography>
//         </Box>
//       );
//     }
// if (step > 0 && mode === "VIEW") {
//     return (
//       <Box sx={{ p: 4, textAlign: "center" }}>
//         <Typography variant="h6" color="primary">
//           Viewing previous year records (Read Only)
//         </Typography>
//       </Box>
//     );
//   }
//     switch (step) {
//    case 0:
//   return (
//     <KycStepperForm
//       userId={clientData.userId}
//       client={clientData}
//       profileId={profileId}   // can be null (CREATE mode)
//       financialYearId={financialYearId}
//       onSave={handleSave}
//     />
//   );




//       case 1:
//         if (!clientData.panNumber) return <Typography color="error">Please complete Basic KYC first.</Typography>;
//         return<BankForm
//   userId={clientData.userId}
//   client={clientData}
//   financialYearId={financialYearId}
//   mode={mode}
//   onSave={handleSave}
// />
// ;

//       case 2: 
//         return <DematForm data={clientData} profileId={profileId} financialYearId={financialYearId} onSave={handleSave} />;
      
//       case 3: 
//         return <EmployerForm data={clientData} profileId={profileId} financialYearId={financialYearId} onSave={handleSave} />;
      
//       case 4:
//         if (investmentSubStep === 0) {
//           return <ResidentialPropAdd data={clientData} profileId={profileId} financialYearId={financialYearId} onSave={handleSave} skip={() => setActiveStep(5)} />;
//         }
//         return (
//           <Box sx={{ p: 4, textAlign: 'center' }}>
//             <Typography variant="h6">Category content for {["Immovable", "Movable", "Securities", "Virtual"][investmentSubStep]} is coming soon.</Typography>
//             <Button variant="outlined" sx={{ mt: 2 }} onClick={(e) => setAnchorEl(e.currentTarget)}>Change Category</Button>
//           </Box>
//         );

//    case 5:
//   return (
//     <FinancialRecord
//      clientProfileId={profileId}

//       financialYearId={financialYearId}
//       mode={mode}
//       onSave={() => markStepCompleted(5)}
//     />
//   );


//       default: return <Typography>Step not found</Typography>;
//     }
//   };

//   return (
//     <Box sx={{ position: "relative", p: 3, minHeight: "100vh", backgroundImage: "url('/images/buisness.webap')", backgroundRepeat: "no-repeat", backgroundSize: "cover", backgroundPosition: "center", backgroundAttachment: "fixed" }}>
      
//       {/* User Info Header */}
//       <Box sx={{ position: "absolute", top: 20, right: 30, display: "flex", alignItems: "center", gap: 1, backgroundColor: "rgba(255,255,255,0.9)", p: 1.5, borderRadius: 3, boxShadow: 3, cursor: "pointer", zIndex: 10 }} onClick={() => setShowFullProfile(true)}>
//         <Box>
//           <Typography fontSize={13} fontWeight={600}>{clientData?.email || "Email"}</Typography>
//           <Typography fontSize={11}>{clientData?.userId || "UserID/ClientID"}</Typography>
//           {!showFullProfile && <Typography fontSize={11} color="error">Click to complete profile</Typography>}
//         </Box>
//       </Box>

//       <WelcomeCard client={clientData} />

//       {/* NEW: Financial Year Selection Header */}
//       <Paper elevation={3} sx={{ p: 2, my: 3, display: 'flex', alignItems: 'center', gap: 2, backgroundColor: "rgba(255,255,255,0.95)", borderRadius: 2 }}>
//         <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>Select Financial Year:</Typography>
//  <FinancialYearSelector
//   value={financialYearId}
//   onChange={(id, yearLabel, isCurrentYear) => {
//     console.log("Selected FY:", id);   // ✅ add here
//     setFinancialYearId(id);
//   }}
// />


//         {financialYearId && (
//           <Typography variant="caption" sx={{ ml: 'auto', color: 'success.main', fontWeight: 'bold' }}>
//             Records active for FY ID: {financialYearId}
//           </Typography>
//         )}
//       </Paper>

//       {!financialYearId && (
//         <Alert severity="warning" sx={{ mb: 2 }}>Please select a Financial Year to view or edit records.</Alert>
//       )}

//       {showFullProfile && (
//         <>
//           <Avatar src={photoUrl} sx={{ width: 100, height: 100, mt: 2, border: '3px solid white' }}>{!photoUrl && avatarInitials}</Avatar>

//           <Card sx={{ mt: 2, p: 2, backgroundColor: "rgba(255,255,255,0.9)" }}>
//             <Typography><strong>Full Name:</strong> {clientData.fullName}</Typography>
//             <Typography><strong>Email:</strong> {clientData.email}</Typography>
//             <Typography sx={{ fontWeight: 600, color: clientData.panNumber ? "green" : "error.main" }}>
//               <strong>PAN Number:</strong> {clientData.panNumber || "KYC not completed"}
//             </Typography>
//           </Card>

//           <Card sx={{ mb: 2, mt: 2, backgroundColor: "rgba(255, 255, 255, 0.5)", backdropFilter: "blur(5px)" }}>
//             <CardContent sx={{ p: 1 }}>
//               <Tabs
//                 value={activeStep}
//                 onChange={handleTabClick}
//                 variant="scrollable"
//                 sx={{ '& .MuiTab-root': { transition: '0.3s' } }}
//               >
//                 {steps.map((label, idx) => (
//                   <Tab key={label} icon={stepIcons[idx]} iconPosition="start" label={label} />
//                 ))}
//               </Tabs>
//             </CardContent>
//           </Card>

//           <Menu
//             anchorEl={anchorEl}
//             open={Boolean(anchorEl)}
//             onClose={() => handleSubMenuClose()}
//             TransitionComponent={Fade}
//             PaperProps={{ sx: { borderRadius: 2, minWidth: 200 } }}
//           >
//             <MenuItem onClick={() => handleSubMenuClose(0)}><ListItemIcon><BusinessIcon /></ListItemIcon><ListItemText>Immovable Property</ListItemText></MenuItem>
//             <MenuItem onClick={() => handleSubMenuClose(1)}><ListItemIcon><DirectionsCarIcon /></ListItemIcon><ListItemText>Movable Assets</ListItemText></MenuItem>
//             <MenuItem onClick={() => handleSubMenuClose(2)}><ListItemIcon><ShowChartIcon /></ListItemIcon><ListItemText>Securities</ListItemText></MenuItem>
//             <MenuItem onClick={() => handleSubMenuClose(3)}><ListItemIcon><CurrencyBitcoinIcon /></ListItemIcon><ListItemText>Virtual Assets</ListItemText></MenuItem>
//           </Menu>

//           <Stepper activeStep={activeStep} alternativeLabel sx={{ mb: 3 }}>
//             {steps.map((label, index) => (
//               <Step key={label} completed={completedSteps[index]}>
//                 <StepLabel StepIconComponent={(props) => <CustomStepIcon {...props} icon={stepIcons[index]} />}>
//                   {label}
//                 </StepLabel>
//               </Step>
//             ))}
//           </Stepper>

//           {activeStep === 4 && (
//              <Typography variant="h6" sx={{ textAlign: 'center', mb: 2, color: 'primary.main', fontWeight: 'bold' }}>
//                Current Selection: {["Immovable Property", "Movable", "Securities", "Virtual Assets"][investmentSubStep]}
//              </Typography>
//           )}

//           <Fade in key={`${activeStep}-${investmentSubStep}-${financialYearId}`}>
//             <Card sx={{ backgroundColor: "rgba(255,255,255,0.95)", borderRadius: 4 }}>
//               <CardContent sx={{ minHeight: 320 }}>
//                 {renderStepContent(activeStep)}
//               </CardContent>
//             </Card>
//           </Fade>

//           <Box sx={{ display: "flex", justifyContent: "space-between", alignItems: "center", mt: 2 }}>
//             <Button disabled={activeStep === 0} variant="outlined" onClick={() => setActiveStep(s => s - 1)}>Back</Button>
            
//             <Box sx={{ textAlign: 'right' }}>
//               <Button variant="contained" disabled={!canGoNext()} onClick={() => setActiveStep((s) => s + 1)}>
//                 {activeStep === steps.length - 1 ? "Finish" : "Next"}
//               </Button>
//               {!canGoNext() && activeStep < 6 && (
//                 <Typography variant="caption" color="error" display="block" sx={{ mt: 1 }}>
//                   Please save this step to continue
//                 </Typography>
//               )}
//             </Box>
//           </Box>
//         </>
//       )}

//       <Snackbar open={popup.show} autoHideDuration={3000} onClose={() => setPopup({ ...popup, show: false })}>
//         <Alert severity={popup.type}>{popup.message}</Alert>
//       </Snackbar>
//     </Box>
//   );
// }





import React, { useState, useEffect, useMemo, useContext } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import {
  Box, Card, CardContent, Typography, Stepper, Step,
  StepLabel, Button, Snackbar, Alert, Tabs, Tab,
  Fade, Avatar, useTheme, Menu, MenuItem, ListItemIcon, ListItemText, Paper,
  CircularProgress
} from "@mui/material";

// Icons
import BusinessIcon from "@mui/icons-material/Business";
import DirectionsCarIcon from "@mui/icons-material/DirectionsCar";
import ShowChartIcon from "@mui/icons-material/ShowChart";
import CurrencyBitcoinIcon from "@mui/icons-material/CurrencyBitcoin";
import PersonIcon from "@mui/icons-material/Person";
import AccountBalanceIcon from "@mui/icons-material/AccountBalance";
import AccountBalanceWalletIcon from "@mui/icons-material/AccountBalanceWallet";
import WorkIcon from "@mui/icons-material/Work";
import HomeIcon from "@mui/icons-material/Home";
import DescriptionIcon from "@mui/icons-material/Description";
import CheckCircleIcon from "@mui/icons-material/CheckCircle";

// Components
import WelcomeCard from "../components/pages/WelcomeCard";
import KycStepperForm from "./KycStepperForm";
import BankForm from "./BankForm";
import DematForm from "./DematForm";
import EmployerForm from "./EmployerForm";
import ResidentialPropAdd from "./ResidentialPropAdd";
import FinancialRecord from "./FinancialRecord";
import FinancialYearSelector from "../components/ViewFinancial/FinancialYearSelector";
import { useClientKyc } from "../Context/ClientKycContext";
import { UserContext } from "../Context/UserContext";


 const API = "http://localhost:8080/api";

 const KYC_STATUS_CONFIG = {
  APPROVED: {
    label: "Approved",
    severity: "success",
    message: "✅ Your KYC is approved"
  },
  IN_PROGRESS: {
    label: "Under Review",
    severity: "info",
    message: "⏳ Your KYC is under review"
  },
  REJECTED: {
    label: "Rejected",
    severity: "error",
    message: "❌ KYC rejected. Please resubmit."
  },
  PENDING: {
    label: "Pending",
    severity: "warning",
    message: "⚠ Please complete KYC details"
  },
  NOT_STARTED: {
    label: "Not Started",
    severity: "warning",
    message: "KYC not started"
  }
};

const steps = [
  "KYC Details",
  "Bank Accounts",
  "Demat Accounts",
  "Employment Info",
  "Investments",
  "Financial Records"
];

const stepIcons = [
  <PersonIcon />,
  <AccountBalanceIcon />,
  <AccountBalanceWalletIcon />,
  <WorkIcon />,
  <HomeIcon />,
  <DescriptionIcon />
];





const CustomStepIcon = ({ completed, icon }) =>
  completed ? <CheckCircleIcon sx={{ color: "green" }} /> : icon;

export default function ClientProfile() {
  const { client: clientData, setClient } = useClientKyc();
  const location = useLocation();
  const navigate = useNavigate();
  const theme = useTheme();
const [kycStatus, setKycStatus] = useState("NOT_STARTED");
  const loginUser = location.state?.user;

  // --- STATE ---
  const [loading, setLoading] = useState(true);
  const [financialYearId, setFinancialYearId] = useState(null);
  const [profileId, setProfileId] = useState(null);
  const [activeStep, setActiveStep] = useState(0);
  const [completedSteps, setCompletedSteps] = useState({});
  const [popup, setPopup] = useState({ show: false, message: "", type: "" });
  const [photoUrl, setPhotoUrl] = useState("");
  const [anchorEl, setAnchorEl] = useState(null);
  const [investmentSubStep, setInvestmentSubStep] = useState(0);
  const [clientInfo, setClientInfo] = useState(null);
 
  const { user, setUser } = useContext(UserContext);
  /* ---------------- CURRENT STATUS (GLOBAL) ---------------- */
const currentStatus =
  KYC_STATUS_CONFIG[kycStatus] || KYC_STATUS_CONFIG.NOT_STARTED;

  

  

useEffect(() => {
  initializeApp();
  //setUser(currentUser);
}, []);

  useEffect(() => {
  // if coming from navigation → set instantly
  if (location.state?.client) {
    setClient(location.state.client);
  }

  if (location.state?.user) {
    setUser(location.state.user);
  }
}, []);

const navigateToStep = (stepIndex) => {

  if (stepIndex > 0 && !financialYearId) {
    showError("Please select Financial Year first");
    return;
  }

  switch (stepIndex) {
    case 0:
      navigate("/update-kyc", { state: { profileId, user, client: clientData } });
      break;
    case 1:
  navigate("/bank-form", {
    state: {
      profileId,
      financialYearId,
      client: clientData,
      panNumber: clientData?.panNumber   // 👈 ADD THIS
    }
  });
  break;
    case 2:
      navigate("/demat-form", { state: { profileId, financialYearId, client: clientData,panNumber: clientData?.panNumber } });
      break;
    case 3:
      navigate("/employer-form", { state: { profileId, financialYearId, client: clientData, panNumber: clientData?.panNumber } });
      break;
    case 4:
      navigate("/investments", { state: { profileId, financialYearId, client: clientData , panNumber: clientData?.panNumber} });
      break;
    case 5:
      navigate("/financial-records", { state: { profileId, financialYearId, client: clientData, panNumber: clientData?.panNumber } });
      break;
  }
};

const initializeApp = async () => {
  try {
    setLoading(true);

    let currentUser = location.state?.user;

    if (!currentUser) {
      const stored = localStorage.getItem("user");
      if (stored) currentUser = JSON.parse(stored);
    }

    if (!currentUser) {
      const res = await axios.get(
        "http://localhost:8080/api/users/me",
        { withCredentials: true }
      );
      currentUser = res.data;
    }

    if (!currentUser) {
      showError("User not found");
      return;
    }

    // save user
    setUser(currentUser);

    // update context
    setClient(prev => ({
      ...prev,
      userId: currentUser.userId,
      email: currentUser.email,
      fullName: currentUser.fullName,
      mobileNumber: currentUser.mobileNumber,
      gender: currentUser.gender
    }));

    // ⭐ wait for profile load
    await fetchUserProfile(currentUser.userId);

  } catch (err) {
    console.error(err);
    showError("Initialization failed");
  } finally {
    setLoading(false);
  }
};

// fetch name/email/mobile + kyc
/* ---------------- KYC STATUS FETCH (UPDATED) ---------------- */
const fetchUserProfile = async (userId) => {
  try {
    const res = await axios.get(
      `${API}/client-profiles/by-user/${userId}`
    );

    if (res.data) {
      setProfileId(res.data.profileId);
      setKycStatus(res.data.kycStatus || "PENDING");

      // ✅ Store PAN in global client context
      setClient(prev => ({
        ...prev,
        profileId: res.data.profileId,
        panNumber: res.data.panId,   // 👈 IMPORTANT
        profileStatus: res.data.kycStatus
      }));
    }
  } catch (error) {
    if (error.response?.status === 404) {
      setProfileId(null);
    } else {
      console.error(error);
    }
  }
};

  const ensureClient = async (userId) => {
    try {
      await axios.get(`${API}/clients/by-user/${userId}`);
    } catch (err) {
      if (err.response?.status === 404) {
        await axios.post(`${API}/clients`, { userId });
        showSuccess("Client created");
      }
    }
  };

  /* ---------------- PROFILE CHECK ---------------- */
  const ensureProfile = async (userId) => {
    try {
      const res = await axios.get(`${API}/client-profiles/by-user/${userId}`);
      setProfileId(res.data.profileId);

      setClient(prev => ({
        ...prev,
        profileId: res.data.profileId,
        panNumber: res.data.panId,
        profileStatus: res.data.kycStatus
      }));

    } catch (err) {
      if (err.response?.status === 404) {
        const res = await axios.post(`${API}/client-profiles`, { userId });
        setProfileId(res.data.profileId);
        showSuccess("Client profile created");
      }
    }
  };



  /* ---------------- FINANCIAL YEAR HEADER ---------------- */
  useEffect(() => {
    const interceptor = axios.interceptors.request.use(config => {
      if (financialYearId) config.headers["X-FINANCIAL-YEAR"] = financialYearId;
      return config;
    });
    return () => axios.interceptors.request.eject(interceptor);
  }, [financialYearId]);


  /* ---------------- AUTO KYC STATUS CHECK ---------------- */
// useEffect(() => {
//   if (!clientData?.userId || kycStatus === "APPROVED") return;

//   const interval = setInterval(() => {
//     fetchClientKycDetails(clientData.userId);
//   }, 5000);

//   return () => clearInterval(interval);
// }, [clientData?.userId, kycStatus]);

  /* ---------------- PHOTO ---------------- */
  useEffect(() => {
    if (!clientData?.email) return;
    axios
      .get(`${API}/register/photo/${clientData.email}`, { responseType: "blob" })
      .then(res => setPhotoUrl(URL.createObjectURL(res.data)))
      .catch(() => {});
  }, [clientData?.email]);

  /* ---------------- AUTO NAVIGATE TO KYC IF PENDING ---------------- */
useEffect(() => {
  if (!kycStatus) return;

  // if pending or not started → open KYC step
  if (kycStatus === "PENDING" || kycStatus === "NOT_STARTED") {
    setActiveStep(0); // opens KYC stepper
    showError("Please complete KYC details");
  }
}, [kycStatus]);
  /* ---------------- HELPERS ---------------- */
  const markStepCompleted = step =>
    setCompletedSteps(prev => ({ ...prev, [step]: true }));

 const handleSave = data => {
  setClient(prev => ({ ...prev, ...data }));

  // if (activeStep === 0) {
  //   fetchClientKycDetails(clientData.userId);
  // }

  markStepCompleted(activeStep);
  showSuccess("Saved successfully");
};
/* ---------------- STEP CLICK ---------------- */
// When user clicks a step, go there and optionally auto-advance dependent steps
/* ---------------- STEP CLICK ---------------- */
// When user clicks a step, auto-navigate dependent steps
// const handleStepClick = async (index) => {
//   const newCompleted = { ...completedSteps };
  
//   // Mark all previous steps as completed
//   for (let i = 0; i < index; i++) {
//     newCompleted[i] = true;
//   }
//   setCompletedSteps(newCompleted);

//   // Set clicked step as active
//   setActiveStep(index);

//   // Auto-advance if Bank step clicked
//   if (index === 1) {
//     // Wait a tiny delay to ensure BankForm renders
//     await new Promise(r => setTimeout(r, 100));
//     markStepCompleted(1);  // BankForm completed
//     setActiveStep(2);      // Move to Demat
//     markStepCompleted(2);  // DematForm completed
//   }
// };

// ---------------- STEP NAVIGATION HANDLERS ----------------
const handleTabClick = (event, stepIndex) => {
  setActiveStep(stepIndex);
  // Optionally, reset investmentSubStep if moving away from Investments
  if (stepIndex !== 4) setInvestmentSubStep(0);
};

const handleStepClick = (stepIndex) => {
  setActiveStep(stepIndex);
  if (stepIndex !== 4) setInvestmentSubStep(0); // reset if leaving investments
};

/* ---------------- NEXT BUTTON ---------------- */
const handleNext = () => {
  markStepCompleted(activeStep);
  setActiveStep(s => (s < steps.length - 1 ? s + 1 : s));

  // Auto-advance logic:
  // If current step is Bank (1), go to Demat (2) automatically
  if (activeStep === 1) {
    setActiveStep(2); // Move to Demat
    markStepCompleted(2);
  } else if (activeStep === 2) {
    setActiveStep(3); // Move to Employer
    markStepCompleted(3);
  } else {
    // Default: move to next step
    setActiveStep(s => (s < steps.length - 1 ? s + 1 : s));
  }
};

const goToKycStep = () => {
  setActiveStep(0); // keep existing behavior
  navigate("/update-kyc", {
    state: {
      profileId: profileId,
      user: user,
      client: clientData
    }
  });
};

  const showSuccess = msg =>
    setPopup({ show: true, message: msg, type: "success" });

  const showError = msg =>
    setPopup({ show: true, message: msg, type: "error" });

  const avatarInitials = useMemo(() => {
    const name = clientData?.fullName || "";
    return name
      ? name.split(" ").map(n => n[0]).slice(0, 2).join("").toUpperCase()
      : "CL";
  }, [clientData]);

  /* ---------------- STEP RENDER ---------------- */
  const renderStepContent = step => {

    if (kycStatus === "APPROVED") {
  return (
    <Alert severity="success">
      ✅ Your KYC is approved
    </Alert>
  );


}



const currentStatus =
  KYC_STATUS_CONFIG[kycStatus] || KYC_STATUS_CONFIG.NOT_STARTED;
    if (!profileId) {
      return (
        <Alert severity="warning">
          Creating profile... please wait
        </Alert>
      );
    }

    if (step > 0 && !financialYearId) {
      return (
        <Alert severity="warning">
          Select Financial Year to continue
        </Alert>
      );
    }

    switch (step) {
      
     case 0:
      console.log("clientData:", clientData);
console.log("userId:", clientData?.userId);
  if (!clientData?.userId) {
    return <CircularProgress />;
  }

  return (
    <KycStepperForm
  financialYearId={financialYearId}
  panNumber={clientData?.panNumber}
/>
  );
      case 1:
        return (
         <BankForm
  profileId={profileId}
  financialYearId={financialYearId}
  panNumber={clientData?.panNumber}
  onSave={handleSave}
/>
        );

      case 2:
        return (
         <DematForm
  profileId={profileId}
  financialYearId={financialYearId}
  panNumber={clientData?.panNumber}
  onSave={handleSave}
/>
        );

      case 3:
        return (
         <EmployerForm
  profileId={profileId}
  financialYearId={financialYearId}
  panNumber={clientData?.panNumber}
  onSave={handleSave}
/>
        );

      case 4:
        return (
          <ResidentialPropAdd
  profileId={profileId}
  financialYearId={financialYearId}
  panNumber={clientData?.panNumber}
  onSave={handleSave}
/>
        );

      case 5:
        return (
         <FinancialRecord
  clientProfileId={profileId}
  financialYearId={financialYearId}
  panNumber={clientData?.panNumber}
  onSave={() => markStepCompleted(5)}
/>
        );

      default:
        return null;
    }
  };

  /* ---------------- LOADING UI ---------------- */
  if (!clientData?.userId) {
    return (
      <Box sx={{ height: "100vh", display: "flex", justifyContent: "center", alignItems: "center" }}>
        <CircularProgress />
      </Box>
    );
  }

  /* ---------------- MAIN UI ---------------- */
  return (
   <Box sx={{ p: 3 }}>
  <WelcomeCard client={clientData} />
  

  {/* ---------------- CLIENT INFO + KYC STATUS (NEW) ---------------- */}
  <Paper sx={{ p: 3, mt: 2, mb: 3, borderRadius: 3 }}>

     
    <Box sx={{ ml: "auto" }}>
  <Typography variant="subtitle2">KYC Status</Typography>

 <Alert
  severity={currentStatus.severity}
  action={
    (kycStatus === "PENDING" || kycStatus === "NOT_STARTED") && (
      <Button
        color="inherit"
        size="small"
        onClick={goToKycStep}
      >
        Complete Now
      </Button>
    )
  }
>
  {currentStatus.message}

  {(kycStatus === "PENDING" || kycStatus === "NOT_STARTED") && (
    <Typography
      variant="body2"
      sx={{ mt: 1, cursor: "pointer", textDecoration: "underline" }}
      onClick={goToKycStep}
    >
      Please complete KYC of this client
    </Typography>
  )}
</Alert>
 <Box sx={{ mt: 2 }}>
  <Typography variant="body1">
    <strong>PAN Number:</strong> {clientData?.panNumber || "-"}
  </Typography>
</Box>
</Box>
    {/* <Typography variant="h6" sx={{ mb: 2 }}>
      Client Information
    </Typography> */}

    <Box sx={{ display: "flex", alignItems: "center", gap: 3 }}>
     

    </Box>
      {/* Avatar */}
      {/* <Avatar src={photoUrl} sx={{ width: 70, height: 70 }}>
        {!photoUrl && avatarInitials}
      </Avatar> */}

      {/* User Details */}
      {/* <Box>
        <Typography><b>Name:</b> {clientInfo?.fullName || "-"}</Typography>
        <Typography><b>Email:</b> {clientInfo?.email || "-"}</Typography>
         <Typography><b>Mobile:</b> {clientInfo?.mobileNumber || "-"}</Typography>
      </Box> */}

      {/* KYC Status */}
      
  </Paper>

      {/* Financial Year */}
      <Paper sx={{ p: 2, my: 3 }}>
        <Typography>Select Financial Year</Typography>
        <FinancialYearSelector
          value={financialYearId}
          onChange={id => setFinancialYearId(id)}
        />
      </Paper>

      {/* Profile */}
      <Avatar src={photoUrl} sx={{ width: 90, height: 90 }}>
        {!photoUrl && avatarInitials}
      </Avatar>

    {/* Tabs */}
{/* Tabs */}
<Tabs
  value={false} // don't control locally
  variant="scrollable"
  sx={{ '& .MuiTab-root': { transition: '0.3s' } }}
>
  {steps.map((label, idx) => (
    <Tab
      key={label}
      icon={stepIcons[idx]}
      iconPosition="start"
      label={label}
      onClick={() => navigateToStep(idx)} // ← navigate on click
    />
  ))}
</Tabs>

{/* Stepper */}
<Stepper alternativeLabel sx={{ mb: 3 }}>
  {steps.map((label, idx) => (
    <Step
      key={label}
      sx={{ cursor: "pointer" }}
      onClick={() => navigateToStep(idx)} // ← navigate on click
    >
      <StepLabel StepIconComponent={(props) => <CustomStepIcon {...props} icon={stepIcons[idx]} />}>
        {label}
      </StepLabel>
    </Step>
  ))}
</Stepper>

      <Card sx={{ mt: 3 }}>
        <CardContent>
          {renderStepContent(activeStep)}
        </CardContent>
      </Card>

 <Box sx={{ display: "flex", justifyContent: "space-between", mt: 2 }}>
  <Button
    disabled={activeStep === 0}
    onClick={() => setActiveStep(s => s - 1)}
  >
    Back
  </Button>

  <Button variant="contained" onClick={handleNext}>
    Next
  </Button>
</Box>
      <Snackbar
        open={popup.show}
        autoHideDuration={3000}
        onClose={() => setPopup({ ...popup, show: false })}
      >
        <Alert severity={popup.type}>{popup.message}</Alert>
      </Snackbar>
    </Box>
  );
}


