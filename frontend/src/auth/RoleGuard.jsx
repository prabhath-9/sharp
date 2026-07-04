import { Navigate } from 'react-router-dom';
import { useAuth } from './AuthContext';

/**
 * UX-level role gate (the real boundary is enforced server-side).
 * Usage: <RoleGuard roles={['ADMIN']}><AdminOnly/></RoleGuard>
 */
export default function RoleGuard({ roles = [], children }) {
  const { hasRole } = useAuth();
  if (roles.length > 0 && !hasRole(...roles)) {
    return <Navigate to="/dashboard" replace />;
  }
  return children;
}
