package m6800;

import javax.swing.*;
import java.awt.*;
import java.awt.Panel;

import static m6800.Main.cpu;
import static m6800.Main.memory;


public class IOModule {

    boolean halfcarry = false;
    boolean interruptmask = false;
    boolean negative = false;
    boolean zero = false;
    boolean overflow = false;
    boolean carryfull = false;
    boolean[] bits = new boolean[8];
    cPanel c = new cPanel(50, 50, 150, 400, Color.LIGHT_GRAY, Color.BLACK, "Half Carry");
    cPanel i = new cPanel(200, 50, 150, 400, Color.GRAY, Color.black, "Interrupt");
    cPanel n = new cPanel(350, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Negative");
    cPanel z = new cPanel(500, 50, 150, 400, Color.GRAY, Color.BLACK, "Zero");
    cPanel v = new cPanel(650, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Overflow");
    cPanel h = new cPanel(800, 50, 150, 400, Color.GRAY, Color.black, "Half Carry");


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
            Computer.cpu.step();
            connect();
            f.repaint();
        });
        f.add(plugin).setBounds(50,450,150,50);

        JButton invert = new JButton("Invert!");
        invert.setBounds(425, 450, 150, 50);
        invert.setVisible(true);
        invert.addActionListener(e->{
            invert();
            f.repaint();
        });
        f.add(invert);


        //cPanel c = new cPanel(50, 50, 150, 400, Color.LIGHT_GRAY, Color.BLACK, "Half Carry");
        f.add(c);

        //cPanel i = new cPanel(200, 50, 150, 400, Color.GRAY, Color.black, "Interrupt");
        f.add(i);

        //cPanel n = new cPanel(350, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Negative");
        f.add(n);

        //cPanel z = new cPanel(500, 50, 150, 400, Color.GRAY, Color.BLACK, "Zero");
        f.add(z);

        //cPanel v = new cPanel(650, 50, 150, 400, Color.LIGHT_GRAY, Color.black, "Overflow");
        f.add(v);

        //cPanel h = new cPanel(800, 50, 150, 400, Color.GRAY, Color.black, "Half Carry");
        f.add(h);
    }

    private void connect(){


        CPU.memory.write(0x8000, 0x07, true); //TPA
        CPU.memory.write(0x8001, 0x7F, true); //clear 0x9000
        CPU.memory.write(0x8002, 0x90, true);
        CPU.memory.write(0x8003, 0x00, true);
        CPU.memory.write(0x8004, 0xB7, true); //STAA extended
        CPU.memory.write(0x8005, 0x90, true); // output address for cpu write address MSB
        CPU.memory.write(0x8006, 0x00, true); // output address for CPU write address LSB
        CPU.memory.write(0x8007, 0x3b, true); //RTI

        Computer.cpu.requestIRQ();
        Computer.cpu.checkInterrupts();
        //Computer.cpu.step();
        readCCR();
        setLEDs();


    }

    private void readCCR(){
        int memReg = 0;
        memReg = Computer.memory.read(0x9000);
        for (int i=0; i<8; i++){ //sets the register value in hex to a boolean[8] array
            bits[i] = ((memReg >>> i) & 1) == 1; //every bit should be represented as binary
        }
    }
    private void setLEDs(){
        for (int k=0; k<8; k++){
            switch (k){
                case 0: writeLed(c, bits[k]);
                case 1: writeLed(v, bits[k]);
                case 2: writeLed(z, bits[k]);
                case 3: writeLed(n, bits[k]);
                case 4: writeLed(i, bits[k]);
                case 5: writeLed(h, bits[k]);
            }
        }
    }
    private void writeLed(cPanel p, boolean value){
        if(value == true){
            p.l = Color.RED;
        } else {
            p.l = Color.BLACK;
        }

    }
    /*
    private void invert(){
        int CCR = CPU.memory.read(0x9000);
        int notCCR = CCR ^ 0xFF;
        cpu.setCCR(notCCR);
        readCCR();
        setLEDs();
        }

     */
    private void invert(){
        for (int k=0; k<6; k++){
            switch (k){
                case 0: writeLed(c, !bits[k]);
                case 1: writeLed(v, !bits[k]);
                case 2: writeLed(z, !bits[k]);
                case 3: writeLed(n, !bits[k]);
                case 4: writeLed(i, !bits[k]);
                case 5: writeLed(h, !bits[k]);
            }
        }
    }



}

