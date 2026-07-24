package ovh.mythmc.socialkit.editor.ui;

import ovh.mythmc.socialkit.editor.model.KitModel;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.stream.Collectors;

public class MetadataPanel extends JPanel {
    private final JTextField namespaceField, idField, nameField, versionField, authorField;
    private final JTextArea descriptionArea, authorsArea, socialVersionsArea;

    public MetadataPanel() {
        setLayout(new GridBagLayout());
        var c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        namespaceField = addRow(c, row++, "Namespace:");
        idField = addRow(c, row++, "ID:");
        nameField = addRow(c, row++, "Name:");
        versionField = addRow(c, row++, "Version:");
        authorField = addRow(c, row++, "Author:");
        
        c.gridx = 0; c.gridy = row++;
        add(new JLabel("Social Versions (one per line):"), c);
        c.gridx = 1; c.weighty = 0.3; c.fill = GridBagConstraints.BOTH;
        socialVersionsArea = new JTextArea(2, 40);
        socialVersionsArea.setLineWrap(true);
        add(new JScrollPane(socialVersionsArea), c);
        c.weighty = 0;

        c.gridx = 0; c.gridy = row++;
        add(new JLabel("Description:"), c);
        c.gridx = 1; c.weightx = 1; c.weighty = 0.5; c.fill = GridBagConstraints.BOTH;
        descriptionArea = new JTextArea(3, 40);
        descriptionArea.setLineWrap(true);
        add(new JScrollPane(descriptionArea), c);
        c.weighty = 0;

        c.gridx = 0; c.gridy = row++;
        add(new JLabel("Authors (one per line):"), c);
        c.gridx = 1; c.weighty = 0.5; c.fill = GridBagConstraints.BOTH;
        authorsArea = new JTextArea(3, 40);
        authorsArea.setLineWrap(true);
        add(new JScrollPane(authorsArea), c);
        c.weighty = 0;

        // filler
        c.gridx = 0; c.gridy = row; c.weighty = 1;
        add(new JPanel(), c);
    }

    private JTextField addRow(GridBagConstraints c, int row, String label) {
        c.gridx = 0; c.gridy = row; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        var field = new JTextField();
        add(field, c);
        return field;
    }

    public void loadFrom(KitModel model) {
        namespaceField.setText(model.namespace);
        idField.setText(model.id);
        nameField.setText(model.name);
        versionField.setText(model.version);
        descriptionArea.setText(model.description);
        authorField.setText(model.author);
        socialVersionsArea.setText(String.join("\n", model.socialVersions));
        authorsArea.setText(String.join("\n", model.authors));
    }

    public void applyTo(KitModel model) {
        model.namespace = namespaceField.getText().trim();
        model.id = idField.getText().trim();
        model.name = nameField.getText().trim();
        model.version = versionField.getText().trim();
        model.description = descriptionArea.getText().trim();
        model.author = authorField.getText().trim();
        model.socialVersions = Arrays.stream(socialVersionsArea.getText().split("\n"))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
        model.authors = Arrays.stream(authorsArea.getText().split("\n"))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }
}
