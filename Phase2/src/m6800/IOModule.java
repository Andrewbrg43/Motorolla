package m6800;

import javax.swing.*;
import java.awt.*;
import java.awt.Panel;


public class IOModule {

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

        Panel c = new Panel(50, 50, 150, 400, Color.LIGHT_GRAY, Color.BLACK, "Half Carry");
        f.add(c);

        Panel i = new Panel(200, 50, 150, 400, Color.GRAY, Color.black, "Interrupt");
        f.add(i);

        Panel n = new Panel(350, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Negative");
        f.add(n);

        Panel z = new Panel(500, 50, 150, 400, Color.GRAY, Color.BLACK, "Zero");
        f.add(z);

        Panel v = new Panel(650, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Overflow");
        f.add(v);

        Panel h = new Panel(800, 50, 150, 400, Color.GRAY, Color.black, "Half Carry");
        f.add(h);
    }


}
