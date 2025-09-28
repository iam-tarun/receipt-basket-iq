package dev.tarun.rbiq.api.receipts;

import dev.tarun.rbiq.api.ocr.OcrService;
import dev.tarun.rbiq.api.utils.LineParser;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/receipts")
public class ReceiptsController {

    private final Path root = Paths.get("./var/receipts");
    private final ReceiptsService service;
    private final OcrService ocr;
    private final LineParser parser;
    private final ReceiptRepo receiptRepo;
    private final ReceiptItemRepo itemRepo;

    public ReceiptsController(ReceiptsService service, OcrService ocr, LineParser parser, ReceiptRepo receiptRepo, ReceiptItemRepo itemRepo) throws IOException {
        this.service = service;
        this.ocr = ocr;
        this.parser = parser;
        Files.createDirectories(root);
        this.receiptRepo = receiptRepo;
        this.itemRepo = itemRepo;
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<?> upload(@RequestPart("image") MultipartFile file) throws IOException, InterruptedException {
        if (file.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "empty file"));

        // size & type guards (tune as you like)
        if (file.getSize() > 15 * 1024 * 1024) return ResponseEntity.badRequest().body(Map.of("error", "file too large"));
        String ctype = Optional.ofNullable(file.getContentType()).orElse("");
        if (!ctype.startsWith("image/") && !ctype.equals("application/pdf")) {
            return ResponseEntity.badRequest().body(Map.of("error", "unsupported content type"));
        }

        String orig = StringUtils.cleanPath(Objects.requireNonNullElse(file.getOriginalFilename(), "receipt"));
        String ext = orig.contains(".") ? orig.substring(orig.lastIndexOf('.')) : "";
        UUID id = UUID.randomUUID();
        String stored = id + ext;

        Path imgPath = root.resolve(stored).normalize();
        Files.createDirectories(root);
        try (var in = file.getInputStream()) {
            Files.copy(in, imgPath, StandardCopyOption.REPLACE_EXISTING);
        }

        // OCR
        String ocrText;
        try {
            ocrText = ocr.ocr(imgPath);
        } catch (Exception e) {
            // Let @Transactional roll back DB work if we had started it later
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", "OCR failed"));
        }
        Path txtPath = root.resolve(id + ".txt");
        Files.writeString(txtPath, ocrText, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        // simple metadata file (optional)
        Files.writeString(root.resolve(id + ".json"),
                "{\"id\":\"" + id + "\",\"filename\":\"" + stored + "\",\"uploadedAt\":\"" + Instant.now() + "\"}\n",
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        // parse
        var parsed = parser.parse(ocrText);

        // persist (now inside the txn)
        Receipt r = new Receipt();
        r.setId(id);
        r.setFilename(stored);
        r.setStoredPath(imgPath.toString());
        r.setOcrTxtPath(txtPath.toString()); // <-- fixed
        Number subtotalNum = (Number) parsed.getOrDefault("subtotal", 0.0d);
        r.setSubtotal(new BigDecimal(subtotalNum.toString()));
        receiptRepo.save(r);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) parsed.getOrDefault("items", List.of());
        for (var it : items) {
            ReceiptItem ri = new ReceiptItem();
            ri.setReceiptId(id);
            ri.setName((String) it.get("name"));
            ri.setQty(((Number) it.getOrDefault("qty", 1)).intValue());
            Number priceNum = (Number) it.getOrDefault("price", 0.0d);
            ri.setPrice(new BigDecimal(priceNum.toString()));
            ri.setCategory((String) it.getOrDefault("category", null));
            itemRepo.save(ri);
        }

        URI location = URI.create("/api/receipt/" + id);
        return ResponseEntity.created(location).body(Map.of(
                "id", id.toString(),
                "filename", stored,
                "size", file.getSize(),
                "parsed", parsed
        ));
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        return receiptRepo.findById(id)
                .map(r -> Map.of(
                        "id", r.getId(),
                        "filename", r.getSubtotal(),
                        "createdAt", r.getCreatedAt(),
                        "items", itemRepo.findByReceiptId(r.getId())
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("")
    public ResponseEntity<ReceiptListResponse> list(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset) {

        int pageSize = Math.max(1, Math.min(limit, 100));
        int pageIdx  = Math.max(0, offset / pageSize);

        var page = receiptRepo.findAll(
                PageRequest.of(pageIdx, pageSize, Sort.by(Sort.Direction.DESC, "createdAt")));

        var items = page.getContent().stream()
                .map(r -> new ReceiptSummary(
                        r.getId().toString(),
                        r.getFilename(),
                        r.getSubtotal(),
                        r.getCreatedAt()))
                .toList();

        Integer nextOffset = page.hasNext() ? (offset + pageSize) : null;

        return ResponseEntity.ok(new ReceiptListResponse(items, items.size(), nextOffset));
    }

    // DTOs
    public record ReceiptSummary(String id, String filename, BigDecimal subtotal, Instant createdAt) {}
    public record ReceiptListResponse(List<ReceiptSummary> items, int count, Integer nextOffset) {}
}
