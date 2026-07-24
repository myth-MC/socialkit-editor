package ovh.mythmc.socialkit.editor.ui;

import ovh.mythmc.socialkit.editor.io.KitFileManager;
import ovh.mythmc.socialkit.editor.model.KitModel;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class SocialKitEditor extends JFrame {

    private final KitModel model = new KitModel();
    private File currentFile;
    private boolean modified;
    private static File lastDirectory;

    private MetadataPanel metadataPanel;
    private EmojisPanel emojisPanel;
    private ReactionsPanel reactionsPanel;
    private FiltersPanel filtersPanel;
    private JLabel statusLabel;

    public SocialKitEditor() {
        setTitle("SocialKit Editor");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                tryExit();
            }
        });

        initMenu();
        initUI();
        updateTitle();
    }

    private void initMenu() {
        var bar = new JMenuBar();
        var file = new JMenu("File");
        file.add(item("New", e -> newFile()));
        file.add(item("Open...", e -> openFile()));
        file.add(item("Save", e -> saveFile(false)));
        file.add(item("Save As...", e -> saveFile(true)));
        file.addSeparator();
        file.add(item("Exit", e -> tryExit()));
        bar.add(file);
        setJMenuBar(bar);
    }

    private JMenuItem item(String label, java.awt.event.ActionListener listener) {
        var item = new JMenuItem(label);
        item.addActionListener(listener);
        return item;
    }

    private void initUI() {
        var tabs = new JTabbedPane();
        
        metadataPanel = new MetadataPanel();
        emojisPanel = new EmojisPanel(model, this::setModified);
        reactionsPanel = new ReactionsPanel(model, this::setModified);
        filtersPanel = new FiltersPanel(model, this::setModified);

        tabs.addTab("Metadata", metadataPanel);
        tabs.addTab("Emojis", emojisPanel);
        tabs.addTab("Reactions", reactionsPanel);
        tabs.addTab("Filters", filtersPanel);
        add(tabs, BorderLayout.CENTER);

        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void newFile() {
        if (!confirmSave()) return;
        model.clear();
        currentFile = null;
        modified = false;
        refreshAll();
        status("New kit created");
    }

    private void openFile() {
        if (!confirmSave()) return;
        var fc = new JFileChooser();
        if (lastDirectory != null)
            fc.setCurrentDirectory(lastDirectory);
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("SocialKit files (*.socialkit)", "socialkit"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        var file = fc.getSelectedFile();
        try {
            KitFileManager.loadFromZip(model, file);
            currentFile = file;
            lastDirectory = file.getParentFile();
            modified = false;
            refreshAll();
            status("Opened " + file.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to open: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFile(boolean saveAs) {
        if (saveAs || currentFile == null) {
            var fc = new JFileChooser();
            if (lastDirectory != null)
                fc.setCurrentDirectory(lastDirectory);
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("SocialKit files (*.socialkit)", "socialkit"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            var f = fc.getSelectedFile();
            if (!f.getName().endsWith(".socialkit")) f = new File(f.getAbsolutePath() + ".socialkit");
            currentFile = f;
            lastDirectory = currentFile.getParentFile();
        }
        try {
            metadataPanel.applyTo(model);
            KitFileManager.saveToZip(model, currentFile);
            modified = false;
            updateTitle();
            status("Saved " + currentFile.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tryExit() {
        if (confirmSave()) System.exit(0);
    }

    private boolean confirmSave() {
        if (!modified) return true;
        int r = JOptionPane.showConfirmDialog(this, "Save changes?", "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (r == JOptionPane.CANCEL_OPTION) return false;
        if (r == JOptionPane.YES_OPTION) saveFile(false);
        return true;
    }

    private void refreshAll() {
        metadataPanel.loadFrom(model);
        emojisPanel.refresh();
        reactionsPanel.refresh();
        filtersPanel.refresh();
        updateTitle();
    }

    private void setModified() {
        modified = true;
        updateTitle();
    }

    private void updateTitle() {
        var sb = new StringBuilder("SocialKit Editor");
        if (currentFile != null) sb.append(" - ").append(currentFile.getName());
        if (modified) sb.append(" *");
        setTitle(sb.toString());
    }

    private void status(String msg) {
        statusLabel.setText(msg);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            var editor = new SocialKitEditor();
            editor.setVisible(true);
            if (args.length > 0) {
                var f = new File(args[0]);
                if (f.exists()) {
                    try {
                        KitFileManager.loadFromZip(editor.model, f);
                        editor.currentFile = f;
                        SocialKitEditor.lastDirectory = f.getParentFile();
                        editor.modified = false;
                        editor.refreshAll();
                        editor.status("Opened " + f.getName());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(editor, "Failed to open " + args[0] + ": " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(editor, "File not found: " + args[0], "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
