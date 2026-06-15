/**
 * All command objects implement this interface.
 * execute() carries out the action; undo() reverses it.
 */
public interface Command {
    void execute();
    void undo();
}
