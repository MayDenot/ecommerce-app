import {useAuth} from "../hooks/useAuth.ts";
import {Navigate} from "react-router-dom";
import {useEffect} from "react";
import {toast} from "sonner";

interface Props {
    children: React.ReactNode;
    roles?: string[];
}

const ProtectedRoute = ({
                            children,
                            roles = []
                        }: Props) => {
    const { token, user, isLoading } = useAuth();

    const hasRequiredRole =
        roles.length === 0 || roles.includes(user?.role ?? "");

    useEffect(() => {
        if (token && !hasRequiredRole) {
            toast.warning("No tenés permisos para acceder a esta sección.");
        }
    }, [hasRequiredRole, token]);

    if (isLoading) return null;

    if (!token) {
        return <Navigate to="/login" replace />;
    }

    if (!hasRequiredRole) {
        return <Navigate to="/" replace />;
    }

    return children;
};

export default ProtectedRoute;