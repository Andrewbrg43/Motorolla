package m6800;

import javax.swing.*;
import java.awt.*;
import java.awt.Panel;


public class IOModule {
    boolean halfcarry = false;
    boolean interruptmask = false;
    boolean negative = false;
    boolean zero = false;
    boolean overflow = false;
    boolean carryfull = false;

    public IOModule(){
        JFrame f = new JFrame("Peripheral Board");
        f.setLayout(null);
        f.setSize(1050,600);
        f.setVisible(true);

        JButton close = new JButton("Close");
        close.addActionListener(e ->{
                    f.dispose();
                });
        f.add(close).setBounds(800,450,150,50);

        JButton plugin = new JButton("Connect");
        plugin.addActionListener(e ->{
                    f.dispose();
                });
        f.add(plugin).setBounds(50,450,150,50);

        cPanel c = new cPanel(50, 50, 150, 400, Color.LIGHT_GRAY, Color.BLACK, "Half Carry");
        f.add(c);

        cPanel i = new cPanel(200, 50, 150, 400, Color.GRAY, Color.black, "Interrupt");
        f.add(i);

        cPanel n = new cPanel(350, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Negative");
        f.add(n);

        cPanel z = new cPanel(500, 50, 150, 400, Color.GRAY, Color.BLACK, "Zero");
        f.add(z);

        cPanel v = new cPanel(650, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Overflow");
        f.add(v);

        cPanel h = new cPanel(800, 50, 150, 400, Color.GRAY, Color.black, "Half Carry");
        f.add(h);
    }

    private boolean connect(){

        //Main.cpu.executeMisc(0x07);
        Main.memory.write(0x8000, 0x07);
        Main.memory.write(0x8001, 0x97);
        Main.memory.write(0x8002, 0x9000);
        Main.memory.write(0x8003, 0x3b);
        Main.cpu.requestIRQ();
        Main.cpu.halted = true;
    }


}
