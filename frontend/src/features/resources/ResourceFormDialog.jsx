import { useEffect } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { Stack, TextField, MenuItem } from '@mui/material';
import FormDialog from '../../components/FormDialog';

const TYPES = ['WHEELCHAIR', 'VENTILATOR', 'OXYGEN_CYLINDER', 'AMBULANCE', 'EQUIPMENT'];
const EMPTY = { name: '', type: 'EQUIPMENT', totalQuantity: 10, lowStockThreshold: 3 };

export default function ResourceFormDialog({ open, initial, loading, onClose, onSubmit }) {
  const editing = Boolean(initial?.id);
  const { register, handleSubmit, control, reset, formState: { errors } } = useForm({ defaultValues: EMPTY });

  useEffect(() => {
    reset(initial ? { ...EMPTY, ...initial } : EMPTY);
  }, [initial, reset, open]);

  const submit = handleSubmit((values) =>
    onSubmit({
      ...values,
      totalQuantity: Number(values.totalQuantity),
      lowStockThreshold: Number(values.lowStockThreshold),
    })
  );

  return (
    <FormDialog
      open={open}
      title={editing ? 'Edit resource' : 'New resource'}
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText={editing ? 'Save changes' : 'Create'}
    >
      <Stack spacing={2}>
        <TextField label="Name" error={!!errors.name} helperText={errors.name?.message}
          {...register('name', { required: 'Required' })} />
        <Controller
          name="type"
          control={control}
          render={({ field }) => (
            <TextField select label="Type" {...field}>
              {TYPES.map((t) => <MenuItem key={t} value={t}>{t.replace('_', ' ')}</MenuItem>)}
            </TextField>
          )}
        />
        <Stack direction="row" spacing={2}>
          <TextField fullWidth label="Total quantity" type="number" {...register('totalQuantity')} />
          <TextField fullWidth label="Low-stock threshold" type="number" {...register('lowStockThreshold')} />
        </Stack>
        {editing && (
          <TextField
            label="Currently available" value={initial?.availableQuantity ?? 0} disabled
            helperText="Use Consume/Restock from the card to change available quantity"
          />
        )}
      </Stack>
    </FormDialog>
  );
}
