import { useState } from 'react';
import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { IconButton, Tooltip, TextField, MenuItem, Typography, Box } from '@mui/material';
import EventRepeatRoundedIcon from '@mui/icons-material/EventRepeatRounded';
import EventBusyRoundedIcon from '@mui/icons-material/EventBusyRounded';
import TodayRoundedIcon from '@mui/icons-material/TodayRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import DataTable from '../../components/DataTable';
import ListToolbar from '../../components/ListToolbar';
import ConfirmDialog from '../../components/ConfirmDialog';
import StatusChip from '../../components/StatusChip';
import BookAppointmentDialog from './BookAppointmentDialog';
import RescheduleDialog from './RescheduleDialog';
import { useServerTable } from '../../hooks/useServerTable';
import { appointmentsApi } from '../../api/appointmentsApi';
import { doctorsApi } from '../../api/doctorsApi';
import { useToast } from '../../app/ToastProvider';
import { useAuth } from '../../auth/AuthContext';
import { apiErrorMessage } from '../../api/axios';

const STATUSES = ['BOOKED', 'RESCHEDULED', 'CANCELLED', 'COMPLETED', 'NO_SHOW'];
const STATUS_COLOR = {
  BOOKED: 'info', RESCHEDULED: 'warning', CANCELLED: 'default', COMPLETED: 'success', NO_SHOW: 'error',
};

function todayIso() {
  return new Date().toISOString().slice(0, 10);
}

export default function AppointmentsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();
  const qc = useQueryClient();
  const canManage = hasRole('ADMIN', 'RECEPTIONIST', 'DOCTOR');

  const table = useServerTable({ defaultSort: 'scheduledAt', defaultDir: 'asc' });
  const [bookOpen, setBookOpen] = useState(false);
  const [rescheduleTarget, setRescheduleTarget] = useState(null);
  const [cancelTarget, setCancelTarget] = useState(null);

  const { data: doctors } = useQuery({
    queryKey: ['doctors', 'options'],
    queryFn: () => doctorsApi.list({ size: 100, sort: 'fullName,asc' }),
  });

  const { data, isLoading, isFetching } = useQuery({
    queryKey: ['appointments', table.params],
    queryFn: () => appointmentsApi.list(table.params),
    placeholderData: keepPreviousData,
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['appointments'] });

  const bookMutation = useMutation({
    mutationFn: (body) => appointmentsApi.book(body),
    onSuccess: () => { notify('Appointment booked', 'success'); setBookOpen(false); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const rescheduleMutation = useMutation({
    mutationFn: ({ id, newScheduledAt }) => appointmentsApi.reschedule(id, newScheduledAt),
    onSuccess: () => { notify('Appointment rescheduled', 'success'); setRescheduleTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const cancelMutation = useMutation({
    mutationFn: (id) => appointmentsApi.cancel(id),
    onSuccess: () => { notify('Appointment cancelled', 'success'); setCancelTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const isTodayFilter = table.filters.date === todayIso();

  const columns = [
    {
      field: 'scheduledAt', headerName: 'When',
      render: (r) => (
        <Box>
          <Typography variant="body2" fontWeight={700}>
            {new Date(r.scheduledAt).toLocaleDateString(undefined, { month: 'short', day: 'numeric' })}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            {new Date(r.scheduledAt).toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' })}
          </Typography>
        </Box>
      ),
    },
    {
      field: 'patientName', headerName: 'Patient / Doctor', sortable: false,
      render: (r) => (
        <Box>
          <Typography variant="body2" fontWeight={700}>{r.patientName}</Typography>
          <Typography variant="caption" color="text.secondary">with {r.doctorName}</Typography>
        </Box>
      ),
    },
    { field: 'departmentName', headerName: 'Department', sortable: false },
    { field: 'reason', headerName: 'Reason', sortable: false, render: (r) => r.reason || '—' },
    { field: 'status', headerName: 'Status', render: (r) => <StatusChip value={r.status} color={STATUS_COLOR[r.status]} label={r.status} /> },
    {
      field: 'actions', headerName: '', align: 'right', sortable: false,
      render: (r) =>
        canManage && (r.status === 'BOOKED' || r.status === 'RESCHEDULED') && (
          <>
            <Tooltip title="Reschedule">
              <IconButton size="small" onClick={(e) => { e.stopPropagation(); setRescheduleTarget(r); }}>
                <EventRepeatRoundedIcon fontSize="small" />
              </IconButton>
            </Tooltip>
            <Tooltip title="Cancel">
              <IconButton size="small" color="error" onClick={(e) => { e.stopPropagation(); setCancelTarget(r); }}>
                <EventBusyRoundedIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          </>
        ),
    },
  ];

  return (
    <PageTransition>
      <PageHeader title="Appointments" subtitle="Booking, rescheduling and doctor calendars" />

      <ListToolbar
        onNew={() => setBookOpen(true)}
        newLabel="Book appointment"
        canCreate={canManage}
      >
        <TextField
          select size="small" label="Doctor" sx={{ minWidth: 180 }}
          value={table.filters.doctorId ?? ''}
          onChange={(e) => table.setFilter('doctorId', e.target.value)}
        >
          <MenuItem value="">All doctors</MenuItem>
          {(doctors?.content ?? []).map((d) => <MenuItem key={d.id} value={d.id}>{d.fullName}</MenuItem>)}
        </TextField>
        <TextField
          select size="small" label="Status" sx={{ minWidth: 150 }}
          value={table.filters.status ?? ''}
          onChange={(e) => table.setFilter('status', e.target.value)}
        >
          <MenuItem value="">All statuses</MenuItem>
          {STATUSES.map((s) => <MenuItem key={s} value={s}>{s}</MenuItem>)}
        </TextField>
        <Tooltip title="Show only today's appointments">
          <IconButton
            color={isTodayFilter ? 'primary' : 'default'}
            onClick={() => table.setFilter('date', isTodayFilter ? undefined : todayIso())}
          >
            <TodayRoundedIcon />
          </IconButton>
        </Tooltip>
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

      <BookAppointmentDialog
        open={bookOpen}
        loading={bookMutation.isPending}
        onClose={() => setBookOpen(false)}
        onSubmit={(body) => bookMutation.mutate(body)}
      />

      <RescheduleDialog
        open={!!rescheduleTarget}
        target={rescheduleTarget}
        loading={rescheduleMutation.isPending}
        onClose={() => setRescheduleTarget(null)}
        onSubmit={(newScheduledAt) => rescheduleMutation.mutate({ id: rescheduleTarget.id, newScheduledAt })}
      />

      <ConfirmDialog
        open={!!cancelTarget}
        title="Cancel this appointment?"
        message={`Cancel the appointment for "${cancelTarget?.patientName}" with ${cancelTarget?.doctorName}?`}
        confirmText="Cancel appointment"
        loading={cancelMutation.isPending}
        onConfirm={() => cancelMutation.mutate(cancelTarget.id)}
        onClose={() => setCancelTarget(null)}
      />
    </PageTransition>
  );
}
