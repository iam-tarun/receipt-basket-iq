package dev.tarun.rbiq.api.receipts;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Dictionary;

public record ReceiptRecord(String id, String username, Instant date, Dictionary<String, ArrayList<String>> items) {
}