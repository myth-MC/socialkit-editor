package ovh.mythmc.socialkit.editor.model;

import java.util.ArrayList;
import java.util.List;

public class EmojiEntry {
    public String type = "string"; // "string" or "object"
    public String name = "";
    public List<String> aliases = new ArrayList<>();
    public String equivalent = "";
    public String unicodeCharacter = "";
    public String texture = "";
}
