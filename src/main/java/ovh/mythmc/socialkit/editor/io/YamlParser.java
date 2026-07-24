package ovh.mythmc.socialkit.editor.io;

import ovh.mythmc.socialkit.editor.model.EmojiEntry;
import ovh.mythmc.socialkit.editor.model.KitModel;
import ovh.mythmc.socialkit.editor.model.ReactionEntry;

import java.util.ArrayList;
import java.util.List;

public class YamlParser {

    public static String unescapeYaml(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    public static String quotedValue(String line) {
        int q1 = line.indexOf('"');
        int q2 = line.lastIndexOf('"');
        if (q1 >= 0 && q2 > q1)
            return unescapeYaml(line.substring(q1 + 1, q2));
        return "";
    }

    public static List<String> inlineListValue(String line) {
        var result = new ArrayList<String>();
        var m = java.util.regex.Pattern.compile("\"([^\"]*?)\"").matcher(line);
        while (m.find())
            result.add(unescapeYaml(m.group(1)));
        return result;
    }

    public static void parseMetadata(KitModel model, String yaml) {
        for (var line : yaml.split("\n")) {
            line = line.strip();
            if (line.startsWith("namespace:")) model.namespace = quotedValue(line);
            else if (line.startsWith("id:")) model.id = quotedValue(line);
            else if (line.startsWith("name:")) model.name = quotedValue(line);
            else if (line.startsWith("version:")) model.version = quotedValue(line);
            else if (line.startsWith("description:")) model.description = quotedValue(line);
            else if (line.startsWith("author:")) model.author = quotedValue(line);
        }
        
        try (var sc = new java.util.Scanner(yaml)) {
            while (sc.hasNextLine()) {
                String l = sc.nextLine();
                if (l.strip().startsWith("socialVersion:")) {
                    if (l.contains("\"")) {
                        model.socialVersions.add(quotedValue(l));
                    } else {
                        while (sc.hasNextLine()) {
                            String next = sc.nextLine().strip();
                            if (next.startsWith("- ")) {
                                model.socialVersions.add(quotedValue(next));
                            } else break;
                        }
                    }
                }
            }
        }
        
        try (var sc = new java.util.Scanner(yaml)) {
            while (sc.hasNextLine()) {
                String l = sc.nextLine().strip();
                if (l.startsWith("authors:")) {
                    if (l.contains("[")) {
                        model.authors = inlineListValue(l);
                    } else {
                        while (sc.hasNextLine()) {
                            String next = sc.nextLine().strip();
                            if (next.startsWith("- ")) model.authors.add(quotedValue(next));
                            else break;
                        }
                    }
                    break;
                }
            }
        }
    }

    public static void parseEmojis(KitModel model, String yaml) {
        var lines = yaml.split("\n");
        EmojiEntry entry = null;
        for (var line : lines) {
            String t = line.strip();
            if (t.startsWith("- type:")) {
                entry = new EmojiEntry();
                entry.type = quotedValue(t);
                model.emojis.add(entry);
            } else if (entry != null) {
                if (t.startsWith("name:")) entry.name = quotedValue(t);
                else if (t.startsWith("equivalent:")) entry.equivalent = quotedValue(t);
                else if (t.startsWith("unicodeCharacter:")) entry.unicodeCharacter = quotedValue(t);
                else if (t.startsWith("texture:")) entry.texture = quotedValue(t);
                else if (t.startsWith("aliases:")) {
                    if (t.contains("["))
                        entry.aliases = inlineListValue(t);
                } else if (t.startsWith("- ") && !t.startsWith("- type:") && entry.aliases.isEmpty()) {
                    entry.aliases.add(quotedValue(t));
                }
            }
        }
    }

    public static void parseReactions(KitModel model, String yaml) {
        var lines = yaml.split("\n");
        ReactionEntry entry = null;
        for (var line : lines) {
            String t = line.strip();
            if (t.startsWith("- name:")) {
                entry = new ReactionEntry();
                entry.name = quotedValue(t);
                model.reactions.add(entry);
            } else if (entry != null) {
                if (t.startsWith("texture:")) entry.texture = quotedValue(t);
                else if (t.startsWith("sound:")) entry.sound = quotedValue(t);
                else if (t.startsWith("particle:")) entry.particle = quotedValue(t);
                else if (t.startsWith("triggerWords:")) {
                    if (t.contains("["))
                        entry.triggerWords = inlineListValue(t);
                } else if (t.startsWith("- ") && entry.triggerWords.isEmpty()) {
                    entry.triggerWords.add(quotedValue(t));
                }
            }
        }
    }

    public static void parseFilters(KitModel model, String yaml) {
        boolean inLiterals = false, inRegex = false;
        for (var line : yaml.split("\n")) {
            String t = line.strip();
            if (t.startsWith("literals:")) { inLiterals = true; inRegex = false; }
            else if (t.startsWith("regex:")) { inRegex = true; inLiterals = false; }
            else if (t.startsWith("- ")) {
                if (inLiterals) model.literals.add(quotedValue(t));
                else if (inRegex) model.regex.add(quotedValue(t));
            }
        }
    }
}
