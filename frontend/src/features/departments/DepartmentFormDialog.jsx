import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { Stack, TextField } from '@mui/material';
import FormDialog from '../../components/FormDialog';

const EMPTY = { name: '', code: '', description: '', floor: '', capacity: '' };

export default function DepartmentFormDialog({ open, initial, loading, onClose, onSubmit }) {
  const editing = Boolean(initial?.id);
  const { register, handleSubmit, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });

  useEffect(() => {
    reset(initial ? { ...EMPTY, ...initial } : EMPTY);
  }, [initial, reset, open]);

  const submit = handleSubmit((values) =>
    onSubmit({
      ...values,
      floor: values.floor === '' ? null : Number(values.floor),
      capacity: values.capacity === '' ? null : Number(values.capacity),
    })
  );

  return (
    <FormDialog
      open={open}
      title={editing ? 'Edit department' : 'New department'}
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText={editing ? 'Save changes' : 'Create'}
    >
      <Stack spacing={2}>
        <TextField label="Name" error={!!errors.name} helperText={errors.name?.message}
          {...register('name', { required: 'Required' })} />
        <TextField label="Code" error={!!errors.code} helperText={errors.code?.message}
          {...register('code', { required: 'Required', maxLength: { value: 15, message: 'Max 15' } })} />
        <TextField label="Description" multiline minRows={2} {...register('description')} />
        <Stack direction="row" spacing={2}>
          <TextField fullWidth label="Floor" type="number" {...register('floor')} />
          <TextField fullWidth label="Capacity" type="number" {...register('capacity')} />
        </Stack>
      </Stack>
    </FormDialog>
  );
}
