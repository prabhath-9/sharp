import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { motion } from 'framer-motion';
import {
  Box, Card, CardContent, Typography, Chip, Button, Stack, TextField, MenuItem,
  IconButton, Tooltip, LinearProgress, Alert, AlertTitle,
} from '@mui/material';
import EditRoundedIcon from '@mui/icons-material/EditRounded';
import DeleteRoundedIcon from '@mui/icons-material/DeleteRounded';
import SwapVertRoundedIcon from '@mui/icons-material/SwapVertRounded';
import WarningAmberRoundedIcon from '@mui/icons-material/WarningAmberRounded';
import Inventory2RoundedIcon from '@mui/icons-material/Inventory2Rounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import ListToolbar from '../../components/ListToolbar';
import ConfirmDialog from '../../components/ConfirmDialog';
import StatusChip from '../../components/StatusChip';
import ResourceFormDialog from './ResourceFormDialog';
import AdjustQuantityDialog from './AdjustQuantityDialog';
import { resourcesApi } from '../../api/resourcesApi';
import { useToast } from '../../app/ToastProvider';
import { useAuth } from '../../auth/AuthContext';
import { apiErrorMessage } from '../../api/axios';
import { useDebounce } from '../../hooks/useDebounce';

const TYPES = ['WHEELCHAIR', 'VENTILATOR', 'OXYGEN_CYLINDER', 'AMBULANCE', 'EQUIPMENT'];
const STATUS_COLOR = { AVAILABLE: 'success', LOW: 'warning', OUT_OF_STOCK: 'error' };

