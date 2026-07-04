import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Card, CardContent, Typography, Button, Stack, ToggleButtonGroup, ToggleButton,
  Table, TableHead, TableBody, TableRow, TableCell,
} from '@mui/material';
import PictureAsPdfRoundedIcon from '@mui/icons-material/PictureAsPdfRounded';
import TableChartRoundedIcon from '@mui/icons-material/TableChartRounded';
import DescriptionRoundedIcon from '@mui/icons-material/DescriptionRounded';
import PageHeader from '../../components/PageHeader';
import PageTransition from '../../components/PageTransition';
import { reportsApi } from '../../api/reportsApi';
import { useToast } from '../../app/ToastProvider';
import { apiErrorMessage } from '../../api/axios';

const PERIODS = [
  { value: 'DAILY', label: 'Daily', fetcher: reportsApi.daily },
  { value: 'WEEKLY', label: 'Weekly', fetcher: reportsApi.weekly },
  { value: 'MONTHLY', label: 'Monthly', fetcher: reportsApi.monthly },
];

const EXPORTS = [
  { format: 'PDF', label: 'PDF', icon: PictureAsPdfRoundedIcon, color: 'error' },
  { format: 'EXCEL', label: 'Excel', icon: TableChartRoundedIcon, color: 'success' },
  { format: 'CSV', label: 'CSV', icon: DescriptionRoundedIcon, color: 'info' },
];

export default function ReportsPage() {
  const { notify } = useToast();
  const [period, setPeriod] = useState('DAILY');
  const [downloading, setDownloading] = useState(null);

  const current = PERIODS.find((p) => p.value === period);
  const { data, isLoading } = useQuery({
    queryKey: ['reports', period],
    queryFn: current.fetcher,
  });

  const handleExport = async (format) => {
    setDownloading(format);
    try {
      await reportsApi.download(period, format);
      notify(`${format} report downloaded`, 'success');
    } catch (e) {
      notify(apiErrorMessage(e, 'Export failed'), 'error');
    } finally {
      setDownloading(null);
    }
  };

  return (
    <PageTransition>
      <PageHeader
        title="Reports"
        subtitle="Hospital operations reports with PDF, Excel and CSV export"
        action={
          <ToggleButtonGroup size="small" exclusive color="primary" value={period} onChange={(_e, v) => v && setPeriod(v)}>
            {PERIODS.map((p) => <ToggleButton key={p.value} value={p.value}>{p.label}</ToggleButton>)}
          </ToggleButtonGroup>
        }
      />

      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2} sx={{ mb: 2 }}>
            <Box>
              <Typography variant="h6">{data?.title ?? 'Hospital Operations Report'}</Typography>
              <Typography variant="body2" color="text.secondary">
                {data?.periodLabel} {data?.generatedAt && `· generated ${new Date(data.generatedAt).toLocaleString()}`}
              </Typography>
            </Box>
            <Stack direction="row" spacing={1}>
              {EXPORTS.map((e) => (
                <Button
                  key={e.format}
                  variant="outlined" color={e.color} size="small"
                  startIcon={<e.icon />}
                  disabled={downloading !== null || isLoading}
                  onClick={() => handleExport(e.format)}
                >
                  {downloading === e.format ? 'Exporting…' : e.label}
                </Button>
              ))}
            </Stack>
          </Stack>

          <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr 1fr', sm: 'repeat(4, 1fr)' }, gap: 1.5, mb: 3 }}>
            {data && Object.entries(data.summary).map(([key, value]) => (
              <Box key={key} sx={{ p: 1.5, borderRadius: 2, bgcolor: 'action.hover' }}>
                <Typography variant="h6" fontWeight={800}>{value}</Typography>
                <Typography variant="caption" color="text.secondary">{key}</Typography>
              </Box>
            ))}
          </Box>

          {data && (
            <Table size="small">
              <TableHead>
                <TableRow>
                  {data.columns.map((c) => <TableCell key={c} sx={{ fontWeight: 700 }}>{c}</TableCell>)}
                </TableRow>
              </TableHead>
              <TableBody>
                {data.rows.map((row, i) => (
                  <TableRow key={i}>
                    {row.map((cell, j) => <TableCell key={j}>{cell}</TableCell>)}
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </PageTransition>
  );
}
