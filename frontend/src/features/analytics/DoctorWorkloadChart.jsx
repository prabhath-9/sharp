import { Card, CardContent, Typography, Box } from '@mui/material';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Cell,
} from 'recharts';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';
import ChartTooltip from '../../components/ChartTooltip';

/** Magnitude comparison across doctors -> sequential, one hue. */
export default function DoctorWorkloadChart({ data = [] }) {
  const { mode } = useColorMode();
  const { sequential, ink } = chartColors(mode);
  const sorted = [...data].sort((a, b) => b.loadPercent - a.loadPercent).slice(0, 8);

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Doctor Workload Today
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Appointment load as % of daily capacity
        </Typography>
        {sorted.length === 0 ? (
          <Box sx={{ height: 240, display: 'grid', placeItems: 'center', color: 'text.secondary' }}>
            <Typography variant="body2">No doctors yet</Typography>
          </Box>
        ) : (
          <Box sx={{ width: '100%', height: Math.max(240, sorted.length * 34) }}>
            <ResponsiveContainer>
              <BarChart data={sorted} layout="vertical" margin={{ left: 8, right: 24 }}>
                <CartesianGrid horizontal={false} stroke={ink.grid} />
                <XAxis type="number" domain={[0, 100]} unit="%" tick={{ fill: ink.muted, fontSize: 12 }} axisLine={{ stroke: ink.axis }} tickLine={false} />
                <YAxis
                  dataKey="fullName" type="category" width={130}
                  tick={{ fill: ink.text, fontSize: 12 }} axisLine={{ stroke: ink.axis }} tickLine={false}
                />
                <Tooltip content={<ChartTooltip valueLabel="% load" />} cursor={{ fill: ink.grid, opacity: 0.5 }} />
                <Bar dataKey="loadPercent" radius={[0, 4, 4, 0]} maxBarSize={20}>
                  {sorted.map((entry) => <Cell key={entry.doctorId} fill={sequential} />)}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </Box>
        )}
      </CardContent>
    </Card>
  );
}
