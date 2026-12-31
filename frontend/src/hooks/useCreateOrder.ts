import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axiosConfig";
import type { Order } from "../types";
import {getErrorMessage} from "../utils/errorMessage";
import {toast} from "sonner";

export const useCreateOrder = () => {
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate();

    const checkout = async () => {
        setLoading(true);
        setError(null);
        try {
            const response = await api.post<Order>("/orders/checkout");
            toast.success("¡Compra realizada correctamente!");
            navigate(`/orders/confirmation/${response.data.id}`);
        } catch (err: unknown) {
            const msg = getErrorMessage(err, "No se pudo procesar la compra.");
            setError(msg);
        } finally {
            setLoading(false);
        }
    };

    const buyNow = async (
        productId: number,
        quantity: number
    ) => {
        setLoading(true);
        setError(null);

        try {
            const response = await api.post<Order>(
                "/orders/buy-now",
                {
                    productId,
                    quantity,
                }
            );

            toast.success("¡Compra realizada correctamente!");
            navigate(
                `/orders/confirmation/${response.data.id}`
            );
        } catch (err: unknown) {
            const message = getErrorMessage(err, "No se pudo procesar la compra.");
            setError(message);
            toast.error(message);
        } finally {
            setLoading(false);
        }
    };

    return { checkout, buyNow, loading, error };
};