import bcrypt from "bcryptjs";
import { NextResponse } from "next/server";
import { connectDB } from "@/lib/db";
import User from "@/models/User";
import { createSession, authResponse } from "@/lib/auth";

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export async function POST(request) {
  try {
    await connectDB();
    const body = await request.json();
    if (!body || typeof body !== "object" || Array.isArray(body)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "Request body must be a JSON object" },
        { status: 400 }
      );
    }

    const password = body.password;

    if (body.fullName === undefined || body.fullName === null || body.fullName === "") {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "fullName is required" },
        { status: 400 }
      );
    }
    if (typeof body.fullName !== "string") {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "fullName must be a string" },
        { status: 400 }
      );
    }
    const fullName = body.fullName.trim();
    if (!fullName) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "fullName is required" },
        { status: 400 }
      );
    }
    if (fullName.length > 120) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "fullName must be at most 120 characters" },
        { status: 400 }
      );
    }
    if (body.email === undefined || body.email === null || body.email === "") {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "email is required" },
        { status: 400 }
      );
    }
    if (typeof body.email !== "string") {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "email must be a string" },
        { status: 400 }
      );
    }
    const email = body.email.trim().toLowerCase();
    if (!email) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "email is required" },
        { status: 400 }
      );
    }
    if (email.length > 254) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "email must be at most 254 characters" },
        { status: 400 }
      );
    }
    if (!EMAIL_RE.test(email)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "email is not valid" },
        { status: 400 }
      );
    }
    if (typeof password !== "string" || password.length < 8 || password.length > 128) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "password must be 8-128 characters" },
        { status: 400 }
      );
    }
    if (await User.exists({ email })) {
      return NextResponse.json(
        { code: "CONFLICT", message: "An account with this email already exists" },
        { status: 409 }
      );
    }

    const passwordHash = await bcrypt.hash(password, 12);
    const user = await User.create({ fullName, email, passwordHash });
    return authResponse(user, await createSession(user), 201);
  } catch (error) {
    if (error instanceof SyntaxError) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "Request body must be a JSON object" },
        { status: 400 }
      );
    }
    if (error?.code === 11000) {
      return NextResponse.json(
        { code: "CONFLICT", message: "An account with this email already exists" },
        { status: 409 }
      );
    }
    if (error?.name === "ValidationError") {
      const message = Object.values(error.errors).map((item) => item.message).join("; ");
      return NextResponse.json({ code: "VALIDATION_ERROR", message }, { status: 400 });
    }
    console.error("Sign up error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
