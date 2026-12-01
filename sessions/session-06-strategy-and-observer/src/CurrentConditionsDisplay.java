public class CurrentConditionsDisplay implements Observer, DisplayElement {

    // TODO: declare float fields: temperature, humidity
    // TODO: declare a Subject field: weatherData

    public CurrentConditionsDisplay(Subject weatherData) {
        // TODO: store weatherData in the field
        // TODO: call weatherData.registerObserver(this) so this display
        //       registers itself when created
    }

    @Override
    public void update(float temperature, float humidity, float pressure) {
        // TODO: store temperature and humidity
        // TODO: call display()
    }

    @Override
    public void display() {
        // TODO: print current conditions in the format:
        //   "Current conditions: 28.5 C and 65.0% humidity"
        // Hint: use System.out.printf with %.1f format specifier
    }
}
