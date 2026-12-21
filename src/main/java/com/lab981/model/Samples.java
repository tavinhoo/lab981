package com.lab981.model;

import java.util.List;
import java.util.ArrayList;
import java.util.function.DoubleFunction;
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

    /** Prefix of uniformly sampled values, ending at the exact selected instant. */
    public static <T> List<T> prefix(List<T> samples, double duration, double time, DoubleFunction<T> exact) {
        if (duration == 0 || samples.size() <= 1 || time >= duration) return samples;
        if (time <= 0) return samples.subList(0, 1);
        int last = samples.size() - 1;
        int index = Math.min(last - 1, (int) (time / duration * last));
        while (index > 0 && duration * index / last > time) index--;
        while (index + 1 < last && duration * (index + 1) / last <= time) index++;
        List<T> reached = samples.subList(0, index + 1);
        if (duration * index / last == time) return reached;
        List<T> prefix = new ArrayList<>(reached);
        prefix.add(exact.apply(time));
        return prefix;
    }

    private static Point point(double time, DoubleUnaryOperator function) {
        double value = function.applyAsDouble(time);
        Motion1D.finite(value);
        return new Point(time, value);
    }
}
