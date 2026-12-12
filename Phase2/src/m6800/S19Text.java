package m6800;

public class S19Text {

    //returns how many bytes were stored
    public static int load(String[] lines, Memory memory, boolean asRom) {
        int stored = 0;
        for (String line : lines) {
            line = line.trim();
            if (line.length() < 8 || line.charAt(0) != 'S' || line.charAt(1) != '1') {
                continue;       //only S1 data records matter
            }
            int byteCount = Integer.parseInt(line.substring(2, 4), 16);
            int address = Integer.parseInt(line.substring(4, 8), 16);
            int dataBytes = byteCount - 3;
            for (int i = 0; i < dataBytes; i++) {
                int value = Integer.parseInt(line.substring(8 + i * 2, 10 + i * 2), 16);
                if (memory.loadByte((address + i) & 0xFFFF, value, asRom)) {
                    stored++;
                }
            }
        }
        return stored;
    }
}
