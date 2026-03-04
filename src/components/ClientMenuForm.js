
import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  Box,
  Button,
  TextField,
  Typography,
  Grid,
  Tabs,
  Tab,
  Paper,
  Table,
  TableHead,
  TableBody,
  TableRow,
  TableCell,
  CircularProgress,
} from '@mui/material';
import 'bootstrap/dist/css/bootstrap.min.css';
import './ClientMenuForm.css';
import { useClientKyc } from "../Context/ClientKycContext";



const ClientMenuForm = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { client: clientData } = useClientKyc();
 // const { client } = location.state || {};
  const passedAsset = location.state?.asset || null;
  //const matchedClients = location.state?.clients || [];
  const assetMap = location.state?.assetMap || {};
  const { assetList: initialAssetList = [] } = location.state || {};

  // const clientData =
  //   location.state?.client ||
  //   (matchedClients.length > 0 ? matchedClients[0] : {});


  
  const defaultTab = location.state?.defaultTab || '1. Immovable_Investments';
  const tabFromNavigation = location.state?.setActiveTab || defaultTab;
  const updatedAsset = location.state?.updatedAsset;

  const [activeTab, setActiveTab] = useState(tabFromNavigation);
  const [activeSubTab, setActiveSubTab] = useState('1.1 Residential');
  const [filter, setFilter] = useState({ type: '', class: '', panId: '' });
  const [formData, setFormData] = useState({
    clientName: '',
    legalName: '',
    panNumber: '',
    homeState: '',
    mobileNumber: '',
    emailId: '',
    contact: '',
  });
  const [assetList, setAssetList] = useState(initialAssetList);
  const [deletingAssetIds, setDeletingAssetIds] = useState(new Set());
  const [showMainTabs, setShowMainTabs] = useState(false);
  const hasFetchedAssets = useRef(false);

  // 🔹 Merge logic unchanged
  const mergeAssets = (prev, newAssets) => {
    const existingKeys = new Set(prev.map((a) => `${a.assetId}-${a.panNumber}`));
    const merged = [...prev];
    newAssets.forEach((asset) => {
      const key = `${asset.assetId}-${asset.panNumber}`;
      if (!existingKeys.has(key)) {
        merged.push(asset);
        existingKeys.add(key);
      }
    });
    return merged;
  };

  const resolvedPan =
  clientData?.panNumber || clientData?.panNumber|| "";


  // ✅ Fetch client name & PAN from ClientProfile
// useEffect(() => {
//   const pan =
//     clientData?.panId ||
//     clientData?.panNumber ||
//     formData?.panId;

//   if (!pan) return;

//   axios
//     .get(`http://localhost:8080/api/clientprofile/by-pan/${pan}`)
//     .then((res) => {
//       const profile = res.data;

//       setFormData((prev) => ({
//         ...prev,
//         clientName: profile.fullName || prev.clientName,
//         legalName: profile.fullName || prev.legalName,
//         panId: profile.panNumber || prev.panId,
//         emailId: profile.email || prev.emailId,
//         mobileNumber: profile.mobileNumber || prev.mobileNumber,
//       }));
//     })
//     .catch((err) => {
//       console.error("❌ Failed to fetch client profile", err);
//     });
// }, [clientData?.panId]);


// ✅ Fetch client name from ClientProfile if not already present
useEffect(() => {
  // If name already exists, do nothing
  if (formData.clientName || !resolvedPan) return;

  axios
    .get(`http://localhost:8080/api/clientprofile/by-pan/${resolvedPan}`)
    .then((res) => {
      const profile = res.data;

      setFormData((prev) => ({
        ...prev,
        clientName: profile.fullName || prev.clientName,
        legalName: profile.fullName || prev.legalName,
        panNumber: profile.panNumber || prev.panNumber,
        emailId: profile.email || prev.emailId,
        mobileNumber: profile.mobileNumber || prev.mobileNumber,
      }));
    })
    .catch((err) => {
      console.error("❌ Failed to fetch client profile", err);
    });
}, [resolvedPan]);


  // 🔹 Load client data + assets (same logic)
//  useEffect(() => {
//   if (!clientData) return;

