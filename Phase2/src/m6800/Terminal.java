package m6800;

public class Terminal implements IODevice {

    public static final int DATA = 0xC020;
    private static final int MAX_CHARS = 20000;

    private final StringBuilder text = new StringBuilder();

    public void attach(Memory memory) {
        memory.mapIO(DATA, this);
    }

    @Override
    public int read(int address) {
        return 0xFF;        //output only
    }

    @Override
    public void write(int address, int value) {
        value = value & 0x7F;
        if (value == 0x0D || value == 0x0A) {
            text.append('\n');
        } else if (value == 0x08) {
            if (text.length() > 0 && text.charAt(text.length() - 1) != '\n') {
                text.deleteCharAt(text.length() - 1);
            }
        } else if (value == 0x0C) {
            text.setLength(0);
        } else if (value >= 0x20 && value < 0x7F) {
            text.append((char) value);
        }
        //keep the buffer from growing forever
        if (text.length() > MAX_CHARS) {
            text.delete(0, text.length() - MAX_CHARS);
        }
    }

    public String getText() {
        return text.toString();
    }

    public void clear() {
        text.setLength(0);
    }
}
