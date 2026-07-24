package ovh.mythmc.socialkit.editor.io;

import ovh.mythmc.socialkit.editor.model.EmojiEntry;
import ovh.mythmc.socialkit.editor.model.KitModel;
import ovh.mythmc.socialkit.editor.model.ReactionEntry;

import java.util.List;
import java.util.stream.Collectors;

public class YamlWriter {

    public static String escapeYaml(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static String listToYaml(List<String> items, int indent) {
        var sb = new StringBuilder();
        String prefix = " ".repeat(indent) + "- \"";
        for (var item : items) {
            sb.append(prefix).append(escapeYaml(item)).append("\"\n");
        }
        return sb.toString();
    }

    public static String writeMetadata(KitModel model) {
        var sb = new StringBuilder();
        sb.append("namespace: \"").append(escapeYaml(model.namespace)).append("\"\n");
        sb.append("id: \"").append(escapeYaml(model.id)).append("\"\n");
        sb.append("name: \"").append(escapeYaml(model.name)).append("\"\n");
        sb.append("version: \"").append(escapeYaml(model.version)).append("\"\n");
        if (!model.description.isEmpty())
            sb.append("description: \"").append(escapeYaml(model.description)).append("\"\n");
        if (!model.author.isEmpty())
            sb.append("author: \"").append(escapeYaml(model.author)).append("\"\n");
        if (!model.authors.isEmpty())
            sb.append("authors:\n").append(listToYaml(model.authors, 2));
        if (model.socialVersions.size() == 1)
            sb.append("socialVersion: \"").append(escapeYaml(model.socialVersions.get(0))).append("\"\n");
        else if (model.socialVersions.size() > 1) {
            sb.append("socialVersion:\n");
            for (var v : model.socialVersions)
                sb.append("  - \"").append(escapeYaml(v)).append("\"\n");
        }
        return sb.toString();
    }

    public static String writeEmojis(KitModel model) {
        var sb = new StringBuilder();
        sb.append("emojis:\n");
        for (var e : model.emojis) {
            sb.append("  - type: \"").append(escapeYaml(e.type)).append("\"\n");
            sb.append("    name: \"").append(escapeYaml(e.name)).append("\"\n");
            if (!e.aliases.isEmpty())
                sb.append("    aliases: [").append(e.aliases.stream().map(a -> "\"" + escapeYaml(a) + "\"").collect(Collectors.joining(", "))).append("]\n");
            if (!e.equivalent.isEmpty())
                sb.append("    equivalent: \"").append(escapeYaml(e.equivalent)).append("\"\n");
            if ("string".equals(e.type) && !e.unicodeCharacter.isEmpty())
                sb.append("    unicodeCharacter: \"").append(escapeYaml(e.unicodeCharacter)).append("\"\n");
            if ("object".equals(e.type) && !e.texture.isEmpty())
                sb.append("    texture: \"").append(escapeYaml(e.texture)).append("\"\n");
        }
        return sb.toString();
    }

    public static String writeReactions(KitModel model) {
        var sb = new StringBuilder();
        sb.append("reactions:\n");
        for (var r : model.reactions) {
            sb.append("  - name: \"").append(escapeYaml(r.name)).append("\"\n");
            sb.append("    texture: \"").append(escapeYaml(r.texture)).append("\"\n");
            if (!r.sound.isEmpty())
                sb.append("    sound: \"").append(escapeYaml(r.sound)).append("\"\n");
            if (!r.particle.isEmpty())
                sb.append("    particle: \"").append(escapeYaml(r.particle)).append("\"\n");
            if (!r.triggerWords.isEmpty())
                sb.append("    triggerWords:\n").append(listToYaml(r.triggerWords, 6));
        }
        return sb.toString();
    }

    public static String writeFilters(KitModel model) {
        var sb = new StringBuilder();
        if (!model.literals.isEmpty()) {
            sb.append("literals:\n");
            sb.append(listToYaml(model.literals, 2));
        }
        if (!model.regex.isEmpty()) {
            sb.append("regex:\n");
            sb.append(listToYaml(model.regex, 2));
        }
        return sb.toString();
    }
}
