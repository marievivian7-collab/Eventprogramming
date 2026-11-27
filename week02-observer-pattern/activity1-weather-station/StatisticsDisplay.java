public class StatisticsDisplay implements Observer {
    // Note: Float.MIN_VALUE is the smallest POSITIVE float, not the most
    // negative one, so -Float.MAX_VALUE is used to make sub-zero
    // temperatures register as a maximum correctly.
    private float maxTemp = -Float.MAX_VALUE;
    private float minTemp = Float.MAX_VALUE;

    @Override
    public void update(float temperature, float humidity, float pressure) {
        maxTemp = Math.max(maxTemp, temperature);
        minTemp = Math.min(minTemp, temperature);
        System.out.println("  [Statistics] Max: " + maxTemp
                + "°C, Min: " + minTemp + "°C");
    }
}
