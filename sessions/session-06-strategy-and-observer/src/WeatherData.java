import java.util.ArrayList;
import java.util.List;

public class WeatherData implements Subject {

    // TODO: declare a List<Observer> field named observers
    // TODO: declare float fields: temperature, humidity, pressure

    public WeatherData() {
        // TODO: initialize observers to a new ArrayList
    }

    @Override
    public void registerObserver(Observer o) {
        // TODO: add o to observers
    }

    @Override
    public void removeObserver(Observer o) {
        // TODO: remove o from observers
    }

    @Override
    public void notifyObservers() {
        // TODO: loop through observers and call update() on each
        //   passing the current temperature, humidity, and pressure
    }

    public void measurementsChanged() {
        notifyObservers();
    }

    public void setMeasurements(float temperature, float humidity, float pressure) {
        this.temperature = temperature;
        this.humidity    = humidity;
        this.pressure    = pressure;
        measurementsChanged();
    }
}
