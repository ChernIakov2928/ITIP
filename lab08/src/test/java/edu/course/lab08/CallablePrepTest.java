package edu.course.lab08;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CallablePrepTest {

    @Test
    void threeCallables_returnInSubmissionOrder() throws Exception {
        List<Integer> result = CallablePrep.runThreeCallables();
        assertEquals(List.of(10, 20, 30), result);
    }
}
