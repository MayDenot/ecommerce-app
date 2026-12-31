import type {User} from "../types";

const configuredDemoAdminEmail =
    import.meta.env.VITE_DEMO_ADMIN_EMAIL?.trim().toLowerCase() ?? "";

export const isDemoAdminEmail = (email?: string | null): boolean => {
    if (!configuredDemoAdminEmail || !email) return false;
    return email.trim().toLowerCase() === configuredDemoAdminEmail;
};

export const isDemoAdminUser = (user?: Pick<User, "email" | "demoAccount"> | null): boolean =>
    user?.demoAccount === true || isDemoAdminEmail(user?.email);
