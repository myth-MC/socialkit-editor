package ovh.mythmc.socialkit.editor.ui;

import ovh.mythmc.socialkit.editor.model.EmojiEntry;
import ovh.mythmc.socialkit.editor.model.KitModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.stream.Collectors;

public class EmojisPanel extends JPanel {
    private final KitModel model;
    private final Runnable onModified;
    private final DefaultTableModel emojiTableModel;
    private final JTable emojiTable;

    public EmojisPanel(KitModel model, Runnable onModified) {
        this.model = model;
        this.onModified = onModified;
        setLayout(new BorderLayout());

        emojiTableModel = new DefaultTableModel(new String[]{"Type", "Name", "Aliases", "Equivalent", "Unicode/Texture"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        emojiTable = new JTable(emojiTableModel);
        add(new JScrollPane(emojiTable), BorderLayout.CENTER);

        var buttons = new JPanel();
        buttons.add(btn("Add Emoji", e -> editEmoji(null)));
        buttons.add(btn("Edit", e -> {
            int sel = emojiTable.getSelectedRow();
            if (sel >= 0) editEmoji(model.emojis.get(sel));
        }));
        buttons.add(btn("Remove", e -> {
            int sel = emojiTable.getSelectedRow();
            if (sel >= 0) { 
                model.emojis.remove(sel); 
                emojiTableModel.removeRow(sel); 
                onModified.run(); 
            }
        }));
        add(buttons, BorderLayout.SOUTH);
    }

    private JButton btn(String label, java.awt.event.ActionListener listener) {
        var b = new JButton(label);
        b.addActionListener(listener);
        return b;
    }

    public void refresh() {
        emojiTableModel.setRowCount(0);
        for (var e : model.emojis) emojiTableModel.addRow(toEmojiRow(e));
    }

    private Object[] toEmojiRow(EmojiEntry e) {
        String unicodeOrTexture = "object".equals(e.type) ? e.texture : e.unicodeCharacter;
        return new Object[]{e.type, e.name, String.join(", ", e.aliases), e.equivalent, unicodeOrTexture};
    }

    private void editEmoji(EmojiEntry existing) {
        var entry = existing != null ? existing : new EmojiEntry();
        boolean isNew = existing == null;

        var fields = new JTextField[4];
        fields[0] = new JTextField(entry.name, 20);
        fields[1] = new JTextField(String.join(", ", entry.aliases), 20);
        fields[2] = new JTextField(entry.equivalent, 20);
        fields[3] = new JTextField(entry.unicodeCharacter, 20);
        var typeCombo = new JComboBox<>(new String[]{"string", "object"});
        typeCombo.setSelectedItem(entry.type);
        var textureField = new JTextField(entry.texture, 20);

        var panel = new JPanel(new GridBagLayout());
        var c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8); c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Type:"), c);
        c.gridx = 1; panel.add(typeCombo, c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Name:"), c);
        c.gridx = 1; panel.add(fields[0], c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Aliases (comma-sep):"), c);
        c.gridx = 1; panel.add(fields[1], c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Equivalent:"), c);
        c.gridx = 1; panel.add(fields[2], c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Unicode Character:"), c);
        c.gridx = 1; panel.add(fields[3], c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Texture URL:"), c);
        c.gridx = 1; panel.add(textureField, c); row++;

        var stringFields = Arrays.asList(fields[3]);
        var objectFields = Arrays.asList(textureField);
        typeCombo.addActionListener(e -> {
            boolean isObj = "object".equals(typeCombo.getSelectedItem());
            for (var f : stringFields) f.setEnabled(!isObj);
            for (var f : objectFields) f.setEnabled(isObj);
        });
        typeCombo.getActionListeners()[0].actionPerformed(null);

        int result = JOptionPane.showConfirmDialog(this, panel,
                isNew ? "Add Emoji" : "Edit Emoji", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        entry.type = (String) typeCombo.getSelectedItem();
        entry.name = fields[0].getText().trim();
        entry.aliases = Arrays.stream(fields[1].getText().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
        entry.equivalent = fields[2].getText().trim();
        entry.unicodeCharacter = fields[3].getText().trim();
        entry.texture = textureField.getText().trim();

        if (entry.name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name is required"); return; }

        if (isNew) {
            model.emojis.add(entry);
            emojiTableModel.addRow(toEmojiRow(entry));
        } else {
            int idx = model.emojis.indexOf(existing);
            if (idx >= 0) model.emojis.set(idx, entry);
            refresh();
        }
        onModified.run();
    }
}
