import { Card, CardContent, Typography, Grid } from "@mui/material";
import ViewField from "./ViewField";

const SectionCard = ({ title, fields = [] }) => {
  if (!fields.length) return null;

  return (
    <Card sx={{ mb: 3 }}>
      <CardContent>
        <Typography variant="h6" gutterBottom>
          {title}
        </Typography>

        <Grid container spacing={2}>
          {fields.map((f, index) => (
            <Grid item xs={12} md={4} key={index}>
              <ViewField label={f.label} value={f.value} />
            </Grid>
          ))}
        </Grid>
      </CardContent>
    </Card>
  );
};

export default SectionCard;
