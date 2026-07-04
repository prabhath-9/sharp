import { useEffect, useState } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { useQuery } from '@tanstack/react-query';
import { Stack, TextField, MenuItem, Autocomplete, Alert } from '@mui/material';
import FormDialog from '../../components/FormDialog';
import { patientsApi } from '../../api/patientsApi';
import { departmentsApi } from '../../api/departmentsApi';
import { useDebounce } from '../../hooks/useDebounce';

const BED_TYPES = ['GENERAL', 'ICU', 'PRIVATE', 'EMERGENCY'];
const EMPTY = { patient: null, bedType: 'GENERAL', preferredDepartmentId: '' };

export default function AllocateBedDialog({ open, loading, onClose, onSubmit }) {
  const { handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });
  const [patientSearch, setPatientSearch] = useState('');
  const debouncedSearch = useDebounce(patientSearch, 300);

  const { data: patients, isFetching } = useQuery({
    queryKey: ['patients', 'options', debouncedSearch],
    queryFn: () => patientsApi.list({ search: debouncedSearch || undefined, active: true, size: 10 }),
    enabled: open,
  });

  const { data: departments } = useQuery({
    queryKey: ['departments', 'options'],
    queryFn: () => departmentsApi.list({ size: 100, sort: 'name,asc' }),
    enabled: open,
  });

  useEffect(() => {
    if (open) reset(EMPTY);
  }, [open, reset]);

  const submit = handleSubmit((values) =>
    onSubmit({
      patientId: values.patient?.id,
      bedType: values.bedType,
      preferredDepartmentId: values.preferredDepartmentId || undefined,
    })
  );

  return (
    <FormDialog
      open={open}
      title="Smart bed allocation"
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText="Allocate best bed"
    >
      <Stack spacing={2}>
        <Alert severity="info" variant="outlined" sx={{ fontSize: 13 }}>
          The engine picks the best vacant bed automatically — preferred department first, then
          hospital-wide. Emergency requests overflow to a General bed if none are free.
        </Alert>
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
          name="bedType"
          control={control}
          render={({ field }) => (
            <TextField select label="Bed type needed" {...field}>
              {BED_TYPES.map((t) => <MenuItem key={t} value={t}>{t}</MenuItem>)}
            </TextField>
          )}
        />
        <Controller
          name="preferredDepartmentId"
          control={control}
          render={({ field }) => (
            <TextField select label="Preferred department (optional)" {...field}>
              <MenuItem value="">Any department</MenuItem>
              {(departments?.content ?? []).map((d) => (
                <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>
              ))}
            </TextField>
          )}
        />
      </Stack>
    </FormDialog>
  );
}
