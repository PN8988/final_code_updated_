


import React, { useEffect, useState } from "react";
import axios from "axios";
import BankForm from "./BankForm";
import {
  Card,
  CardContent,
  Typography,
  Divider,
  Grid,
  Box,
  Chip,
} from "@mui/material";
import AccountBalanceIcon from "@mui/icons-material/AccountBalance";

const BankDetails = ({ client }) => {
  const [banksSaved, setBanksSaved] = useState([]);

  useEffect(() => {
    if (!client?.panNumber) return;

    axios
      .get(`http://localhost:8080/api/bank/getByPan/${client.panNumber}`)
      .then(res => setBanksSaved(res.data || []));
  }, [client?.panNumber]);

  return (
    <Box sx={{ maxWidth: 1000, mx: "auto", mt: 4 }}>

      <Card sx={{ mb: 4, borderRadius: 3 }}>
        <CardContent>
          <Typography variant="h6" fontWeight="bold" gutterBottom>
            Client Information
          </Typography>
          <Divider sx={{ mb: 2 }} />

          <Grid container spacing={2}>
            <Grid item xs={12} md={4}>
              <Typography variant="caption">Name</Typography>
              <Typography fontWeight={600}>{client.fullName}</Typography>
            </Grid>

            <Grid item xs={12} md={4}>
              <Typography variant="caption">Mobile</Typography>
              <Typography fontWeight={600}>{client.mobileNumber}</Typography>
            </Grid>

            <Grid item xs={12} md={4}>
              <Typography variant="caption">PAN</Typography>
              <Typography fontWeight={600}>{client.panNumber}</Typography>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      <Card sx={{ mb: 5, borderRadius: 3 }}>
        <CardContent>
          <Typography variant="h6" fontWeight="bold" gutterBottom>
            Add Bank Account
          </Typography>
          <Divider sx={{ mb: 3 }} />

          <BankForm
            client={client}
            existingBanks={banksSaved}
            onSave={(bank) =>
              setBanksSaved(prev => [...prev, bank])
            }
          />
        </CardContent>
      </Card>

      {banksSaved.length > 0 && (
        <Box>
          <Typography variant="h6" fontWeight="bold" gutterBottom>
            Saved Bank Accounts
          </Typography>
          <Divider sx={{ mb: 3 }} />

          <Grid container spacing={3}>
            {banksSaved.map((bank, index) => (
              <Grid item xs={12} md={6} key={index}>
                <Card
                  sx={{
                    borderRadius: 3,
                    borderLeft: "5px solid #1976d2",
                    height: "100%",
                  }}
                >
                  <CardContent>
                    <Box display="flex" alignItems="center" gap={1} mb={1}>
                      <AccountBalanceIcon color="primary" />
                      <Typography fontWeight="bold">
                        Bank Account #{index + 1}
                      </Typography>
                    </Box>

                    <Divider sx={{ mb: 2 }} />

                    <Grid container spacing={2}>
                      <Grid item xs={6}>
                        <Typography variant="caption">Account Number</Typography>
                        <Typography fontWeight={600}>
                          {bank.accountNumber}
                        </Typography>
                      </Grid>

                      <Grid item xs={6}>
                        <Typography variant="caption">IFSC Code</Typography>
                        <Typography fontWeight={600}>
                          {bank.ifscCode}
                        </Typography>
                      </Grid>

                      <Grid item xs={6}>
                        <Typography variant="caption">Account Type</Typography>
                        <Chip
                          label={bank.accountType}
                          color="success"
                          size="small"
                        />
                      </Grid>
                    </Grid>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </Box>
      )}
    </Box>
  );
};

export default BankDetails;
