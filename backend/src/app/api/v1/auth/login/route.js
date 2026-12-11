import bcrypt from "bcryptjs";
import { NextResponse } from "next/server";
import { connectDB } from "@/lib/db";
import User from "@/models/User";
import { createSession, authResponse } from "@/lib/auth";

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

    const password = typeof body.password === "string" ? body.password : "";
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
    if (email.length > 200) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "email must be at most 200 characters" },
        { status: 400 }
      );
    }

    const user = await User.findOne({ email }).select("+passwordHash");
    const passwordMatches = user && await bcrypt.compare(password, user.passwordHash);
    if (!passwordMatches) {
      return NextResponse.json(
        { code: "INVALID_CREDENTIALS", message: "Email or password is incorrect" },
        { status: 401 }
      );
    }

    return authResponse(user, await createSession(user));
  } catch (error) {
    if (error instanceof SyntaxError) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "Request body must be a JSON object" },
        { status: 400 }
      );
    }
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    console.error("Sign in error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
