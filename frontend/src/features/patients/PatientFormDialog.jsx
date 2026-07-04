import { useEffect } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { Stack, TextField, MenuItem } from '@mui/material';
import FormDialog from '../../components/FormDialog';

const GENDERS = ['MALE', 'FEMALE', 'OTHER'];
const EMPTY = {
  fullName: '', dateOfBirth: '', gender: 'MALE', bloodGroup: '',
  phone: '', email: '', address: '', emergencyContact: '',
};

export default function PatientFormDialog({ open, initial, loading, onClose, onSubmit }) {
  const editing = Boolean(initial?.id);
  const { register, handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });

  useEffect(() => {
    reset(initial ? { ...EMPTY, ...initial } : EMPTY);
  }, [initial, reset, open]);

  const submit = handleSubmit((values) => onSubmit(values));

  return (
    <FormDialog
      open={open}
      title={editing ? 'Edit patient' : 'Register patient'}
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText={editing ? 'Save changes' : 'Register'}
    >
      <Stack spacing={2}>
        <TextField label="Full name" error={!!errors.fullName} helperText={errors.fullName?.message}
          {...register('fullName', { required: 'Required' })} />
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField
            fullWidth label="Date of birth" type="date" InputLabelProps={{ shrink: true }}
            error={!!errors.dateOfBirth} helperText={errors.dateOfBirth?.message}
            {...register('dateOfBirth', { required: 'Required' })}
          />
          <Controller
            name="gender"
            control={control}
            render={({ field }) => (
              <TextField select fullWidth label="Gender" {...field}>
                {GENDERS.map((g) => (
                  <MenuItem key={g} value={g}>{g}</MenuItem>
                ))}
              </TextField>
            )}
          />
          <TextField fullWidth label="Blood group" {...register('bloodGroup')} />
        </Stack>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField fullWidth label="Phone" {...register('phone')} />
          <TextField fullWidth label="Email" type="email" {...register('email')} />
        </Stack>
        <TextField label="Address" {...register('address')} />
        <TextField label="Emergency contact" {...register('emergencyContact')} />
      </Stack>
    </FormDialog>
  );
}
