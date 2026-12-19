package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class Lab07Test {

    private final DataAnalytics analytics = new DataAnalytics();

    // --- Подготовительная часть ---
    @Test
    void prepTask_returnsExpectedAndDoesNotMutateOriginal() {
        List<String> original = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(original);

        List<String> result = StreamPrep.processStrings(original);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, original);
    }

    // --- Обязательные тесты ---
    @Test
    void emptyList_allOperationsReturnEmptyResults() {
        List<Observation> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, "RAW").isEmpty());
        assertTrue(analytics.getNormalizedLabels(empty).isEmpty());
        assertTrue(analytics.countByLabel(empty).isEmpty());
        assertTrue(analytics.findMaxFeatureCount(empty).isEmpty());
        assertTrue(analytics.sortByTwoKeys(empty).isEmpty());
        assertTrue(analytics.averageFeatureCountByLabel(empty).isEmpty());
    }

    @Test
    void singleElement_worksCorrectly() {
        Observation obs = new Observation("RAW", "camera-1", "Cat", 12);
        List<Observation> list = List.of(obs);

        assertEquals(List.of(obs), analytics.filterByStatus(list, "raw"));
        assertEquals(List.of("cat"), analytics.getNormalizedLabels(list));
        assertEquals(Map.of("cat", 1L), analytics.countByLabel(list));

        Optional<Observation> max = analytics.findMaxFeatureCount(list);
        assertTrue(max.isPresent());
        assertEquals(obs, max.orElseThrow());

        assertEquals(List.of(obs), analytics.sortByTwoKeys(list));
        assertEquals(Map.of("cat", 12.0), analytics.averageFeatureCountByLabel(list));
    }

    @Test
    void multipleStatusesAndGroups_workCorrectly() {
        List<Observation> data = List.of(
                new Observation("RAW", "sensor-1", " Cat ", 10),
                new Observation("DONE", "camera-2", "cat", 20),
                new Observation("RAW", "api", "Dog", 15),
                new Observation("FAILED", "sensor-3", "Unknown", 5)
        );

        List<Observation> raw = analytics.filterByStatus(data, "RAW");
        assertEquals(2, raw.size());

        List<String> labels = analytics.getNormalizedLabels(data);
        assertEquals(List.of("cat", "dog", "unknown"), labels);

        Map<String, Long> counts = analytics.countByLabel(data);
        assertEquals(2L, counts.get("cat"));
        assertEquals(1L, counts.get("dog"));
        assertEquals(1L, counts.get("unknown"));

        Map<String, Double> avg = analytics.averageFeatureCountByLabel(data);
        assertEquals(15.0, avg.get("cat"), 0.001);
        assertEquals(15.0, avg.get("dog"), 0.001);
        assertEquals(5.0, avg.get("unknown"), 0.001);
    }

    @Test
    void equalPrimaryKeys_sortedBySecondaryKeyDescending() {
        List<Observation> data = List.of(
                new Observation("RAW", "s1", "Cat", 10),
                new Observation("RAW", "s2", " cat ", 30),
                new Observation("RAW", "s3", "CAT", 20)
        );

        List<Observation> sorted = analytics.sortByTwoKeys(data);

        assertEquals(List.of(30, 20, 10),
                sorted.stream().map(Observation::featureCount).toList());
    }

    @Test
    void noMaxElement_returnsEmptyOptional() {
        Optional<Observation> max = analytics.findMaxFeatureCount(List.of());
        assertTrue(max.isEmpty());
    }

    @Test
    void inputListIsNotModified() {
        List<Observation> original = new ArrayList<>(List.of(
                new Observation("RAW", "s1", "Cat", 10),
                new Observation("DONE", "s2", "Dog", 20)
        ));
        List<Observation> copy = new ArrayList<>(original);

        analytics.filterByStatus(original, "RAW");
        analytics.getNormalizedLabels(original);
        analytics.countByLabel(original);
        analytics.findMaxFeatureCount(original);
        analytics.sortByTwoKeys(original);
        analytics.averageFeatureCountByLabel(original);

        assertEquals(copy, original);
    }
}
