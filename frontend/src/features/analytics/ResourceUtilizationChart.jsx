import { Card, CardContent, Typography, Box } from '@mui/material';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Cell,
} from 'recharts';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';
import ChartTooltip from '../../components/ChartTooltip';

const TYPE_LABEL = {
  WHEELCHAIR: 'Wheelchairs', VENTILATOR: 'Ventilators', OXYGEN_CYLINDER: 'Oxygen Cylinders',
  AMBULANCE: 'Ambulances', EQUIPMENT: 'Equipment',
};

/** Magnitude across fixed resource-type categories -> sequential, one hue. */
export default function ResourceUtilizationChart({ data = [] }) {
  const { mode } = useColorMode();
  const { sequential, ink } = chartColors(mode);
  const chartData = data.map((d) => ({ ...d, label: TYPE_LABEL[d.type] ?? d.type }));

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Resource Utilization
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          % of stock currently in use, by category
        </Typography>
        <Box sx={{ width: '100%', height: 260 }}>
          <ResponsiveContainer>
            <BarChart data={chartData} margin={{ top: 8, right: 16 }}>
              <CartesianGrid vertical={false} stroke={ink.grid} />
              <XAxis dataKey="label" tick={{ fill: ink.muted, fontSize: 11 }} axisLine={{ stroke: ink.axis }} tickLine={false} interval={0} angle={-15} textAnchor="end" height={50} />
              <YAxis domain={[0, 100]} unit="%" tick={{ fill: ink.muted, fontSize: 12 }} axisLine={false} tickLine={false} width={36} />
              <Tooltip content={<ChartTooltip valueLabel="% utilized" />} cursor={{ fill: ink.grid, opacity: 0.5 }} />
              <Bar dataKey="utilizationPercent" radius={[4, 4, 0, 0]} maxBarSize={46}>
                {chartData.map((entry) => <Cell key={entry.type} fill={sequential} />)}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </Box>
      </CardContent>
    </Card>
  );
}
