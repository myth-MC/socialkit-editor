package ovh.mythmc.socialkit.editor.ui;

import ovh.mythmc.socialkit.editor.model.KitModel;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;

public class FiltersPanel extends JPanel {
    private final KitModel model;
    private final Runnable onModified;
    private final DefaultListModel<String> literalsModel, regexModel;
    private final JList<String> literalsList, regexList;

    public FiltersPanel(KitModel model, Runnable onModified) {
        this.model = model;
        this.onModified = onModified;
        setLayout(new GridLayout(1, 2, 8, 0));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        literalsModel = new DefaultListModel<>();
        literalsList = new JList<>(literalsModel);
        var litPanel = new JPanel(new BorderLayout());
        litPanel.setBorder(BorderFactory.createTitledBorder("Literal Filters"));
        litPanel.add(new JScrollPane(literalsList), BorderLayout.CENTER);
        var litBtns = new JPanel();
        litBtns.add(btn("Add", e -> addFilterItem(literalsModel, "Enter literal filter:")));
        litBtns.add(btn("Remove", e -> removeListItem(literalsModel, literalsList)));
        litPanel.add(litBtns, BorderLayout.SOUTH);

        regexModel = new DefaultListModel<>();
        regexList = new JList<>(regexModel);
        var rePanel = new JPanel(new BorderLayout());
        rePanel.setBorder(BorderFactory.createTitledBorder("Regex Filters"));
        rePanel.add(new JScrollPane(regexList), BorderLayout.CENTER);
        var reBtns = new JPanel();
        reBtns.add(btn("Add", e -> addFilterItem(regexModel, "Enter regex pattern:")));
        reBtns.add(btn("Remove", e -> removeListItem(regexModel, regexList)));
        rePanel.add(reBtns, BorderLayout.SOUTH);

        add(litPanel);
        add(rePanel);
    }

    private JButton btn(String label, java.awt.event.ActionListener listener) {
        var b = new JButton(label);
        b.addActionListener(listener);
        return b;
    }

    public void refresh() {
        literalsModel.clear();
        model.literals.forEach(literalsModel::addElement);
        regexModel.clear();
        model.regex.forEach(regexModel::addElement);
    }

    private void addFilterItem(DefaultListModel<String> listModel, String prompt) {
        var input = JOptionPane.showInputDialog(this, prompt);
        if (input != null && !input.trim().isEmpty()) {
            listModel.addElement(input.trim());
            updateModel();
        }
    }

    private void removeListItem(DefaultListModel<String> listModel, JList<String> list) {
        int sel = list.getSelectedIndex();
        if (sel >= 0) {
            listModel.remove(sel);
            updateModel();
        }
    }

    private void updateModel() {
        model.literals = Collections.list(literalsModel.elements());
        model.regex = Collections.list(regexModel.elements());
        onModified.run();
    }
}
