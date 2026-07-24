package ovh.mythmc.socialkit.editor.io;

import ovh.mythmc.socialkit.editor.model.KitModel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class KitFileManager {

    public static void loadFromZip(KitModel model, File file) throws IOException {
        model.clear();
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(file))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String content = new String(zis.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                switch (entry.getName()) {
                    case "metadata.yml" -> YamlParser.parseMetadata(model, content);
                    case "emojis.yml" -> YamlParser.parseEmojis(model, content);
                    case "reactions.yml" -> YamlParser.parseReactions(model, content);
                    case "filters.yml" -> YamlParser.parseFilters(model, content);
                }
            }
        }
    }

    public static void saveToZip(KitModel model, File file) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file))) {
            zos.putNextEntry(new ZipEntry("metadata.yml"));
            zos.write(YamlWriter.writeMetadata(model).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zos.closeEntry();

            if (!model.emojis.isEmpty()) {
                zos.putNextEntry(new ZipEntry("emojis.yml"));
                zos.write(YamlWriter.writeEmojis(model).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                zos.closeEntry();
            }

            if (!model.reactions.isEmpty()) {
                zos.putNextEntry(new ZipEntry("reactions.yml"));
                zos.write(YamlWriter.writeReactions(model).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                zos.closeEntry();
            }

            if (!model.literals.isEmpty() || !model.regex.isEmpty()) {
                zos.putNextEntry(new ZipEntry("filters.yml"));
                zos.write(YamlWriter.writeFilters(model).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }
    }
}
