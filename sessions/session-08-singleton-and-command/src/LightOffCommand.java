public class LightOffCommand implements Command {
    Light light;

    // TODO: Store the light in an instance variable.
    public LightOffCommand(Light light) {
        // TODO: assign the parameter to the field
    }

    // TODO: call light.off() in execute()
    public void execute() {}

    // TODO: call light.on() in undo() — turning off is undone by turning on
    public void undo() {}
}
