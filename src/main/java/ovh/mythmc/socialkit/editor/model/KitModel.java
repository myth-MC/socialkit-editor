package ovh.mythmc.socialkit.editor.model;

import java.util.ArrayList;
import java.util.List;

public class KitModel {
    public String namespace = "", id = "", name = "", version = "1.0.0", description = "", author = "";
    public List<String> socialVersions = new ArrayList<>();
    public List<String> authors = new ArrayList<>();
    public List<EmojiEntry> emojis = new ArrayList<>();
    public List<ReactionEntry> reactions = new ArrayList<>();
    public List<String> literals = new ArrayList<>();
    public List<String> regex = new ArrayList<>();

    public void clear() {
        namespace = id = name = "";
        version = "1.0.0";
        description = author = "";
        socialVersions.clear();
        authors.clear();
        emojis.clear();
        reactions.clear();
        literals.clear();
        regex.clear();
    }
}
