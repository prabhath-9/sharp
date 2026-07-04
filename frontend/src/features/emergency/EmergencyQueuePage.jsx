import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Box, Card, CardContent, Typography, Chip, Button, Stack, IconButton, Tooltip, alpha,
} from '@mui/material';
import LocalHospitalRoundedIcon from '@mui/icons-material/LocalHospitalRounded';
import AddRoundedIcon from '@mui/icons-material/AddRounded';
import PersonAddAlt1RoundedIcon from '@mui/icons-material/PersonAddAlt1Rounded';
import CheckCircleRoundedIcon from '@mui/icons-material/CheckCircleRounded';
import AccessTimeRoundedIcon from '@mui/icons-material/AccessTimeRounded';
import RefreshRoundedIcon from '@mui/icons-material/RefreshRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import ConfirmDialog from '../../components/ConfirmDialog';
import EmergencyRegisterDialog from './EmergencyRegisterDialog';
import AssignDoctorDialog from './AssignDoctorDialog';
import { emergencyApi } from '../../api/emergencyApi';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

const SEVERITY_STYLE = {
  CRITICAL: { color: 'error', label: 'Critical' },
  SEVERE: { color: 'warning', label: 'Severe' },
  MODERATE: { color: 'info', label: 'Moderate' },
  MINOR: { color: 'success', label: 'Minor' },
};

export default function EmergencyQueuePage() {
  const { notify } = useToast();
  const qc = useQueryClient();

  const [registerOpen, setRegisterOpen] = useState(false);
  const [assignTarget, setAssignTarget] = useState(null);
  const [resolveTarget, setResolveTarget] = useState(null);

  const { data: queue, isLoading, isFetching, refetch } = useQuery({
    queryKey: ['emergency', 'queue'],
    queryFn: emergencyApi.queue,
    refetchInterval: 15_000,
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['emergency'] });

  const registerMutation = useMutation({
    mutationFn: (body) => emergencyApi.register(body),
    onSuccess: () => { notify('Emergency case registered and triaged', 'success'); setRegisterOpen(false); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const assignMutation = useMutation({
    mutationFn: ({ id, doctorId }) => emergencyApi.assign(id, doctorId),
    onSuccess: () => { notify('Doctor assigned — moved to treatment', 'success'); setAssignTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  const resolveMutation = useMutation({
    mutationFn: (id) => emergencyApi.resolve(id),
    onSuccess: () => { notify('Case resolved', 'success'); setResolveTarget(null); invalidate(); },
    onError: (e) => notify(apiErrorMessage(e), 'error'),
  });

  return (
    <PageTransition>
      <PageHeader
        title="Emergency Priority Queue"
        subtitle="Live triage board — highest priority first, auto-escalating with wait time"
        action={
          <Stack direction="row" spacing={1}>
            <Tooltip title="Refresh now">
              <IconButton onClick={() => refetch()} disabled={isFetching}>
                <RefreshRoundedIcon />
              </IconButton>
            </Tooltip>
            <Button variant="contained" color="error" startIcon={<AddRoundedIcon />} onClick={() => setRegisterOpen(true)}>
              Register emergency
            </Button>
          </Stack>
        }
      />

      {!isLoading && (queue?.length ?? 0) === 0 && (
        <Card sx={{ p: 6, textAlign: 'center' }}>
          <LocalHospitalRoundedIcon sx={{ fontSize: 44, opacity: 0.3, mb: 1 }} />
          <Typography color="text.secondary">No patients currently waiting. Queue is clear.</Typography>
        </Card>
      )}

      <Stack spacing={1.5}>
        <AnimatePresence initial={false}>
          {(queue ?? []).map((c, index) => {
            const style = SEVERITY_STYLE[c.severity] ?? SEVERITY_STYLE.MINOR;
            return (
              <motion.div
                key={c.id}
                layout
                initial={{ opacity: 0, y: -12 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, x: 40 }}
                transition={{ duration: 0.35 }}
              >
                <Card
                  sx={{
                    borderLeft: (t) => `4px solid ${t.palette[style.color].main}`,
                  }}
                >
                  <CardContent sx={{ display: 'flex', alignItems: 'center', gap: 2, flexWrap: 'wrap' }}>
                    <Box
                      sx={(t) => ({
                        width: 40, height: 40, borderRadius: '50%',
                        display: 'grid', placeItems: 'center', fontWeight: 800, flexShrink: 0,
                        color: t.palette[style.color].main,
                        bgcolor: alpha(t.palette[style.color].main, 0.14),
                      })}
                    >
                      #{index + 1}
                    </Box>

                    <Box sx={{ flex: 1, minWidth: 180 }}>
                      <Stack direction="row" spacing={1} alignItems="center">
                        <Typography variant="subtitle1" fontWeight={700}>{c.patientName}</Typography>
                        <Chip label={style.label} color={style.color} size="small" sx={{ fontWeight: 700 }} />
                      </Stack>
                      <Typography variant="body2" color="text.secondary">
                        {c.mrn} · age {c.ageSnapshot ?? '—'} · {c.emergencyType}
                      </Typography>
                    </Box>

                    <Stack alignItems="center" sx={{ minWidth: 90 }}>
                      <Typography variant="h6" fontWeight={800}>{c.priorityScore.toFixed(0)}</Typography>
                      <Typography variant="caption" color="text.secondary">priority</Typography>
                    </Stack>

                    <Stack direction="row" spacing={0.5} alignItems="center" sx={{ minWidth: 90 }}>
                      <AccessTimeRoundedIcon fontSize="small" color="disabled" />
                      <Typography variant="body2" color="text.secondary">{c.waitingMinutes}m</Typography>
                    </Stack>

                    <Stack direction="row" spacing={1}>
                      <Button
                        size="small" variant="outlined" startIcon={<PersonAddAlt1RoundedIcon />}
                        onClick={() => setAssignTarget(c)}
                      >
                        Assign
                      </Button>
                      <Button
                        size="small" variant="outlined" color="success" startIcon={<CheckCircleRoundedIcon />}
                        onClick={() => setResolveTarget(c)}
                      >
                        Resolve
                      </Button>
                    </Stack>
                  </CardContent>
                </Card>
              </motion.div>
            );
          })}
        </AnimatePresence>
      </Stack>

      <EmergencyRegisterDialog
        open={registerOpen}
        loading={registerMutation.isPending}
        onClose={() => setRegisterOpen(false)}
        onSubmit={(body) => registerMutation.mutate(body)}
      />

      <AssignDoctorDialog
        open={!!assignTarget}
        targetCase={assignTarget}
        loading={assignMutation.isPending}
        onClose={() => setAssignTarget(null)}
        onSubmit={(doctorId) => assignMutation.mutate({ id: assignTarget.id, doctorId })}
      />

      <ConfirmDialog
        open={!!resolveTarget}
        title="Resolve this case?"
        message={`Mark "${resolveTarget?.patientName}"'s emergency case as resolved. It will be removed from the priority queue.`}
        confirmText="Resolve"
        confirmColor="success"
        loading={resolveMutation.isPending}
        onConfirm={() => resolveMutation.mutate(resolveTarget.id)}
        onClose={() => setResolveTarget(null)}
      />
    </PageTransition>
  );
}
