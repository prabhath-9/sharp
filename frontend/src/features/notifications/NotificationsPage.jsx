import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import {
  Box, Card, CardContent, Typography, Chip, Button, Stack, IconButton, Tooltip, alpha,
} from '@mui/material';
import DoneAllRoundedIcon from '@mui/icons-material/DoneAllRounded';
import CheckRoundedIcon from '@mui/icons-material/CheckRounded';
import NotificationsNoneRoundedIcon from '@mui/icons-material/NotificationsNoneRounded';
import LocalHospitalRoundedIcon from '@mui/icons-material/LocalHospitalRounded';
import Inventory2RoundedIcon from '@mui/icons-material/Inventory2Rounded';
import MedicalServicesRoundedIcon from '@mui/icons-material/MedicalServicesRounded';
import InfoRoundedIcon from '@mui/icons-material/InfoRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import { useServerTable } from '../../hooks/useServerTable';
import { notificationsApi } from '../../api/notificationsApi';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

const TYPE_ICON = {
  EMERGENCY: LocalHospitalRoundedIcon,
  RESOURCE: Inventory2RoundedIcon,
  DOCTOR: MedicalServicesRoundedIcon,
  PATIENT: MedicalServicesRoundedIcon,
  SYSTEM: InfoRoundedIcon,
};

const SEVERITY_COLOR = { INFO: 'info', WARNING: 'warning', CRITICAL: 'error' };

function timeAgo(iso) {
  const diffMs = Date.now() - new Date(iso).getTime();
  const mins = Math.floor(diffMs / 60000);
  if (mins < 1) return 'just now';
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  return `${Math.floor(hrs / 24)}d ago`;
}

export default function NotificationsPage() {
  const { notify } = useToast();
  const qc = useQueryClient();
  const table = useServerTable({ defaultSort: 'createdAt', defaultDir: 'desc', defaultSize: 15 });

  const { data, isLoading } = useQuery({
    queryKey: ['notifications', table.params],
    queryFn: () => notificationsApi.list(table.params),
    placeholderData: keepPreviousData,
  });

  const invalidate = () => {
    qc.invalidateQueries({ queryKey: ['notifications'] });
  };

  const markReadMutation = useMutation({
    mutationFn: (id) => notificationsApi.markRead(id),
    onSuccess: invalidate,
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const markAllReadMutation = useMutation({
    mutationFn: () => notificationsApi.markAllRead(),
    onSuccess: (count) => { notify(`Marked ${count} notification${count === 1 ? '' : 's'} as read`, 'success'); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const rows = data?.content ?? [];
  const hasUnread = rows.some((n) => !n.read);

  return (
    <PageTransition>
      <PageHeader
        title="Notifications"
        subtitle="Alerts from emergencies, resources and staffing across the platform"
        action={
          <Button
            variant="outlined" startIcon={<DoneAllRoundedIcon />}
            disabled={!hasUnread || markAllReadMutation.isPending}
            onClick={() => markAllReadMutation.mutate()}
          >
            Mark all read
          </Button>
        }
      />

      {!isLoading && rows.length === 0 && (
        <Card sx={{ p: 6, textAlign: 'center' }}>
          <NotificationsNoneRoundedIcon sx={{ fontSize: 44, opacity: 0.3, mb: 1 }} />
          <Typography color="text.secondary">You're all caught up — no notifications yet.</Typography>
        </Card>
      )}

      <Stack spacing={1.25}>
        {rows.map((n) => {
          const Icon = TYPE_ICON[n.type] ?? InfoRoundedIcon;
          const color = SEVERITY_COLOR[n.severity] ?? 'info';
          return (
            <Card
              key={n.id}
              sx={{
                borderLeft: (t) => `3px solid ${n.read ? t.palette.divider : t.palette[color].main}`,
                opacity: n.read ? 0.7 : 1,
              }}
            >
              <CardContent sx={{ display: 'flex', alignItems: 'flex-start', gap: 2 }}>
                <Box
                  sx={(t) => ({
                    width: 40, height: 40, borderRadius: 2.5, display: 'grid', placeItems: 'center', flexShrink: 0,
                    color: t.palette[color].main, bgcolor: alpha(t.palette[color].main, 0.14),
                  })}
                >
                  <Icon fontSize="small" />
                </Box>
                <Box sx={{ flex: 1, minWidth: 0 }}>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <Typography variant="subtitle2" fontWeight={700}>{n.title}</Typography>
                    {!n.read && <Chip label="New" size="small" color={color} sx={{ height: 18, fontSize: 10 }} />}
                  </Stack>
                  <Typography variant="body2" color="text.secondary">{n.message}</Typography>
                  <Typography variant="caption" color="text.secondary">{timeAgo(n.createdAt)}</Typography>
                </Box>
                {!n.read && (
                  <Tooltip title="Mark as read">
                    <IconButton size="small" onClick={() => markReadMutation.mutate(n.id)}>
                      <CheckRoundedIcon fontSize="small" />
                    </IconButton>
                  </Tooltip>
                )}
              </CardContent>
            </Card>
          );
        })}
      </Stack>
    </PageTransition>
  );
}
