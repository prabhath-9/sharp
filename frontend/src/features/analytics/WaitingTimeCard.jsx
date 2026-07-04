import { Card, CardContent, Typography, Box, Stack, LinearProgress } from '@mui/material';
import AccessTimeRoundedIcon from '@mui/icons-material/AccessTimeRounded';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';

const SEVERITY_LABEL = { CRITICAL: 'Critical', SEVERE: 'Severe', MODERATE: 'Moderate', MINOR: 'Minor' };

export default function WaitingTimeCard({ data }) {
  const { mode } = useColorMode();
  const { sequential } = chartColors(mode);
  const bySeverity = data?.resolvedBySeverity ?? [];
  const maxAvg = Math.max(1, ...bySeverity.map((s) => s.averageMinutes));

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Emergency Waiting Time
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Current queue + historical average by severity
        </Typography>

        <Stack direction="row" alignItems="center" spacing={2} sx={{ mb: 3 }}>
          <Box
            sx={(t) => ({
              width: 56, height: 56, borderRadius: 3, display: 'grid', placeItems: 'center',
              color: t.palette.primary.main, bgcolor: 'action.hover',
            })}
          >
            <AccessTimeRoundedIcon />
          </Box>
          <Box>
            <Typography variant="h5" fontWeight={800}>
              {(data?.currentQueueAverageMinutes ?? 0).toFixed(0)} min
            </Typography>
            <Typography variant="body2" color="text.secondary">
              average wait — {data?.currentQueueSize ?? 0} in queue now
            </Typography>
          </Box>
        </Stack>

        <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 1 }}>
          Historical time-to-resolution
        </Typography>
        <Stack spacing={1.5}>
          {bySeverity.map((s) => (
            <Box key={s.severity}>
              <Stack direction="row" justifyContent="space-between">
                <Typography variant="body2">{SEVERITY_LABEL[s.severity] ?? s.severity}</Typography>
                <Typography variant="caption" color="text.secondary">
                  {s.averageMinutes.toFixed(0)} min · {s.sampleCount} case{s.sampleCount === 1 ? '' : 's'}
                </Typography>
              </Stack>
              <LinearProgress
                variant="determinate"
                value={(s.averageMinutes / maxAvg) * 100}
                sx={{ height: 6, borderRadius: 3, mt: 0.5, '& .MuiLinearProgress-bar': { bgcolor: sequential } }}
              />
            </Box>
          ))}
        </Stack>
      </CardContent>
    </Card>
  );
}
