public class RemoteLoader {
    public static void main(String[] args) {
        RemoteControl remoteControl = new RemoteControl();

        // Devices (receivers)
        Light livingRoomLight = new Light("Living Room");
        Stereo stereo         = new Stereo("Living Room");

        // TODO: Create LightOnCommand and LightOffCommand for livingRoomLight.
        // TODO: Create StereoOnWithCDCommand and StereoOffCommand for stereo.

        // TODO: Load slot 0 with the light commands (setCommand).
        // TODO: Load slot 1 with the stereo commands.

        System.out.println(remoteControl);

        // TODO: Press on and off for slot 0, then slot 1.
        //       Use remoteControl.onButtonWasPushed(0) etc.

        System.out.println("\n--- Undo test ---");
        // TODO: Press slot 0 on, then call undoButtonWasPushed() — light should go back off.
    }
}
