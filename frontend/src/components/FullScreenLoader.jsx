import { Box, CircularProgress, Typography } from '@mui/material';
import { motion } from 'framer-motion';

export default function FullScreenLoader({ label = 'Loading…' }) {
  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        gap: 2,
      }}
    >
      <Box sx={{ display: 'grid', placeItems: 'center', gap: 2 }}>
        <motion.div
          animate={{ scale: [1, 1.12, 1], opacity: [0.7, 1, 0.7] }}
          transition={{ duration: 1.4, repeat: Infinity, ease: 'easeInOut' }}
        >
          <CircularProgress size={46} thickness={4} />
        </motion.div>
        <Typography variant="body2" color="text.secondary">
          {label}
        </Typography>
      </Box>
    </Box>
  );
}
