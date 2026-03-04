import React, { useEffect, useState } from "react";
import axios from "axios";
import { getBankMasterList } from "../service/BankService";
import { useClientKyc } from "../Context/ClientKycContext";
import {
  TextField,
  Card,
  CardContent,
  Box,
  Grid,
  MenuItem,
  Typography,
  Button,
  DialogActions,
  DialogContent,
  DialogTitle,
  Dialog,
} from "@mui/material";

const BankForm = ({ client, onSave, existingBanks = [] }) => {
  const { client: kycClient } = useClientKyc();
  const panNumber = kycClient?.panNumber;

  const [banks, setBanks] = useState([]);
  const [saving, setSaving] = useState(false);
  const [bankDetails, setBankDetails] = useState(null);
  const [openBanksDialog, setOpenBanksDialog] = useState(false);

  const [financialYear, setFinancialYear] = useState(""); // dynamic FY
  const [availableYears, setAvailableYears] = useState([]); // list of FYs

  const [formData, setFormData] = useState({
    accountNumber: "",
    accountType: "",
    hasNominee: "",
    nominee: "",
    ifscCode: "",
  });

  // Generate last 10 financial years dynamically
  useEffect(() => {
    const currentYear = new Date().getFullYear();
    const years = [];
    for (let i = 0; i < 10; i++) {
      const fy = `${currentYear - i - 1}-${currentYear - i}`;
      years.push(fy);
    }
    setAvailableYears(years);
    setFinancialYear(years[0]); // default FY
  }, []);

  // Fetch bank master list once
  useEffect(() => {
    getBankMasterList().then((res) => setBanks(res.data || []));
  }, []);

  // Handle IFSC input and fetch bank details
  const handleChange = async (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));

   if (name === "ifscCode") {
  const ifscCode = value?.trim()?.toUpperCase();

  if (!ifscCode) {
    setBankDetails(null);
    return;
  }

  try {
    const res = await axios.get(
      `http://localhost:8080/api/bank-master/${ifscCode}`
    );
    setBankDetails(res.data);
  } catch (error) {
    console.error("Error fetching bank by IFSC:", error);
    setBankDetails(null);
  }
}
  }

  // Save bank account for selected financial year
