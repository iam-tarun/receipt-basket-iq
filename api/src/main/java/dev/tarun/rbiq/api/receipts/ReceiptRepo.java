package dev.tarun.rbiq.api.receipts;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReceiptRepo extends JpaRepository<Receipt, UUID> {
}
