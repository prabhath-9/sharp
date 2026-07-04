import { Box, Typography, Paper } from '@mui/material';

/** Shared Recharts tooltip content styled to match the app's card surface. */
export default function ChartTooltip({ active, payload, label, valueLabel = '' }) {
  if (!active || !payload?.length) return null;
  return (
    <Paper sx={{ px: 1.5, py: 1, backdropFilter: 'blur(8px)' }} elevation={4}>
      {label && (
        <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>
          {label}
        </Typography>
      )}
      {payload.map((p) => (
        <Box key={p.dataKey} sx={{ display: 'flex', alignItems: 'center', gap: 0.75 }}>
          <Box sx={{ width: 8, height: 8, borderRadius: '50%', bgcolor: p.color }} />
          <Typography variant="body2" fontWeight={700}>
            {p.value}
          </Typography>
          {(p.name || valueLabel) && (
            <Typography variant="caption" color="text.secondary">
              {p.name || valueLabel}
            </Typography>
          )}
        </Box>
      ))}
    </Paper>
  );
}
