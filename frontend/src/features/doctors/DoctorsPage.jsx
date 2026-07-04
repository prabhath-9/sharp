import { useState } from 'react';
import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { IconButton, Tooltip, TextField, MenuItem, Typography, Box } from '@mui/material';
import EditRoundedIcon from '@mui/icons-material/EditRounded';
import DeleteRoundedIcon from '@mui/icons-material/DeleteRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import DataTable from '../../components/DataTable';
import ListToolbar from '../../components/ListToolbar';
import ConfirmDialog from '../../components/ConfirmDialog';
import StatusChip from '../../components/StatusChip';
import DoctorFormDialog from './DoctorFormDialog';
import { useServerTable } from '../../hooks/useServerTable';
import { doctorsApi } from '../../api/doctorsApi';
import { departmentsApi } from '../../api/departmentsApi';
import { useToast } from '../../app/ToastProvider';
import { useAuth } from '../../auth/AuthContext';
import { apiErrorMessage } from '../../api/axios';

const AVAILABILITY = ['AVAILABLE', 'BUSY', 'OFF_DUTY', 'ON_LEAVE'];

export default function DoctorsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();
  const qc = useQueryClient();
  const canManage = hasRole('ADMIN');

  const table = useServerTable({ defaultSort: 'fullName', defaultDir: 'asc' });
  const [editing, setEditing] = useState(null);
  const [formOpen, setFormOpen] = useState(false);
  const [toDelete, setToDelete] = useState(null);

  const { data, isLoading, isFetching } = useQuery({
    queryKey: ['doctors', table.params],
    queryFn: () => doctorsApi.list(table.params),
    placeholderData: keepPreviousData,
  });

  const { data: departments } = useQuery({
    queryKey: ['departments', 'options'],
    queryFn: () => departmentsApi.list({ size: 100, sort: 'name,asc' }),
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['doctors'] });

  const saveMutation = useMutation({
    mutationFn: (values) =>
      editing?.id ? doctorsApi.update(editing.id, values) : doctorsApi.create(values),
    onSuccess: () => {
      notify(editing?.id ? 'Doctor updated' : 'Doctor created', 'success');
      setFormOpen(false); setEditing(null); invalidate();
    },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => doctorsApi.remove(id),
    onSuccess: () => { notify('Doctor deleted', 'success'); setToDelete(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const openNew = () => { setEditing(null); setFormOpen(true); };
  const openEdit = (row) => { setEditing(row); setFormOpen(true); };

  const columns = [
    {
      field: 'fullName', headerName: 'Doctor',
      render: (r) => (
        <Box>
          <Typography variant="body2" fontWeight={700}>{r.fullName}</Typography>
          <Typography variant="caption" color="text.secondary">{r.specialization}</Typography>
        </Box>
      ),
    },
    { field: 'departmentName', headerName: 'Department', sortable: false },
    { field: 'licenseNo', headerName: 'License' },
    { field: 'maxDailyPatients', headerName: 'Capacity', align: 'center' },
    { field: 'availability', headerName: 'Availability', render: (r) => <StatusChip value={r.availability} label={r.availability.replace('_', ' ')} /> },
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
            <Tooltip title="Delete">
              <IconButton size="small" color="error" onClick={(e) => { e.stopPropagation(); setToDelete(r); }}>
                <DeleteRoundedIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          </>
        ),
    },
  ];

  return (
    <PageTransition>
      <PageHeader title="Doctors" subtitle="Clinical staff, specializations and availability" />

      <ListToolbar
        searchValue={table.search}
        onSearch={table.onSearchChange}
        searchPlaceholder="Search name, specialization, license…"
        onNew={openNew}
        newLabel="New doctor"
        canCreate={canManage}
      >
        <TextField
          select size="small" label="Department" sx={{ minWidth: 160 }}
          value={table.filters.departmentId ?? ''}
          onChange={(e) => table.setFilter('departmentId', e.target.value)}
        >
          <MenuItem value="">All</MenuItem>
          {(departments?.content ?? []).map((d) => (
            <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>
          ))}
        </TextField>
        <TextField
          select size="small" label="Availability" sx={{ minWidth: 150 }}
          value={table.filters.availability ?? ''}
          onChange={(e) => table.setFilter('availability', e.target.value)}
        >
          <MenuItem value="">All</MenuItem>
          {AVAILABILITY.map((a) => (
            <MenuItem key={a} value={a}>{a.replace('_', ' ')}</MenuItem>
          ))}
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

      <DoctorFormDialog
        open={formOpen}
        initial={editing}
        loading={saveMutation.isPending}
        onClose={() => { setFormOpen(false); setEditing(null); }}
        onSubmit={(values) => saveMutation.mutate(values)}
      />

      <ConfirmDialog
        open={!!toDelete}
        title="Delete doctor?"
        message={`This will permanently delete "${toDelete?.fullName}".`}
        confirmText="Delete"
        loading={deleteMutation.isPending}
        onConfirm={() => deleteMutation.mutate(toDelete.id)}
        onClose={() => setToDelete(null)}
      />
    </PageTransition>
  );
}
