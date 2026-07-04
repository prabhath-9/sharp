import { useState } from 'react';
import { Link as RouterLink, useNavigate, useLocation } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { Box, TextField, Button, Stack, Link, Typography, Divider, Chip } from '@mui/material';
import LoginRoundedIcon from '@mui/icons-material/LoginRounded';
import AuthShell from './AuthShell';
import { useAuth } from '../../auth/AuthContext';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

const DEMO = [
  ['admin', 'Admin'],
  ['dr.rao', 'Doctor'],
  ['nurse.jane', 'Nurse'],
  ['reception', 'Reception'],
];

export default function LoginPage() {
  const { login } = useAuth();
  const { notify } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const [loading, setLoading] = useState(false);

  const { register, handleSubmit, setValue, formState: { errors } } = useForm({
    defaultValues: { usernameOrEmail: '', password: '' },
  });

  const from = location.state?.from?.pathname || '/dashboard';

  const onSubmit = async (values) => {
    setLoading(true);
    try {
      await login(values);
      notify('Welcome back to SHARP', 'success');
      navigate(from, { replace: true });
    } catch (err) {
      notify(apiErrorMessage(err, 'Login failed'), 'error');
    } finally {
      setLoading(false);
    }
  };

  const useDemo = (username) => {
    setValue('usernameOrEmail', username);
    setValue('password', 'password');
  };

  return (
    <AuthShell title="Welcome back" subtitle="Sign in to your SHARP workspace">
      <Box component="form" onSubmit={handleSubmit(onSubmit)}>
        <Stack spacing={2.2}>
          <TextField
            label="Username or email"
            autoFocus
            error={!!errors.usernameOrEmail}
            helperText={errors.usernameOrEmail?.message}
            {...register('usernameOrEmail', { required: 'Required' })}
          />
          <TextField
            label="Password"
            type="password"
            error={!!errors.password}
            helperText={errors.password?.message}
            {...register('password', { required: 'Required' })}
          />
          <Box sx={{ textAlign: 'right' }}>
            <Link component={RouterLink} to="/forgot-password" underline="hover" variant="body2">
              Forgot password?
            </Link>
          </Box>
          <Button
            type="submit"
            variant="contained"
            size="large"
            disabled={loading}
            startIcon={<LoginRoundedIcon />}
          >
            {loading ? 'Signing in…' : 'Sign in'}
          </Button>
        </Stack>
      </Box>

      <Divider sx={{ my: 3 }}>
        <Typography variant="caption" color="text.secondary">
          demo accounts · password: password
        </Typography>
      </Divider>
      <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap justifyContent="center">
        {DEMO.map(([username, label]) => (
          <Chip key={username} label={label} onClick={() => useDemo(username)} variant="outlined" size="small" />
        ))}
      </Stack>

      <Typography variant="body2" color="text.secondary" align="center" sx={{ mt: 3 }}>
        New here?{' '}
        <Link component={RouterLink} to="/register" underline="hover" fontWeight={700}>
          Create an account
        </Link>
      </Typography>
    </AuthShell>
  );
}
