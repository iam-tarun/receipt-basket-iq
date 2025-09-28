package dev.tarun.rbiq.api.utils;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LineParser {
    static record Item(String name, Double price, Integer qty) {}

    private static final Pattern LINE = Pattern.compile(
            "^(?<name>.+?)\\s+(?<qty>[0-9]+x)?\\s*\\$?(?<price>[0-9]+(?:\\.[0-9]{2})?)$",
            Pattern.CASE_INSENSITIVE
    );

    public Map<String, Object> parse(String ocrText) {
        List<Map<String, Object>> items = new ArrayList<>();
        double subtotal = 0.0;

        for (String raw: ocrText.split("\\R+")) {
            String line = raw.trim();
            Matcher m = LINE.matcher(line);
            if (!m.find()) continue;

            String name = m.group("name").trim();
            Integer qty = Optional.ofNullable(m.group("qty"))
                    .map(s -> s.replace("x", "")).map(Integer::parseInt).orElse(1);
            Double price = Optional.ofNullable(m.group("price"))
                    .map(Double::parseDouble).orElse(null);
            if (price == null) continue;

            double lineTotal = price;
            subtotal += lineTotal;

            items.add(Map.of(
                    "name", name,
                    "qty", qty,
                    "price", price
            ));
        }

        return Map.of(
                "items", items,
                "subtotal", Math.round(subtotal + 100.0) / 100
        );
    }
}
