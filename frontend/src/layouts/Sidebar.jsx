import { NavLink, useLocation } from 'react-router-dom';
import {
  Box,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Chip,
  Typography,
  alpha,
} from '@mui/material';
import Logo from '../components/Logo';
import { NAV_ITEMS } from './navItems';
import { useAuth } from '../auth/AuthContext';
import { BRAND_GRADIENT } from '../app/theme';

export default function Sidebar({ onNavigate }) {
  const { hasRole } = useAuth();
  const location = useLocation();

  const visibleItems = NAV_ITEMS.filter(
    (item) => item.roles.length === 0 || hasRole(...item.roles)
  );

  return (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column', px: 1.5, py: 2 }}>
      <Box sx={{ px: 1.5, py: 1, mb: 1 }}>
        <Logo />
      </Box>

      <List sx={{ flex: 1, overflowY: 'auto' }}>
        {visibleItems.map((item) => {
          const active = location.pathname.startsWith(item.path);
          const Icon = item.icon;
          return (
            <ListItemButton
              key={item.path}
              component={item.ready ? NavLink : 'div'}
              to={item.ready ? item.path : undefined}
              onClick={item.ready ? onNavigate : undefined}
              disabled={!item.ready}
              sx={{
                borderRadius: 2.5,
                mb: 0.5,
                color: active ? 'primary.main' : 'text.secondary',
                backgroundColor: active
                  ? (theme) => alpha(theme.palette.primary.main, 0.12)
                  : 'transparent',
                '&:hover': {
                  backgroundColor: (theme) => alpha(theme.palette.primary.main, 0.08),
                },
                '&.Mui-disabled': { opacity: 0.55 },
              }}
            >
              <ListItemIcon sx={{ minWidth: 38, color: 'inherit' }}>
                <Icon fontSize="small" />
              </ListItemIcon>
              <ListItemText
                primary={item.label}
                primaryTypographyProps={{ fontWeight: active ? 700 : 500, fontSize: 14 }}
              />
              {active && (
                <Box sx={{ width: 6, height: 6, borderRadius: '50%', backgroundImage: BRAND_GRADIENT }} />
              )}
              {!item.ready && <Chip label="soon" size="small" sx={{ height: 18, fontSize: 10 }} />}
            </ListItemButton>
          );
        })}
      </List>

      <Box sx={{ px: 2, py: 1.5, borderTop: (t) => `1px solid ${t.palette.divider}` }}>
        <Typography variant="caption" color="text.secondary">
          SHARP v0.1 · Slice 1
        </Typography>
      </Box>
    </Box>
  );
}
