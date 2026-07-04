import { createTheme, alpha } from '@mui/material/styles';

// Brand gradient used across buttons, active nav and accents.
export const BRAND_GRADIENT = 'linear-gradient(135deg, #2563eb 0%, #06b6d4 100%)';
export const BRAND_GRADIENT_SOFT = 'linear-gradient(135deg, #6366f1 0%, #22d3ee 100%)';

const tokens = {
  light: {
    primary: '#2563eb',
    secondary: '#7c3aed',
    background: '#eef2f9',
    paper: '#ffffff',
    glass: alpha('#ffffff', 0.72),
    border: alpha('#0f172a', 0.08),
    textPrimary: '#0f172a',
    textSecondary: '#5b6472',
  },
  dark: {
    primary: '#60a5fa',
    secondary: '#a78bfa',
    background: '#0a0f1f',
    paper: '#111a2e',
    glass: alpha('#111a2e', 0.6),
    border: alpha('#ffffff', 0.08),
    textPrimary: '#e8edf7',
    textSecondary: '#9aa6bd',
  },
};

export function createAppTheme(mode) {
  const t = tokens[mode];

  return createTheme({
    palette: {
      mode,
      primary: { main: t.primary },
      secondary: { main: t.secondary },
      success: { main: '#10b981' },
      warning: { main: '#f59e0b' },
      error: { main: '#ef4444' },
      info: { main: '#06b6d4' },
      background: { default: t.background, paper: t.paper },
      text: { primary: t.textPrimary, secondary: t.textSecondary },
      divider: t.border,
    },
    shape: { borderRadius: 14 },
    typography: {
      fontFamily: "'Inter', 'Segoe UI', Roboto, system-ui, -apple-system, sans-serif",
      h4: { fontWeight: 700, letterSpacing: -0.5 },
      h5: { fontWeight: 700, letterSpacing: -0.3 },
      h6: { fontWeight: 700 },
      subtitle2: { fontWeight: 600 },
      button: { fontWeight: 600, textTransform: 'none' },
    },
    components: {
      MuiCssBaseline: {
        styleOverrides: {
          body: {
            backgroundImage:
              mode === 'dark'
                ? 'radial-gradient(1200px 600px at 100% -10%, rgba(37,99,235,0.18), transparent), radial-gradient(900px 500px at -10% 110%, rgba(124,58,237,0.14), transparent)'
                : 'radial-gradient(1200px 600px at 100% -10%, rgba(37,99,235,0.10), transparent), radial-gradient(900px 500px at -10% 110%, rgba(6,182,212,0.10), transparent)',
            backgroundAttachment: 'fixed',
          },
        },
      },
      MuiPaper: {
        styleOverrides: {
          root: {
            backgroundImage: 'none',
            border: `1px solid ${t.border}`,
            backdropFilter: 'blur(10px)',
          },
        },
      },
      MuiCard: {
        defaultProps: { elevation: 0 },
        styleOverrides: {
          root: {
            backgroundColor: t.glass,
            border: `1px solid ${t.border}`,
            borderRadius: 18,
            backdropFilter: 'blur(14px)',
            transition: 'transform .18s ease, box-shadow .18s ease, border-color .18s ease',
          },
        },
      },
      MuiButton: {
        defaultProps: { disableElevation: true },
        styleOverrides: {
          root: { borderRadius: 12, paddingInline: 18, paddingBlock: 9 },
          containedPrimary: {
            backgroundImage: BRAND_GRADIENT,
            boxShadow: '0 8px 20px -8px rgba(37,99,235,0.6)',
            '&:hover': { backgroundImage: BRAND_GRADIENT_SOFT },
          },
        },
      },
      MuiChip: { styleOverrides: { root: { fontWeight: 600, borderRadius: 8 } } },
      MuiTextField: { defaultProps: { variant: 'outlined', size: 'medium' } },
      MuiOutlinedInput: { styleOverrides: { root: { borderRadius: 12 } } },
    },
  });
}
