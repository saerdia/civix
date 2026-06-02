/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.utils;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 *
 * @author A1047782
 */
public class FileUtils {

    public static File newTmpFile(String prefix, String suffix) throws IOException {
        UUID uuid = UUID.randomUUID();
        String fileName = uuid.toString() + suffix;
        String filePath = prefix.replace(" ", "_") + "-" + fileName;
        File tempFile = new File(filePath);
        tempFile.createNewFile();
        return tempFile;
    }
}
