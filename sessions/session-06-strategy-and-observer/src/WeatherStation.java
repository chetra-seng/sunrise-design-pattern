public class WeatherStation {
    public static void main(String[] args) {
        WeatherData weatherData = new WeatherData();

        CurrentConditionsDisplay currentDisplay =
                new CurrentConditionsDisplay(weatherData);

        // Push three measurements through
        weatherData.setMeasurements(28.5f, 65.0f, 1013.1f);
        weatherData.setMeasurements(27.2f, 70.4f, 1012.5f);
        weatherData.setMeasurements(26.0f, 75.0f, 1011.0f);

        // TODO: Exercise Step 2 — create a StatisticsDisplay (it registers itself),
        //       push two more measurements, then call
        //       weatherData.removeObserver(...) on it and push one more.
    }
}