//   setFormData(prev => ({
//     ...prev,
//     clientName: clientData.fullName || "",
//     legalName: clientData.fullName || "",
//     panNumber: resolvedPan,
//     emailId: clientData.email || "",
//     mobileNumber: clientData.mobileNumber || "",
//   }));
// }, [clientData, resolvedPan]);


  useEffect(() => {
    if (clientData?.panNumber && !hasFetchedAssets.current) {
      fetchExistingAssets();
      hasFetchedAssets.current = true;
    }
  }, [clientData?.panNumber]);

  const fetchExistingAssets = async () => {
  if (!resolvedPan) return;

  try {
    const res = await axios.get(
      "http://localhost:8080/api/residential/getAssets",
      { params: { panNumber: resolvedPan } }
    );

    setAssetList(prev => mergeAssets(prev, res.data || []));
  } catch (err) {
    console.error("❌ Error fetching assets", err);
  }
};


  const handleDeleteAsset = async (assetId) => {
    if (!assetId) return;
    if (!window.confirm('Are you sure you want to delete this asset?')) return;
    if (deletingAssetIds.has(assetId)) return;

    setDeletingAssetIds((prev) => new Set(prev).add(assetId));
    try {
      await axios.delete('http://localhost:8080/api/residential/deleteAssets', {
        data: { assetId },
      });
      alert('✅ Asset deleted successfully!');
      setAssetList((prev) => prev.filter((asset) => asset.assetId !== assetId));
    } catch (error) {
      console.error('❌ Error deleting asset:', error);
      alert('Failed to delete asset. Please try again.');
    } finally {
      setDeletingAssetIds((prev) => {
        const copy = new Set(prev);
        copy.delete(assetId);
        return copy;
      });
    }
  };

 const filteredAssets = assetList
  .filter(item => item.panNumber === resolvedPan)
  .filter(
    item =>
      (!filter.panId || item.panId?.toLowerCase().includes(filter.panNumber.toLowerCase())) &&
      (!filter.type || item.type?.toLowerCase().includes(filter.type.toLowerCase())) &&
      (!filter.class || item.class?.toLowerCase().includes(filter.class.toLowerCase()))
  );


  return (
    <Box className="container mt-4">
      {/* 🔹 Client Info Card */}
      {/* <Paper elevation={4} className="p-4 mb-4">
        <Typography variant="h5" gutterBottom sx={{ fontWeight: 'bold' }}>
          Client Menu
        </Typography>
        <Grid container spacing={2}>
          <Grid item xs={12} md={4}>
           <TextField
  fullWidth
  label="Client Name"
  value={clientData?.fullName || ""}
  InputProps={{ readOnly: true }}
/>

<TextField
  fullWidth
  label="Legal Name"
  value={clientData?.fullName || ""}
  InputProps={{ readOnly: true }}
/>

<TextField
  fullWidth
  label="PAN Number"
  value={clientData?.panNumber || ""}
  InputProps={{ readOnly: true }}
/>

          </Grid>
        </Grid> */}
      {/* </Paper> */}

      {/* 🔹 Investments Section */}
      <Paper elevation={3} className="p-4">
        <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold' }}>
          Investment Details
        </Typography>

        {!showMainTabs && (
          <Button variant="contained" color="primary" onClick={() => setShowMainTabs(true)}>
            Show Investments
          </Button>
        )}

        {showMainTabs && (
          <Box className="mt-3">
            <Tabs
              value={activeTab}
              onChange={(e, newValue) => {
                setActiveTab(newValue);
                setActiveSubTab('');
              }}
              variant="scrollable"
              scrollButtons="auto"
              textColor="primary"
              indicatorColor="primary"
            >
              {[
                '1. Immovable_Investments',
                '2. Securities_Investments',
                '3. Virtual Assets_Investments',
                '4. Employer',
                '5. Bank',
                '6. Demat Account',
              ].map((tab) => (
                <Tab key={tab} label={tab} value={tab} />
              ))}
            </Tabs>

            {/* 🔹 Sub Tabs - Example for Immovable */}
            {activeTab === '1. Immovable_Investments' && (
              <Box className="mt-3 d-flex flex-wrap gap-2">
                {['1.1 Residential', '1.2 Commercial', '1.3 Industrial', '1.4 Flat', '1.5 Plot'].map((sub) => (
                  <Button
                    key={sub}
                    variant={activeSubTab === sub ? 'contained' : 'outlined'}
                    onClick={() => {
                      setActiveSubTab(sub);
                      if (sub.startsWith('1.1')) {
                        navigate('/residential-property-form', {
                          state: { client: formData, from: 'ClientMenuForm', propertyType: 'Residential' },
                        });
                      }
                    }}
                  >
                    {sub}
                  </Button>
                ))}
              </Box>
            )}
          </Box>
        )}
      </Paper>

      {/* 🔹 Asset Table */}
      {activeTab === '1. Immovable_Investments' && activeSubTab.startsWith('1.') && (
        <Paper elevation={3} className="p-4 mt-4">
          <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold' }}>
            {formData.clientName ? `${formData.clientName}’s Asset Listing` : 'Asset Listing'}
          </Typography>

          <Box className="d-flex gap-2 mb-3">
            <TextField label="Filter by Type" size="small" onChange={(e) => setFilter({ ...filter, type: e.target.value })} />
            <TextField label="Filter by Class" size="small" onChange={(e) => setFilter({ ...filter, class: e.target.value })} />
            <TextField label="Filter by PAN" size="small" onChange={(e) => setFilter({ ...filter, panId: e.target.value })} />
          </Box>

          <Table bordered responsive>
            <TableHead>
              <TableRow>
                <TableCell>Sr. No</TableCell>
                <TableCell>Client PAN</TableCell>
                <TableCell>Ledger Name</TableCell>
                <TableCell>Asset ID</TableCell>
                <TableCell>Govt Value</TableCell>
                <TableCell>Client Share Amount</TableCell>
                <TableCell>Action</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {filteredAssets.length > 0 ? (
                filteredAssets.map((asset, index) => (
                  <TableRow key={index}>
                    <TableCell>{index + 1}</TableCell>
                    <TableCell>{asset.panNumber}</TableCell>
                    <TableCell>{asset.ledgerName}</TableCell>
                    <TableCell>{asset.assetId}</TableCell>
                    <TableCell>{asset.govtValue}</TableCell>
                    <TableCell>{asset.shareAmount}</TableCell>
                    <TableCell>
                      <Button
                        variant="outlined"
                        color="error"
                        size="small"
                        onClick={() => handleDeleteAsset(asset.assetId)}
                        disabled={deletingAssetIds.has(asset.assetId)}
                      >
                        {deletingAssetIds.has(asset.assetId) ? <CircularProgress size={18} /> : 'Delete'}
                      </Button>
                    </TableCell>
                  </TableRow>
                ))
              ) : (
                <TableRow>
                  <TableCell colSpan={7} align="center">
                    No assets found for this client.
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </Paper>
      )}
    </Box>
  );
};

export default ClientMenuForm;

