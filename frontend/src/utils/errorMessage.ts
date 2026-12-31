import axios from "axios";

interface ApiErrorBody {
    message?: unknown;
    fieldErrors?: Record<string, string>;
}

export const getErrorMessage = (error: unknown, fallback: string): string => {
    if (!axios.isAxiosError<ApiErrorBody | Record<string, string>>(error)) {
        return fallback;
    }

    if (!error.response) {
        return "No se pudo conectar con el servidor. Intentá nuevamente.";
    }

    const { status, data } = error.response;

    if (status === 401) {
        if (error.config?.url?.includes("/auth/login")) {
            return "El correo electrónico o la contraseña son incorrectos.";
        }
        return "Tu sesión venció. Iniciá sesión nuevamente.";
    }
    if (status === 403) {
        return "No tenés permisos para realizar esta acción.";
    }
    if (status >= 500) {
        return "Ocurrió un error inesperado. Intentá nuevamente.";
    }

    if (data && typeof data === "object") {
        const body = data as ApiErrorBody;
        if (body.fieldErrors) {
            const firstFieldError = Object.values(body.fieldErrors)[0];
            if (firstFieldError) return firstFieldError;
        }
        if (typeof body.message === "string" && body.message.trim()) {
            return body.message;
        }

        const firstLegacyFieldError = Object.values(data).find(
            (value): value is string => typeof value === "string"
        );
        if (firstLegacyFieldError) return firstLegacyFieldError;
    }

    if (status === 404) return "No se encontró la información solicitada.";
    if (status === 409) return "No se pudo completar la operación porque ya existe.";
    if (status === 400) return "Revisá los datos ingresados.";
    return fallback;
};
