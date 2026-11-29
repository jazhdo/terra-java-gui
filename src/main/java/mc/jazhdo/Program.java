package mc.jazhdo;

import java.awt.Dimension;

import javax.swing.JFrame;

public abstract class Program {
    protected JFrame frame;
    protected String name;

    public Program(String name) {
        this.name = name;
        frame = Main.newWindow(name, getSize().width, getSize().height);

        Runnable close = () -> {
            wrapUp();
            Main.openPrograms.remove(this);
            frame.dispose();
        };
        Main.onClose(frame, close);
        Main.addCtrlOrCmdKeyPlusWCloseKey(frame, frame.getRootPane(), close);
    }

    protected abstract Dimension getSize();
    protected abstract void wrapUp();
}
