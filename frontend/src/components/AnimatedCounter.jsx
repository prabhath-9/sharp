import { useEffect, useState } from 'react';
import { animate } from 'framer-motion';

/** Counts up to `value` on mount / value change. */
export default function AnimatedCounter({ value = 0, duration = 1.1, decimals = 0 }) {
  const [display, setDisplay] = useState(0);

  useEffect(() => {
    const controls = animate(0, value, {
      duration,
      ease: 'easeOut',
      onUpdate: (v) => setDisplay(v),
    });
    return () => controls.stop();
  }, [value, duration]);

  return <>{display.toFixed(decimals)}</>;
}
