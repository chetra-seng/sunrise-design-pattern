/** Subsystem class (provided). */
public class Amplifier {
    public void on()  { System.out.println("Amplifier on"); }
    public void off() { System.out.println("Amplifier off"); }

    public void setStreamingPlayer(StreamingPlayer player) {
        System.out.println("Amplifier setting Streaming player");
    }

    public void setSurroundSound() {
        System.out.println("Amplifier surround sound on (5 speakers, 1 subwoofer)");
    }

    public void setVolume(int level) {
        System.out.println("Amplifier setting volume to " + level);
    }
}
