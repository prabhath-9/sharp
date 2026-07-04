import { useState } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { useForm, Controller } from 'react-hook-form';
import {
  Box, TextField, Button, Stack, Link, Typography, MenuItem,
} from '@mui/material';
import PersonAddRoundedIcon from '@mui/icons-material/PersonAddRounded';
import AuthShell from './AuthShell';
import { useAuth } from '../../auth/AuthContext';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

const ROLES = ['PATIENT', 'DOCTOR', 'NURSE', 'RECEPTIONIST', 'PHARMACIST', 'ADMIN'];

export default function RegisterPage() {
  const { register: signup } = useAuth();
  const { notify } = useToast();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);

  const { register, handleSubmit, control, formState: { errors } } = useForm({
    defaultValues: { username: '', email: '', fullName: '', phone: '', password: '', role: 'PATIENT' },
  });

  const onSubmit = async (values) => {
    setLoading(true);
    try {
      await signup(values);
      notify('Account created — welcome to SHARP', 'success');
      navigate('/dashboard', { replace: true });
    } catch (err) {
      notify(apiErrorMessage(err, 'Registration failed'), 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthShell title="Create your account" subtitle="Join the SHARP operations platform">
      <Box component="form" onSubmit={handleSubmit(onSubmit)}>
        <Stack spacing={2}>
          <TextField
            label="Full name"
            error={!!errors.fullName}
            helperText={errors.fullName?.message}
            {...register('fullName', { required: 'Required' })}
          />
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
            <TextField
              fullWidth
              label="Username"
              error={!!errors.username}
              helperText={errors.username?.message}
              {...register('username', { required: 'Required', minLength: { value: 3, message: 'Min 3 chars' } })}
            />
            <TextField
              fullWidth
              label="Phone"
              {...register('phone')}
            />
          </Stack>
          <TextField
            label="Email"
            type="email"
            error={!!errors.email}
            helperText={errors.email?.message}
            {...register('email', { required: 'Required' })}
          />
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
            <TextField
              fullWidth
              label="Password"
              type="password"
              error={!!errors.password}
              helperText={errors.password?.message}
              {...register('password', { required: 'Required', minLength: { value: 6, message: 'Min 6 chars' } })}
            />
            <Controller
              name="role"
              control={control}
              render={({ field }) => (
                <TextField select fullWidth label="Role" {...field}>
                  {ROLES.map((r) => (
                    <MenuItem key={r} value={r}>{r}</MenuItem>
                  ))}
                </TextField>
              )}
            />
          </Stack>
          <Button
            type="submit"
            variant="contained"
            size="large"
            disabled={loading}
            startIcon={<PersonAddRoundedIcon />}
          >
            {loading ? 'Creating…' : 'Create account'}
          </Button>
        </Stack>
      </Box>

      <Typography variant="body2" color="text.secondary" align="center" sx={{ mt: 3 }}>
        Already have an account?{' '}
        <Link component={RouterLink} to="/login" underline="hover" fontWeight={700}>
          Sign in
        </Link>
      </Typography>
    </AuthShell>
  );
}
