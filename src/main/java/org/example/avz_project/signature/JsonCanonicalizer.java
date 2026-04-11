package org.example.avz_project.signature;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

@Service
public class JsonCanonicalizer {

    private final ObjectMapper objectMapper;

    public JsonCanonicalizer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public byte[] canonicalize(Object payload) {
        try {
            JsonNode rootNode = objectMapper.valueToTree(payload);
            String canonicalJson = canonicalizeNode(rootNode);

            return canonicalJson.getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) throw e;
            throw new RuntimeException("Error: Failed to canonicalize payload", e);
        }
    }

    private String canonicalizeNode(JsonNode node) {
        if (node.isObject()) {
            TreeMap<String, JsonNode> sortedMap = new TreeMap<>();
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                sortedMap.put(field.getKey(), field.getValue());
            }

            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, JsonNode> entry : sortedMap.entrySet()) {
                if (!first) sb.append(",");
                sb.append(escapeString(entry.getKey())).append(":").append(canonicalizeNode(entry.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();

        } else if (node.isArray()) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (JsonNode element : node) {
                if (!first) sb.append(",");
                sb.append(canonicalizeNode(element));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        } else if (node.isTextual()) {
            return escapeString(node.asText());
        } else if (node.isNumber()) {
            return serializeNumber(node);
        } else if (node.isBoolean()) {
            return node.asBoolean() ? "true" : "false";
        } else if (node.isNull()) {
            return "null";
        } else {
            return node.toString();
        }
    }

    private String escapeString(String str) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"':  sb.append("\\\""); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < '\u0020') sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        sb.append("\"");

        return sb.toString();
    }

    private String serializeNumber(JsonNode node) {
        if (node.isFloatingPointNumber()) {
            double d = node.asDouble();

            if (Double.isNaN(d) || Double.isInfinite(d)) throw new IllegalArgumentException("Error: NaN and Infinity are not allowed in JSON");

            if (d == Math.floor(d)) {
                if (d >= Long.MIN_VALUE && d <= Long.MAX_VALUE) return String.valueOf((long) d);
            }

            String text = node.asText();

            if (text.contains("E") || text.contains("e")) {
                text = text.toLowerCase();
                text = text.replaceAll("e([0-9])", "e+$1");
            }

            if (text.endsWith(".0")) text = text.substring(0, text.length() - 2);
            return text;
        } else {
            return node.asText();
        }
    }

}