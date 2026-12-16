package m6800;

import javax.swing.*;
import java.awt.*;
public class cPanel extends JPanel{
    Color l;
    JButton b;
    JLabel jl;
    String s = "!bit";
    Boolean pressed = false;

    //public cPanel(){}

    public cPanel(int x, int y, int w, int h, Color c, Color led, String label){

        this.setLayout(null);
        this.setBackground(c);
        this.setBounds(x, y, w, h);
        jl = new JLabel(label);
        jl.setBounds(50, 10, 100, 50);
        this.add(jl);
        //this.add(new JLabel(label));
        l = led;
        //addButton();
        this.setVisible(true);
    }
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        g.setColor(l);
        g.fillOval(37, 50, 75, 75);
    }
    protected void paintComponent(Graphics g, Color r){
        super.paintComponent(g);
        g.setColor(Color.red);
        g.fillOval(25, 50, 75, 75);
    }

    public Color getColor(){
        return getColor();
    }
    public void setColor(Color c){
        this.setColor(c);
    }
    /*
    public void addButton(){
        JButton b = new JButton(s);
        b.setBounds(25, 300, 100, 50);
        b.setVisible(true);
        b.addActionListener(e->{

        });
        this.add(b);
    }

     */

}
