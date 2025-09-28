package dev.tarun.rbiq.api.receipts;

import org.springframework.stereotype.Service;
import java.util.HashMap;

@Service
public class ReceiptsService {

    HashMap<String, ReceiptRecord> receipts = new HashMap<>();

    public Boolean addReceipt(ReceiptRecord receipt) {
        this.receipts.put(receipt.id(), receipt);
        return true;
    }

    public ReceiptRecord getReceiptById(String id) {
        return this.receipts.get(id);
    }

    public Boolean updateReceipt(ReceiptRecord receipt) {
        if (this.receipts.containsKey(receipt.id())) {
            this.receipts.put(receipt.id(), receipt);
            return true;
        }
        return false;
    }

    public void deleteReceipt(String id) {
        this.receipts.remove(id);
    }
}
