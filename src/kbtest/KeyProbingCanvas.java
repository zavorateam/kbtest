package kbtest;

import java.util.Vector;
import javax.microedition.lcdui.*;

public class KeyProbingCanvas extends Canvas {

    private KeyboardTestMIDlet midlet;

    private Vector targetLabels = new Vector();
    private Vector recordedCodes = new Vector();

    private int currentStep = 0;
    private int probingMode = 0;

    private int lastComboKey = 0;
    private int comboCount = 0;
    private long lastComboTime = 0;

    public KeyProbingCanvas(KeyboardTestMIDlet midlet) {
        this.midlet = midlet;
        setFullScreenMode(true);
    }

    public void startWizard(int mode) {
        this.probingMode = mode;
        this.currentStep = 0;
        targetLabels.removeAllElements();
        recordedCodes.removeAllElements();

        if (mode == 0) { // Standard 9-Button + Media/SE
            String[] list = {
                "LEFT SOFTKEY", 
                "RIGHT SOFTKEY", 
                "D-Pad UP", 
                "D-Pad DOWN", 
                "D-Pad LEFT", 
                "D-Pad RIGHT", 
                "D-Pad CENTER",
                "CLEAR / 'C'",
                "VOLUME UP", 
                "VOLUME DOWN", 
                "WALKMAN / MEDIA",
                "NUM 1", "NUM 2", "NUM 3", "NUM 4", "NUM 5", 
                "NUM 6", "NUM 7", "NUM 8", "NUM 9", "NUM 0", "STAR (*)", "POUND (#)"
            };
            for (int i = 0; i < list.length; i++) targetLabels.addElement(list[i]);
        } else if (mode == 1) { // QWERTY
            String[] list = { "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "SPACE", "ENTER", "BACKSPACE" };
            for (int i = 0; i < list.length; i++) targetLabels.addElement(list[i]);
        } else { // Freeform
            targetLabels.addElement("Press keys sequentially...");
        }

        repaint();
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        // Background
        g.setColor(0x121218);
        g.fillRect(0, 0, w, h);

        // Header
        g.setColor(0x0E0E12);
        g.fillRect(0, 0, w, 36);
        g.setColor(0x282836);
        g.fillRect(0, 0, w, 18);
        g.setColor(0x444455);
        g.drawLine(0, 36, w, 36);

        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
        g.setColor(0xFF9900);
        g.drawString("Key Probing (RAW)", w / 2, 7, Graphics.TOP | Graphics.HCENTER);

        if (probingMode != 2 && currentStep < targetLabels.size()) {
            // Progress
            g.setColor(0x00E5FF);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Step " + (currentStep + 1) + " of " + targetLabels.size(), 12, 44, Graphics.TOP | Graphics.LEFT);

            // Target Key Card
            int cardW = w - 24;
            g.setColor(0x1E1E2B);
            g.fillRoundRect(12, 62, cardW, 58, 10, 10);
            g.setColor(0x38384D);
            g.drawRoundRect(12, 62, cardW, 58, 10, 10);

            g.setColor(0xFFD700);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            String prompt = (String) targetLabels.elementAt(currentStep);
            g.drawString(prompt, w / 2, 72, Graphics.TOP | Graphics.HCENTER);

            g.setColor(0x00FFCC);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Press THIS physical button", w / 2, 96, Graphics.TOP | Graphics.HCENTER);
        } else {
            g.setColor(0x00E5FF);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Freeform mode. Recorded: " + recordedCodes.size(), 12, 44, Graphics.TOP | Graphics.LEFT);
        }

        // Recorded List
        int listY = 128;
        g.setColor(0x8888AA);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.drawString("Recorded (" + recordedCodes.size() + "):", 12, listY, Graphics.TOP | Graphics.LEFT);
        listY += 16;

        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.setColor(0xFFFFFF);
        int startIdx = Math.max(0, recordedCodes.size() - 5);
        for (int i = startIdx; i < recordedCodes.size(); i++) {
            g.drawString((String)recordedCodes.elementAt(i), 16, listY, Graphics.TOP | Graphics.LEFT);
            listY += 14;
        }

        // Footer Bar with Shortened Hint
        g.setColor(0x0E0E12);
        g.fillRect(0, h - 22, w, 22);
        g.setColor(0x333344);
        g.drawLine(0, h - 23, w, h - 23);

        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.setColor(0x8888AA);
        g.drawString("**:Skip  |  ##:Save  |  000:Exit", w / 2, h - 17, Graphics.TOP | Graphics.HCENTER);
    }

    protected void keyPressed(int keyCode) {
        long now = System.currentTimeMillis();

        if (keyCode == lastComboKey && (now - lastComboTime < 800)) {
            comboCount++;
        } else {
            lastComboKey = keyCode;
            comboCount = 1;
        }
        lastComboTime = now;

        // Command: 0 0 0 -> Exit to main screen
        if (keyCode == KEY_NUM0 && comboCount >= 3) {
            midlet.showTestCanvas();
            return;
        }

        // Command: # # -> Finish & Save
        if (keyCode == KEY_POUND && comboCount >= 2) {
            finishAndSave();
            return;
        }

        // Command: * * -> Skip step
        if (keyCode == KEY_STAR && comboCount >= 2) {
            nextStep("SKIPPED");
            return;
        }

        // Record key press
        String label = (probingMode != 2 && currentStep < targetLabels.size()) ? 
                        (String)targetLabels.elementAt(currentStep) : KeyTestCanvas.getKeyLabel(keyCode);

        recordedCodes.addElement(label + " = " + keyCode);

        currentStep++;
        if (probingMode != 2 && currentStep >= targetLabels.size()) {
            finishAndSave();
        } else {
            repaint();
        }
    }

    private void nextStep(String code) {
        if (currentStep < targetLabels.size()) {
            recordedCodes.addElement((String)targetLabels.elementAt(currentStep) + " = " + code);
            currentStep++;
            if (currentStep >= targetLabels.size()) {
                finishAndSave();
            } else {
                repaint();
            }
        }
    }

    private void finishAndSave() {
        StringBuffer sb = new StringBuffer();
        sb.append("# kbTestJava Key Mapping Dump\n");
        sb.append("# Platform: ").append(System.getProperty("microedition.platform")).append("\n\n");
        sb.append("[KEY_MAPPING]\n");

        for (int i = 0; i < recordedCodes.size(); i++) {
            sb.append((String)recordedCodes.elementAt(i)).append("\n");
        }

        String dumpContent = sb.toString();
        String savedPath = FileSaverUtil.saveToFile(dumpContent, "kbtest_mapping.txt");

        midlet.onProbingFinished(savedPath, dumpContent);
    }
}