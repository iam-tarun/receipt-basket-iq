package dev.tarun.rbiq.api.ocr;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class OcrService {
    public String ocr(Path imagePath) throws IOException, InterruptedException {
        Path outTxt = Files.createTempFile("ocr-", ".txt");

        Path outNoExt = outTxt.resolveSibling(outTxt.getFileName().toString().replace(".txt", ""));
        Process p = new ProcessBuilder("tesseract",
                imagePath.toAbsolutePath().toString(),
                outNoExt.toAbsolutePath().toString(),
                "--dpi", "300")
                .redirectErrorStream(true).start();
        int code = p.waitFor();
        if(code != 0) throw new IOException("tesseract failed code=" + code);
        Path path = Path.of(outNoExt + ".txt");
        String text = Files.readString(path, StandardCharsets.UTF_8);
        Files.deleteIfExists(path);
        return text;
    }
}
