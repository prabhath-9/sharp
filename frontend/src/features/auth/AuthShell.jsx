import { Box, Card, Typography, Stack } from '@mui/material';
import CheckCircleRoundedIcon from '@mui/icons-material/CheckCircleRounded';
import { motion } from 'framer-motion';
import Logo from '../../components/Logo';
import { BRAND_GRADIENT } from '../../app/theme';

const HIGHLIGHTS = [
  'Emergency priority engine that never lets a patient starve',
  'Smart bed allocation across ICU, wards & private rooms',
  'Live occupancy, workload & resource intelligence',
];

export default function AuthShell({ title, subtitle, children }) {
  return (
    <Box sx={{ minHeight: '100vh', display: 'flex' }}>
      {/* Brand panel */}
      <Box
        sx={{
          flex: 1.1,
          display: { xs: 'none', md: 'flex' },
          flexDirection: 'column',
          justifyContent: 'space-between',
          p: 6,
          color: '#fff',
          backgroundImage: BRAND_GRADIENT,
          position: 'relative',
          overflow: 'hidden',
        }}
      >
        <Box sx={{ position: 'relative', zIndex: 1 }}>
          <Logo />
        </Box>

        <Box sx={{ position: 'relative', zIndex: 1 }}>
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6 }}
          >
            <Typography variant="h3" sx={{ fontWeight: 800, mb: 2, maxWidth: 460 }}>
              Optimizing hospital operations through intelligence.
            </Typography>
            <Stack spacing={1.5} sx={{ mt: 4 }}>
              {HIGHLIGHTS.map((h) => (
                <Stack key={h} direction="row" spacing={1.5} alignItems="center">
                  <CheckCircleRoundedIcon sx={{ opacity: 0.9 }} />
                  <Typography sx={{ opacity: 0.95 }}>{h}</Typography>
                </Stack>
              ))}
            </Stack>
          </motion.div>
        </Box>

        <Typography variant="caption" sx={{ opacity: 0.8, position: 'relative', zIndex: 1 }}>
          SHARP · Smart Hospital Resource & Patient Flow Intelligence Platform
        </Typography>

        {/* decorative orbs */}
        <Box sx={{ position: 'absolute', top: -80, right: -80, width: 340, height: 340, borderRadius: '50%', background: 'rgba(255,255,255,0.12)' }} />
        <Box sx={{ position: 'absolute', bottom: -120, left: -60, width: 300, height: 300, borderRadius: '50%', background: 'rgba(255,255,255,0.08)' }} />
      </Box>

      {/* Form panel */}
      <Box sx={{ flex: 1, display: 'grid', placeItems: 'center', p: { xs: 2, sm: 4 } }}>
        <motion.div
          initial={{ opacity: 0, y: 16 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.4 }}
          style={{ width: '100%', maxWidth: 420 }}
        >
          <Box sx={{ display: { md: 'none' }, mb: 3 }}>
            <Logo />
          </Box>
          <Card sx={{ p: { xs: 3, sm: 4 } }}>
            <Typography variant="h5" sx={{ mb: 0.5 }}>
              {title}
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              {subtitle}
            </Typography>
            {children}
          </Card>
        </motion.div>
      </Box>
    </Box>
  );
}
