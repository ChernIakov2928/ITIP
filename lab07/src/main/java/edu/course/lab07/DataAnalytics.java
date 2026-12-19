package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    private static String normalizeLabel(String label) {
        return label == null ? "" : label.trim().toLowerCase(Locale.ROOT);
    }

    // 1. Фильтрация по статусу
    public List<Observation> filterByStatus(List<Observation> observations, String status) {
        if (status == null) {
            return List.of();
        }
        return observations.stream()
                .filter(o -> status.equalsIgnoreCase(o.status()))
                .toList();
    }

    // 2. Отсортированный список нормализованных меток
    public List<String> getNormalizedLabels(List<Observation> observations) {
        return observations.stream()
                .map(Observation::label)
                .filter(l -> l != null && !l.isBlank())
                .map(l -> l.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .sorted()
                .toList();
    }

    // 3. Подсчёт числа наблюдений по метке (groupingBy + counting)
    public Map<String, Long> countByLabel(List<Observation> observations) {
        return observations.stream()
                .filter(o -> o.label() != null && !o.label().isBlank())
                .collect(Collectors.groupingBy(
                        o -> normalizeLabel(o.label()),
                        Collectors.counting()
                ));
    }

    // 4. Объект с максимальным числом признаков -> Optional
    public Optional<Observation> findMaxFeatureCount(List<Observation> observations) {
        return observations.stream()
                .max(Comparator.comparingInt(Observation::featureCount));
    }

    // 5. Новый список, отсортированный по двум ключам:
    // метка (по алфавиту), затем число признаков (по убыванию)
    public List<Observation> sortByTwoKeys(List<Observation> observations) {
        Comparator<Observation> comparator = Comparator
                .comparing((Observation o) -> normalizeLabel(o.label()))
                .thenComparing(Observation::featureCount, Comparator.reverseOrder())
                .thenComparing(o -> o.source() == null ? "" : o.source());

        return observations.stream()
                .sorted(comparator)
                .toList();
    }

    public Map<String, Double> averageFeatureCountByLabel(List<Observation> observations) {
        return observations.stream()
                .filter(o -> o.label() != null && !o.label().isBlank())
                .collect(Collectors.groupingBy(
                        o -> normalizeLabel(o.label()),
                        Collectors.averagingInt(Observation::featureCount)
                ));
    }
}
