import { Card, CardContent, Typography, Box, Stack, Avatar, Chip } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import StatusChip from '../../components/StatusChip';

function initials(name = '') {
  return name.split(' ').map((n) => n[0]).filter(Boolean).slice(0, 2).join('').toUpperCase();
}

function timeAgo(iso) {
  const diffMs = Date.now() - new Date(iso).getTime();
  const mins = Math.floor(diffMs / 60000);
  if (mins < 1) return 'just now';
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  return `${Math.floor(hrs / 24)}d ago`;
}

export default function RecentPatientsCard({ patients = [] }) {
  const navigate = useNavigate();

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Recently Registered
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Newest patients in the registry
        </Typography>

        {patients.length === 0 ? (
          <Box sx={{ py: 4, textAlign: 'center', color: 'text.secondary' }}>
            <Typography variant="body2">No patients registered yet</Typography>
          </Box>
        ) : (
          <Stack spacing={1.5}>
            {patients.map((p) => (
              <Stack
                key={p.id}
                direction="row"
                alignItems="center"
                spacing={1.5}
                onClick={() => navigate('/patients')}
                sx={{
                  cursor: 'pointer',
                  p: 1,
                  borderRadius: 2,
                  '&:hover': { bgcolor: 'action.hover' },
                }}
              >
                <Avatar sx={{ width: 36, height: 36, fontSize: 13, bgcolor: 'primary.main' }}>
                  {initials(p.fullName)}
                </Avatar>
                <Box sx={{ flex: 1, minWidth: 0 }}>
                  <Typography variant="body2" fontWeight={700} noWrap>
                    {p.fullName}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    {p.mrn}
                  </Typography>
                </Box>
                <StatusChip value={p.gender} />
                <Chip label={timeAgo(p.createdAt)} size="small" variant="outlined" sx={{ fontWeight: 500 }} />
              </Stack>
            ))}
          </Stack>
        )}
      </CardContent>
    </Card>
  );
}
