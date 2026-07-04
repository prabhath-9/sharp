import { Card, CardContent, Box, Typography, alpha } from '@mui/material';
import { motion } from 'framer-motion';
import AnimatedCounter from './AnimatedCounter';

const MotionCard = motion.create(Card);

export default function StatCard({ label, value, icon, color = 'primary', suffix, delay = 0 }) {
  return (
    <MotionCard
      initial={{ opacity: 0, y: 18 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.4, delay }}
      whileHover={{ y: -4 }}
      sx={{ height: '100%' }}
    >
      <CardContent sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
        <Box
          sx={(theme) => ({
            width: 52,
            height: 52,
            borderRadius: 3,
            display: 'grid',
            placeItems: 'center',
            color: theme.palette[color].main,
            backgroundColor: alpha(theme.palette[color].main, 0.14),
          })}
        >
          {icon}
        </Box>
        <Box>
          <Typography variant="h4" sx={{ fontWeight: 800, lineHeight: 1.1 }}>
            <AnimatedCounter value={value} />
            {suffix}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {label}
          </Typography>
        </Box>
      </CardContent>
    </MotionCard>
  );
}
