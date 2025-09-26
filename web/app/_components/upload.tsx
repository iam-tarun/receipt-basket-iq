import { revalidatePath } from "next/cache";

export default function UploadReceipt() {
  async function uploadData(formData: FormData) {
    'use server'

    const image = formData.get('receipt') as File | null
    if (!image) throw new Error('No file');

    const backendForm = new FormData();
    backendForm.append('image', image);

    const res = await fetch(`http://localhost:8080/api/v1/receipts/upload`, {
      method: 'POST',
      body: backendForm
    });

    if (!res.ok) throw new Error('Backend Error');

    revalidatePath('/dashboard');

    return
  }

  return <form action={uploadData}>
    <h1>upload your receipt!</h1>
    <input type="file" name="receipt" id="receipt" />
    <button type="submit">Submit</button>
  </form>
}