import { Card, CardContent, Typography, Box, Stack } from '@mui/material';
import {
  ResponsiveContainer, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
} from 'recharts';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';
import ChartTooltip from '../../components/ChartTooltip';

function formatLabel(iso) {
  const d = new Date(iso);
  return d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}

/** Two distinct series (admissions vs discharges) -> fixed categorical order. */
export default function AdmissionDischargeChart({ data = [], days }) {
  const { mode } = useColorMode();
  const { categorical, ink } = chartColors(mode);
  const chartData = data.map((d) => ({ ...d, label: formatLabel(d.date) }));

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Admissions vs. Discharges
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Last {days} days
        </Typography>
        <Box sx={{ width: '100%', height: 260 }}>
          <ResponsiveContainer>
            <LineChart data={chartData} margin={{ top: 8, left: 0, right: 8, bottom: 0 }}>
              <CartesianGrid vertical={false} stroke={ink.grid} />
              <XAxis dataKey="label" tick={{ fill: ink.muted, fontSize: 12 }} axisLine={{ stroke: ink.axis }} tickLine={false} interval={Math.ceil(days / 8)} />
              <YAxis allowDecimals={false} tick={{ fill: ink.muted, fontSize: 12 }} axisLine={false} tickLine={false} width={28} />
              <Tooltip content={<ChartTooltip />} cursor={{ stroke: ink.axis, strokeDasharray: '3 3' }} />
              <Legend
                verticalAlign="top" align="right" height={28}
                formatter={(value) => <Stack component="span" sx={{ fontSize: 13, color: ink.text }}>{value}</Stack>}
              />
              <Line type="monotone" dataKey="admissions" name="Admissions" stroke={categorical[0]} strokeWidth={2} dot={false} activeDot={{ r: 5 }} />
              <Line type="monotone" dataKey="discharges" name="Discharges" stroke={categorical[1]} strokeWidth={2} dot={false} activeDot={{ r: 5 }} />
            </LineChart>
          </ResponsiveContainer>
        </Box>
      </CardContent>
    </Card>
  );
}
