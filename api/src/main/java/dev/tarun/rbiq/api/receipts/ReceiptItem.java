package dev.tarun.rbiq.api.receipts;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="receipt_items")
@Getter
@Setter
@NoArgsConstructor
public class ReceiptItem {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY) private Long id;
    private UUID receiptId;
    private String name;
    private Integer qty;
    private BigDecimal price;
    private String category;
}