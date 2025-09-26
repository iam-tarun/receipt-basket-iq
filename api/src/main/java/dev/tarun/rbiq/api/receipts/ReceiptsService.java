package dev.tarun.rbiq.api.receipts;

import org.springframework.stereotype.Service;
import java.util.HashMap;

@Service
public class ReceiptsService {

    HashMap<String, Receipt> receipts = new HashMap<>();

    public Boolean addReceipt(Receipt receipt) {
        this.receipts.put(receipt.id(), receipt);
        return true;
    }

    public Receipt getReceiptById(String id) {
        return this.receipts.get(id);
    }

    public Boolean updateReceipt(Receipt receipt) {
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
