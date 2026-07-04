import { useState } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { Box, TextField, Button, Stack, Link, Typography, Alert } from '@mui/material';
import AuthShell from './AuthShell';
import { authApi } from '../../api/authApi';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

export default function ForgotPasswordPage() {
  const { notify } = useToast();
  const navigate = useNavigate();
  const [step, setStep] = useState('request'); // request | reset
  const [loading, setLoading] = useState(false);
  const [devToken, setDevToken] = useState(null);

  const requestForm = useForm({ defaultValues: { email: '' } });
  const resetForm = useForm({ defaultValues: { token: '', newPassword: '' } });

  const onRequest = async ({ email }) => {
    setLoading(true);
    try {
      const res = await authApi.forgotPassword({ email });
      notify(res.message || 'If that email exists, a reset link was sent', 'info');
      // Dev convenience: backend surfaces the token so you can complete the flow.
      if (res.data) {
        setDevToken(res.data);
        resetForm.setValue('token', res.data);
      }
      setStep('reset');
    } catch (err) {
      notify(apiErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  const onReset = async (values) => {
    setLoading(true);
    try {
      await authApi.resetPassword(values);
      notify('Password reset — please sign in', 'success');
      navigate('/login', { replace: true });
    } catch (err) {
      notify(apiErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthShell
      title={step === 'request' ? 'Reset your password' : 'Choose a new password'}
      subtitle={
        step === 'request'
          ? "Enter your email and we'll send a reset token"
          : 'Enter the reset token and your new password'
      }
    >
      {step === 'request' ? (
        <Box component="form" onSubmit={requestForm.handleSubmit(onRequest)}>
          <Stack spacing={2.2}>
            <TextField
              label="Email"
              type="email"
              autoFocus
              error={!!requestForm.formState.errors.email}
              helperText={requestForm.formState.errors.email?.message}
              {...requestForm.register('email', { required: 'Required' })}
            />
            <Button type="submit" variant="contained" size="large" disabled={loading}>
              {loading ? 'Sending…' : 'Send reset token'}
            </Button>
          </Stack>
        </Box>
      ) : (
        <Box component="form" onSubmit={resetForm.handleSubmit(onReset)}>
          <Stack spacing={2.2}>
            {devToken && (
              <Alert severity="info" sx={{ wordBreak: 'break-all' }}>
                Dev token prefilled below.
              </Alert>
            )}
            <TextField
              label="Reset token"
              error={!!resetForm.formState.errors.token}
              helperText={resetForm.formState.errors.token?.message}
              {...resetForm.register('token', { required: 'Required' })}
            />
            <TextField
              label="New password"
              type="password"
              error={!!resetForm.formState.errors.newPassword}
              helperText={resetForm.formState.errors.newPassword?.message}
              {...resetForm.register('newPassword', { required: 'Required', minLength: { value: 6, message: 'Min 6 chars' } })}
            />
            <Button type="submit" variant="contained" size="large" disabled={loading}>
              {loading ? 'Resetting…' : 'Reset password'}
            </Button>
          </Stack>
        </Box>
      )}

      <Typography variant="body2" color="text.secondary" align="center" sx={{ mt: 3 }}>
        <Link component={RouterLink} to="/login" underline="hover" fontWeight={700}>
          Back to sign in
        </Link>
      </Typography>
    </AuthShell>
  );
}
