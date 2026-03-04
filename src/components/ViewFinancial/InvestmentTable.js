import { Card, CardContent, Typography } from "@mui/material";
import { DataGrid } from "@mui/x-data-grid";

const InvestmentTable = ({ investments = [] }) => {
  if (!investments.length) return null;

  const columns = [
    { field: "investmentType", headerName: "Type", flex: 1 },
    { field: "amount", headerName: "Amount", flex: 1 },
    { field: "currentValue", headerName: "Current Value", flex: 1 }
  ];

  return (
    <Card sx={{ mb: 3 }}>
      <CardContent>
        <Typography variant="h6" gutterBottom>
          Investments
        </Typography>

        <div style={{ height: 350 }}>
          <DataGrid
            rows={investments}
            columns={columns}
            getRowId={(row) => row.investmentId}
            hideFooter
            disableRowSelectionOnClick
          />
        </div>
      </CardContent>
    </Card>
  );
};

export default InvestmentTable;
