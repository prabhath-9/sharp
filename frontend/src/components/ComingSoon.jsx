import { Box, Card, Typography, Chip } from '@mui/material';
import ConstructionRoundedIcon from '@mui/icons-material/ConstructionRounded';
import { motion } from 'framer-motion';
import PageTransition from './PageTransition';

export default function ComingSoon({ title, slice }) {
  return (
    <PageTransition>
      <Card sx={{ p: 6, textAlign: 'center', maxWidth: 560, mx: 'auto', mt: 6 }}>
        <motion.div
          animate={{ y: [0, -8, 0] }}
          transition={{ duration: 2.4, repeat: Infinity, ease: 'easeInOut' }}
        >
          <Box
            sx={{
              width: 72,
              height: 72,
              mx: 'auto',
              mb: 2,
              borderRadius: 4,
              display: 'grid',
              placeItems: 'center',
              color: 'primary.main',
              bgcolor: (t) => t.palette.action.hover,
            }}
          >
            <ConstructionRoundedIcon fontSize="large" />
          </Box>
        </motion.div>
        <Typography variant="h5" gutterBottom>
          {title}
        </Typography>
        <Typography color="text.secondary" sx={{ mb: 2 }}>
          This module is on the roadmap and lands in a later slice.
        </Typography>
        {slice && <Chip label={slice} color="primary" variant="outlined" />}
      </Card>
    </PageTransition>
  );
}