const handleSubmit = async (e) => {
  e.preventDefault();

  if (!panNumber)
    return alert("PAN not available. Please complete KYC first.");

  if (!financialYear)
    return alert("Please select a Financial Year first.");

  const duplicate = existingBanks.some(
    (b) =>
      b.ifscCode === formData.ifscCode &&
      b.accountNumber === formData.accountNumber &&
      b.financialYear === financialYear &&
      b.panNumber === panNumber // ✅ PAN-based uniqueness
  );

  if (duplicate)
    return alert(`This bank account already exists for ${financialYear}.`);

  const payload = {
    clientProfileId: client?.profileId, // 🔒 kept as-is
    panNumber,                          // ✅ NEW (PAN-based support)
    financialYear,
    accountHolderName: client?.fullName || "",
    accountNumber: formData.accountNumber,
    accountType: formData.accountType,
    nominee: formData.hasNominee === "YES" ? formData.nominee : null,
    ifscCode: formData.ifscCode,
  };

  setSaving(true);
  try {
    const res = await axios.post(
  `http://localhost:8080/api/bank-accounts/by-pan/${panNumber}`,
  payload
);

    onSave?.(res.data);

    setFormData({
      accountNumber: "",
      accountType: "",
      hasNominee: "",
      nominee: "",
      ifscCode: "",
    });

    setBankDetails(null);
  } catch (err) {
    console.error(err);
    alert("Failed to save bank details");
  } finally {
    setSaving(false);
  }
};


  return (
    <Card elevation={3}>
      <CardContent>
        <Box mb={2}>
          <TextField fullWidth label="PAN Number" value={panNumber || ""} InputProps={{ readOnly: true }} />
        </Box>

        {/* Financial Year Selector */}
        <Box mb={2} display="flex" gap={2}>
          <TextField
            select
            label="Financial Year"
            value={financialYear}
            onChange={(e) => setFinancialYear(e.target.value)}
            fullWidth
          >
            {availableYears.map((fy) => (
              <MenuItem key={fy} value={fy}>
                {fy}
              </MenuItem>
            ))}
          </TextField>

          <Button
            variant="outlined"
            onClick={() => setOpenBanksDialog(true)}
            sx={{ whiteSpace: "nowrap" }}
          >
            View Bank Accounts
          </Button>
        </Box>

        <form onSubmit={handleSubmit}>
          <Grid container spacing={2}>
            <Grid item xs={6}>
              <TextField
                fullWidth
                label="Account Number"
                name="accountNumber"
                value={formData.accountNumber}
                onChange={handleChange}
                required
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                select
                fullWidth
                label="Account Type"
                name="accountType"
                value={formData.accountType}
                onChange={handleChange}
                required
              >
                <MenuItem value="SAVINGS">Savings</MenuItem>
                <MenuItem value="CURRENT">Current</MenuItem>
              </TextField>
            </Grid>

            <Grid item xs={6}>
              <TextField
                select
                fullWidth
                label="Nominee?"
                name="hasNominee"
                value={formData.hasNominee}
                onChange={handleChange}
              >
                <MenuItem value="YES">Yes</MenuItem>
                <MenuItem value="NO">No</MenuItem>
              </TextField>
            </Grid>

            {formData.hasNominee === "YES" && (
              <Grid item xs={6}>
                <TextField
                  fullWidth
                  label="Nominee Name"
                  name="nominee"
                  value={formData.nominee}
                  onChange={handleChange}
                  required
                />
              </Grid>
            )}

            <Grid item xs={12}>
              <TextField
                select
                fullWidth
                label={`Bank (IFSC) — FY: ${financialYear}`}
                name="ifscCode"
                value={formData.ifscCode}
                onChange={handleChange}
                required
              >
                {banks.map((b) => (
                  <MenuItem key={b.ifscCode} value={b.ifscCode}>
                    {b.bankName} — {b.ifscCode}
                  </MenuItem>
                ))}
              </TextField>
            </Grid>

            {bankDetails && (
              <>
                <Grid item xs={6}>
                  <TextField
                    fullWidth
                    label="Bank Manager Name"
                    value={bankDetails.managerName || ""}
                    InputProps={{ readOnly: true }}
                  />
                </Grid>
                <Grid item xs={6}>
                  <TextField
                    fullWidth
                    label="Branch Address"
                    value={bankDetails.branchAddress || ""}
                    InputProps={{ readOnly: true }}
                  />
                </Grid>
                <Grid item xs={6}>
                  <TextField
                    fullWidth
                    label="Bank Website"
                    value={bankDetails.bankWebsite || ""}
                    InputProps={{ readOnly: true }}
                  />
                </Grid>
                <Grid item xs={6}>
                  <TextField
                    fullWidth
                    label="Manager EmailId"
                    value={bankDetails.managerEmail || ""}
                    InputProps={{ readOnly: true }}
                  />
                </Grid>
                 <Grid item xs={6}>
                  <TextField
                    fullWidth
                    label="Manager Contact"
                    value={bankDetails.managerContact || ""}
                    InputProps={{ readOnly: true }}
                  />
                </Grid>
              </>
            )}
          </Grid>

          <Box mt={3} display="flex" justifyContent="center">
            <Button type="submit" variant="contained" disabled={saving || !panNumber || !financialYear}>
              {saving ? `Saving for ${financialYear}...` : `Add Bank for ${financialYear}`}
            </Button>
          </Box>
        </form>

        {/* Dialog for viewing bank accounts */}
        <Dialog open={openBanksDialog} onClose={() => setOpenBanksDialog(false)} fullWidth maxWidth="md">
          <DialogTitle>Client Bank Accounts — {financialYear}</DialogTitle>
          <DialogContent dividers>
            {existingBanks.filter((b) => b.financialYear === financialYear).length === 0 ? (
              <Typography>No bank accounts found for this FY.</Typography>
            ) : (
              existingBanks
                .filter((b) => b.financialYear === financialYear)
                .map((b, index) => (
                  <Box key={index} sx={{ mb: 2, p: 2, border: "1px solid #e0e0e0", borderRadius: 2 }}>
                    <Grid container spacing={2}>
                      <Grid item xs={6}>
                        <Typography variant="caption">Account Number</Typography>
                        <Typography>{b.accountNumber}</Typography>
                      </Grid>
                      <Grid item xs={6}>
                        <Typography variant="caption">Account Type</Typography>
                        <Typography>{b.accountType}</Typography>
                      </Grid>
                      <Grid item xs={6}>
                        <Typography variant="caption">IFSC Code</Typography>
                        <Typography>{b.ifscCode}</Typography>
                      </Grid>
                      {b.bankName && (
                        <Grid item xs={6}>
                          <Typography variant="caption">Bank Name</Typography>
                          <Typography>{b.bankName}</Typography>
                        </Grid>
                      )}
                    </Grid>
                  </Box>
                ))
            )}
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpenBanksDialog(false)}>Close</Button>
          </DialogActions>
        </Dialog>
      </CardContent>
    </Card>
  );
};

export default BankForm;
