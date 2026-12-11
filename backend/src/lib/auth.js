import jwt from "jsonwebtoken";
import { NextResponse } from "next/server";
import User from "@/models/User";
import Session from "@/models/Session";

export const COOKIE_NAME = "syncfit_token";
const days = () => Number(process.env.SESSION_DAYS) || 7;

function unauthorized(message = "Authentication required") {
  return Object.assign(new Error(message), { status: 401, code: "UNAUTHORIZED" });
}

function secret() {
  if (!process.env.JWT_SECRET) throw new Error("JWT_SECRET is not defined");
  return process.env.JWT_SECRET;
}

export async function createSession(user) {
  const expiresAt = new Date(Date.now() + days() * 86400000);
  const session = await Session.create({ userId: user._id, expiresAt });
  const token = jwt.sign({ sid: session.id, sub: user.id }, secret(), { expiresIn: `${days()}d` });
  return { token, expiresAt };
}

export function attachSessionCookie(res, token, expiresAt) {
  res.cookies.set(COOKIE_NAME, token, {
    httpOnly: true,
    sameSite: "lax",
    secure: process.env.NODE_ENV === "production",
    path: "/",
    expires: expiresAt,
  });
  return res;
}

export function clearSessionCookie(res) {
  res.cookies.set(COOKIE_NAME, "", { httpOnly: true, path: "/", maxAge: 0 });
  return res;
}

function readToken(req) {
  const header = req.headers.get("authorization");
  if (header?.toLowerCase().startsWith("bearer ")) return header.slice(7).trim();
  return req.cookies.get(COOKIE_NAME)?.value || null;
}

export async function requireAuth(req) {
  const token = readToken(req);
  if (!token) throw unauthorized();
  let payload;
  try {
    payload = jwt.verify(token, secret());
  } catch {
    throw unauthorized("Invalid or expired token");
  }
  const session = await Session.findById(payload.sid);
  if (!session || session.expiresAt < new Date()) throw unauthorized("Session expired");
  const user = await User.findById(session.userId);
  if (!user) throw unauthorized();
  return { user, session };
}

export function authResponse(user, { token, expiresAt }, status = 200) {
  const res = NextResponse.json({ user: user.toJSON(), token }, { status });
  return attachSessionCookie(res, token, expiresAt);
}
