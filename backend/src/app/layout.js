import "./globals.css";

export const metadata = {
  title: "SyncFit | Skills Meet Opportunity",
  description: "Discover opportunities, manage applications, and find your fit with SyncFit for Windows.",
};

export default function RootLayout({ children }) {
  return (
    <html lang="en" className="h-full antialiased">
      <body className="min-h-full flex flex-col font-sans">{children}</body>
    </html>
  );
}
