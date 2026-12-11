import { NextResponse } from "next/server";
import { connectDB } from "@/lib/db";
import Job from "@/models/Job";
import { requireAuth } from "@/lib/auth";

const validationError = (message) =>
  Object.assign(new Error(message), { status: 400, code: "VALIDATION_ERROR" });

const today = () => new Date().toISOString().slice(0, 10);
const escapeRegex = (value) => value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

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

function parseSkills(value) {
  if (value === undefined) return undefined;
  const skills = Array.isArray(value) ? value : typeof value === "string" ? value.split(",") : null;
  if (!skills) {
    throw validationError("skills must be an array of strings or a comma-separated string");
  }
  const uniqueSkills = [...new Set(skills.map((skill) => String(skill).trim()).filter(Boolean))];
  if (uniqueSkills.length > 50) throw validationError("skills may contain at most 50 items");
  return uniqueSkills;
}

// GET /api/v1/jobs?query=&type=&mode=&openOnly=true
export async function GET(request) {
  try {
    await connectDB();
    const searchParams = request.nextUrl.searchParams;
    const query = searchParams.get("query")?.trim();
    const type = searchParams.get("type")?.trim();
    const mode = searchParams.get("mode")?.trim();
    const openOnly = searchParams.get("openOnly") !== "false";

    const filter = {};
    if (query) {
      const regex = new RegExp(escapeRegex(query), "i");
      filter.$or = [{ title: regex }, { company: regex }, { skills: regex }];
    }
    if (type) filter.type = new RegExp(`^${escapeRegex(type)}$`, "i");
    if (mode) filter.mode = new RegExp(`^${escapeRegex(mode)}$`, "i");
    if (openOnly) filter.deadline = { $gte: today() };

    const jobs = await Job.find(filter).sort({ deadline: 1, createdAt: -1 }).limit(100);
    return NextResponse.json(jobs.map((job) => job.toJSON()));
  } catch (error) {
    console.error("Find jobs error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}

export async function POST(request) {
  try {
    await connectDB();
    const { user } = await requireAuth(request);
    const body = await request.json();
    if (!body || typeof body !== "object" || Array.isArray(body)) {
      throw validationError("Request body must be a JSON object");
    }

    const deadline = requireString(body, "deadline", { max: 10 });
    if (!/^\d{4}-\d{2}-\d{2}$/.test(deadline) || Number.isNaN(Date.parse(deadline))) {
      throw validationError("deadline must be an ISO date (YYYY-MM-DD)");
    }
    if (deadline < today()) throw validationError("deadline cannot be in the past");

    const job = await Job.create({
      ownerId: user._id,
      title: requireString(body, "title", { max: 160 }),
      company: requireString(body, "company", { max: 160 }),
      mode: requireString(body, "mode", { max: 40 }),
      type: requireString(body, "type", { max: 40 }),
      hours: requireString(body, "hours", { max: 80, required: false }) ?? "",
      pay: requireString(body, "pay", { max: 80, required: false }) ?? "",
      shift: requireString(body, "shift", { max: 80, required: false }) ?? "",
      deadline,
      skills: parseSkills(body.skills) ?? [],
    });
    return NextResponse.json(job.toJSON(), { status: 201 });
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
    if (error?.name === "ValidationError") {
      const message = Object.values(error.errors).map((item) => item.message).join("; ");
      return NextResponse.json({ code: "VALIDATION_ERROR", message }, { status: 400 });
    }
    if (error?.code === 11000) {
      return NextResponse.json({ code: "CONFLICT", message: "Duplicate value" }, { status: 409 });
    }
    console.error("Create job error:", error);
    return NextResponse.json(
      { code: "INTERNAL_ERROR", message: "Something went wrong" },
      { status: 500 }
    );
  }
}