export default function ResourcesPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();
  const qc = useQueryClient();
  const canManage = hasRole('ADMIN', 'PHARMACIST');
  const canAdjust = hasRole('ADMIN', 'PHARMACIST', 'NURSE');

  const [search, setSearch] = useState('');
  const [type, setType] = useState('');
  const [status, setStatus] = useState('');
  const debouncedSearch = useDebounce(search, 350);

  const [editing, setEditing] = useState(null);
  const [formOpen, setFormOpen] = useState(false);
  const [adjustTarget, setAdjustTarget] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const { data: lowStock } = useQuery({
    queryKey: ['resources', 'low-stock'],
    queryFn: resourcesApi.lowStock,
    refetchInterval: 30_000,
  });

  const { data, isLoading } = useQuery({
    queryKey: ['resources', { search: debouncedSearch, type, status }],
    queryFn: () => resourcesApi.list({
      search: debouncedSearch || undefined, type: type || undefined, status: status || undefined, size: 100,
    }),
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['resources'] });

  const saveMutation = useMutation({
    mutationFn: (values) => (editing?.id ? resourcesApi.update(editing.id, values) : resourcesApi.create(values)),
    onSuccess: () => { notify(editing?.id ? 'Resource updated' : 'Resource created', 'success'); setFormOpen(false); setEditing(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => resourcesApi.remove(id),
    onSuccess: () => { notify('Resource deleted', 'success'); setDeleteTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const adjustMutation = useMutation({
    mutationFn: ({ id, delta }) => resourcesApi.adjust(id, delta),
    onSuccess: () => { notify('Stock adjusted', 'success'); setAdjustTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const rows = data?.content ?? [];

  return (
    <PageTransition>
      <PageHeader title="Resources" subtitle="Equipment & supply inventory with low-stock alerts" />

      {lowStock?.length > 0 && (
        <Alert severity="warning" icon={<WarningAmberRoundedIcon />} sx={{ mb: 3 }}>
          <AlertTitle>{lowStock.length} resource{lowStock.length > 1 ? 's' : ''} need attention</AlertTitle>
          {lowStock.map((r) => `${r.name} (${r.availableQuantity} left)`).join(' · ')}
        </Alert>
      )}

      <ListToolbar
        searchValue={search}
        onSearch={setSearch}
        searchPlaceholder="Search resources…"
        onNew={() => { setEditing(null); setFormOpen(true); }}
        newLabel="New resource"
        canCreate={canManage}
      >
        <TextField select size="small" label="Type" sx={{ minWidth: 160 }} value={type} onChange={(e) => setType(e.target.value)}>
          <MenuItem value="">All types</MenuItem>
          {TYPES.map((t) => <MenuItem key={t} value={t}>{t.replace('_', ' ')}</MenuItem>)}
        </TextField>
        <TextField select size="small" label="Status" sx={{ minWidth: 150 }} value={status} onChange={(e) => setStatus(e.target.value)}>
          <MenuItem value="">All statuses</MenuItem>
          <MenuItem value="AVAILABLE">Available</MenuItem>
          <MenuItem value="LOW">Low</MenuItem>
          <MenuItem value="OUT_OF_STOCK">Out of stock</MenuItem>
        </TextField>
      </ListToolbar>

      {!isLoading && rows.length === 0 && (
        <Card sx={{ p: 6, textAlign: 'center' }}>
          <Inventory2RoundedIcon sx={{ fontSize: 44, opacity: 0.3, mb: 1 }} />
          <Typography color="text.secondary">No resources match these filters.</Typography>
        </Card>
      )}

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', md: 'repeat(3, 1fr)' }, gap: 2 }}>
        {rows.map((r, i) => {
          const percent = r.totalQuantity === 0 ? 0 : (r.availableQuantity / r.totalQuantity) * 100;
          return (
            <motion.div key={r.id} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.25, delay: i * 0.02 }}>
              <Card sx={{ height: '100%' }}>
                <CardContent>
                  <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                    <Box>
                      <Typography variant="subtitle1" fontWeight={700}>{r.name}</Typography>
                      <Chip label={r.type.replace('_', ' ')} size="small" variant="outlined" sx={{ mt: 0.5 }} />
                    </Box>
                    <StatusChip value={r.status} color={STATUS_COLOR[r.status]} label={r.status.replaceAll('_', ' ')} />
                  </Stack>

                  <Box sx={{ mt: 2.5 }}>
                    <Stack direction="row" justifyContent="space-between" sx={{ mb: 0.5 }}>
                      <Typography variant="body2" fontWeight={700}>{r.availableQuantity} / {r.totalQuantity}</Typography>
                      <Typography variant="caption" color="text.secondary">threshold {r.lowStockThreshold}</Typography>
                    </Stack>
                    <LinearProgress
                      variant="determinate" value={percent}
                      color={STATUS_COLOR[r.status]}
                      sx={{ height: 8, borderRadius: 4 }}
                    />
                  </Box>

                  <Stack direction="row" spacing={1} sx={{ mt: 2.5 }}>
                    {canAdjust && (
                      <Button size="small" variant="outlined" startIcon={<SwapVertRoundedIcon />} fullWidth
                        onClick={() => setAdjustTarget(r)}>
                        Adjust
                      </Button>
                    )}
                    {canManage && (
                      <>
                        <Tooltip title="Edit">
                          <IconButton size="small" onClick={() => { setEditing(r); setFormOpen(true); }}>
                            <EditRoundedIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Delete">
                          <IconButton size="small" color="error" onClick={() => setDeleteTarget(r)}>
                            <DeleteRoundedIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      </>
                    )}
                  </Stack>
                </CardContent>
              </Card>
            </motion.div>
          );
        })}
      </Box>

      <ResourceFormDialog
        open={formOpen}
        initial={editing}
        loading={saveMutation.isPending}
        onClose={() => { setFormOpen(false); setEditing(null); }}
        onSubmit={(values) => saveMutation.mutate(values)}
      />

      <AdjustQuantityDialog
        open={!!adjustTarget}
        target={adjustTarget}
        loading={adjustMutation.isPending}
        onClose={() => setAdjustTarget(null)}
        onSubmit={(delta) => adjustMutation.mutate({ id: adjustTarget.id, delta })}
      />

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete resource?"
        message={`This will permanently delete "${deleteTarget?.name}".`}
        confirmText="Delete"
        loading={deleteMutation.isPending}
        onConfirm={() => deleteMutation.mutate(deleteTarget.id)}
        onClose={() => setDeleteTarget(null)}
      />
    </PageTransition>
  );
}
