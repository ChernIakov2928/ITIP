package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SampleFileLoader {

    public LoadResult load(Path path) {
        List<DataSample> validSamples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            String header = reader.readLine();
            if (header == null || !header.trim().equals("id;label;source;featureCount;status")) {
                throw new DataLoadingException("Invalid file header", null);
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";", -1);

                if (parts.length != 5) {
                    errors.add(new ValidationError(lineNumber, "row", "Expected 5 columns, got " + parts.length));
                    continue;
                }

                String id = parts[0].trim();
                String label = parts[1].trim();
                String source = parts[2].trim();
                String featureCountStr = parts[3].trim();
                String statusStr = parts[4].trim();

                if (id.isEmpty() || label.isEmpty() || source.isEmpty()) {
                    errors.add(new ValidationError(lineNumber, "fields", "ID, label, or source cannot be empty"));
                    continue;
                }

                int featureCount;
                try {
                    featureCount = Integer.parseInt(featureCountStr);
                    if (featureCount < 0) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    errors.add(new ValidationError(lineNumber, "featureCount", "Invalid or negative number: " + featureCountStr));
                    continue;
                }

                SampleStatus status;
                try {
                    status = SampleStatus.valueOf(statusStr);
                } catch (IllegalArgumentException e) {
                    errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + statusStr));
                    continue;
                }

                try {
                    DataSample sample = new DataSample(id, label, source, featureCount, status);
                    validSamples.add(sample);
                } catch (IllegalArgumentException e) {
                    errors.add(new ValidationError(lineNumber, "domain", e.getMessage()));
                }
            }

        } catch (IOException e) {
            throw new DataLoadingException("Cannot read file: " + path, e);
        }

        return new LoadResult(validSamples, errors);
    }
}
