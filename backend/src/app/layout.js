import "./globals.css";

export const metadata = {
  title: "SyncFit | Find work that fits your next move",
  description: "Discover flexible opportunities, manage applications, and connect with candidates in one SyncFit workspace.",
};

export default function RootLayout({ children }) {
  return (
    <html lang="en" className="h-full antialiased">
      <body className="min-h-full flex flex-col font-sans">{children}</body>
    </html>
  );
}
