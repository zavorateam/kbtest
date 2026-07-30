package kbtest;

import java.util.Vector;
import javax.microedition.lcdui.*;

public class KeyTestCanvas extends Canvas implements CommandListener {

    private KeyboardTestMIDlet midlet;

    private int lastKeyCode = 0;
    private boolean isKeyPressed = false;
    private int totalPresses = 0;

    private Vector history = new Vector();

    private Command cmdProbing = new Command("Probe", Command.ITEM, 1);
    private Command cmdExit = new Command("Exit", Command.EXIT, 2);

    public KeyTestCanvas(KeyboardTestMIDlet midlet) {
        this.midlet = midlet;
        setFullScreenMode(true);
        addCommand(cmdProbing);
        addCommand(cmdExit);
        setCommandListener(this);
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        // Background
        g.setColor(0x121218);
        g.fillRect(0, 0, w, h);
        g.setColor(0x1A1A24);
        for (int y = 0; y < h; y += 4) g.drawLine(0, y, w, y);

        // Header
        g.setColor(0x0E0E12);
        g.fillRect(0, 0, w, 36);
        g.setColor(0x282836);
        g.fillRect(0, 0, w, 18);
        g.setColor(0x444455);
        g.drawLine(0, 36, w, 36);

        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
        g.setColor(0xFFFFFF);
        g.drawString("kbTestJava v1.0", w / 2, 7, Graphics.TOP | Graphics.HCENTER);

        // Key Card
        int cardX = 10;
        int cardY = 44;
        int cardW = w - 20;
        int cardH = 115;

        g.setColor(0x08080C);
        g.fillRoundRect(cardX + 2, cardY + 2, cardW, cardH, 12, 12);
        g.setColor(0x1E1E2B);
        g.fillRoundRect(cardX, cardY, cardW, cardH, 12, 12);

        if (isKeyPressed) {
            g.setColor(0xFF9900);
            g.drawRoundRect(cardX, cardY, cardW, cardH, 12, 12);
        } else {
            g.setColor(0x38384D);
            g.drawRoundRect(cardX, cardY, cardW, cardH, 12, 12);
        }

        if (lastKeyCode == 0) {
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_MEDIUM));
            g.setColor(0x8888A0);
            g.drawString("Press any key...", w / 2, cardY + 48, Graphics.TOP | Graphics.HCENTER);
        } else {
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
            g.setColor(0xFFFFFF);
            g.drawString("CODE: " + lastKeyCode, cardX + 14, cardY + 12, Graphics.TOP | Graphics.LEFT);

            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.setColor(0x00E5FF);
            g.drawString("0x" + Integer.toHexString(lastKeyCode).toUpperCase(), cardX + cardW - 14, cardY + 14, Graphics.TOP | Graphics.RIGHT);

            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
            g.setColor(0xFFD700);
            g.drawString(getKeyLabel(lastKeyCode), cardX + 14, cardY + 42, Graphics.TOP | Graphics.LEFT);

            int badgeY = cardY + 78;
            if (isKeyPressed) {
                g.setColor(0xFF5500);
                g.fillRoundRect(cardX + 14, badgeY, 90, 22, 6, 6);
                g.setColor(0xFFFFFF);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
                g.drawString("[ PRESSED ]", cardX + 59, badgeY + 4, Graphics.TOP | Graphics.HCENTER);
            } else {
                g.setColor(0x2E2E3E);
                g.fillRoundRect(cardX + 14, badgeY, 90, 22, 6, 6);
                g.setColor(0x8888A0);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                g.drawString("[ RELEASED ]", cardX + 59, badgeY + 4, Graphics.TOP | Graphics.HCENTER);
            }

            g.setColor(0x777799);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Total: " + totalPresses, cardX + cardW - 14, badgeY + 4, Graphics.TOP | Graphics.RIGHT);
        }

        // Event History Log
        int logY = cardY + cardH + 12;
        int logH = h - logY - 22;

        g.setColor(0x161620);
        g.fillRect(10, logY, w - 20, logH);
        g.setColor(0x2E2E3E);
        g.drawRect(10, logY, w - 20, logH);

        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        int lineY = logY + 6;

        for (int i = history.size() - 1; i >= 0 && lineY < logY + logH - 12; i--) {
            String evt = (String) history.elementAt(i);
            g.setColor(evt.startsWith("P") ? 0x00FFCC : 0xAAAAAA);
            g.drawString(evt, 16, lineY, Graphics.TOP | Graphics.LEFT);
            lineY += 15;
        }

        // Footer Bar
        g.setColor(0x0E0E12);
        g.fillRect(0, h - 18, w, 18);
        g.setColor(0x333344);
        g.drawLine(0, h - 19, w, h - 19);

        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.setColor(0x8888AA);
        g.drawString("LSK: Probe", 6, h - 15, Graphics.TOP | Graphics.LEFT);
        g.drawString("RSK: Exit", w - 6, h - 15, Graphics.TOP | Graphics.RIGHT);
    }

    protected void keyPressed(int keyCode) {
        lastKeyCode = keyCode;
        isKeyPressed = true;
        totalPresses++;

        addHistory("P #" + totalPresses + " Code: " + keyCode + " (" + getKeyLabel(keyCode) + ")");
        repaint();
    }

    protected void keyReleased(int keyCode) {
        isKeyPressed = false;
        addHistory("R #" + totalPresses + " Code: " + keyCode);
        repaint();
    }

    private void addHistory(String msg) {
        history.addElement(msg);
        if (history.size() > 8) history.removeElementAt(0);
    }

    public static String getKeyLabel(int code) {
        if (code >= '0' && code <= '9') return "NUM_" + (char)code;
        if (code >= 'a' && code <= 'z') return "KEY_" + (char)(code - 32);
        if (code >= 'A' && code <= 'Z') return "KEY_" + (char)code;
        if (code == KEY_STAR) return "STAR (*)";
        if (code == KEY_POUND) return "POUND (#)";
        if (code == -1 || code == 38) return "D-PAD UP";
        if (code == -2 || code == 40) return "D-PAD DOWN";
        if (code == -3 || code == 37) return "D-PAD LEFT";
        if (code == -4 || code == 39) return "D-PAD RIGHT";
        if (code == -5 || code == 10 || code == 32) return "D-PAD CENTER";
        if (code == -6 || code == -21) return "SOFT_LEFT";
        if (code == -7 || code == -22) return "SOFT_RIGHT";
        if (code == -8) return "CLEAR / C";
        if (code == -10 || code == -11 || code == -30) return "WALKMAN / MEDIA";
        if (code == -36 || code == 12) return "VOLUME_UP";
        if (code == -37 || code == 13) return "VOLUME_DOWN";
        return "KEY_CODE (" + code + ")";
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdProbing) {
            midlet.showProbingModeSelector();
        } else if (c == cmdExit) {
            midlet.notifyDestroyed();
        }
    }
}