package m6800;


public class HexKeypad implements IODevice {

    public static final int DATA = 0xC000;
    public static final int STATUS = 0xC001;

    private final CPU cpu;
    private int data = 0;
    private boolean ready = false;

    public HexKeypad(CPU cpu) {
        this.cpu = cpu;
    }

    public void attach(Memory memory) {
        memory.mapIO(DATA, this);
        memory.mapIO(STATUS, this);
    }

    @Override
    public int read(int address) {
        if (address == DATA) {
            ready = false;          //reading the data clears the flag
            return data;
        }
        return ready ? 0x80 : 0x00;
    }

    @Override
    public void write(int address, int value) {
        //input only device, nothing to do
    }

    //called by the GUI when a key is pressed
    public void press(int key) {
        data = key & 0x0F;
        ready = true;
        cpu.requestIRQ();
    }
}
