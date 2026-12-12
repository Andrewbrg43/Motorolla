package m6800;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.JPanel;


public final class DisplayPanel extends JPanel {

    private static final Color BACKGROUND = new Color(20, 8, 8);
    private static final Color LIT = new Color(255, 70, 40);
    private static final Color UNLIT = new Color(62, 22, 18);

    private static final int DIGIT_W = 52;      //width
    private static final int DIGIT_H = 96;      //height
    private static final int THICK = 9;         //thickness
    private static final int SPACING = 76;      //spacing

    private final SegmentDisplay display;

    public DisplayPanel(SegmentDisplay display) {
        this.display = display;
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(SPACING * SegmentDisplay.DIGITS + 30, DIGIT_H + 50));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < SegmentDisplay.DIGITS; i++) {
            int x = 22 + i * SPACING;
            int y = 25;
            drawDigit(g2, x, y, display.getSegments(i));
        }
    }

    //draws digit with its top left corner at x, y
    private void drawDigit(Graphics2D g2, int x, int y, int bits) {
        int t = THICK;
        int w = DIGIT_W;
        int h = DIGIT_H;
        int horizontalLength = w - t;
        int verticalLength = h / 2 - t;


        drawHorizontal(g2, x + t / 2, y, horizontalLength, t, (bits & 0x01) != 0);                 // a
        drawVertical(g2, x + w - t, y + t / 2, t, verticalLength, (bits & 0x02) != 0);             // b
        drawVertical(g2, x + w - t, y + h / 2 + 1, t, verticalLength, (bits & 0x04) != 0);         // c
        drawHorizontal(g2, x + t / 2, y + h - t, horizontalLength, t, (bits & 0x08) != 0);         // d
        drawVertical(g2, x, y + h / 2 + 1, t, verticalLength, (bits & 0x10) != 0);                 // e
        drawVertical(g2, x, y + t / 2, t, verticalLength, (bits & 0x20) != 0);                     // f
        drawHorizontal(g2, x + t / 2, y + h / 2 - t / 2, horizontalLength, t, (bits & 0x40) != 0); // g

        //decimal point
        g2.setColor((bits & 0x80) != 0 ? LIT : UNLIT);
        g2.fillOval(x + w + 5, y + h - 10, 10, 10);
    }

    private void drawHorizontal(Graphics2D g2, int x, int y, int length, int thick, boolean lit) {
        Polygon p = new Polygon();
        p.addPoint(x, y + thick / 2);
        p.addPoint(x + thick / 2, y);
        p.addPoint(x + length - thick / 2, y);
        p.addPoint(x + length, y + thick / 2);
        p.addPoint(x + length - thick / 2, y + thick);
        p.addPoint(x + thick / 2, y + thick);
        g2.setColor(lit ? LIT : UNLIT);
        g2.fillPolygon(p);
    }

    private void drawVertical(Graphics2D g2, int x, int y, int thick, int length, boolean lit) {
        Polygon p = new Polygon();
        p.addPoint(x + thick / 2, y);
        p.addPoint(x + thick, y + thick / 2);
        p.addPoint(x + thick, y + length - thick / 2);
        p.addPoint(x + thick / 2, y + length);
        p.addPoint(x, y + length - thick / 2);
        p.addPoint(x, y + thick / 2);
        g2.setColor(lit ? LIT : UNLIT);
        g2.fillPolygon(p);
    }
}
