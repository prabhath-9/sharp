import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { Box, Typography, TextField, MenuItem } from '@mui/material';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import DataTable from '../../components/DataTable';
import ListToolbar from '../../components/ListToolbar';
import { useServerTable } from '../../hooks/useServerTable';
import { auditApi } from '../../api/auditApi';

const ENTITY_TYPES = [
  'PATIENT', 'DOCTOR', 'BED', 'EMERGENCY_CASE', 'RESOURCE', 'APPOINTMENT', 'ADMISSION',
];

export default function AuditLogsPage() {
  const table = useServerTable({ defaultSort: 'timestamp', defaultDir: 'desc' });

  const { data, isLoading, isFetching } = useQuery({
    queryKey: ['audit-logs', table.params],
    queryFn: () => auditApi.list(table.params),
    placeholderData: keepPreviousData,
  });

  const columns = [
    {
      field: 'timestamp', headerName: 'When',
      render: (r) => (
        <Box>
          <Typography variant="body2" fontWeight={700}>
            {new Date(r.timestamp).toLocaleDateString(undefined, { month: 'short', day: 'numeric' })}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            {new Date(r.timestamp).toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' })}
          </Typography>
        </Box>
      ),
    },
    { field: 'username', headerName: 'User', sortable: false },
    { field: 'action', headerName: 'Action', sortable: false },
    {
      field: 'entityType', headerName: 'Entity', sortable: false,
      render: (r) => `${r.entityType}${r.entityId ? ' #' + r.entityId : ''}`,
    },
    { field: 'details', headerName: 'Details', sortable: false, render: (r) => r.details || '—' },
    { field: 'ipAddress', headerName: 'IP', sortable: false, render: (r) => r.ipAddress || '—' },
  ];

  return (
    <PageTransition>
      <PageHeader title="Audit Logs" subtitle="Immutable trail of sensitive actions across the platform" />

      <ListToolbar canCreate={false}>
        <TextField
          select size="small" label="Entity type" sx={{ minWidth: 180 }}
          value={table.filters.entityType ?? ''}
          onChange={(e) => table.setFilter('entityType', e.target.value)}
        >
          <MenuItem value="">All entities</MenuItem>
          {ENTITY_TYPES.map((t) => <MenuItem key={t} value={t}>{t.replace('_', ' ')}</MenuItem>)}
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
        emptyText="No audited actions match these filters."
      />
    </PageTransition>
  );
}
