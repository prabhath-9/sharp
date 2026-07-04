import { useState } from 'react';
import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { IconButton, Tooltip, TextField, MenuItem, Typography, Box, Chip } from '@mui/material';
import EditRoundedIcon from '@mui/icons-material/EditRounded';
import PersonOffRoundedIcon from '@mui/icons-material/PersonOffRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import DataTable from '../../components/DataTable';
import ListToolbar from '../../components/ListToolbar';
import ConfirmDialog from '../../components/ConfirmDialog';
import StatusChip from '../../components/StatusChip';
import PatientFormDialog from './PatientFormDialog';
import { useServerTable } from '../../hooks/useServerTable';
import { patientsApi } from '../../api/patientsApi';
import { useToast } from '../../app/ToastProvider';
import { useAuth } from '../../auth/AuthContext';
import { apiErrorMessage } from '../../api/axios';

const GENDERS = ['MALE', 'FEMALE', 'OTHER'];

export default function PatientsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();
  const qc = useQueryClient();
  const canManage = hasRole('ADMIN', 'RECEPTIONIST');

  const table = useServerTable({ defaultSort: 'createdAt', defaultDir: 'desc' });
  const [editing, setEditing] = useState(null);
  const [formOpen, setFormOpen] = useState(false);
  const [toDeactivate, setToDeactivate] = useState(null);

  const { data, isLoading, isFetching } = useQuery({
    queryKey: ['patients', table.params],
    queryFn: () => patientsApi.list(table.params),
    placeholderData: keepPreviousData,
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['patients'] });

  const saveMutation = useMutation({
    mutationFn: (values) =>
      editing?.id ? patientsApi.update(editing.id, values) : patientsApi.create(values),
    onSuccess: () => {
      notify(editing?.id ? 'Patient updated' : 'Patient registered', 'success');
      setFormOpen(false); setEditing(null); invalidate();
    },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const deactivateMutation = useMutation({
    mutationFn: (id) => patientsApi.remove(id),
    onSuccess: () => { notify('Patient deactivated', 'success'); setToDeactivate(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const openNew = () => { setEditing(null); setFormOpen(true); };
  const openEdit = (row) => { setEditing(row); setFormOpen(true); };

  const columns = [
    { field: 'mrn', headerName: 'MRN', render: (r) => <Chip label={r.mrn} size="small" variant="outlined" /> },
    {
      field: 'fullName', headerName: 'Patient',
      render: (r) => (
        <Box>
          <Typography variant="body2" fontWeight={700}>{r.fullName}</Typography>
          <Typography variant="caption" color="text.secondary">{r.bloodGroup || '—'} · {r.phone || 'no phone'}</Typography>
        </Box>
      ),
    },
    { field: 'age', headerName: 'Age', align: 'center', sortable: false },
    { field: 'gender', headerName: 'Gender', render: (r) => <StatusChip value={r.gender} /> },
    { field: 'active', headerName: 'Status', render: (r) => <StatusChip value={r.active ? 'ACTIVE' : 'INACTIVE'} label={r.active ? 'Active' : 'Inactive'} /> },
    {
      field: 'actions', headerName: '', align: 'right', sortable: false,
      render: (r) =>
        canManage && (
          <>
            <Tooltip title="Edit">
              <IconButton size="small" onClick={(e) => { e.stopPropagation(); openEdit(r); }}>
                <EditRoundedIcon fontSize="small" />
              </IconButton>
            </Tooltip>
            {r.active && (
              <Tooltip title="Deactivate">
                <IconButton size="small" color="error" onClick={(e) => { e.stopPropagation(); setToDeactivate(r); }}>
                  <PersonOffRoundedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            )}
          </>
        ),
    },
  ];

  return (
    <PageTransition>
      <PageHeader title="Patients" subtitle="Patient registry with medical record numbers" />

      <ListToolbar
        searchValue={table.search}
        onSearch={table.onSearchChange}
        searchPlaceholder="Search name, MRN, phone…"
        onNew={openNew}
        newLabel="Register patient"
        canCreate={canManage}
      >
        <TextField
          select size="small" label="Gender" sx={{ minWidth: 130 }}
          value={table.filters.gender ?? ''}
          onChange={(e) => table.setFilter('gender', e.target.value)}
        >
          <MenuItem value="">All</MenuItem>
          {GENDERS.map((g) => <MenuItem key={g} value={g}>{g}</MenuItem>)}
        </TextField>
        <TextField
          select size="small" label="Status" sx={{ minWidth: 130 }}
          value={table.filters.active ?? ''}
          onChange={(e) => table.setFilter('active', e.target.value)}
        >
          <MenuItem value="">All</MenuItem>
          <MenuItem value="true">Active</MenuItem>
          <MenuItem value="false">Inactive</MenuItem>
        </TextField>
      </ListToolbar>

      <DataTable
        columns={columns}
        rows={data?.content ?? []}
        loading={isLoading || isFetching}
        page={table.page}
        pageSize={table.pageSize}
        total={data?.totalElements ?? 0}
        onPageChange={table.setPage}
        onPageSizeChange={table.onPageSizeChange}
        sortField={table.sortField}
        sortDir={table.sortDir}
        onSort={table.onSort}
      />

      <PatientFormDialog
        open={formOpen}
        initial={editing}
        loading={saveMutation.isPending}
        onClose={() => { setFormOpen(false); setEditing(null); }}
        onSubmit={(values) => saveMutation.mutate(values)}
      />

      <ConfirmDialog
        open={!!toDeactivate}
        title="Deactivate patient?"
        message={`This deactivates "${toDeactivate?.fullName}" (history is kept and can be reactivated by editing).`}
        confirmText="Deactivate"
        loading={deactivateMutation.isPending}
        onConfirm={() => deactivateMutation.mutate(toDeactivate.id)}
        onClose={() => setToDeactivate(null)}
      />
    </PageTransition>
  );
}
