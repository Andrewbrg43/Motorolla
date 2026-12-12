package m6800;


public class SegmentDisplay implements IODevice {

    public static final int BASE = 0xC110;     //address of the leftmost digit
    public static final int DIGITS = 6;

    private final int[] segments = new int[DIGITS];

    //hooks every digit address onto the memory map
    public void attach(Memory memory) {
        for (int i = 0; i < DIGITS; i++) {
            memory.mapIO(BASE + i, this);
        }
    }

    //output only
    @Override
    public int read(int address) {
        return 0xFF;
    }

    @Override
    public void write(int address, int value) {
        segments[address - BASE] = value & 0xFF;
    }

    //used by the GUI. digit 0 is the leftmost
    public int getSegments(int digit) {
        return segments[digit];
    }
}
