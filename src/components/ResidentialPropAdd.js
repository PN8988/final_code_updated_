


import React, { useState, useEffect } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import {
  Box,
  Grid,
  Paper,
  TextField,
  Typography,
  Button,
  RadioGroup,
  FormControlLabel,
  Radio,
  Divider,
} from "@mui/material";
import { toast, ToastContainer } from "react-toastify";
import "bootstrap/dist/css/bootstrap.min.css";
import "react-toastify/dist/ReactToastify.css";


import { useClientKyc } from "../Context/ClientKycContext";

const ResidentialPropAdd = () => {
  const { client } = useClientKyc();

  const clientName = client.fullName;
  const panId = client.panNumber;

  const location = useLocation();
  const navigate = useNavigate();
  const isEditMode = location.state?.mode === "edit";

  const propertyType = location.state?.propertyType || "Property";

  const { client: clientData } = useClientKyc();




  const [occupancy, setOccupancy] = useState("");
  const [itemValue, setItemValue] = useState("");
  const [propId, setPropId] = useState("");
  const [propertyList, setPropertyList] = useState([]);

  const [formData, setFormData] = useState({
    assetId: "",
    panNumber:"",
    unitNo: "",
    buildingName: "",
    street: "",
    area: "",
    pincode: "",
    country: "",
    state: "",
    city: "",
    ledgerId: "",
  });

  // ✅ Edit Mode
  useEffect(() => {
    const property = location.state?.propertyData;
    

    if (isEditMode && property) {
      setOccupancy(property.occupancy || "");
      // setFormData({
       setFormData(prev => ({
  ...prev,   // 👈 keeps pan, name, email
  assetId: property.assetId || "",
  unitNo: property.unitNo || "",
  buildingName: property.buildingName || "",
  street: property.street || "",
  area: property.area || "",
  pincode: property.pincode || "",
  country: property.country || "",
  state: property.state || "",
  city: property.city || "",
  ledgerId: property.ledgerId || "",
}));

      setPropId(property.assetId || "");
      setItemValue(property.ledgerId || "");
    }
  }, [location.state]);

  // ✅ Fetch Saved Properties
  useEffect(() => {
    const fetchSavedProperties = async () => {
      if (!panId) return;
      try {
        const res = await axios.get(`http://localhost:8080/api/residential/pan/${panId}`);
        setPropertyList(res.data || []);
      } catch (err) {
        console.error("❌ Failed to load existing properties:", err);
      }
    };
    fetchSavedProperties();
  }, [panId]);

  // ✅ Generate Asset ID
  useEffect(() => {
    const getOccupancyCode = (occ) => {
      if (!occ) return "UNKNOWN";
      const val = occ.toLowerCase();
      if (val === "let out") return "LO";
      if (val === "self occupied") return "SO";
      return val.toUpperCase().replace(/\s+/g, "_");
    };

    const generateAssetIdWithCounter = () => {
      if (panId && occupancy) {
        const code = getOccupancyCode(occupancy);
        const baseId = `${panId}_RES_${code}`;
        const matchingAssets = propertyList.filter((prop) => prop.assetId?.includes(baseId));
        const nextNumber = String(matchingAssets.length + 1).padStart(2, "0");
        const newAssetId = `${nextNumber}_${baseId}`;
        setPropId(newAssetId);
      }
    };

    generateAssetIdWithCounter();
  }, [panId, occupancy, propertyList]);

  // ✅ Generate Ledger Name
  useEffect(() => {
    const { unitNo, buildingName, pincode } = formData;
    if (occupancy && unitNo && buildingName && pincode) {
      const generatedValue = `RES_${occupancy}_${unitNo}_${buildingName}_${pincode}`;
      setItemValue(generatedValue);
    }
  }, [occupancy, formData.unitNo, formData.buildingName, formData.pincode]);

  // ✅ Handle Input Changes
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => {
      const updated = { ...prev, [name]: value };
      if (name === "pincode" && value.length === 6) {
        fetchLocationFromPincode(value);
      }
      return updated;
    });
  };

  // ✅ Auto-fill City/State from Pincode
  const fetchLocationFromPincode = async (pincode) => {
    try {
      const res = await axios.get(`https://api.postalpincode.in/pincode/${pincode}`);
      const data = res.data[0];
      if (data.Status === "Success") {
        const place = data.PostOffice[0];
        setFormData((prev) => ({
          ...prev,
          city: place.District,
          state: place.State,
          country: "India",
        }));
      } else throw new Error();
    } catch {
      toast.error("Invalid or unsupported pincode");
    }
  };

  // ✅ Handle Occupancy
  const handleOccupancyChange = (e) => setOccupancy(e.target.value);

  // ✅ Submit Form
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (
      !formData.pincode ||
      !formData.unitNo ||
      !formData.area ||
      !formData.city ||
      !formData.state ||
      !formData.country ||
      !occupancy ||
      !propId ||
      !itemValue
    ) {
      toast.warn("Please fill all mandatory fields.");
      return;
    }

   const newEntry = {
  assetId: propId,
  occupancy,
  unitNo: formData.unitNo,
  buildingName: formData.buildingName,
  street: formData.street,
  area: formData.area,
  pincode: formData.pincode,
  city: formData.city,
  state: formData.state,
  country: formData.country,
  ledgerId: itemValue,

  panNumber: panId   // 👈 simple field
};


 try {
  if (isEditMode) {
    await axios.put(
      `http://localhost:8080/api/residential/update/${propId}`,
      newEntry
    );
    toast.success("Property updated successfully!");
  } else {
    await axios.post(
      "http://localhost:8080/api/residential/addProperty",
      newEntry
    );
    toast.success("Property saved successfully!");
  }

  navigate("/addresidentialprop", {
    state: {
      property: newEntry,
      clientProfile: clientData
    }
  });

} catch (error) {
  console.error("Error saving to backend:", error);
  toast.error("Failed to save data.");
}
  }


  // ✅ Delete Property
  const handleDelete = async (assetId) => {
    try {
      await axios.delete(`http://localhost:8080/api/residential/delete/${assetId}`);
      setPropertyList((prevList) => prevList.filter((p) => p.assetId !== assetId));
      toast.success("Property deleted successfully!");
    } catch {
      toast.error("Failed to delete property.");
    }
  };

  return (
    <Box className="container mt-4">
      <ToastContainer />

      {/* 🔹 Client Header Section */}
      <Paper elevation={3} className="p-4 mb-4">
        <Typography variant="h5" gutterBottom color="primary">
          Client Menu
        </Typography>

       <Grid container spacing={2}>
  <Grid item xs={12} md={4}>
    <TextField
      fullWidth
      label="Client Name"
      value={client.fullName || ""}
      InputProps={{ readOnly: true }}
    />
  </Grid>

  <Grid item xs={12} md={4}>
    <TextField
      fullWidth
      label="Email"
      value={client.email || ""}
      InputProps={{ readOnly: true }}
    />
  </Grid>

  <Grid item xs={12} md={4}>
    <TextField
      fullWidth
      label="PAN Number"
      value={client.panNumber || ""}
      InputProps={{ readOnly: true }}
    />
  </Grid>
</Grid>


        <Box className="mt-3 d-flex gap-3">
          <Button
            variant="contained"
            color="primary"
            onClick={() =>
              navigate("/acquisition-form", {
                state: { client: clientData, property: { ...formData, assetId: propId, ledgerId: itemValue, occupancy } },
              })
            }
          >
            Acquisition
          </Button>
          <Button
            variant="outlined"
            color="secondary"
            onClick={() =>
              navigate("/display-property", {
                state: { client: clientData, selectedProperty: { ...formData, assetId: propId, ledgerId: itemValue, occupancy } },
              })
            }
          >
            View
          </Button>
        </Box>
      </Paper>

      {/* 🔹 Property Form Section */}
      <Paper elevation={3} className="p-4">
        <Typography variant="h5" gutterBottom>
          Add Property Address Details
        </Typography>
        <Typography variant="subtitle1" color="text.secondary">
          Property Type: {propertyType}
        </Typography>

        <Divider className="my-3" />

        {/* Occupancy Radio Buttons */}
        <Typography variant="subtitle1">Occupancy:</Typography>
        <RadioGroup
          row
          value={occupancy}
          onChange={handleOccupancyChange}
          className="mb-3"
        >
          <FormControlLabel value="LET-OUT" control={<Radio />} label="Let Out" />
          <FormControlLabel value="SELF-OCCUPIED" control={<Radio />} label="Self Occupied" />
        </RadioGroup>

        {occupancy && (
          <form onSubmit={handleSubmit}>
            <Grid container spacing={2}>
              <Grid item xs={12} md={4}>
                <TextField required fullWidth label="Pincode" name="pincode" value={formData.pincode} onChange={handleChange} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField required fullWidth label="Unit No." name="unitNo" value={formData.unitNo} onChange={handleChange} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField fullWidth label="Building Name" name="buildingName" value={formData.buildingName} onChange={handleChange} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField fullWidth label="Street" name="street" value={formData.street} onChange={handleChange} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField required fullWidth label="Area" name="area" value={formData.area} onChange={handleChange} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField fullWidth label="City" name="city" value={formData.city} InputProps={{ readOnly: true }} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField fullWidth label="State" name="state" value={formData.state} InputProps={{ readOnly: true }} />
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField fullWidth label="Country" name="country" value={formData.country} InputProps={{ readOnly: true }} />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField fullWidth label="Property ID" value={propId} InputProps={{ readOnly: true }} />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField fullWidth label="Ledger Name" value={itemValue} InputProps={{ readOnly: true }} />
              </Grid>
            </Grid>

            <Box className="mt-4 d-flex justify-content-end gap-3">
             <Button variant="contained" color="success" type="submit">
  {isEditMode ? "Update Property" : "Save Property"}
</Button>

              <Button variant="outlined" color="error" onClick={() => handleDelete(propId)}>
                Delete Property
              </Button>
            </Box>
          </form>
        )}
      </Paper>
    </Box>
  );
};

export default ResidentialPropAdd;
