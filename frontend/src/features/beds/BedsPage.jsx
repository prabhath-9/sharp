import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { motion } from 'framer-motion';
import {
  Box, Card, CardContent, Typography, Chip, Button, Stack, TextField, MenuItem, alpha,
} from '@mui/material';
import HotelRoundedIcon from '@mui/icons-material/HotelRounded';
import BuildRoundedIcon from '@mui/icons-material/BuildRounded';
import BoltRoundedIcon from '@mui/icons-material/BoltRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import ConfirmDialog from '../../components/ConfirmDialog';
import AllocateBedDialog from './AllocateBedDialog';
import { bedsApi } from '../../api/bedsApi';
import { departmentsApi } from '../../api/departmentsApi';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

const BED_TYPES = ['GENERAL', 'ICU', 'PRIVATE', 'EMERGENCY'];
const STATUSES = ['VACANT', 'OCCUPIED', 'RESERVED', 'MAINTENANCE'];

const STATUS_STYLE = {
  VACANT: { color: 'success', label: 'Vacant' },
  OCCUPIED: { color: 'error', label: 'Occupied' },
  RESERVED: { color: 'warning', label: 'Reserved' },
  MAINTENANCE: { color: 'default', label: 'Maintenance' },
};

export default function BedsPage() {
  const { notify } = useToast();
  const qc = useQueryClient();

  const [departmentId, setDepartmentId] = useState('');
  const [bedType, setBedType] = useState('');
  const [status, setStatus] = useState('');
  const [allocateOpen, setAllocateOpen] = useState(false);
  const [releaseTarget, setReleaseTarget] = useState(null);

  const { data: departments } = useQuery({
    queryKey: ['departments', 'options'],
    queryFn: () => departmentsApi.list({ size: 100, sort: 'name,asc' }),
  });

  const { data: beds, isLoading } = useQuery({
    queryKey: ['beds', { departmentId, bedType, status }],
    queryFn: () => bedsApi.list({
      departmentId: departmentId || undefined,
      type: bedType || undefined,
      status: status || undefined,
      size: 100,
      sort: 'bedNumber,asc',
    }),
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['beds'] });

  const allocateMutation = useMutation({
    mutationFn: (body) => bedsApi.allocate(body),
    onSuccess: (res) => {
      notify(`Allocated bed ${res.bed.bedNumber} for ${res.admission.patientName}`, 'success');
      setAllocateOpen(false);
      invalidate();
    },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const releaseMutation = useMutation({
    mutationFn: (id) => bedsApi.release(id),
    onSuccess: () => { notify('Bed released', 'success'); setReleaseTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const rows = beds?.content ?? [];
  const summary = STATUSES.map((s) => ({ status: s, count: rows.filter((b) => b.status === s).length }));

  return (
    <PageTransition>
      <PageHeader
        title="Beds"
        subtitle="Ward occupancy and smart bed allocation"
        action={
          <Button variant="contained" color="error" startIcon={<BoltRoundedIcon />} onClick={() => setAllocateOpen(true)}>
            Allocate bed
          </Button>
        }
      />

      <Stack direction="row" spacing={1.5} sx={{ mb: 2, flexWrap: 'wrap' }}>
        {summary.map((s) => {
          const style = STATUS_STYLE[s.status];
          return (
            <Chip
              key={s.status}
              label={`${style.label}: ${s.count}`}
              color={style.color === 'default' ? undefined : style.color}
              variant={status === s.status ? 'filled' : 'outlined'}
              onClick={() => setStatus(status === s.status ? '' : s.status)}
              sx={{ fontWeight: 700, cursor: 'pointer' }}
            />
          );
        })}
      </Stack>

      <Stack direction="row" spacing={1.5} sx={{ mb: 3, flexWrap: 'wrap' }}>
        <TextField select size="small" label="Department" sx={{ minWidth: 180 }}
          value={departmentId} onChange={(e) => setDepartmentId(e.target.value)}>
          <MenuItem value="">All departments</MenuItem>
          {(departments?.content ?? []).map((d) => <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>)}
        </TextField>
        <TextField select size="small" label="Bed type" sx={{ minWidth: 150 }}
          value={bedType} onChange={(e) => setBedType(e.target.value)}>
          <MenuItem value="">All types</MenuItem>
          {BED_TYPES.map((t) => <MenuItem key={t} value={t}>{t}</MenuItem>)}
        </TextField>
      </Stack>

      {!isLoading && rows.length === 0 && (
        <Card sx={{ p: 6, textAlign: 'center' }}>
          <HotelRoundedIcon sx={{ fontSize: 44, opacity: 0.3, mb: 1 }} />
          <Typography color="text.secondary">No beds match these filters.</Typography>
        </Card>
      )}

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', md: 'repeat(3, 1fr)', lg: 'repeat(4, 1fr)' }, gap: 2 }}>
        {rows.map((bed, i) => {
          const style = STATUS_STYLE[bed.status];
          const Icon = bed.status === 'MAINTENANCE' ? BuildRoundedIcon : HotelRoundedIcon;
          return (
            <motion.div key={bed.id} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.25, delay: i * 0.015 }}>
              <Card sx={{ height: '100%', borderTop: (t) => `3px solid ${style.color === 'default' ? t.palette.text.disabled : t.palette[style.color].main}` }}>
                <CardContent>
                  <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                    <Box>
                      <Typography variant="subtitle1" fontWeight={800}>{bed.bedNumber}</Typography>
                      <Typography variant="caption" color="text.secondary">{bed.departmentName}</Typography>
                    </Box>
                    <Icon fontSize="small" sx={(t) => ({ color: style.color === 'default' ? t.palette.text.disabled : t.palette[style.color].main })} />
                  </Stack>
                  <Stack direction="row" spacing={1} sx={{ mt: 1.5 }}>
                    <Chip label={bed.bedType} size="small" variant="outlined" />
                    <Chip
                      label={style.label}
                      size="small"
                      color={style.color === 'default' ? undefined : style.color}
                      sx={style.color === 'default' ? { bgcolor: (t) => alpha(t.palette.text.primary, 0.08) } : { fontWeight: 700 }}
                    />
                  </Stack>
                  {bed.status === 'OCCUPIED' && (
                    <Button
                      size="small" fullWidth variant="outlined" color="success" sx={{ mt: 2 }}
                      onClick={() => setReleaseTarget(bed)}
                    >
                      Release
                    </Button>
                  )}
                </CardContent>
              </Card>
            </motion.div>
          );
        })}
      </Box>

      <AllocateBedDialog
        open={allocateOpen}
        loading={allocateMutation.isPending}
        onClose={() => setAllocateOpen(false)}
        onSubmit={(body) => allocateMutation.mutate(body)}
      />

      <ConfirmDialog
        open={!!releaseTarget}
        title="Release this bed?"
        message={`This discharges the current patient from bed ${releaseTarget?.bedNumber} and marks it vacant.`}
        confirmText="Release"
        confirmColor="success"
        loading={releaseMutation.isPending}
        onConfirm={() => releaseMutation.mutate(releaseTarget.id)}
        onClose={() => setReleaseTarget(null)}
      />
    </PageTransition>
  );
}
