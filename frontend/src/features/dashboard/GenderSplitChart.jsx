import { Card, CardContent, Typography, Box, Stack } from '@mui/material';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';

const LABELS = { MALE: 'Male', FEMALE: 'Female', OTHER: 'Other' };

/** Part-to-whole across 3 categories -> single stacked bar, fixed categorical order. */
export default function GenderSplitChart({ data = [] }) {
  const { mode } = useColorMode();
  const { categorical } = chartColors(mode);
  const total = data.reduce((sum, d) => sum + d.count, 0) || 1;
  const segments = data.filter((d) => d.count > 0);

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Patients by Gender
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Registered patient population
        </Typography>

        {total === 0 || segments.length === 0 ? (
          <Box sx={{ height: 120, display: 'grid', placeItems: 'center', color: 'text.secondary' }}>
            <Typography variant="body2">No patients yet</Typography>
          </Box>
        ) : (
          <>
            <Box
              sx={{
                display: 'flex',
                width: '100%',
                height: 22,
                borderRadius: 999,
                overflow: 'hidden',
                gap: '2px',
                mb: 2.5,
              }}
            >
              {data.map((d, i) =>
                d.count > 0 ? (
                  <Box
                    key={d.gender}
                    sx={{
                      width: `${(d.count / total) * 100}%`,
                      bgcolor: categorical[i % categorical.length],
                      transition: 'width .4s ease',
                    }}
                  />
                ) : null
              )}
            </Box>

            <Stack spacing={1.25}>
              {data.map((d, i) => (
                <Stack key={d.gender} direction="row" alignItems="center" spacing={1.25}>
                  <Box
                    sx={{
                      width: 10, height: 10, borderRadius: '50%',
                      bgcolor: categorical[i % categorical.length], flexShrink: 0,
                    }}
                  />
                  <Typography variant="body2" sx={{ flex: 1 }}>
                    {LABELS[d.gender] || d.gender}
                  </Typography>
                  <Typography variant="body2" fontWeight={700}>
                    {d.count}
                  </Typography>
                  <Typography variant="caption" color="text.secondary" sx={{ width: 42, textAlign: 'right' }}>
                    {((d.count / total) * 100).toFixed(0)}%
                  </Typography>
                </Stack>
              ))}
            </Stack>
          </>
        )}
      </CardContent>
    </Card>
  );
}
