import {createContext} from "react";
import type {User} from "../types";

export interface AuthContextType {
    user: User | null;
    token: string | null;
    isLoading: boolean;
    updateUser: (user: User) => void;
    login: (token: string, refreshToken: string, user: User) => void;
    logout: () => void;
}

export const AuthContext = createContext<AuthContextType>({} as AuthContextType);
