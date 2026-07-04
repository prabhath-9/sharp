import { useEffect, useState } from 'react';
import { Stack, ToggleButton, ToggleButtonGroup, TextField, Typography } from '@mui/material';
import FormDialog from '../../components/FormDialog';

export default function AdjustQuantityDialog({ open, target, loading, onClose, onSubmit }) {
  const [mode, setMode] = useState('CONSUME');
  const [amount, setAmount] = useState(1);

  useEffect(() => {
    if (open) { setMode('CONSUME'); setAmount(1); }
  }, [open]);

  const max = mode === 'CONSUME' ? target?.availableQuantity ?? 0 : (target?.totalQuantity ?? 0) - (target?.availableQuantity ?? 0);

  const submit = (e) => {
    e.preventDefault();
    const delta = mode === 'CONSUME' ? -Math.abs(amount) : Math.abs(amount);
    onSubmit(delta);
  };

  return (
    <FormDialog
      open={open}
      title={`Adjust stock — ${target?.name ?? ''}`}
      onClose={onClose}
      onSubmit={submit}
      loading={loading}
      submitText={mode === 'CONSUME' ? 'Consume' : 'Restock'}
    >
      <Stack spacing={2.5}>
        <Typography variant="body2" color="text.secondary">
          Currently {target?.availableQuantity} / {target?.totalQuantity} available.
        </Typography>
        <ToggleButtonGroup
          exclusive fullWidth color="primary"
          value={mode}
          onChange={(_e, val) => {
            if (!val) return;
            setMode(val);
            setAmount(1);
          }}
        >
          <ToggleButton value="CONSUME">Consume</ToggleButton>
          <ToggleButton value="RESTOCK">Restock</ToggleButton>
        </ToggleButtonGroup>
        <TextField
          label="Quantity" type="number" value={amount}
          onChange={(e) => setAmount(Math.max(1, Math.min(max || 1, Number(e.target.value) || 1)))}
          inputProps={{ min: 1, max: max || 1 }}
          helperText={max === 0 ? 'Nothing available to move in this direction' : `Max: ${max}`}
        />
      </Stack>
    </FormDialog>
  );
}
