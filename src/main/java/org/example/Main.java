package org.example;

import io.nutrient.sdk.Document;
import io.nutrient.sdk.Vision;
import io.nutrient.sdk.enums.VisionEngine;
import io.nutrient.sdk.exceptions.NutrientException;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    public static void main(final String[] args) throws NutrientException, IOException {
        final String inputFilePath = readConfig("OCR_INPUT_FILE", "input_documents/document.pdf");
        final String outputJsonPath = readConfig("OCR_OUTPUT_JSON", "output_documents/output.json");

        final Path outputPath = Path.of(outputJsonPath);
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }

        try (Document document = Document.open(inputFilePath)) {
            document.getSettings().getVisionSettings().setEngine(VisionEngine.Ocr);

            final Vision vision = Vision.set(document);
            final String contentJson = vision.extractContent();

            try (FileWriter writer = new FileWriter(outputPath.toFile(), StandardCharsets.UTF_8)) {
                writer.write(contentJson);
            }
        }
    }

    private static String readConfig(final String key, final String defaultValue) throws IOException {
        final String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        final Path envPath = Path.of(".env");
        if (Files.exists(envPath)) {
            final List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            for (final String rawLine : lines) {
                final String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                final int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                final String k = line.substring(0, eq).trim();
                if (!key.equals(k)) {
                    continue;
                }
                String v = line.substring(eq + 1).trim();
                if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'")))) {
                    v = v.substring(1, v.length() - 1).trim();
                }
                if (!v.isEmpty()) {
                    return v;
                }
            }
        }

        return defaultValue;
    }
}
