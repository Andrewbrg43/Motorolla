package m6800;

public class AsciiKeyboard implements IODevice {

    public static final int DATA = 0xC010;
    public static final int STATUS = 0xC011;

    private final CPU cpu;
    private int data = 0;
    private boolean ready = false;

    public AsciiKeyboard(CPU cpu) {
        this.cpu = cpu;
    }

    public void attach(Memory memory) {
        memory.mapIO(DATA, this);
        memory.mapIO(STATUS, this);
    }

    @Override
    public int read(int address) {
        if (address == DATA) {
            ready = false;
            return data;
        }
        return ready ? 0x80 : 0x00;
    }

    @Override
    public void write(int address, int value) {
        //input only
    }

    //called by the GUI when a something is typed
    public void type(int ascii) {
        data = ascii & 0x7F;
        ready = true;
        cpu.requestIRQ();
    }
}
