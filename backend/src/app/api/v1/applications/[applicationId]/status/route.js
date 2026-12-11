import { NextResponse } from "next/server";
import mongoose from "mongoose";
import { connectDB } from "@/lib/db";
import Application from "@/models/Application";
import Job from "@/models/Job";
import { requireAuth } from "@/lib/auth";

export async function PATCH(request, { params }) {
  try {
    await connectDB();
    const { user } = await requireAuth(request);
    const { applicationId } = await params;
    if (!mongoose.isValidObjectId(applicationId)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "applicationId is not a valid id" },
        { status: 400 }
      );
    }

    const body = await request.json();
    if (!body || typeof body !== "object" || Array.isArray(body)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "Request body must be a JSON object" },
        { status: 400 }
      );
    }
    const { status } = body;
    if (!["ACCEPTED", "REJECTED"].includes(status)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "status must be ACCEPTED or REJECTED" },
        { status: 400 }
      );
    }

    const application = await Application.findById(applicationId);
    if (!application) {
      return NextResponse.json(
        { code: "NOT_FOUND", message: "Application not found" },
        { status: 404 }
      );
    }

    const job = await Job.findById(application.jobId);
    if (!job || String(job.ownerId) !== user.id) {
      return NextResponse.json(
        { code: "FORBIDDEN", message: "Only the job owner can update this application" },
        { status: 403 }
      );
    }

    application.status = status;
    await application.save();
    return NextResponse.json(application.toJSON());
  } catch (error) {
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    if (error instanceof SyntaxError) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "Request body must be a JSON object" },
        { status: 400 }
      );
    }
    if (error?.name === "ValidationError") {
      const message = Object.values(error.errors).map((item) => item.message).join("; ");
      return NextResponse.json({ code: "VALIDATION_ERROR", message }, { status: 400 });
    }
    if (error?.name === "CastError") {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: `Invalid value for ${error.path}` },
        { status: 400 }
      );
    }
    if (error?.code === 11000) {
      return NextResponse.json({ code: "CONFLICT", message: "Duplicate value" }, { status: 409 });
    }
    console.error("Update application status error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
