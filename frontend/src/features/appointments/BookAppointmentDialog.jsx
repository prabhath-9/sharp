import { useEffect, useState } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { useQuery } from '@tanstack/react-query';
import { Stack, TextField, MenuItem, Autocomplete } from '@mui/material';
import FormDialog from '../../components/FormDialog';
import { patientsApi } from '../../api/patientsApi';
import { doctorsApi } from '../../api/doctorsApi';
import { useDebounce } from '../../hooks/useDebounce';

const EMPTY = { patient: null, doctorId: '', scheduledAt: '', reason: '' };

function toDatetimeLocalMin() {
  const d = new Date(Date.now() + 5 * 60000); // 5 min from now, matches @Future
  d.setSeconds(0, 0);
  return d.toISOString().slice(0, 16);
}

export default function BookAppointmentDialog({ open, loading, onClose, onSubmit }) {
  const { handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });
  const [patientSearch, setPatientSearch] = useState('');
  const debouncedSearch = useDebounce(patientSearch, 300);

  const { data: patients, isFetching } = useQuery({
    queryKey: ['patients', 'options', debouncedSearch],
    queryFn: () => patientsApi.list({ search: debouncedSearch || undefined, active: true, size: 10 }),
    enabled: open,
  });

  const { data: doctors } = useQuery({
    queryKey: ['doctors', 'options'],
    queryFn: () => doctorsApi.list({ size: 100, sort: 'fullName,asc' }),
    enabled: open,
  });

  useEffect(() => {
    if (open) reset(EMPTY);
  }, [open, reset]);

  const submit = handleSubmit((values) => {
    const doctor = doctors?.content?.find((d) => d.id === values.doctorId);
    onSubmit({
      patientId: values.patient?.id,
      doctorId: values.doctorId,
      departmentId: doctor?.departmentId,
      scheduledAt: values.scheduledAt ? new Date(values.scheduledAt).toISOString() : null,
      reason: values.reason,
    });
  });

  return (
    <FormDialog
      open={open}
      title="Book appointment"
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText="Book"
    >
      <Stack spacing={2}>
        <Controller
          name="patient"
          control={control}
          rules={{ required: 'Select a patient' }}
          render={({ field: { onChange, value } }) => (
            <Autocomplete
              options={patients?.content ?? []}
              loading={isFetching}
              value={value}
              onChange={(_e, val) => onChange(val)}
              onInputChange={(_e, val) => setPatientSearch(val)}
              getOptionLabel={(p) => (p ? `${p.fullName} (${p.mrn})` : '')}
              isOptionEqualToValue={(a, b) => a.id === b.id}
              renderInput={(params) => (
                <TextField {...params} label="Patient" placeholder="Search by name or MRN…"
                  error={!!errors.patient} helperText={errors.patient?.message} />
              )}
            />
          )}
        />
        <Controller
          name="doctorId"
          control={control}
          rules={{ required: 'Select a doctor' }}
          render={({ field }) => (
            <TextField select label="Doctor" error={!!errors.doctorId} helperText={errors.doctorId?.message} {...field}>
              {(doctors?.content ?? []).map((d) => (
                <MenuItem key={d.id} value={d.id}>{d.fullName} — {d.specialization}</MenuItem>
              ))}
            </TextField>
          )}
        />
        <Controller
          name="scheduledAt"
          control={control}
          rules={{ required: 'Select a date & time' }}
          render={({ field }) => (
            <TextField
              type="datetime-local" label="Date & time" InputLabelProps={{ shrink: true }}
              inputProps={{ min: toDatetimeLocalMin() }}
              error={!!errors.scheduledAt} helperText={errors.scheduledAt?.message}
              {...field}
            />
          )}
        />
        <Controller
          name="reason"
          control={control}
          render={({ field }) => <TextField label="Reason" {...field} />}
        />
      </Stack>
    </FormDialog>
  );
}
