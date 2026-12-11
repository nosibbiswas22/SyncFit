import { NextResponse } from "next/server";
import { connectDB } from "@/lib/db";
import Application from "@/models/Application";
import Job from "@/models/Job";
import { requireAuth } from "@/lib/auth";

export async function GET(request) {
  try {
    await connectDB();
    const { user } = await requireAuth(request);
    const applications = await Application.find({ userId: user._id }).sort({ appliedAt: -1 });
    const jobs = await Job.find({ _id: { $in: applications.map((application) => application.jobId) } });
    const jobsById = new Map(jobs.map((job) => [job.id, job.toJSON()]));
    return NextResponse.json(
      applications.map((application) => ({
        ...application.toJSON(),
        job: jobsById.get(String(application.jobId)) ?? null,
      }))
    );
  } catch (error) {
    if (error?.status && error?.code) {
      return NextResponse.json({ code: error.code, message: error.message }, { status: error.status });
    }
    console.error("Get my applications error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
