import { Card, CardContent, Typography, Box } from '@mui/material';
import {
  ResponsiveContainer, AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip,
} from 'recharts';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';
import ChartTooltip from '../../components/ChartTooltip';

function formatDay(iso) {
  const d = new Date(iso);
  return d.toLocaleDateString(undefined, { weekday: 'short' });
}

/** Trend over time, single series -> sequential one hue. */
export default function PatientTrendChart({ data = [] }) {
  const { mode } = useColorMode();
  const { sequential, ink } = chartColors(mode);
  const chartData = data.map((d) => ({ ...d, label: formatDay(d.date) }));

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          New Patient Registrations
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Last 7 days
        </Typography>
        <Box sx={{ width: '100%', height: 220 }}>
          <ResponsiveContainer>
            <AreaChart data={chartData} margin={{ top: 8, left: 0, right: 8, bottom: 0 }}>
              <defs>
                <linearGradient id="trendFill" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor={sequential} stopOpacity={0.35} />
                  <stop offset="100%" stopColor={sequential} stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid vertical={false} stroke={ink.grid} />
              <XAxis dataKey="label" tick={{ fill: ink.muted, fontSize: 12 }} axisLine={{ stroke: ink.axis }} tickLine={false} interval={0} />
              <YAxis allowDecimals={false} tick={{ fill: ink.muted, fontSize: 12 }} axisLine={false} tickLine={false} width={36} />
              <Tooltip content={<ChartTooltip valueLabel="new patients" />} cursor={{ stroke: ink.axis, strokeDasharray: '3 3' }} />
              <Area
                type="monotone"
                dataKey="newPatients"
                stroke={sequential}
                strokeWidth={2}
                fill="url(#trendFill)"
                dot={{ r: 3, fill: sequential, strokeWidth: 0 }}
                activeDot={{ r: 5 }}
              />
            </AreaChart>
          </ResponsiveContainer>
        </Box>
      </CardContent>
    </Card>
  );
}
