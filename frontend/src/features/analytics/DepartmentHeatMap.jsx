import { Card, CardContent, Typography, Box, Tooltip, alpha } from '@mui/material';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';

/** Occupancy magnitude across departments -> sequential one hue, intensity = value. */
export default function DepartmentHeatMap({ data = [] }) {
  const { mode } = useColorMode();
  const { sequential } = chartColors(mode);

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Department Bed Occupancy
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Darker = higher occupancy
        </Typography>
        {data.length === 0 ? (
          <Box sx={{ height: 180, display: 'grid', placeItems: 'center', color: 'text.secondary' }}>
            <Typography variant="body2">No departments yet</Typography>
          </Box>
        ) : (
          <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(120px, 1fr))', gap: 1.25 }}>
            {data.map((d) => {
              const intensity = d.bedTotal === 0 ? 0 : Math.min(d.occupancyPercent / 100, 1);
              return (
                <Tooltip
                  key={d.departmentId}
                  title={d.bedTotal === 0 ? `${d.name}: no beds registered` : `${d.name}: ${d.bedOccupied}/${d.bedTotal} beds occupied`}
                >
                  <Box
                    sx={{
                      p: 1.5,
                      borderRadius: 2.5,
                      textAlign: 'center',
                      bgcolor: d.bedTotal === 0 ? 'action.hover' : alpha(sequential, 0.12 + intensity * 0.65),
                      border: (t) => `1px solid ${t.palette.divider}`,
                      cursor: 'default',
                    }}
                  >
                    <Typography variant="h6" fontWeight={800}>
                      {d.bedTotal === 0 ? '—' : `${Math.round(d.occupancyPercent)}%`}
                    </Typography>
                    <Typography variant="caption" sx={{ display: 'block', fontWeight: 600 }} noWrap>
                      {d.name}
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      {d.doctorCount} doctor{d.doctorCount === 1 ? '' : 's'}
                    </Typography>
                  </Box>
                </Tooltip>
              );
            })}
          </Box>
        )}
      </CardContent>
    </Card>
  );
}
