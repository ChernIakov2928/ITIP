package edu.course.lab06;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class SampleAnalyticsTest {

    @Test
    void analyticsWorkCorrectly() {
        DataSample s1 = new DataSample("A", "cam-1", 10, SampleStatus.READY);
        DataSample s2 = new DataSample("B", "cam-2", 20, SampleStatus.READY);
        DataSample s3 = new DataSample("C", "cam-1", 5, SampleStatus.NEW);
        List<DataSample> samples = List.of(s1, s2, s3);

        SampleAnalytics analytics = new SampleAnalytics();

        Map<SampleStatus, Integer> counts = analytics.countByStatus(samples);
        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.NEW));

        Set<String> sources = analytics.getUniqueSources(samples);
        assertEquals(2, sources.size());
        assertTrue(sources.contains("cam-1"));

        List<DataSample> sorted = analytics.getSortedSamples(samples);
        assertEquals("B", sorted.get(0).getId());
        assertEquals("A", sorted.get(1).getId());
        assertEquals("C", sorted.get(2).getId());

        assertEquals("A", samples.get(0).getId());
    }
}
