import { NextResponse } from "next/server";
import mongoose from "mongoose";
import { connectDB } from "@/lib/db";
import Application from "@/models/Application";
import Job from "@/models/Job";
import { requireAuth } from "@/lib/auth";

const validationError = (message) =>
  Object.assign(new Error(message), { status: 400, code: "VALIDATION_ERROR" });

const today = () => new Date().toISOString().slice(0, 10);

function requireString(body, field, { max = 200, required = true } = {}) {
  const value = body[field];
  if (value === undefined || value === null || value === "") {
    if (required) throw validationError(`${field} is required`);
    return undefined;
  }
  if (typeof value !== "string") throw validationError(`${field} must be a string`);
  const trimmed = value.trim();
  if (required && !trimmed) throw validationError(`${field} is required`);
  if (trimmed.length > max) throw validationError(`${field} must be at most ${max} characters`);
  return trimmed;
}

// Apply: the candidate is built from the signed-in user.
export async function POST(request, { params }) {
  try {
    await connectDB();
    const { user } = await requireAuth(request);
    const { jobId } = await params;
    if (!mongoose.isValidObjectId(jobId)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "jobId is not a valid id" },
        { status: 400 }
      );
    }

    const job = await Job.findById(jobId);
    if (!job) {
      return NextResponse.json({ code: "NOT_FOUND", message: "Job not found" }, { status: 404 });
    }
    if (String(job.ownerId) === user.id) {
      return NextResponse.json(
        { code: "FORBIDDEN", message: "You cannot apply to your own job" },
        { status: 403 }
      );
    }
    if (job.deadline < today()) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "This job is no longer accepting applications" },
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
    const coverLetter = requireString(body, "coverLetter", { max: 5000 });
    const resumeUrl = requireString(body, "resumeUrl", { max: 500, required: false }) ?? "";
    if (resumeUrl && !/^https?:\/\//i.test(resumeUrl)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "resumeUrl must be an http(s) URL" },
        { status: 400 }
      );
    }

    if (await Application.exists({ jobId, userId: user._id })) {
      return NextResponse.json(
        { code: "CONFLICT", message: "You have already applied to this job" },
        { status: 409 }
      );
    }

    const application = await Application.create({
      jobId,
      userId: user._id,
      candidate: {
        name: user.fullName,
        headline: user.professionalTitle || "",
        email: user.email,
        skills: user.skills,
      },
      coverLetter,
      resumeUrl,
    });
    return NextResponse.json(application.toJSON(), { status: 201 });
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
    if (error?.code === 11000) {
      return NextResponse.json({ code: "CONFLICT", message: "You have already applied to this job" }, { status: 409 });
    }
    if (error?.name === "ValidationError") {
      const message = Object.values(error.errors).map((item) => item.message).join("; ");
      return NextResponse.json({ code: "VALIDATION_ERROR", message }, { status: 400 });
    }
    console.error("Apply for job error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}

// Employer view: only the job owner may list applicants.
export async function GET(request, { params }) {
  try {
    await connectDB();
    const { user } = await requireAuth(request);
    const { jobId } = await params;
    if (!mongoose.isValidObjectId(jobId)) {
      return NextResponse.json(
        { code: "VALIDATION_ERROR", message: "jobId is not a valid id" },
        { status: 400 }
      );
    }

    const job = await Job.findById(jobId);
    if (!job) {
      return NextResponse.json({ code: "NOT_FOUND", message: "Job not found" }, { status: 404 });
    }
    if (String(job.ownerId) !== user.id) {
      return NextResponse.json(
        { code: "FORBIDDEN", message: "Only the job owner can view applicants" },
        { status: 403 }
      );
    }

    const applications = await Application.find({ jobId }).sort({ appliedAt: -1 });
    return NextResponse.json(applications.map((application) => application.toJSON()));
  } catch (error) {
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    console.error("Get job applicants error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
