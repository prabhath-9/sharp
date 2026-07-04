import { Chip } from '@mui/material';

const COLOR_MAP = {
  // doctor availability
  AVAILABLE: 'success',
  BUSY: 'warning',
  OFF_DUTY: 'default',
  ON_LEAVE: 'info',
  // generic
  ACTIVE: 'success',
  INACTIVE: 'default',
  MALE: 'info',
  FEMALE: 'secondary',
  OTHER: 'default',
};

export default function StatusChip({ value, label, color }) {
  const resolved = color || COLOR_MAP[String(value).toUpperCase()] || 'default';
  return (
    <Chip
      size="small"
      color={resolved}
      variant={resolved === 'default' ? 'outlined' : 'filled'}
      label={label ?? value}
      sx={{ fontWeight: 600 }}
    />
  );
}
