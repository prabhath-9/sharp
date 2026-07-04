import { Box, Typography } from '@mui/material';
import MonitorHeartRoundedIcon from '@mui/icons-material/MonitorHeartRounded';
import { BRAND_GRADIENT } from '../app/theme';

export default function Logo({ compact = false, size = 34 }) {
  return (
    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.2 }}>
      <Box
        sx={{
          width: size,
          height: size,
          borderRadius: 2,
          display: 'grid',
          placeItems: 'center',
          color: '#fff',
          backgroundImage: BRAND_GRADIENT,
          boxShadow: '0 8px 18px -8px rgba(37,99,235,0.7)',
        }}
      >
        <MonitorHeartRoundedIcon sx={{ fontSize: size * 0.62 }} />
      </Box>
      {!compact && (
        <Box sx={{ lineHeight: 1 }}>
          <Typography
            sx={{
              fontWeight: 800,
              letterSpacing: 1,
              fontSize: 20,
              backgroundImage: BRAND_GRADIENT,
              backgroundClip: 'text',
              WebkitBackgroundClip: 'text',
              color: 'transparent',
            }}
          >
            SHARP
          </Typography>
          <Typography variant="caption" color="text.secondary" sx={{ fontSize: 10, letterSpacing: 0.4 }}>
            Hospital Intelligence
          </Typography>
        </Box>
      )}
    </Box>
  );
}
