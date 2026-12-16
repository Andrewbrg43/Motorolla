package m6800;


//  memory map
//    $0000-$7FFF  RAM
//    $C000-$C001  hex keypad
//    $C010-$C011  ASCII keyboard
//    $C020        terminal
//    $C110-$C115  segment display digits
//    $F000-$FFFF  monitor ROM (vectors at $FFF8-$FFFF)
public final class Computer {

    //public final Memory memory;
    public static Memory memory;
    public static CPU cpu;
    public final SegmentDisplay display;
    public final HexKeypad keypad;
    public final AsciiKeyboard keyboard;
    public final Terminal terminal;

    public Computer() {
        memory = new Memory();
        cpu = new CPU(memory);

        display = new SegmentDisplay();
        keypad = new HexKeypad(cpu);
        keyboard = new AsciiKeyboard(cpu);
        terminal = new Terminal();

        display.attach(memory);
        keypad.attach(memory);
        keyboard.attach(memory);
        terminal.attach(memory);

        installMonitor();
        cpu.reset();
    }

    //puts monitor into ROM (replacing any ROM that was there)
    public void installMonitor() {
        memory.clearRom();
        S19Text.load(MonitorRom.S19, memory, true);
    }

    //runs n instructions, stops early if the CPU stops
    public int run(int n) {
        int done = 0;
        while (done < n && cpu.canRun()) {
            cpu.step();
            done++;
        }
        return done;
    }
}
