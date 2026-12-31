import {useAuth} from "../hooks/useAuth.ts";
import {Link, useNavigate} from "react-router-dom";
import {useRef, useState, type ChangeEvent, type FormEvent} from "react";
import type {AuthResponse, RegisterRequest} from "../types";
import api from "../api/axiosConfig.ts";
import {toast} from "sonner";
import {getErrorMessage} from "../utils/errorMessage";

export const RegisterPage = () => {
    const {login} = useAuth();
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const isSubmitting = useRef(false);

    const [form, setForm] = useState<RegisterRequest>({
        name: '',
        email: '',
        password: '',
    });

    const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
        setForm({...form, [e.target.name]: e.target.value});
    }

    const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (isSubmitting.current) return;
        if (!form.name.trim() || !form.email.trim() || !form.password) {
            toast.warning("Completá todos los campos para crear tu cuenta.");
            return;
        }
        if (form.password.length < 8) {
            toast.error("La contraseña debe tener al menos 8 caracteres.");
            return;
        }

        isSubmitting.current = true;
        setLoading(true);
        try {
            const response = await api.post<AuthResponse>("/auth/register", {
                ...form,
                name: form.name.trim(),
                email: form.email.trim(),
            });
            const { accessToken, refreshToken, user } = response.data;

            login(accessToken, refreshToken, user);
            toast.success("Tu cuenta fue creada correctamente.");
            navigate("/");
        } catch (error: unknown) {
            toast.error(getErrorMessage(error, "No se pudo crear la cuenta. Intentá nuevamente."));
        } finally {
            isSubmitting.current = false;
            setLoading(false);
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center bg-gray-100">
            <div className="bg-white p-8 rounded-xl shadow-md w-full max-w-md shadow-xl shadow-blue-200">
                <h2 className="text-2xl font-bold text-black mb-6 text-center">
                    Crear cuenta
                </h2>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="block text-sm font-medium text-gray-500 text-start mb-1">
                            Nombre
                        </label>
                        <input
                            type="text"
                            name="name"
                            value={form.name}
                            onChange={handleChange}
                            required
                            className="w-full border border-gray-300 rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="Tu nombre"
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-gray-500 text-start mb-1">
                            Email
                        </label>
                        <input
                            type="email"
                            name="email"
                            value={form.email}
                            onChange={handleChange}
                            required
                            className="w-full border border-gray-300 rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="tu@email.com"
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-gray-500 text-start mb-1">
                            Contraseña
                        </label>
                        <input
                            type="password"
                            name="password"
                            value={form.password}
                            onChange={handleChange}
                            required
                            minLength={8}
                            className="w-full border border-gray-300 rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="••••••••"
                        />
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="
                            w-full
                            bg-blue-600
                            text-white
                            py-2
                            rounded-lg
                            hover:bg-blue-700
                            transition
                            cursor-pointer
                            disabled:cursor-not-allowed disabled:opacity-60
                        ">
                        {loading ? "Creando cuenta..." : "Crear cuenta"}
                    </button>
                </form>

                <p className="text-sm text-center text-gray-500 pt-4">
                    ¿Ya tenés cuenta?{' '}
                    <Link to="/login" className="text-blue-600 hover:underline">
                        Iniciá sesión
                    </Link>
                </p>
            </div>
        </div>
    );
}

export default RegisterPage;