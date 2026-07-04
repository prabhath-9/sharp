import { Card, CardContent, Typography, Box } from '@mui/material';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Cell,
} from 'recharts';
import { useColorMode } from '../../app/ColorModeContext';
import { chartColors } from '../../app/chartPalette';
import ChartTooltip from '../../components/ChartTooltip';

/** Magnitude comparison across categories -> sequential, one hue (per dataviz skill). */
export default function DepartmentLoadChart({ data = [] }) {
  const { mode } = useColorMode();
  const { sequential, ink } = chartColors(mode);

  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="subtitle1" fontWeight={700} gutterBottom>
          Doctors by Department
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Staffing distribution across active departments
        </Typography>
        {data.length === 0 ? (
          <EmptyChart />
        ) : (
          <Box sx={{ width: '100%', height: 260 }}>
            <ResponsiveContainer>
              <BarChart data={data} layout="vertical" margin={{ left: 8, right: 16 }}>
                <CartesianGrid horizontal={false} stroke={ink.grid} />
                <XAxis type="number" allowDecimals={false} tick={{ fill: ink.muted, fontSize: 12 }} axisLine={{ stroke: ink.axis }} tickLine={false} />
                <YAxis
                  dataKey="departmentName"
                  type="category"
                  width={110}
                  tick={{ fill: ink.text, fontSize: 12 }}
                  axisLine={{ stroke: ink.axis }}
                  tickLine={false}
                />
                <Tooltip content={<ChartTooltip valueLabel="doctors" />} cursor={{ fill: ink.grid, opacity: 0.5 }} />
                <Bar dataKey="doctorCount" radius={[0, 4, 4, 0]} maxBarSize={22}>
                  {data.map((entry) => (
                    <Cell key={entry.departmentName} fill={sequential} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </Box>
        )}
      </CardContent>
    </Card>
  );
}

function EmptyChart() {
  return (
    <Box sx={{ height: 260, display: 'grid', placeItems: 'center', color: 'text.secondary' }}>
      <Typography variant="body2">No data yet</Typography>
    </Box>
  );
}
