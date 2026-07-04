import { Card, CardContent, Typography, Box } from '@mui/material';
import {
  ResponsiveContainer, AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip,
} from 'recharts';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';
import ChartTooltip from '../../components/ChartTooltip';

function formatLabel(iso, days) {
  const d = new Date(iso);
  return days <= 14
    ? d.toLocaleDateString(undefined, { weekday: 'short' })
    : d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}

/** Trend over time, single series -> sequential one hue (per dataviz skill). */
export default function PatientTrendAreaChart({ data = [], days }) {
  const { mode } = useColorMode();
  const { sequential, ink } = chartColors(mode);
  const chartData = data.map((d) => ({ ...d, label: formatLabel(d.date, days) }));
  const tickInterval = days <= 10 ? 0 : Math.ceil(days / 8);

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          New Patient Registrations
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Last {days} days
        </Typography>
        <Box sx={{ width: '100%', height: 260 }}>
          <ResponsiveContainer>
            <AreaChart data={chartData} margin={{ top: 8, left: 0, right: 8, bottom: 0 }}>
              <defs>
                <linearGradient id="analyticsTrendFill" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor={sequential} stopOpacity={0.35} />
                  <stop offset="100%" stopColor={sequential} stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid vertical={false} stroke={ink.grid} />
              <XAxis dataKey="label" tick={{ fill: ink.muted, fontSize: 12 }} axisLine={{ stroke: ink.axis }} tickLine={false} interval={tickInterval} />
              <YAxis allowDecimals={false} tick={{ fill: ink.muted, fontSize: 12 }} axisLine={false} tickLine={false} width={32} />
              <Tooltip content={<ChartTooltip valueLabel="new patients" />} cursor={{ stroke: ink.axis, strokeDasharray: '3 3' }} />
              <Area
                type="monotone"
                dataKey="newPatients"
                stroke={sequential}
                strokeWidth={2}
                fill="url(#analyticsTrendFill)"
                dot={days <= 14 ? { r: 3, fill: sequential, strokeWidth: 0 } : false}
                activeDot={{ r: 5 }}
              />
            </AreaChart>
          </ResponsiveContainer>
        </Box>
      </CardContent>
    </Card>
  );
}
