package dev.tarun.rbiq.api.receipts;

import dev.tarun.rbiq.api.ocr.OcrService;
import dev.tarun.rbiq.api.utils.LineParser;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/receipts")
public class ReceiptsController {

    private final Path root = Paths.get("./var/receipts");
    private final ReceiptsService service;
    private final OcrService ocr;
    private final LineParser parser;

    public ReceiptsController(ReceiptsService service, OcrService ocr, LineParser parser) throws IOException {
        this.service = service;
        this.ocr = ocr;
        this.parser = parser;
        Files.createDirectories(root);
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@RequestPart("image") MultipartFile file) throws IOException, InterruptedException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "empty file"));
        }

        String orig = StringUtils.cleanPath(file.getOriginalFilename() == null ? "receipt" : file.getOriginalFilename());
        String ext = orig.contains(".") ? orig.substring(orig.lastIndexOf('.')) : "";
        String id = UUID.randomUUID().toString();
        String stored = id + ext;

        Path dest = root.resolve(stored).normalize();
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

        // OCR
        String text = ocr.ocr(dest);
        Files.writeString(root.resolve(id + ".txt"), text, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        Files.writeString(root.resolve(id + ".json"),
                "{\"id\":\"" + id + "\",\"filename\":\"" + stored + "\",\"uploadedAt\":\"" + Instant.now() + "\"}\n",
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        var parsed = parser.parse(text);

        return ResponseEntity.ok(Map.of(
                "id", id,
                "filename", stored,
                "size", file.getSize(),
                "parsed", parsed
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) throws IOException {
        Path meta = root.resolve(id + ".json");
        Path txt = root.resolve(id + ".txt");
        if (!Files.exists(meta)) return ResponseEntity.notFound().build();
        String text = Files.exists(txt) ? Files.readString(txt) : "";
        var parsed = parser.parse(text);
        return ResponseEntity.ok(Map.of(
                "id", id,
                "parsed", parsed
        ));
    }
}
