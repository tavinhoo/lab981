package com.lab981.model;

import java.util.List;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.IntStream;

/** Uniform sampling including both endpoints, independent of the playback rate. */
public final class Samples {
    public static final int MAX = 241;

    private Samples() {}

    public record Point(double time, double value) {}

    public static List<Point> evaluate(double duration, DoubleUnaryOperator function) {
        Motion1D.finite(duration);
        if (duration < 0) throw new IllegalArgumentException("range");
        if (duration == 0) return List.of(point(0, function));
        return IntStream.range(0, MAX)
                .mapToObj(index -> point(index == MAX - 1 ? duration : duration * index / (MAX - 1), function))
                .toList();
    }

    private static Point point(double time, DoubleUnaryOperator function) {
        double value = function.applyAsDouble(time);
        Motion1D.finite(value);
        return new Point(time, value);
    }
}
