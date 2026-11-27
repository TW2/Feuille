package feuille.dialog;

import feuille.component.PlaceholderTextField;
import feuille.io.Exchange;
import feuille.module.editor.base.bookmark.*;
import feuille.util.DialogResult;
import feuille.util.Loader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class BookmarksDialog extends JDialog {

    private final Exchange exchange;

    private DialogResult dialogResult;
    private final PlaceholderTextField tfName;
    private final DefaultListModel<Bookmark> bookmarksListModel;
    private final JList<Bookmark> bookmarksList;
    private final DefaultComboBoxModel<Bookmark> bookmarksComboBoxModel;

    public BookmarksDialog(Exchange exchange) {
        super(exchange.getMainFrame());
        this.exchange = exchange;

        setTitle(Loader.language("dialog.bookmarks", "Bookmarks"));
        setModal(true);
        setResizable(false);
        setSize(500, 400);

        dialogResult = DialogResult.None;

        JPanel contentPane = new JPanel(new BorderLayout());
        setContentPane(contentPane);

        // ### CENTER #####################################
        JPanel centerPanel = new JPanel(new BorderLayout());
        bookmarksListModel = new DefaultListModel<>();
        bookmarksList = new JList<>(bookmarksListModel);
        JScrollPane scrollBookmarksList = new JScrollPane(bookmarksList);
        scrollBookmarksList.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollBookmarksList.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JPanel nameCtrlPanel = new JPanel(new GridLayout(3, 1));
        bookmarksComboBoxModel = new DefaultComboBoxModel<>();
        JComboBox<Bookmark> bookmarksComboBox = new JComboBox<>(bookmarksComboBoxModel);
        tfName = new PlaceholderTextField();
        tfName.setPlaceholder(Loader.language("placeholder.dialog.bookmark", "Bookmark name"));
        JPanel controlsPanel = new JPanel(new GridLayout(1, 3));
        JButton btnAddBk = new JButton(Loader.language("dialog.settings.btn.add", "Add"));
        JButton btnModifyBk = new JButton(Loader.language("dialog.settings.btn.change", "Change"));
        JButton btnRemoveBk = new JButton(Loader.language("dialog.settings.btn.remove", "Remove"));
        btnAddBk.addActionListener(this::btnAddBkActionPerformed);
        btnModifyBk.addActionListener(this::btnModifyBkActionPerformed);
        btnRemoveBk.addActionListener(this::btnRemoveBkActionPerformed);
        controlsPanel.add(btnAddBk);
        controlsPanel.add(btnModifyBk);
        controlsPanel.add(btnRemoveBk);
        nameCtrlPanel.add(bookmarksComboBox);
        nameCtrlPanel.add(tfName);
        nameCtrlPanel.add(controlsPanel);

        centerPanel.add(scrollBookmarksList, BorderLayout.CENTER);
        centerPanel.add(nameCtrlPanel, BorderLayout.SOUTH);
        // ################################################

        // ### SOUTH ######################################
        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        resultPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        JButton btnOK = new JButton(Loader.language("dialog.ok", "OK"));
        btnOK.addActionListener(this::btnOKActionPerformed);
        JButton btnCancel = new JButton(Loader.language("dialog.cancel", "Cancel"));
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        resultPanel.add(btnOK);
        resultPanel.add(btnCancel);
        getRootPane().setDefaultButton(btnOK);

        JPanel helpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        helpPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        JButton btnHelp = new JButton(Loader.language("dialog.help", "Help"));
        btnHelp.addActionListener(this::btnHelpActionPerformed);
        helpPanel.add(btnHelp);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(helpPanel, BorderLayout.WEST);
        southPanel.add(resultPanel, BorderLayout.CENTER);
        // ################################################

        contentPane.add(centerPanel, BorderLayout.CENTER);
        contentPane.add(southPanel, BorderLayout.SOUTH);

        bookmarksComboBoxModel.addElement(new CheckedBookmark(""));
        bookmarksComboBoxModel.addElement(new CompletedBookmark(""));
        bookmarksComboBoxModel.addElement(new KaraokeBookmark(""));
        bookmarksComboBoxModel.addElement(new TimedBookmark(""));
        bookmarksComboBoxModel.addElement(new TranslatedBookmark(""));
        bookmarksComboBox.setSelectedIndex(0);
    }

    public List<Bookmark> getBookmarksList(){
        List<Bookmark> bookmarks = new ArrayList<>();
        for(int i=0; i<bookmarksListModel.getSize(); i++){
            bookmarks.add(bookmarksListModel.getElementAt(i));
        }
        return bookmarks;
    }

    public void setBookmarksList(List<Bookmark> bookmarks){
        bookmarksListModel.removeAllElements();
        bookmarksListModel.addAll(bookmarks);
    }

    public void showDialog() {
        setLocationRelativeTo(exchange.getMainFrame());
        setVisible(true);
    }

    public DialogResult getDialogResult() {
        return dialogResult;
    }

    public void btnOKActionPerformed(ActionEvent e) {
        dialogResult = DialogResult.OK;
        setVisible(false);
        dispose();
    }

    public void btnCancelActionPerformed(ActionEvent e) {
        dialogResult = DialogResult.Cancel;
        setVisible(false);
        dispose();
    }

    public void btnHelpActionPerformed(ActionEvent e) {
        HTMLHelpDialog help = new HTMLHelpDialog(exchange);

    }

    public void btnAddBkActionPerformed(ActionEvent e) {
        Object obj = bookmarksComboBoxModel.getSelectedItem();
        switch(obj){
            case CheckedBookmark v -> bookmarksListModel.addElement(new CheckedBookmark(tfName.getText()));
            case CompletedBookmark v -> bookmarksListModel.addElement(new CompletedBookmark(tfName.getText()));
            case KaraokeBookmark v -> bookmarksListModel.addElement(new KaraokeBookmark(tfName.getText()));
            case TimedBookmark v -> bookmarksListModel.addElement(new TimedBookmark(tfName.getText()));
            case TranslatedBookmark v -> bookmarksListModel.addElement(new TranslatedBookmark(tfName.getText()));
            case null, default -> {}
        }
    }

    public void btnModifyBkActionPerformed(ActionEvent e) {
        if(bookmarksList.getSelectedIndex() == -1) return;
        int[] selected = bookmarksList.getSelectedIndices();
        for(int i = selected.length - 1; i>=0; i--){
            bookmarksListModel.removeElementAt(i);
        }
        Object obj = bookmarksComboBoxModel.getSelectedItem();
        switch(obj){
            case CheckedBookmark v -> bookmarksListModel.addElement(new CheckedBookmark(tfName.getText()));
            case CompletedBookmark v -> bookmarksListModel.addElement(new CompletedBookmark(tfName.getText()));
            case KaraokeBookmark v -> bookmarksListModel.addElement(new KaraokeBookmark(tfName.getText()));
            case TimedBookmark v -> bookmarksListModel.addElement(new TimedBookmark(tfName.getText()));
            case TranslatedBookmark v -> bookmarksListModel.addElement(new TranslatedBookmark(tfName.getText()));
            case null, default -> {}
        }
    }

    public void btnRemoveBkActionPerformed(ActionEvent e) {
        if(bookmarksList.getSelectedIndex() == -1) return;
        int[] selected = bookmarksList.getSelectedIndices();
        for(int i = selected.length - 1; i>=0; i--){
            bookmarksListModel.removeElementAt(i);
        }
    }
}
