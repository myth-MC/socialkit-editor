package ovh.mythmc.socialkit.editor.ui;

import ovh.mythmc.socialkit.editor.model.KitModel;
import ovh.mythmc.socialkit.editor.model.ReactionEntry;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ReactionsPanel extends JPanel {
    private final KitModel model;
    private final Runnable onModified;
    private final DefaultTableModel reactionTableModel;
    private final JTable reactionTable;

    public ReactionsPanel(KitModel model, Runnable onModified) {
        this.model = model;
        this.onModified = onModified;
        setLayout(new BorderLayout());

        reactionTableModel = new DefaultTableModel(new String[]{"Name", "Texture", "Sound", "Particle", "Triggers"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reactionTable = new JTable(reactionTableModel);
        add(new JScrollPane(reactionTable), BorderLayout.CENTER);

        var buttons = new JPanel();
        buttons.add(btn("Add Reaction", e -> editReaction(null)));
        buttons.add(btn("Edit", e -> {
            int sel = reactionTable.getSelectedRow();
            if (sel >= 0) editReaction(model.reactions.get(sel));
        }));
        buttons.add(btn("Remove", e -> {
            int sel = reactionTable.getSelectedRow();
            if (sel >= 0) { 
                model.reactions.remove(sel); 
                reactionTableModel.removeRow(sel); 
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
        reactionTableModel.setRowCount(0);
        for (var r : model.reactions) reactionTableModel.addRow(toReactionRow(r));
    }

    private Object[] toReactionRow(ReactionEntry r) {
        return new Object[]{r.name, r.texture, r.sound, r.particle, String.join(", ", r.triggerWords)};
    }

    private void editReaction(ReactionEntry existing) {
        var entry = existing != null ? existing : new ReactionEntry();
        boolean isNew = existing == null;

        var nameField = new JTextField(entry.name, 20);
        var textureField = new JTextField(entry.texture, 20);
        var soundField = new JTextField(entry.sound, 20);
        var particleField = new JTextField(entry.particle, 20);
        var triggersField = new JTextField(String.join(", ", entry.triggerWords), 20);

        var panel = new JPanel(new GridBagLayout());
        var c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8); c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Name:"), c);
        c.gridx = 1; panel.add(nameField, c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Texture URL:"), c);
        c.gridx = 1; panel.add(textureField, c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Sound:"), c);
        c.gridx = 1; panel.add(soundField, c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Particle:"), c);
        c.gridx = 1; panel.add(particleField, c); row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Trigger Words (comma-sep):"), c);
        c.gridx = 1; panel.add(triggersField, c); row++;

        int result = JOptionPane.showConfirmDialog(this, panel,
                isNew ? "Add Reaction" : "Edit Reaction", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        entry.name = nameField.getText().trim();
        entry.texture = textureField.getText().trim();
        entry.sound = soundField.getText().trim();
        entry.particle = particleField.getText().trim();
        entry.triggerWords = Arrays.stream(triggersField.getText().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());

        if (entry.name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name is required"); return; }

        if (isNew) {
            model.reactions.add(entry);
            reactionTableModel.addRow(toReactionRow(entry));
        } else {
            int idx = model.reactions.indexOf(existing);
            if (idx >= 0) model.reactions.set(idx, entry);
            refresh();
        }
        onModified.run();
    }
}
