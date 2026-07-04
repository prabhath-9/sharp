import { useState } from 'react';
import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { IconButton, Tooltip, Chip } from '@mui/material';
import EditRoundedIcon from '@mui/icons-material/EditRounded';
import DeleteRoundedIcon from '@mui/icons-material/DeleteRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import DataTable from '../../components/DataTable';
import ListToolbar from '../../components/ListToolbar';
import ConfirmDialog from '../../components/ConfirmDialog';
import DepartmentFormDialog from './DepartmentFormDialog';
import { useServerTable } from '../../hooks/useServerTable';
import { departmentsApi } from '../../api/departmentsApi';
import { useToast } from '../../app/ToastProvider';
import { useAuth } from '../../auth/AuthContext';
import { apiErrorMessage } from '../../api/axios';

export default function DepartmentsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();
  const qc = useQueryClient();
  const canManage = hasRole('ADMIN');

  const table = useServerTable({ defaultSort: 'name', defaultDir: 'asc' });
  const [editing, setEditing] = useState(null);
  const [formOpen, setFormOpen] = useState(false);
  const [toDelete, setToDelete] = useState(null);

  const { data, isLoading, isFetching } = useQuery({
    queryKey: ['departments', table.params],
    queryFn: () => departmentsApi.list(table.params),
    placeholderData: keepPreviousData,
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['departments'] });

  const saveMutation = useMutation({
    mutationFn: (values) =>
      editing?.id ? departmentsApi.update(editing.id, values) : departmentsApi.create(values),
    onSuccess: () => {
      notify(editing?.id ? 'Department updated' : 'Department created', 'success');
      setFormOpen(false);
      setEditing(null);
      invalidate();
    },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => departmentsApi.remove(id),
    onSuccess: () => {
      notify('Department deleted', 'success');
      setToDelete(null);
      invalidate();
    },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const openNew = () => { setEditing(null); setFormOpen(true); };
  const openEdit = (row) => { setEditing(row); setFormOpen(true); };

  const columns = [
    { field: 'code', headerName: 'Code', render: (r) => <Chip label={r.code} size="small" variant="outlined" /> },
    { field: 'name', headerName: 'Name' },
    { field: 'floor', headerName: 'Floor', align: 'center', render: (r) => r.floor ?? '—' },
    { field: 'capacity', headerName: 'Capacity', align: 'center' },
    { field: 'doctorCount', headerName: 'Doctors', align: 'center', sortable: false },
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
      <PageHeader title="Departments" subtitle="Hospital departments and their capacity" />

      <ListToolbar
        searchValue={table.search}
        onSearch={table.onSearchChange}
        searchPlaceholder="Search by name or code…"
        onNew={openNew}
        newLabel="New department"
        canCreate={canManage}
      />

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

      <DepartmentFormDialog
        open={formOpen}
        initial={editing}
        loading={saveMutation.isPending}
        onClose={() => { setFormOpen(false); setEditing(null); }}
        onSubmit={(values) => saveMutation.mutate(values)}
      />

      <ConfirmDialog
        open={!!toDelete}
        title="Delete department?"
        message={`This will permanently delete "${toDelete?.name}". Departments with assigned doctors cannot be deleted.`}
        confirmText="Delete"
        loading={deleteMutation.isPending}
        onConfirm={() => deleteMutation.mutate(toDelete.id)}
        onClose={() => setToDelete(null)}
      />
    </PageTransition>
  );
}
