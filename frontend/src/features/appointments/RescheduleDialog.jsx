import { useEffect } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { Stack, TextField, Typography } from '@mui/material';
import FormDialog from '../../components/FormDialog';

function toDatetimeLocalMin() {
  const d = new Date(Date.now() + 5 * 60000);
  d.setSeconds(0, 0);
  return d.toISOString().slice(0, 16);
}

export default function RescheduleDialog({ open, target, loading, onClose, onSubmit }) {
  const { handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: { scheduledAt: '' } });

  useEffect(() => {
    if (open) reset({ scheduledAt: '' });
  }, [open, reset]);

  const submit = handleSubmit((values) =>
    onSubmit(values.scheduledAt ? new Date(values.scheduledAt).toISOString() : null)
  );

  return (
    <FormDialog
      open={open}
      title="Reschedule appointment"
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText="Reschedule"
    >
      <Stack spacing={2}>
        {target && (
          <Typography variant="body2" color="text.secondary">
            {target.patientName} with {target.doctorName}
          </Typography>
        )}
        <Controller
          name="scheduledAt"
          control={control}
          rules={{ required: 'Select a new date & time' }}
          render={({ field }) => (
            <TextField
              type="datetime-local" label="New date & time" InputLabelProps={{ shrink: true }}
              inputProps={{ min: toDatetimeLocalMin() }}
              error={!!errors.scheduledAt} helperText={errors.scheduledAt?.message}
              {...field}
            />
          )}
        />
      </Stack>
    </FormDialog>
  );
}
