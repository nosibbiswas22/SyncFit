import mongoose from "mongoose";

const JobSchema = new mongoose.Schema(
  {
    ownerId: { type: mongoose.Schema.Types.ObjectId, ref: "User", required: true, index: true },
    title: { type: String, required: true, trim: true, maxlength: 160 },
    company: { type: String, required: true, trim: true, maxlength: 160 },
    mode: { type: String, required: true, trim: true, maxlength: 40 }, // e.g. Remote, On-site, Hybrid
    type: { type: String, required: true, trim: true, maxlength: 40 }, // e.g. Part-time, Internship
    hours: { type: String, trim: true, maxlength: 80, default: "" },
    pay: { type: String, trim: true, maxlength: 80, default: "" },
    shift: { type: String, trim: true, maxlength: 80, default: "" },
    // ISO date (YYYY-MM-DD); string comparison works for "is open" checks.
    deadline: {
      type: String,
      required: true,
      match: [/^\d{4}-\d{2}-\d{2}$/, "deadline must be an ISO date (YYYY-MM-DD)"],
      index: true,
    },
    skills: { type: [String], default: [] },
  },
  {
    timestamps: true,
    toJSON: {
      virtuals: false,
      versionKey: false,
      transform(doc, ret) {
        ret.id = String(ret._id);
        delete ret._id;
        ret.ownerId = String(ret.ownerId);
        return ret;
      },
    },
  }
);

export default mongoose.models.Job || mongoose.model("Job", JobSchema);
