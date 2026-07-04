import { useEffect } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { useQuery } from '@tanstack/react-query';
import { Stack, TextField, MenuItem, Typography } from '@mui/material';
import FormDialog from '../../components/FormDialog';
import { doctorsApi } from '../../api/doctorsApi';

export default function AssignDoctorDialog({ open, targetCase, loading, onClose, onSubmit }) {
  const { handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: { doctorId: '' } });

  const { data: doctors } = useQuery({
    queryKey: ['doctors', 'options'],
    queryFn: () => doctorsApi.list({ size: 100, sort: 'fullName,asc' }),
    enabled: open,
  });

  useEffect(() => {
    if (open) reset({ doctorId: '' });
  }, [open, reset]);

  const submit = handleSubmit((values) => onSubmit(values.doctorId));

  return (
    <FormDialog
      open={open}
      title="Assign a doctor"
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText="Assign"
    >
      <Stack spacing={2}>
        {targetCase && (
          <Typography variant="body2" color="text.secondary">
            Assigning for <strong>{targetCase.patientName}</strong> — {targetCase.emergencyType}
          </Typography>
        )}
        <Controller
          name="doctorId"
          control={control}
          rules={{ required: 'Select a doctor' }}
          render={({ field }) => (
            <TextField select label="Doctor" error={!!errors.doctorId} helperText={errors.doctorId?.message} {...field}>
              {(doctors?.content ?? []).map((d) => (
                <MenuItem key={d.id} value={d.id}>
                  {d.fullName} — {d.specialization} ({d.availability.replace('_', ' ')})
                </MenuItem>
              ))}
            </TextField>
          )}
        />
      </Stack>
    </FormDialog>
  );
}
