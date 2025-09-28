package dev.tarun.rbiq.api.receipts;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReceiptItemRepo extends JpaRepository<ReceiptItem, Long> {
    List<ReceiptItem> findByReceiptId(UUID receiptId);
}
