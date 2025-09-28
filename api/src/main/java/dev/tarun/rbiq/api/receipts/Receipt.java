package dev.tarun.rbiq.api.receipts;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="receipts")
@Getter
@Setter
@NoArgsConstructor
public class Receipt {
    @Id
    private UUID id;
    private String filename;
    private String storedPath;
    private String ocrTxtPath;
    private BigDecimal subtotal;
    @Column(columnDefinition="timestamp") private Instant createdAt = Instant.now();
}
