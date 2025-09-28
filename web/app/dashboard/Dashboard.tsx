// app/dashboard/Dashboard.tsx
"use client";

import { Item } from "../_lib/types";
import { uploadReceipt } from "./uploadReceipt";
import { useActionState } from "react";

export default function Dashboard({ receipts }: { receipts: {filename: string}[] }) {
  const [state, formAction] = useActionState(uploadReceipt, { items: [] });

  return (
    <section>
      <div>
        <form action={formAction}>
          <label>Upload your Receipt!</label>
          <input type="file" name="receipt" id="receipt" />
          <button type="submit">Upload</button>
        </form>
      </div>
      <div>
        {state.items?.map((it: Item, i: number) => (
          <span key={i}>
            Name: {it.name}, Qty: {it.qty}, Price: {it.price} <br />
          </span>
        ))}
      </div>
      <div>
        <h2>current receipts!</h2>
        {receipts?.map((rt, i: number) => (
          <span key={i} >{rt.filename} <br /> </span>
        ))}
      </div>
    </section>
  );
}
