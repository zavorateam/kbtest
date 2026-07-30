package kbtest;

import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.*;

public class KeyboardTestMIDlet extends MIDlet implements CommandListener {

    private Display display;
    private KeyTestCanvas testCanvas;
    private KeyProbingCanvas probingCanvas;
    private List modeList;

    public KeyboardTestMIDlet() {
        display = Display.getDisplay(this);
        testCanvas = new KeyTestCanvas(this);
        probingCanvas = new KeyProbingCanvas(this);
    }

    protected void startApp() {
        showTestCanvas();
    }

    public void showTestCanvas() {
        display.setCurrent(testCanvas);
    }

    public void showProbingModeSelector() {
        modeList = new List("Select Probing Mode", List.IMPLICIT);
        modeList.append("1. Standard 9-Button + Media", null);
        modeList.append("2. Full QWERTY Layout", null);
        modeList.append("3. Freeform Probing", null);
        modeList.addCommand(new Command("Back", Command.BACK, 1));
        modeList.setCommandListener(this);
        display.setCurrent(modeList);
    }

    public void startProbing(int mode) {
        probingCanvas.startWizard(mode);
        display.setCurrent(probingCanvas);
    }

    public void onProbingFinished(String resultFilePath, String dumpContent) {
        Form resultForm = new Form("Mapping Saved");
        resultForm.append("Mapping file saved to:\n" + resultFilePath + "\n\nContent:\n");
        resultForm.append(dumpContent);

        Command cmdOk = new Command("OK", Command.OK, 1);
        resultForm.addCommand(cmdOk);
        resultForm.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                showTestCanvas();
            }
        });
        display.setCurrent(resultForm);
    }

    public void commandAction(Command c, Displayable d) {
        if (d == modeList) {
            if (c == List.SELECT_COMMAND) {
                int idx = modeList.getSelectedIndex();
                startProbing(idx);
            } else if (c.getCommandType() == Command.BACK) {
                showTestCanvas();
            }
        }
    }

    protected void pauseApp() {}
    protected void destroyApp(boolean unconditional) {}
}