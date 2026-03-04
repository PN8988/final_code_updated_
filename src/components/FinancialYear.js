import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  Box,
  Grid,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Switch,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  IconButton,
} from "@mui/material";
import { AddCircle, Save, Edit } from "@mui/icons-material";
import "bootstrap/dist/css/bootstrap.min.css";

const FinancialYear = ({ onSelectYear }) => {
  // ✅ always array
  const [financialYears, setFinancialYears] = useState([]);

  const [newYearLabel, setNewYearLabel] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [isEditing, setIsEditing] = useState(false);
  const [editYearId, setEditYearId] = useState(null);

  /*
  ============================================
  FETCH ALL FINANCIAL YEARS
  ============================================
  */
  useEffect(() => {
    fetchFinancialYears();
  }, []);

  const fetchFinancialYears = async () => {
    try {
      const response = await axios.get(
        "http://localhost:8080/api/financial-years/current"
      );

      console.log("API response:", response.data);

      // ✅ handle wrapper response safely
      const data = response?.data?.data || response?.data || [];

      // ✅ always ensure array
      setFinancialYears(Array.isArray(data) ? data : [data]);

    } catch (error) {
      console.error("Error fetching financial years:", error);
      setFinancialYears([]); // prevent crash
    }
  };

  /*
  ============================================
  AUTO GENERATE LABEL
  ============================================
  */
  useEffect(() => {
    if (startDate && endDate) {
      const start = new Date(startDate);
      const end = new Date(endDate);
      setNewYearLabel(`${start.getFullYear()}-${end.getFullYear()}`);
    }
  }, [startDate, endDate]);

  /*
  ============================================
  VALIDATE APRIL → MARCH RANGE
  ============================================
  */
  const isValidFinancialYear = (start, end) => {
    const startDt = new Date(start);
    const endDt = new Date(end);

    const isStartApril = startDt.getMonth() === 3 && startDt.getDate() === 1;
    const isEndMarch = endDt.getMonth() === 2 && endDt.getDate() === 31;

    return (
      endDt.getFullYear() - startDt.getFullYear() === 1 &&
      isStartApril &&
      isEndMarch
    );
  };

  /*
  ============================================
  ADD / UPDATE YEAR
  ============================================
  */
  const handleSaveYear = async () => {
    if (!startDate || !endDate)
      return alert("Please select both start and end dates.");

    if (!isValidFinancialYear(startDate, endDate))
      return alert("Financial Year must be April 1 → March 31");

    const payload = {
      yearLabel: newYearLabel,
      startDate,
      endDate,
      active: true,
    };

    try {
      if (isEditing) {
        await axios.put(
          `http://localhost:8080/api/financial-years/${editYearId}`,
          payload
        );
      } else {
        await axios.post(
          "http://localhost:8080/api/financial-years",
          payload
        );
      }

      setNewYearLabel("");
      setStartDate("");
      setEndDate("");
      setIsEditing(false);
      setEditYearId(null);

      fetchFinancialYears();
    } catch (error) {
      console.error("Error saving financial year:", error);
    }
  };

  /*
  ============================================
  EDIT YEAR
  ============================================
  */
  const handleEdit = (year) => {
    setNewYearLabel(year.yearLabel);
    setStartDate(year.startDate || "");
    setEndDate(year.endDate || "");
    setIsEditing(true);
    setEditYearId(year.financeId);
  };

  /*
  ============================================
  TOGGLE ACTIVE
  ============================================
  */
  const handleToggleActive = async (year) => {
    try {
      await axios.put(
        `http://localhost:8080/api/financial-years/${year.financeId}`,
        {
          yearLabel: year.yearLabel,
          startDate: year.startDate,
          endDate: year.endDate,
          active: !year.active,
        }
      );

      fetchFinancialYears();
    } catch (error) {
      console.error("Error updating status:", error);
    }
  };

  /*
  ============================================
  SELECT YEAR
  ============================================
  */
  const handleSelectYear = (year) => {
    if (onSelectYear) onSelectYear(year);
  };

  return (
    <Box sx={{ p: 2 }}>
      <Card sx={{ boxShadow: 3, borderRadius: 3 }}>
        <CardContent>
          <Typography
            variant="h6"
            className="mb-3 text-center"
            style={{ fontWeight: "bold" }}
          >
            Financial Year Management
          </Typography>

          {/* FORM */}
          <Grid container spacing={2} alignItems="center" className="mb-3">
            <Grid item xs={12} sm={3}>
              <TextField
                fullWidth
                type="date"
                label="Start Date"
                InputLabelProps={{ shrink: true }}
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
              />
            </Grid>

            <Grid item xs={12} sm={3}>
              <TextField
                fullWidth
                type="date"
                label="End Date"
                InputLabelProps={{ shrink: true }}
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
              />
            </Grid>

            <Grid item xs={12} sm={3}>
              <TextField fullWidth label="Financial Year" value={newYearLabel} disabled />
            </Grid>

            <Grid item xs={12} sm={3} className="text-center">
              <Button
                variant="contained"
                color={isEditing ? "success" : "primary"}
                onClick={handleSaveYear}
                startIcon={isEditing ? <Save /> : <AddCircle />}
              >
                {isEditing ? "Update Year" : "Add Year"}
              </Button>
            </Grid>
          </Grid>

          {/* TABLE */}
          <TableContainer component={Paper}>
            <Table>
              <TableHead style={{ backgroundColor: "#f5f5f5" }}>
                <TableRow>
                  <TableCell><strong>ID</strong></TableCell>
                  <TableCell><strong>Year Label</strong></TableCell>
                  <TableCell><strong>Start Date</strong></TableCell>
                  <TableCell><strong>End Date</strong></TableCell>
                  <TableCell><strong>Active</strong></TableCell>
                  <TableCell><strong>Actions</strong></TableCell>
                </TableRow>
              </TableHead>

              <TableBody>
                {Array.isArray(financialYears) && financialYears.length > 0 ? (
                  financialYears.map((year) => (
                    <TableRow
                      key={year.financeId}
                      hover
                      onClick={() => handleSelectYear(year)}
                      style={{ cursor: "pointer" }}
                    >
                      <TableCell>{year.financeId}</TableCell>
                      <TableCell>{year.yearLabel}</TableCell>
                      <TableCell>{year.startDate}</TableCell>
                      <TableCell>{year.endDate}</TableCell>

                      <TableCell>
                        <Switch
                          checked={year.active}
                          onChange={() => handleToggleActive(year)}
                        />
                      </TableCell>

                      <TableCell>
                        <IconButton
                          color="secondary"
                          onClick={() => handleEdit(year)}
                        >
                          <Edit />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                  ))
                ) : (
                  <TableRow>
                    <TableCell colSpan={6} align="center">
                      No financial years found
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>

            </Table>
          </TableContainer>
        </CardContent>
      </Card>
    </Box>
  );
};

export default FinancialYear;
