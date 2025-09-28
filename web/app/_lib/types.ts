export type Item = {
  name: string,
  price: number,
  qty: number
}

export type UploadResult = | { ok: true; items: Item[] } | { ok: false; message: string }