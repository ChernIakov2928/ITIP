package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SampleAnalytics {

    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Map<SampleStatus, Integer> counts = new HashMap<>();
        for (DataSample sample : samples) {
            counts.put(sample.getStatus(), counts.getOrDefault(sample.getStatus(), 0) + 1);
        }
        return counts;
    }

    public Set<String> getUniqueSources(List<DataSample> samples) {
        Set<String> sources = new HashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<DataSample> getSortedSamples(List<DataSample> samples) {
        List<DataSample> sortedList = new ArrayList<>(samples);

        Comparator<DataSample> comparator = Comparator
                .comparingInt(DataSample::getFeatureCount).reversed()
                .thenComparing(DataSample::getId);

        sortedList.sort(comparator);
        return sortedList;
    }
}
