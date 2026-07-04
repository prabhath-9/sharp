// Fixed-order categorical slots (never cycled) + a single sequential hue for
// magnitude charts, per the dataviz skill's color-formula. Values track
// references/palette.md; dark variants are the same hues stepped for the dark surface.
export const CATEGORICAL = {
  light: ['#2a78d6', '#1baf7a', '#4a3aa7', '#eb6834', '#e34948'],
  dark: ['#3987e5', '#199e70', '#9085e9', '#d95926', '#e66767'],
};

export const SEQUENTIAL_BLUE = {
  light: '#2a78d6',
  dark: '#3987e5',
};

export const CHART_INK = {
  light: { grid: '#e1e0d9', axis: '#c3c2b7', muted: '#898781', text: '#0b0b0b' },
  dark: { grid: '#2c2c2a', axis: '#383835', muted: '#898781', text: '#ffffff' },
};

export function chartColors(mode) {
  return {
    categorical: CATEGORICAL[mode],
    sequential: SEQUENTIAL_BLUE[mode],
    ink: CHART_INK[mode],
  };
}
