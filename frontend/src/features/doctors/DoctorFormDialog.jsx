import { useEffect } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { useQuery } from '@tanstack/react-query';
import { Stack, TextField, MenuItem } from '@mui/material';
import FormDialog from '../../components/FormDialog';
import { departmentsApi } from '../../api/departmentsApi';

const AVAILABILITY = ['AVAILABLE', 'BUSY', 'OFF_DUTY', 'ON_LEAVE'];
const EMPTY = {
  fullName: '', email: '', phone: '', departmentId: '', specialization: '',
  licenseNo: '', availability: 'AVAILABLE', maxDailyPatients: 20,
};

export default function DoctorFormDialog({ open, initial, loading, onClose, onSubmit }) {
  const editing = Boolean(initial?.id);
  const { register, handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });

  const { data: departments } = useQuery({
    queryKey: ['departments', 'options'],
    queryFn: () => departmentsApi.list({ size: 100, sort: 'name,asc' }),
    enabled: open,
  });

  useEffect(() => {
    reset(initial ? { ...EMPTY, ...initial } : EMPTY);
  }, [initial, reset, open]);

  const submit = handleSubmit((values) =>
    onSubmit({ ...values, maxDailyPatients: Number(values.maxDailyPatients) || 20 })
  );

  return (
    <FormDialog
      open={open}
      title={editing ? 'Edit doctor' : 'New doctor'}
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText={editing ? 'Save changes' : 'Create'}
    >
      <Stack spacing={2}>
        <TextField label="Full name" error={!!errors.fullName} helperText={errors.fullName?.message}
          {...register('fullName', { required: 'Required' })} />
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField fullWidth label="Email" type="email" {...register('email')} />
          <TextField fullWidth label="Phone" {...register('phone')} />
        </Stack>
        <Controller
          name="departmentId"
          control={control}
          rules={{ required: 'Required' }}
          render={({ field }) => (
            <TextField select label="Department" error={!!errors.departmentId}
              helperText={errors.departmentId?.message} {...field}>
              {(departments?.content ?? []).map((d) => (
                <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>
              ))}
            </TextField>
          )}
        />
        <TextField label="Specialization" error={!!errors.specialization}
          helperText={errors.specialization?.message} {...register('specialization', { required: 'Required' })} />
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField fullWidth label="License no." error={!!errors.licenseNo}
            helperText={errors.licenseNo?.message} {...register('licenseNo', { required: 'Required' })} />
          <TextField fullWidth label="Max daily patients" type="number" {...register('maxDailyPatients')} />
        </Stack>
        <Controller
          name="availability"
          control={control}
          render={({ field }) => (
            <TextField select label="Availability" {...field}>
              {AVAILABILITY.map((a) => (
                <MenuItem key={a} value={a}>{a.replace('_', ' ')}</MenuItem>
              ))}
            </TextField>
          )}
        />
      </Stack>
    </FormDialog>
  );
}
