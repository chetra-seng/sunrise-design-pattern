/**
 * Null Object: a do-nothing command used to initialise empty remote slots.
 * Eliminates null checks in RemoteControl.
 */
public class NoCommand implements Command {
    public void execute() {}
    public void undo()    {}
}
