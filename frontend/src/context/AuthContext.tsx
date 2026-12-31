import type {User} from "../types";
import {type ReactNode, useEffect, useState} from "react";
import {AuthContext} from "./authContextDefinition";

const clearStoredSession = () => {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    localStorage.removeItem("user");
};

const readStoredSession = () => {
    const savedToken = localStorage.getItem("accessToken");
    const savedUser = localStorage.getItem("user");
    if (!savedToken || !savedUser) {
        clearStoredSession();
        return {token: null, user: null};
    }

    try {
        const parsedUser = JSON.parse(savedUser) as User;
        if (
            typeof parsedUser?.id === "number" &&
            (parsedUser.role === "ADMIN" || parsedUser.role === "USER")
        ) {
            return {token: savedToken, user: parsedUser};
        }
    } catch {
        clearStoredSession();
        return {token: null, user: null};
    }

    clearStoredSession();
    return {token: null, user: null};
};

export const AuthProvider = ({children}: {children: ReactNode}) => {
    const [initialSession] = useState(readStoredSession);
    const [user, setUser] = useState<User | null>(initialSession.user);
    const [token, setToken] = useState<string | null>(initialSession.token);
    const isLoading = false;

    useEffect(() => {
        const handleSessionExpired = () => {
            setToken(null);
            setUser(null);
        };
        const handleTokenRefreshed = (event: Event) => {
            setToken((event as CustomEvent<string>).detail);
        };
        window.addEventListener("auth:session-expired", handleSessionExpired);
        window.addEventListener("auth:token-refreshed", handleTokenRefreshed);

        return () => {
            window.removeEventListener("auth:session-expired", handleSessionExpired);
            window.removeEventListener("auth:token-refreshed", handleTokenRefreshed);
        };
    }, []);

    const updateUser = (updatedUser: User) => {
        setUser(updatedUser);
        localStorage.setItem("user", JSON.stringify(updatedUser));
    }

    const login = (accessToken: string, refreshToken: string, user: User | null) => {
        localStorage.setItem("accessToken", accessToken);
        localStorage.setItem("refreshToken", refreshToken);
        localStorage.setItem("user", JSON.stringify(user));
        setToken(accessToken);
        setUser(user);
    }

    const logout = () => {
        clearStoredSession();
        setToken(null);
        setUser(null);
    }

    return (
        <AuthContext.Provider value={{user, token, isLoading, updateUser, login, logout}}>
            {children}
        </AuthContext.Provider>
    );
}