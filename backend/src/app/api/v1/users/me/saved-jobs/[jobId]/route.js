import { NextResponse } from "next/server";
import mongoose from "mongoose";
import { connectDB } from "@/lib/db";
import Job from "@/models/Job";
import User from "@/models/User";
import { requireAuth } from "@/lib/auth";

// PUT is idempotent: saving twice has the same result as saving once.
export async function PUT(request, { params }) {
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
    if (!(await Job.exists({ _id: jobId }))) {
      return NextResponse.json({ code: "NOT_FOUND", message: "Job not found" }, { status: 404 });
    }
    await User.updateOne({ _id: user._id }, { $addToSet: { savedJobs: jobId } });
    return new NextResponse(null, { status: 204 });
  } catch (error) {
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    console.error("Save job error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}

export async function DELETE(request, { params }) {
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
    await User.updateOne({ _id: user._id }, { $pull: { savedJobs: jobId } });
    return new NextResponse(null, { status: 204 });
  } catch (error) {
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    console.error("Remove saved job error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
