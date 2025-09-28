// app/dashboard/actions.ts
"use server";

export async function uploadReceipt(prevState: any, formData: FormData) {
  const file = formData.get("receipt") as File;

  const backendForm = new FormData();
  backendForm.append("image", file);

  const res = await fetch("http://localhost:8080/api/v1/receipts/upload", {
    method: "POST",
    body: backendForm,
  });

  const data = await res.json();
  return { items: data.parsed.items };
}
