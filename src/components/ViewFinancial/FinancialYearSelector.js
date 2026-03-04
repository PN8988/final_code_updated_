import React, { useEffect, useState } from "react";
import axios from "axios";
import { TextField, MenuItem } from "@mui/material";

const FinancialYearSelector = ({ value, onChange }) => {
  const [years, setYears] = useState([]);

  useEffect(() => {
    axios
      .get("http://localhost:8080/api/financial-years/current")
      .then(res => {
        console.log("API response:", res.data);

        // handle Spring Boot response structure
        const data = res.data.data || res.data;

        if (Array.isArray(data)) {
          setYears(data.filter(y => y.active));
        } else if (data) {
          setYears([data]); // convert single object → array
        } else {
          setYears([]);
        }
      })
      .catch(console.error);
  }, []);

  return (
    <TextField
      select
      fullWidth
      label="Financial Year"
      value={value || ""}
      onChange={(e) => onChange(e.target.value)}
      sx={{ mb: 2 }}
    >
      {years.map(y => (
        <MenuItem key={y.financeId} value={y.financeId}>
          {y.yearLabel}
        </MenuItem>
      ))}
    </TextField>
  );
};

export default FinancialYearSelector;
