import {z} from "zod";

export const registerSchema = z.object({
    username: z.string().trim().min(3, "Minimum 3 characters"),
    email: z.email("Email not provided"),
    phoneNumber: z.string().regex(/^0\d{9}$/, "About 10 digits, Start from 0"),
    // not trimmed: login sends the password exactly as typed
    password: z.string().min(8, "Minimum 8 characters"),
    confirmPassword: z.string(),
}).refine((values) => values.password === values.confirmPassword, {
    path: ["confirmPassword"],
    message: "Passwords do not match",
});

export const otpSchema = z.object({
    code: z.string().trim().toUpperCase().regex(/^[A-Z0-9]{6}$/, "Otp about 6 digits"),
});

export const loginSchema = z.object({
    usernameOrEmailOrPhoneNumber: z.string().trim().min(1, "Required"),
    password: z.string().min(1, "Required"),
});
