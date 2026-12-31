import axios from 'axios';
import type { InternalAxiosRequestConfig } from 'axios';

const baseURL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';

const api = axios.create({ baseURL });
let refreshPromise: Promise<string> | null = null;
let isRedirectingToLogin = false;

const isAuthRequest = (url?: string) =>
    /(^|\/)auth\/(login|register|refresh)\/?$/.test(url?.split('?')[0] ?? '');

const clearSessionAndRedirect = () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    window.dispatchEvent(new Event('auth:session-expired'));

    if (!isRedirectingToLogin && window.location.pathname !== '/login') {
        isRedirectingToLogin = true;
        window.location.assign('/login');
    }
};

api.interceptors.request.use((config) => {
    if (!isAuthRequest(config.url)) {
        const token = localStorage.getItem('accessToken');

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
    }

    return config;
});

const refreshAccessToken = async () => {
    const refreshToken = localStorage.getItem('refreshToken');

    if (!refreshToken) {
        throw new Error('No hay un refresh token disponible.');
    }

    const response = await axios.post<{ accessToken?: string }>(
        '/auth/refresh',
        { refreshToken },
        { baseURL }
    );

    if (localStorage.getItem('refreshToken') !== refreshToken) {
        throw new Error('La sesión cambió durante la renovación.');
    }

    const newAccessToken = response.data.accessToken;
    if (!newAccessToken) {
        throw new Error('El servidor no devolvió un token de acceso válido.');
    }

    localStorage.setItem('accessToken', newAccessToken);
    window.dispatchEvent(new CustomEvent('auth:token-refreshed', { detail: newAccessToken }));

    return newAccessToken;
};

api.interceptors.response.use(
    (response) => response,
    async (error: unknown) => {
        if (!axios.isAxiosError(error) || !error.config) {
            return Promise.reject(error);
        }

        const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };

        if (
            error.response?.status === 401 &&
            !isAuthRequest(originalRequest.url) &&
            !originalRequest._retry
        ) {
            originalRequest._retry = true;
            const latestAccessToken = localStorage.getItem('accessToken');
            const requestToken = originalRequest.headers.get('Authorization');

            if (latestAccessToken && requestToken !== `Bearer ${latestAccessToken}`) {
                originalRequest.headers.set('Authorization', `Bearer ${latestAccessToken}`);
                return api(originalRequest);
            }

            try {
                if (!refreshPromise) {
                    refreshPromise = refreshAccessToken().finally(() => {
                        refreshPromise = null;
                    });
                }
                const newAccessToken = await refreshPromise;
                originalRequest.headers.set('Authorization', `Bearer ${newAccessToken}`);

                return api(originalRequest);
            } catch {
                clearSessionAndRedirect();
                return Promise.reject(error);
            }
        }

        return Promise.reject(error);
    }
);

export default api;
