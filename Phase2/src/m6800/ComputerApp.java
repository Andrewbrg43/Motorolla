package m6800;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ComputerApp {

    private static final int TIMER_MS = 10;
    private static final int DEFAULT_SPEED_K = 200;
    private static final int MAX_PER_TICK = 100000;

    private final Computer computer = new Computer();

    private DisplayPanel displayPanel;
    private JTextArea terminalArea;
    private JTextArea registersArea;
    private JTextArea memoryArea;
    private JTextField memoryAddress;
    private JTextField keyboardField;
    private JLabel lastKeyLabel;
    private JLabel statusLabel;
    private JLabel speedLabel;
    private JButton runButton;
    private JComboBox<String> exampleBox;

    private boolean running = true;
    private int speedK = DEFAULT_SPEED_K;
    private double owed = 0;
    private long lastTime = System.nanoTime();
    private int refreshCounter = 0;
    private String shownTerminalText = "";
    private File lastDirectory = new File(System.getProperty("user.dir"));

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ComputerApp().show());
    }

    //builds the window and starts the timer
    public void show() {
        JFrame frame = new JFrame("6800 Computer (Phase 3)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(createContent());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        new Timer(TIMER_MS, e -> tick()).start();
    }

    //builds everything that goes inside the window
    public JComponent createContent() {
        JPanel root = new JPanel(new BorderLayout(6, 6));
        root.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        root.add(createToolbar(), BorderLayout.NORTH);


        JPanel centre = new JPanel(new GridLayout(1, 2, 8, 8));
        JPanel left = new JPanel(new BorderLayout(6, 6));
        displayPanel = new DisplayPanel(computer.display);
        left.add(displayPanel, BorderLayout.NORTH);
        left.add(createKeypadPanel(), BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(6, 6));
        right.add(createTerminalPanel(), BorderLayout.CENTER);
        right.add(createKeyboardPanel(), BorderLayout.SOUTH);
        centre.add(left);
        centre.add(right);
        root.add(centre, BorderLayout.CENTER);


        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        JPanel info = new JPanel(new GridLayout(1, 2, 8, 8));
        info.add(createRegistersPanel());
        info.add(createMemoryPanel());
        bottom.add(info, BorderLayout.CENTER);
        statusLabel = new JLabel("Welcome. The monitor shows HELLO. Pick an example program and press Load, then press A on the keypad.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        bottom.add(statusLabel, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        refreshAll();
        return root;
    }

    private JComponent createToolbar() {
        JPanel bar = new JPanel();
        bar.setLayout(new BorderLayout());

        //loading
        JPanel loading = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        JButton loadProgram = new JButton("Load program (.s19) into RAM...");
        loadProgram.addActionListener(e -> loadProgramFile());
        loading.add(loadProgram);

        exampleBox = new JComboBox<String>(BuiltinPrograms.NAMES);
        loading.add(exampleBox);
        JButton loadExample = new JButton("Load example");
        loadExample.addActionListener(e -> loadExample());
        loading.add(loadExample);

        JButton loadRom = new JButton("Load ROM (.s19)...");
        loadRom.addActionListener(e -> loadRomFile());
        loading.add(loadRom);
        JButton restoreRom = new JButton("Restore monitor ROM");
        restoreRom.addActionListener(e -> {
            computer.installMonitor();
            computer.cpu.reset();
            status("Built in monitor ROM restored and the CPU reset.");
        });
        loading.add(restoreRom);
        JButton peripheral = new JButton("Plug in Peripheral");
        peripheral.addActionListener(e -> {
            IOModule mod = new IOModule();

        });
        loading.add(peripheral);

        //running
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        runButton = new JButton("Pause");
        runButton.addActionListener(e -> {
            running = !running;
            runButton.setText(running ? "Pause" : "Run");
            refreshAll();
        });
        controls.add(runButton);

        JButton stepButton = new JButton("Step");
        stepButton.setToolTipText("Run one instruction (pauses the CPU first)");
        stepButton.addActionListener(e -> {
            running = false;
            runButton.setText("Run");
            computer.run(1);
            refreshAll();
        });
        controls.add(stepButton);

        JButton clearRam = new JButton("Clear RAM");
        clearRam.addActionListener(e -> {
            computer.memory.clearRam();
            computer.cpu.reset();           //the monitor keeps its variables in RAM, so restart it
            status("All RAM set to 00 and the CPU was reset (the monitor starts again).");
            refreshAll();
        });
        controls.add(clearRam);

        controls.add(new JLabel("   Speed:"));
        JSlider speed = new JSlider(1, 2000, DEFAULT_SPEED_K);
        speed.setPreferredSize(new Dimension(220, 24));
        speedLabel = new JLabel();
        updateSpeedLabel();
        speed.addChangeListener(e -> {
            speedK = speed.getValue();
            updateSpeedLabel();
        });
        controls.add(speed);
        controls.add(speedLabel);

        bar.add(loading, BorderLayout.NORTH);
        bar.add(controls, BorderLayout.SOUTH);
        return bar;
    }

    private void updateSpeedLabel() {
        speedLabel.setText(String.format("%,d instructions/second", speedK * 1000));
    }

    //keypad and reset button
    private JComponent createKeypadPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Hex keypad (interrupt driven)"));

        JPanel keys = new JPanel(new GridLayout(4, 4, 5, 5));
        String[] names = {"", "", "", "", "", "", "", "", "", "", "AUTO", "BACK", "CHANGE", "DO", "EXAM", "FWD"};
        for (int k = 0; k < 16; k++) {
            final int key = k;
            String label = Integer.toHexString(k).toUpperCase();
            if (!names[k].isEmpty()) {
                label = "<html><center><b>" + label + "</b><br><font size=-2>" + names[k] + "</font></center></html>";
            }
            JButton button = new JButton(label);
            button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));
            button.setFocusable(false);
            button.addActionListener(e -> computer.keypad.press(key));
            keys.add(button);
        }
        panel.add(keys, BorderLayout.CENTER);

        JButton reset = new JButton("RESET");
        reset.setForeground(new Color(170, 0, 0));
        reset.setFont(reset.getFont().deriveFont(Font.BOLD, 14f));
        reset.setFocusable(false);
        reset.addActionListener(e -> {
            computer.cpu.reset();
            status("CPU reset. PC loaded from the reset vector.");
            refreshAll();
        });
        panel.add(reset, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent createTerminalPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Terminal (output, $C020)"));
        terminalArea = new JTextArea(12, 36);
        terminalArea.setEditable(false);
        terminalArea.setBackground(Color.BLACK);
        terminalArea.setForeground(new Color(60, 255, 90));
        terminalArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        panel.add(new JScrollPane(terminalArea), BorderLayout.CENTER);
        JButton clear = new JButton("Clear terminal");
        clear.addActionListener(e -> {
            computer.terminal.clear();
            refreshAll();
        });
        panel.add(clear, BorderLayout.SOUTH);
        return panel;
    }

    //turns keys typed into an ASCII character for the CPU
    private JComponent createKeyboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("ASCII keyboard (interrupt driven, $C010)"));
        keyboardField = new JTextField("Click here, then type");
        keyboardField.setEditable(false);
        keyboardField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        keyboardField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char ch = e.getKeyChar();
                int code = -1;
                if (ch == '\n') {
                    code = 0x0D;
                } else if (ch == '\b' || ch == '\t' || (ch >= 0x20 && ch < 0x7F)) {
                    code = ch;
                }
                if (code != -1) {
                    sendKey(code);
                }
                e.consume();
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    sendKey(0x1B);
                    e.consume();
                }
            }
        });
        panel.add(keyboardField, BorderLayout.CENTER);
        lastKeyLabel = new JLabel("Last key sent: none");
        panel.add(lastKeyLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void sendKey(int ascii) {
        computer.keyboard.type(ascii);
        String shown = (ascii >= 0x20 && ascii < 0x7F) ? "'" + (char) ascii + "'" : "control";
        lastKeyLabel.setText(String.format("Last key sent: %s = $%02X", shown, ascii));
    }

    private JComponent createRegistersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("CPU"));
        registersArea = new JTextArea(5, 30);
        registersArea.setEditable(false);
        registersArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        panel.add(registersArea, BorderLayout.CENTER);
        return panel;
    }

    private JComponent createMemoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Memory (hex)"));
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 2));
        JPanel showRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JPanel pokeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        top.add(showRow);
        top.add(pokeRow);
        showRow.add(new JLabel("Show from $"));
        memoryAddress = new JTextField("0100", 5);
        memoryAddress.addActionListener(e -> refreshAll());
        showRow.add(memoryAddress);
        JButton go = new JButton("Show");
        go.addActionListener(e -> refreshAll());
        showRow.add(go);
        showRow.add(new JLabel("(IO addresses show as --)"));

        //write one byte into memory
        pokeRow.add(new JLabel("Poke $"));
        JTextField pokeAddress = new JTextField("0200", 5);
        JTextField pokeValue = new JTextField("00", 3);
        JButton poke = new JButton("Poke");
        poke.addActionListener(e -> {
            try {
                int address = Integer.parseInt(pokeAddress.getText().trim().replace("$", ""), 16) & 0xFFFF;
                int value = Integer.parseInt(pokeValue.getText().trim().replace("$", ""), 16) & 0xFF;
                int kind = computer.memory.getKind(address);
                computer.memory.write(address, value);
                if (kind == Memory.RAM || kind == Memory.IO) {
                    status(String.format("Wrote $%02X to $%04X.", value, address));
                } else {
                    status(String.format("Nothing changed: $%04X is not writable.", address));
                }
            } catch (NumberFormatException ex) {
                status("Poke needs an address and a value in hex.");
            }
            refreshAll();
        });
        pokeRow.add(pokeAddress);
        pokeRow.add(new JLabel("="));
        pokeRow.add(pokeValue);
        pokeRow.add(poke);
        panel.add(top, BorderLayout.NORTH);
        memoryArea = new JTextArea(6, 56);
        memoryArea.setEditable(false);
        memoryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        panel.add(memoryArea, BorderLayout.CENTER);
        return panel;
    }

    private void status(String message) {
        statusLabel.setText(message);
    }

    private File chooseFile(String title) {
        JFileChooser chooser = new JFileChooser(lastDirectory);
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter("S19 files (*.s19)", "s19"));
        if (chooser.showOpenDialog(statusLabel) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file.getParentFile() != null) {
                lastDirectory = file.getParentFile();
            }
            return file;
        }
        return null;
    }

    private void loadProgramFile() {
        File file = chooseFile("Choose a user program (.s19) to load into RAM");
        if (file == null) {
            return;
        }
        try {
            S19Loader.Result r = S19Loader.load(file.getPath(), computer.memory, false);
            String message = "Loaded " + r.bytesLoaded + " bytes into RAM from " + file.getName() + ".";
            if (r.bytesSkipped > 0) {
                message += String.format(" WARNING: %d bytes were not RAM and were skipped (first at $%04X).",
                        r.bytesSkipped, r.firstSkippedAddress);
            }
            message += runHint(r.startAddress);
            status(message);
        } catch (IOException ex) {
            status("Could not load " + file.getName() + ": " + ex.getMessage());
        }
        refreshAll();
    }

    private void loadExample() {
        int index = exampleBox.getSelectedIndex();
        if (index < 0) {
            return;
        }
        int bytes = S19Text.load(BuiltinPrograms.S19[index], computer.memory, false);
        status("Loaded \"" + BuiltinPrograms.NAMES[index] + "\" (" + bytes + " bytes) into RAM." + runHint(0x0100));
        refreshAll();
    }

    private String runHint(int startAddress) {
        if (startAddress == -1 || startAddress == 0x0100) {
            return " Press A (AUTO) on the keypad to run it.";
        }
        return String.format(" Press E, type %04X, then D on the keypad to run it.", startAddress);
    }

    //swaps the ROM, resets CPU
    private void loadRomFile() {
        File file = chooseFile("Choose a ROM (.s19) to replace the monitor");
        if (file == null) {
            return;
        }
        try {
            computer.memory.clearRom();
            S19Loader.Result r = S19Loader.load(file.getPath(), computer.memory, true);
            if (r.bytesLoaded == 0) {
                computer.installMonitor();
                status("That file had no data, the monitor ROM was put back.");
            } else {
                status("Loaded " + r.bytesLoaded + " bytes as ROM from " + file.getName() + " and reset the CPU.");
            }
        } catch (IOException ex) {
            computer.installMonitor();
            status("Could not load " + file.getName() + ": " + ex.getMessage() + " (monitor ROM put back)");
        }
        computer.cpu.reset();
        refreshAll();
    }



    //gives CPU the number of instructions it is owed
    private void tick() {
        long now = System.nanoTime();
        double seconds = (now - lastTime) / 1e9;
        lastTime = now;

        if (running) {
            owed += seconds * speedK * 1000.0;
            int wanted = (int) Math.min(owed, MAX_PER_TICK);
            int done = computer.run(wanted);
            owed -= done;
            if (done < wanted || owed > MAX_PER_TICK) {
                owed = 0;               //CPU stopped
            }
        } else {
            owed = 0;
        }

        displayPanel.repaint();
        refreshCounter++;
        if (refreshCounter >= 10) {
            refreshCounter = 0;
            refreshAll();
        }
    }

    //updates registers, memory view, terminal, display
    void refreshAll() {
        CPU cpu = computer.cpu;

        String state;
        if (cpu.isHalted()) {
            state = "HALTED: " + cpu.getHaltReason();
        } else if (cpu.isWaiting()) {
            state = "WAITING (WAI) for an interrupt";
        } else {
            state = running ? "RUNNING" : "PAUSED";
        }
        registersArea.setText(String.format(
                "State: %s%n"
                        + "A  = $%02X     B  = $%02X%n"
                        + "X  = $%04X   SP = $%04X   PC = $%04X%n"
                        + "CCR = $%02X   H=%d I=%d N=%d Z=%d V=%d C=%d%n"
                        + "Instructions since reset: %d",
                state, cpu.getA(), cpu.getB(), cpu.getX(), cpu.getSP(), cpu.getPC(),
                cpu.getCCR(), bit(cpu.getH()), bit(cpu.getI()), bit(cpu.getN()),
                bit(cpu.getZ()), bit(cpu.getV()), bit(cpu.getC()), cpu.getInstructionCount()));

        //memory dump
        int start;
        try {
            start = Integer.parseInt(memoryAddress.getText().trim().replace("$", ""), 16) & 0xFFFF;
        } catch (NumberFormatException e) {
            start = 0;
        }
        start = start & 0xFFF0;
        Memory memory = computer.memory;
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < 6; row++) {
            int base = (start + row * 16) & 0xFFFF;
            sb.append(String.format("%04X:", base));
            for (int col = 0; col < 16; col++) {
                int value = memory.peek((base + col) & 0xFFFF);
                if (value == -1) {
                    sb.append(" --");
                } else {
                    sb.append(String.format(" %02X", value));
                }
            }
            sb.append('\n');
        }
        memoryArea.setText(sb.toString());

        //terminal text
        String text = computer.terminal.getText();
        if (!text.equals(shownTerminalText)) {
            shownTerminalText = text;
            terminalArea.setText(text);
            terminalArea.setCaretPosition(text.length());
        }

        displayPanel.repaint();
    }

    private static int bit(boolean flag) {
        return flag ? 1 : 0;
    }


    Computer getComputer() {
        return computer;
    }
}
