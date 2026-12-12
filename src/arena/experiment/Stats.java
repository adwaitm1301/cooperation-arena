package arena.experiment;

/** Mean and spread of a set of numbers. */
public record Stats(double mean, double sd, double min, double max) {

    public static Stats of(double[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("no values");
        }
        double sum = 0;
        double min = values[0];
        double max = values[0];
        for (double v : values) {
            sum += v;
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        double mean = sum / values.length;
        double squares = 0;
        for (double v : values) {
            squares += (v - mean) * (v - mean);
        }
        // Sample standard deviation (divides by n - 1).
        double sd = values.length > 1 ? Math.sqrt(squares / (values.length - 1)) : 0;
        return new Stats(mean, sd, min, max);
    }
}
