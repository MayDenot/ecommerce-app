import {useContext} from "react";
import {AuthContext} from "../context/authContextDefinition.ts";

export const useAuth = () => useContext(AuthContext);