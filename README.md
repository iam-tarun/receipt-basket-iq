# Receipt-Basket IQ

MVP: upload a receipt image -> extract line-items -> show totals by category.

**Done when**: real receipt uploads return a table of parsed items and a subtotal.

## Services (MVP)
- web: Next.js uploader + results view
- api: Spring Boot (POST /receipt), local file store, Tesseract parse


## Roadmap (thin phases)
0) Single-service MVP (local)
1) Persistence/Auth
2) Events split
3) AWS deploy
4) Insights/LLM
5) Scale/SLOs
