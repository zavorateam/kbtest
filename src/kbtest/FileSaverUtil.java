package kbtest;

import javax.microedition.io.Connector;
import javax.microedition.io.file.FileConnection;
import javax.microedition.io.file.FileSystemRegistry;
import java.io.OutputStream;
import java.util.Enumeration;

public class FileSaverUtil {

    public static String saveToFile(String content, String fileName) {
        String targetUri = null;
        try {
            Enumeration roots = FileSystemRegistry.listRoots();
            String preferredRoot = null;

            while (roots.hasMoreElements()) {
                String root = (String) roots.nextElement();
                if (preferredRoot == null) preferredRoot = root;
                if (root.toLowerCase().indexOf("e") != -1 || root.toLowerCase().indexOf("card") != -1) {
                    preferredRoot = root;
                    break;
                }
            }

            if (preferredRoot == null) preferredRoot = "c:/";

            targetUri = "file:///" + preferredRoot + fileName;

            FileConnection fc = (FileConnection) Connector.open(targetUri, Connector.READ_WRITE);
            if (!fc.exists()) {
                fc.create();
            } else {
                fc.truncate(0);
            }

            OutputStream os = fc.openOutputStream();
            os.write(content.getBytes("UTF-8"));
            os.flush();
            os.close();
            fc.close();

            return targetUri;
        } catch (Exception e) {
            e.printStackTrace();
            return "Save Error: " + e.getMessage();
        }
    }
}