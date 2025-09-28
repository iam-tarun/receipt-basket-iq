// app/dashboard/page.tsx (Server Component by default)

import Dashboard from "./Dashboard";

export default async function DashboardPage() {
  // ✅ Fetch happens on the server *before rendering*
  const res = await fetch("http://localhost:8080/api/v1/receipts", {
    method: 'GET',
    cache: "no-store",
  });
  const data = await res.json();
  console.log(data);

  return <Dashboard receipts={data.items} />;
}
