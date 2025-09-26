package dev.tarun.rbiq.api.receipts;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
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

    public ReceiptsController(ReceiptsService service) throws IOException {
        this.service = service;
        Files.createDirectories(root);
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@RequestPart("image") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "empty file"));
        }

        String orig = StringUtils.cleanPath(file.getOriginalFilename() == null ? "receipt" : file.getOriginalFilename());
        String ext = orig.contains(".") ? orig.substring(orig.lastIndexOf('.')) : "";
        String id = UUID.randomUUID().toString();
        String stored = id + ext;

        Path dest = root.resolve(stored).normalize();
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

        Files.writeString(root.resolve(id + ".json"),
                "{\"id\":\"" + id + "\",\"filename\":\"" + stored + "\",\"uploadedAt\":\"" + Instant.now() + "\"}\n",
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        return ResponseEntity.ok(Map.of(
                "id", id,
                "filename", stored,
                "size", file.getSize()
        ));
    }
}
