import {
  Dialog, DialogTitle, DialogContent, DialogActions, Button, IconButton, Box,
} from '@mui/material';
import CloseRoundedIcon from '@mui/icons-material/CloseRounded';

/** A reusable modal that wraps a form; the caller supplies fields + submit handler. */
export default function FormDialog({
  open, title, onClose, onSubmit, submitText = 'Save', loading = false, children, maxWidth = 'sm',
}) {
  return (
    <Dialog open={open} onClose={onClose} maxWidth={maxWidth} fullWidth
            PaperProps={{ component: 'form', onSubmit }}>
      <DialogTitle sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        {title}
        <IconButton onClick={onClose} size="small">
          <CloseRoundedIcon fontSize="small" />
        </IconButton>
      </DialogTitle>
      <DialogContent dividers>
        <Box sx={{ pt: 1 }}>{children}</Box>
      </DialogContent>
      <DialogActions sx={{ p: 2 }}>
        <Button onClick={onClose} color="inherit">
          Cancel
        </Button>
        <Button type="submit" variant="contained" disabled={loading}>
          {loading ? 'Saving…' : submitText}
        </Button>
      </DialogActions>
    </Dialog>
  );
}
