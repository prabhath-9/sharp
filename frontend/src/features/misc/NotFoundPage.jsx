import { useNavigate } from 'react-router-dom';
import { Box, Button, Typography } from '@mui/material';
import { BRAND_GRADIENT } from '../../app/theme';

export default function NotFoundPage() {
  const navigate = useNavigate();
  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', textAlign: 'center', p: 3 }}>
      <Box>
        <Typography
          sx={{
            fontSize: 120,
            fontWeight: 900,
            lineHeight: 1,
            backgroundImage: BRAND_GRADIENT,
            backgroundClip: 'text',
            WebkitBackgroundClip: 'text',
            color: 'transparent',
          }}
        >
          404
        </Typography>
        <Typography variant="h6" sx={{ mb: 2 }}>
          This page checked out of the hospital.
        </Typography>
        <Button variant="contained" onClick={() => navigate('/dashboard')}>
          Back to dashboard
        </Button>
      </Box>
    </Box>
  );
}
