import { NextResponse } from "next/server";
import { connectDB } from "@/lib/db";
import Session from "@/models/Session";
import { requireAuth, clearSessionCookie } from "@/lib/auth";

export async function POST(request) {
  try {
    await connectDB();
    const { session } = await requireAuth(request);
    await Session.deleteOne({ _id: session._id });
    return clearSessionCookie(new NextResponse(null, { status: 204 }));
  } catch (error) {
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    console.error("Sign out error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
