import { useEffect, useState } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { useQuery } from '@tanstack/react-query';
import { Stack, TextField, MenuItem, Autocomplete } from '@mui/material';
import FormDialog from '../../components/FormDialog';
import { patientsApi } from '../../api/patientsApi';
import { useDebounce } from '../../hooks/useDebounce';

const SEVERITIES = ['CRITICAL', 'SEVERE', 'MODERATE', 'MINOR'];
const COMMON_TYPES = [
  'Cardiac arrest', 'Stroke', 'Seizure', 'Trauma', 'Gunshot wound',
  'Breathing difficulty', 'Fracture - fall', 'High fever', 'Sprained ankle',
];
const EMPTY = { patient: null, severity: 'MODERATE', emergencyType: '' };

export default function EmergencyRegisterDialog({ open, loading, onClose, onSubmit }) {
  const { handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });
  const [patientSearch, setPatientSearch] = useState('');
  const debouncedSearch = useDebounce(patientSearch, 300);

  const { data: patients, isFetching } = useQuery({
    queryKey: ['patients', 'options', debouncedSearch],
    queryFn: () => patientsApi.list({ search: debouncedSearch || undefined, active: true, size: 10 }),
    enabled: open,
  });

  useEffect(() => {
    if (open) reset(EMPTY);
  }, [open, reset]);

  const submit = handleSubmit((values) =>
    onSubmit({ patientId: values.patient?.id, severity: values.severity, emergencyType: values.emergencyType })
  );

  return (
    <FormDialog
      open={open}
      title="Register emergency case"
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText="Register & triage"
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
          name="severity"
          control={control}
          render={({ field }) => (
            <TextField select label="Severity" {...field}>
              {SEVERITIES.map((s) => <MenuItem key={s} value={s}>{s}</MenuItem>)}
            </TextField>
          )}
        />
        <Controller
          name="emergencyType"
          control={control}
          rules={{ required: 'Required' }}
          render={({ field: { onChange, value } }) => (
            <Autocomplete
              freeSolo
              options={COMMON_TYPES}
              value={value}
              onInputChange={(_e, val) => onChange(val)}
              renderInput={(params) => (
                <TextField {...params} label="Emergency type" placeholder="e.g. Cardiac arrest"
                  error={!!errors.emergencyType} helperText={errors.emergencyType?.message} />
              )}
            />
          )}
        />
      </Stack>
    </FormDialog>
  );
}
