package edu.course.lab08;

public class ArrayStatsFunction implements TaskFunction<int[], ArrayStats> {

    @Override
    public ArrayStats apply(int[] part) throws Exception {
        if (part == null) {
            throw new IllegalArgumentException("Часть данных не может быть null");
        }
        if (part.length == 0) {
            throw new IllegalArgumentException("Часть данных не может быть пустой");
        }

        long sum = 0;
        for (int value : part) {
            sum += value;
        }
        double average = (double) sum / part.length;
        return new ArrayStats(part.length, sum, average);
    }
}
