package feuille.dialog;

import feuille.component.CodeLanguage;
import feuille.component.PlaceholderTextField;
import feuille.document.XfxStyledDocument;
import feuille.io.Exchange;
import feuille.io.assa.*;
import feuille.io.db.ScriptingCollectionDB;
import feuille.io.db.UserScriptsDB;
import feuille.scripting.xfx.XfxType;
import feuille.util.DialogResult;
import feuille.util.Loader;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionEvent;
import javax.swing.filechooser.FileFilter;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AssEffectsDialog extends JDialog {

    private final Exchange exchange;
    private final AssEvent currentEvent;

    private DialogResult dialogResult;
    private final JTabbedPane tabbedPane;

    //=================================================== Effects collector
    private final DefaultListModel<AssEffect> storageModel;
    private final JList<AssEffect> storageList;
    private final PlaceholderTextField tfCol;
    private final DefaultComboBoxModel<AssEffectsCollection> modelColEffects;
    private final JComboBox<AssEffectsCollection> cbColEffect;
    private final DefaultListModel<AssEffect> effectStorageModel;
    private final JList<AssEffect> effectStorageList;

    //=================================================== Effects editor
    private final RSyntaxTextArea textArea;
    private final PlaceholderTextField tfScriptName;
    private final JTextPane tpEffects;
    private final XfxStyledDocument xfxStyledDocument;
    private final DefaultListModel<String> listEffectsModel;
    private final JList<String> listEffects;

    public AssEffectsDialog(Exchange exchange){
        super(exchange.getMainFrame());
        this.exchange = exchange;

        currentEvent = exchange.getCurrentEvent();

        setTitle("Effects");
        setModal(true);
        setResizable(false);
        setSize(900, 700);

        dialogResult = DialogResult.None;
        JPopupMenu storagePopupMenu = getStoragePopupMenu();
        JPopupMenu effectStoragePopupMenu = getScriptStoragePopupMenu();

        JPanel contentPane = new JPanel(new BorderLayout());
        setContentPane(contentPane);

        // ### NORTH ######################################
        tabbedPane = new JTabbedPane();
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

        contentPane.add(tabbedPane, BorderLayout.CENTER);
        contentPane.add(southPanel, BorderLayout.SOUTH);

        Border bdTab = BorderFactory.createLineBorder(
                UIManager.getColor("TabbedPane.underlineColor"));

        //=================================================== Effects collector
        JPanel collectorPanel = new JPanel(new BorderLayout());
        JPanel collectorColPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JPanel collectorMainPanel = new JPanel(new GridLayout(1, 2));
        collectorPanel.add(collectorColPanel, BorderLayout.NORTH);
        collectorPanel.add(collectorMainPanel, BorderLayout.CENTER);
        collectorPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblCol = new JLabel(Loader.language("dialog.lbl.col", "Collection: "));
        modelColEffects = new DefaultComboBoxModel<>();
        cbColEffect = new JComboBox<>(modelColEffects);
        cbColEffect.setPreferredSize(new Dimension(300, 26));
        cbColEffect.addActionListener(this::cbColEffectActionPerformed);
        tfCol = new PlaceholderTextField();
        tfCol.setPlaceholder(Loader.language("dialog.new.col.name", "New collection name"));
        tfCol.setPreferredSize(new Dimension(300, 26));
        JButton btnAddCol = new JButton(Loader.language("dialog.add", "Add"));
        btnAddCol.addActionListener(this::btnAddColActionPerformed);
        JButton btnRemoveCol = new JButton(Loader.language("dialog.remove", "Remove"));
        btnRemoveCol.addActionListener(this::btnRemoveColActionPerformed);
        collectorColPanel.add(lblCol);
        collectorColPanel.add(cbColEffect);
        collectorColPanel.add(tfCol);
        collectorColPanel.add(btnAddCol);
        collectorColPanel.add(btnRemoveCol);

        JPanel storagePanel = new JPanel(new BorderLayout());
        storageModel = new DefaultListModel<>();
        storageList = new JList<>(storageModel);
        storageList.setComponentPopupMenu(storagePopupMenu);
        storageList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        storagePanel.add(new JScrollPane(storageList), BorderLayout.CENTER);
        storagePanel.setBorder(BorderFactory.createTitledBorder(bdTab, Loader.language("dialog.main.fx",  "Main effects")));
        collectorMainPanel.add(storagePanel);

        JPanel scriptStoragePanel = new JPanel(new BorderLayout());
        effectStorageModel = new DefaultListModel<>();
        effectStorageList = new JList<>(effectStorageModel);
        effectStorageList.setComponentPopupMenu(effectStoragePopupMenu);
        effectStorageList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        scriptStoragePanel.add(new JScrollPane(effectStorageList), BorderLayout.CENTER);
        scriptStoragePanel.setBorder(BorderFactory.createTitledBorder(bdTab, Loader.language("dialog.script.fx", "Script effects")));
        effectStorageList.addListSelectionListener(this::effectStorageListSelectionChanged);
        collectorMainPanel.add(scriptStoragePanel);

        tabbedPane.add(Loader.language("dialog.title.fx.col", "Effects Collector"), collectorPanel);

        //=============================================================
        JPanel effectsPanel = new JPanel();
        effectsPanel.setLayout(new BoxLayout(effectsPanel, BoxLayout.PAGE_AXIS));
        effectsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        PlaceholderTextField tfName = new PlaceholderTextField();
        tfName.setPlaceholder("A name for this script effect");
        tfName.setPreferredSize(new Dimension(250, 22));
        effectsPanel.add(tfName);

        tpEffects = new JTextPane();
        tpEffects.setFont(tpEffects.getFont().deriveFont(24f));
        xfxStyledDocument = new XfxStyledDocument();
        tpEffects.setDocument(xfxStyledDocument);
        JScrollPane scrollTaEffects = new JScrollPane(tpEffects);
        scrollTaEffects.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollTaEffects.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollTaEffects.setPreferredSize(new Dimension(870, 150));
        scrollTaEffects.setBorder(bdTab);
        tpEffects.setComponentPopupMenu(getTemplatePopupMenu());
        effectsPanel.add(scrollTaEffects);

        JPanel controlsPanel = new JPanel(new GridLayout(1, 3));
        JButton btnAdd = new JButton("Add");
        btnAdd.addActionListener(this::btnAddMethodActionPerformed);
        controlsPanel.add(btnAdd);
        JButton btnModify = new JButton("Modify");
        btnModify.addActionListener(this::btnModifyMethodActionPerformed);
        controlsPanel.add(btnModify);
        JButton btnRemove = new JButton("Remove");
        btnRemove.addActionListener(this::btnRemoveMethodActionPerformed);
        controlsPanel.add(btnRemove);
        effectsPanel.add(controlsPanel);

        listEffectsModel = new DefaultListModel<>();
        listEffects = new JList<>(listEffectsModel);
        JScrollPane scrollListEffects = new JScrollPane(listEffects);
        scrollListEffects.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollListEffects.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollListEffects.setPreferredSize(new Dimension(870, 100));
        scrollListEffects.setBorder(bdTab);
        effectsPanel.add(scrollListEffects);

        JPanel leftCodeCtrl = new JPanel(new GridLayout(1,3));
        JButton btnSaveCode = new JButton(Loader.language("dialog.save.code", "Save"));
        btnSaveCode.addActionListener(this::btnSaveCodeActionPerformed);
        leftCodeCtrl.add(btnSaveCode);
        JButton btnModifyCode = new JButton(Loader.language("dialog.modify.code", "Modify"));
        btnModifyCode.addActionListener(this::btnModifyCodeActionPerformed);
        leftCodeCtrl.add(btnModifyCode);
        JButton btnLoadCode = new JButton(Loader.language("dialog.load.code", "Load"));
        btnLoadCode.addActionListener(this::btnLoadCodeActionPerformed);
        leftCodeCtrl.add(btnLoadCode);
        JPanel mainCodeCtrl = new JPanel(new GridLayout(1, 3));
        CodeLanguage codeLanguage = new CodeLanguage();
        tfScriptName = new PlaceholderTextField();
        tfScriptName.setPlaceholder(Loader.language("dialog.scriptname.code", "Script name"));
        mainCodeCtrl.add(codeLanguage);
        mainCodeCtrl.add(tfScriptName);
        mainCodeCtrl.add(leftCodeCtrl);
        effectsPanel.add(mainCodeCtrl);

        textArea = new RSyntaxTextArea(20, 60);
        textArea.setFont(textArea.getFont().deriveFont(18f));
        textArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
        textArea.setCodeFoldingEnabled(true);
        RTextScrollPane codeEditorScrollPane = new RTextScrollPane(textArea);
        codeEditorScrollPane.setPreferredSize(new Dimension(870, 200));
        codeEditorScrollPane.setBorder(bdTab);
        effectsPanel.add(codeEditorScrollPane);


        tabbedPane.add(Loader.language("dialog.title.fx.edit", "Effects Editor"), effectsPanel);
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
        if(tabbedPane.getSelectedIndex() == 0){
            help.showDialog("EffectsCollection");
        }else if(tabbedPane.getSelectedIndex() == 1){
            help.showDialog("EffectsEditor");
        }
    }

    public void saveEffects(){
        try{
            ScriptingCollectionDB db = new ScriptingCollectionDB(exchange);
            db.clear();
            db.create();
            for(int i=0; i<cbColEffect.getItemCount(); i++){
                String colName = cbColEffect.getItemAt(i).getName();
                for(AssEffect ef : cbColEffect.getItemAt(i).getEffects()){
                    db.add(ef, colName);
                }
            }
        }catch(Exception _){
        }
    }

    public void loadEffects(){
        try{
            ScriptingCollectionDB db = new ScriptingCollectionDB(exchange);
            List<AssEffectsCollection> cols = new ArrayList<>();
            for(AssEffect ef : db.getAssEffects()){
                AssEffectsCollection c = null;
                for(AssEffectsCollection col : cols){
                    if(col.getName().equals(ef.getCollectionName())){
                        c = col;
                    }
                }
                if(c != null){
                    c.getEffects().add(ef);
                }else{
                    AssEffectsCollection col = new AssEffectsCollection(ef.getCollectionName());
                    col.getEffects().add(ef);
                    cols.add(col);
                }
            }
            modelColEffects.addAll(cols);
            if(modelColEffects.getSize() > 0){
                cbColEffect.setSelectedIndex(0);
            }
        }catch(Exception _){
        }
    }

    //-------------------------------------------------------------------------

    public JPopupMenu getStoragePopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();

        JMenuItem mScCopy = new JMenuItem(Loader.language("storage.copy.from.ext.script", "Copy from external script"));
        mScCopy.addActionListener(this::btnScCopyActionPerformed);
        mScCopy.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideCopy.png"))));
        popupMenu.add(mScCopy);
        JMenuItem mScRemove = new JMenuItem(Loader.language("storage.remove", "Remove"));
        mScRemove.addActionListener(this::btnScRemoveActionPerformed);
        mScRemove.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideCircleX.png"))));
        popupMenu.add(mScRemove);
        JMenuItem mScToScript = new JMenuItem(Loader.language("storage.copy.to.script", "Copy to script"));
        mScToScript.addActionListener(this::btnScToScriptActionPerformed);
        mScToScript.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideDownload.png"))));
        popupMenu.add(mScToScript);

        return popupMenu;
    }

    public JPopupMenu getScriptStoragePopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();

        JMenuItem mScSNew = new JMenuItem(Loader.language("storage.new.style", "New"));
        mScSNew.addActionListener(this::btnScSNewActionPerformed);
        mScSNew.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideCirclePlus.png"))));
        popupMenu.add(mScSNew);
        JMenuItem mScSDuplicate = new JMenuItem(Loader.language("storage.duplicate", "Duplicate"));
        mScSDuplicate.addActionListener(this::btnScSDuplicateActionPerformed);
        mScSDuplicate.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideBookCopy.png"))));
        popupMenu.add(mScSDuplicate);
        JMenuItem mScSCopy = new JMenuItem(Loader.language("storage.copy.from.ext.script", "Copy from external script"));
        mScSCopy.addActionListener(this::btnScSCopyActionPerformed);
        mScSCopy.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideCopy.png"))));
        popupMenu.add(mScSCopy);
        JMenuItem mScSRemove = new JMenuItem(Loader.language("storage.remove", "Remove"));
        mScSRemove.addActionListener(this::btnScSRemoveActionPerformed);
        mScSRemove.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideCircleX.png"))));
        popupMenu.add(mScSRemove);
        JMenuItem mScSToStorage = new JMenuItem(Loader.language("storage.copy.to.storage", "Copy to storage"));
        mScSToStorage.addActionListener(this::btnScSToStorageActionPerformed);
        mScSToStorage.setIcon(new ImageIcon(Objects.requireNonNull(
                AssEffectsDialog.class.getResource("/images/16-LucideDownload.png"))));
        popupMenu.add(mScSToStorage);

        return popupMenu;
    }

    public JPopupMenu getTemplatePopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();

        JMenu mTpBasicFx = new JMenu(Loader.language("tp.basic.fx", "Use Basic XFX"));
        popupMenu.add(mTpBasicFx);
        JMenuItem mTpBasicFxNormal = new JMenuItem(Loader.language("tp.basic.fx.line", "Apply to line"));
        mTpBasicFxNormal.setIcon(Loader.fromResource("/images/16-line-sfx.png", 16, 16));
        mTpBasicFxNormal.addActionListener(this::mTpBasicFxNormalActionPerformed);
        mTpBasicFx.add(mTpBasicFxNormal);
        JMenuItem mTpBasicFxComplex = new JMenuItem(Loader.language("tp.basic.fx.complex", "Apply to complex line"));
        mTpBasicFxComplex.setIcon(Loader.fromResource("/images/16-line-sfx.png", 16, 16));
        mTpBasicFxComplex.addActionListener(this::mTpBasicFxComplexActionPerformed);
        mTpBasicFx.add(mTpBasicFxComplex);
        JMenuItem mTpBasicFxSyl = new JMenuItem(Loader.language("tp.basic.fx.syl", "Apply to syllable"));
        mTpBasicFxSyl.setIcon(Loader.fromResource("/images/16-line-sfx.png", 16, 16));
        mTpBasicFxSyl.addActionListener(this::mTpBasicFxSylActionPerformed);
        mTpBasicFx.add(mTpBasicFxSyl);
        JMenuItem mTpBasicFxLet = new JMenuItem(Loader.language("tp.basic.fx.let", "Apply to letter"));
        mTpBasicFxLet.setIcon(Loader.fromResource("/images/16-line-sfx.png", 16, 16));
        mTpBasicFxLet.addActionListener(this::mTpBasicFxLetActionPerformed);
        mTpBasicFx.add(mTpBasicFxLet);

        JMenu mTpRandomFx = new JMenu(Loader.language("tp.rand.fx", "Use Random XFX"));
        popupMenu.add(mTpRandomFx);
        JMenuItem mTpRandomFxNormal = new JMenuItem(Loader.language("tp.rand.fx.line", "Apply to line"));
        mTpRandomFxNormal.setIcon(Loader.fromResource("/images/16-dice-sfx.png", 16, 16));
        mTpRandomFxNormal.addActionListener(this::mTpRandomFxNormalActionPerformed);
        mTpRandomFx.add(mTpRandomFxNormal);
        JMenuItem mTpRandomFxComplex = new JMenuItem(Loader.language("tp.rand.fx.complex", "Apply to complex line"));
        mTpRandomFxComplex.setIcon(Loader.fromResource("/images/16-dice-sfx.png", 16, 16));
        mTpRandomFxComplex.addActionListener(this::mTpRandomFxComplexActionPerformed);
        mTpRandomFx.add(mTpRandomFxComplex);
        JMenuItem mTpRandomFxSyl = new JMenuItem(Loader.language("tp.rand.fx.syl", "Apply to syllable"));
        mTpRandomFxSyl.setIcon(Loader.fromResource("/images/16-dice-sfx.png", 16, 16));
        mTpRandomFxSyl.addActionListener(this::mTpRandomFxSylActionPerformed);
        mTpRandomFx.add(mTpRandomFxSyl);
        JMenuItem mTpRandomFxLet = new JMenuItem(Loader.language("tp.rand.fx.let", "Apply to letter"));
        mTpRandomFxLet.setIcon(Loader.fromResource("/images/16-dice-sfx.png", 16, 16));
        mTpRandomFxLet.addActionListener(this::mTpRandomFxLetActionPerformed);
        mTpRandomFx.add(mTpRandomFxLet);

        JMenu mTpPeriodFx = new JMenu(Loader.language("tp.period.fx", "Use Period XFX"));
        popupMenu.add(mTpPeriodFx);
        JMenuItem mTpPeriodFxNormal = new JMenuItem(Loader.language("tp.period.fx.line", "Apply to line"));
        mTpPeriodFxNormal.setIcon(Loader.fromResource("/images/16-cycle-sfx.png", 16, 16));
        mTpPeriodFxNormal.addActionListener(this::mTpPeriodFxNormalActionPerformed);
        mTpPeriodFx.add(mTpPeriodFxNormal);
        JMenuItem mTpPeriodFxComplex = new JMenuItem(Loader.language("tp.period.fx.complex", "Apply to complex line"));
        mTpPeriodFxComplex.setIcon(Loader.fromResource("/images/16-cycle-sfx.png", 16, 16));
        mTpPeriodFxComplex.addActionListener(this::mTpPeriodFxComplexActionPerformed);
        mTpPeriodFx.add(mTpPeriodFxComplex);
        JMenuItem mTpPeriodFxSyl = new JMenuItem(Loader.language("tp.period.fx.syl", "Apply to syllable"));
        mTpPeriodFxSyl.setIcon(Loader.fromResource("/images/16-cycle-sfx.png", 16, 16));
        mTpPeriodFxSyl.addActionListener(this::mTpPeriodFxSylActionPerformed);
        mTpPeriodFx.add(mTpPeriodFxSyl);
        JMenuItem mTpPeriodFxLet = new JMenuItem(Loader.language("tp.period.fx.let", "Apply to letter"));
        mTpPeriodFxLet.setIcon(Loader.fromResource("/images/16-cycle-sfx.png", 16, 16));
        mTpPeriodFxLet.addActionListener(this::mTpPeriodFxLetActionPerformed);
        mTpPeriodFx.add(mTpPeriodFxLet);

        JMenu mTpMirrorFx = new JMenu(Loader.language("tp.mirror.fx", "Use Mirror XFX"));
        popupMenu.add(mTpMirrorFx);
        JMenuItem mTpMirrorFxNormal = new JMenuItem(Loader.language("tp.mirror.fx.line", "Apply to line"));
        mTpMirrorFxNormal.setIcon(Loader.fromResource("/images/16-mirror.png", 16, 16));
        mTpMirrorFxNormal.addActionListener(this::mTpMirrorFxNormalActionPerformed);
        mTpMirrorFx.add(mTpMirrorFxNormal);
        JMenuItem mTpMirrorFxComplex = new JMenuItem(Loader.language("tp.mirror.fx.complex", "Apply to complex line"));
        mTpMirrorFxComplex.setIcon(Loader.fromResource("/images/16-mirror.png", 16, 16));
        mTpMirrorFxComplex.addActionListener(this::mTpMirrorFxComplexActionPerformed);
        mTpMirrorFx.add(mTpMirrorFxComplex);
        JMenuItem mTpMirrorFxSyl = new JMenuItem(Loader.language("tp.mirror.fx.syl", "Apply to syllable"));
        mTpMirrorFxSyl.setIcon(Loader.fromResource("/images/16-mirror.png", 16, 16));
        mTpMirrorFxSyl.addActionListener(this::mTpMirrorFxSylActionPerformed);
        mTpMirrorFx.add(mTpMirrorFxSyl);
        JMenuItem mTpMirrorFxLet = new JMenuItem(Loader.language("tp.mirror.fx.let", "Apply to letter"));
        mTpMirrorFxLet.setIcon(Loader.fromResource("/images/16-mirror.png", 16, 16));
        mTpMirrorFxLet.addActionListener(this::mTpMirrorFxLetActionPerformed);
        mTpMirrorFx.add(mTpMirrorFxLet);

        return popupMenu;
    }

    public void cbColEffectActionPerformed(ActionEvent e) {
        if(cbColEffect.getSelectedItem() instanceof AssEffectsCollection c){
            storageModel.removeAllElements();
            for(AssEffect fx : c.getEffects()){
                storageModel.addElement(fx);
            }
        }
    }

    public void btnAddColActionPerformed(ActionEvent e) {
        AssEffect newEffect = new AssEffect();
        AssEffectsCollection newCol = new AssEffectsCollection(tfCol.getText());
        newCol.getEffects().add(newEffect);
        modelColEffects.addElement(newCol);
    }

    public void btnRemoveColActionPerformed(ActionEvent e) {
        if(cbColEffect.getSelectedIndex() != -1) {
            AssEffectsCollection c = cbColEffect.getItemAt((cbColEffect.getSelectedIndex()));
            int z = JOptionPane.showConfirmDialog(
                    this,
                    "Do you really want to remove this collection?\n" + c.getName(),
                    "Confirm action",
                    JOptionPane.YES_NO_OPTION
            );
            if(z == JOptionPane.YES_OPTION) {
                storageModel.removeAllElements();
                modelColEffects.removeElement(c);
            }
        }
    }

    public void btnScCopyActionPerformed(ActionEvent e) {
        // External file copy
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setDialogType(JFileChooser.OPEN_DIALOG);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setDialogTitle("Select file");
        chooser.setApproveButtonText("Select");
        chooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                if(f.isDirectory()) return true;
                return f.getName().toLowerCase().endsWith(".ass");
            }

            @Override
            public String getDescription() {
                return "Advanced SubStation Alpha scripts | ASSA (*.ass)";
            }
        });
        int z = chooser.showOpenDialog(this);
        if(z == JFileChooser.APPROVE_OPTION) {
            ASS ass = ASS.read(chooser.getSelectedFile().getAbsolutePath());
            ChooseEffectsDialog ce = new ChooseEffectsDialog(exchange.getMainFrame());
            ce.showDialog(ass.getEffects());
            if(ce.getDialogResult() == DialogResult.OK) {
                storageModel.addAll(ce.getEffects());
            }
        }
    }

    public void btnScRemoveActionPerformed(ActionEvent e) {
        if(storageList.getSelectedIndex() != -1) {
            int z = JOptionPane.showConfirmDialog(
                    this,
                    "Do you really want to remove these storage effects?",
                    "Confirm action",
                    JOptionPane.YES_NO_OPTION
            );
            if(z == JOptionPane.YES_OPTION) {
                for(int i=storageList.getSelectedIndices().length-1; i>=0; i--) {
                    storageModel.remove(storageList.getSelectedIndices()[i]);
                }
            }
        }
    }

    public void btnScToScriptActionPerformed(ActionEvent e) {
        if(storageList.getSelectedIndex() != -1) {
            for(int i=0; i<storageList.getSelectedIndices().length; i++) {
                effectStorageModel.addElement(storageModel.get(i));
            }
        }
    }

    public void btnScSNewActionPerformed(ActionEvent e) {
        AssEffect assEffect = new AssEffect();
        effectStorageModel.addElement(assEffect);
    }

    public void btnScSDuplicateActionPerformed(ActionEvent e) {
        if(effectStorageList.getSelectedIndex() != -1) {
            AssEffect selected = effectStorageModel.getElementAt(effectStorageList.getSelectedIndex());
            AssEffect newEffect = new AssEffect();
            newEffect.setName(selected.getName() + " copy");
            newEffect.setEffects(selected.getEffects());
            effectStorageModel.addElement(newEffect);
        }
    }

    public void btnScSCopyActionPerformed(ActionEvent e) {
        // External file copy
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setDialogType(JFileChooser.OPEN_DIALOG);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setDialogTitle("Select file");
        chooser.setApproveButtonText("Select");
        chooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                if(f.isDirectory()) return true;
                return f.getName().toLowerCase().endsWith(".ass");
            }

            @Override
            public String getDescription() {
                return "Advanced SubStation Alpha scripts | ASSA (*.ass)";
            }
        });
        int z = chooser.showOpenDialog(this);
        if(z == JFileChooser.APPROVE_OPTION) {
            ASS ass = ASS.read(chooser.getSelectedFile().getAbsolutePath());
            ChooseEffectsDialog ce = new ChooseEffectsDialog(exchange.getMainFrame());
            ce.showDialog(ass.getEffects());
            if(ce.getDialogResult() == DialogResult.OK) {
                effectStorageModel.addAll(ce.getEffects());
            }
        }
    }

    public void btnScSRemoveActionPerformed(ActionEvent e) {
        if(effectStorageList.getSelectedIndex() != -1) {
            int z = JOptionPane.showConfirmDialog(
                    this,
                    "Do you really want to remove these storage effects?",
                    "Confirm action",
                    JOptionPane.YES_NO_OPTION
            );
            if(z == JOptionPane.YES_OPTION) {
                for(int i=effectStorageList.getSelectedIndices().length-1; i>=0; i--) {
                    effectStorageModel.remove(effectStorageList.getSelectedIndices()[i]);
                }
            }
        }
    }

    public void btnScSToStorageActionPerformed(ActionEvent e) {
        if(effectStorageList.getSelectedIndex() != -1) {
            for(int i=0; i<effectStorageList.getSelectedIndices().length; i++) {
                storageModel.addElement(effectStorageModel.get(i));
            }
        }
    }

    public void effectStorageListSelectionChanged(ListSelectionEvent e) {
        int index = effectStorageList.getSelectedIndex();
        if(index == -1) return;
        // TODO
    }

    public void btnAddMethodActionPerformed(ActionEvent event){
        listEffectsModel.addElement(tpEffects.getText());
    }

    public void btnModifyMethodActionPerformed(ActionEvent event){
        if(listEffects.getSelectedIndex() == -1) return;
        int index = listEffects.getSelectedIndex();
        listEffectsModel.remove(index);
        listEffectsModel.add(index, tpEffects.getText());
    }

    public void btnRemoveMethodActionPerformed(ActionEvent event){
        if(listEffects.getSelectedIndex() == -1) return;
        int[] indices = listEffects.getSelectedIndices();
        for(int i=indices.length-1; i>=0; i--){
            listEffectsModel.remove(indices[i]);
        }
    }

    public void btnSaveCodeActionPerformed(ActionEvent event){
        UserScriptsDB db = new UserScriptsDB(exchange);
        db.create();
        db.add(tfScriptName.getText(), textArea.getText());
    }

    public void btnModifyCodeActionPerformed(ActionEvent event){
        UserScriptsDB db = new UserScriptsDB(exchange);
        db.create();
        List<String[]> objects = db.getObjects();
        int index = -1;
        for(int i=0; i<objects.size(); i++){
            String[] result = objects.get(i);
            if(result[0].equalsIgnoreCase(tfScriptName.getText())){
                index = i;
                break;
            }
        }
        if(index == -1) return;
        objects.remove(index);
        db.clear();
        db.create();
        for(String[] r : objects){
            db.add(r[0], r[1]);
        }
        db.add(tfScriptName.getText(), textArea.getText());
    }

    public void btnLoadCodeActionPerformed(ActionEvent event){
        UserScriptsDB db = new UserScriptsDB(exchange);
        db.create();
        List<String[]> objects = db.getObjects();
        // TODO: use dialog and choose an effect
    }

    public void mTpBasicFxNormalActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.BasicLine);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpBasicFxComplexActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.BasicComplex);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpBasicFxSylActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.BasicSyl);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpBasicFxLetActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.BasicLet);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpRandomFxNormalActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.RandomLine);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpRandomFxComplexActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.RandomComplex);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpRandomFxSylActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.RandomSyl);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpRandomFxLetActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.RandomLet);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpPeriodFxNormalActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.PeriodLine);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpPeriodFxComplexActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.PeriodComplex);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpPeriodFxSylActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.PeriodSyl);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpPeriodFxLetActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.PeriodLet);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpMirrorFxNormalActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.MirrorLine);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpMirrorFxComplexActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.MirrorComplex);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpMirrorFxSylActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.MirrorSyl);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }

    public void mTpMirrorFxLetActionPerformed(ActionEvent event){
        try{
            xfxStyledDocument.add(XfxType.MirrorLet);
        }catch(BadLocationException e){
            Loader.dialogErr(e.getMessage());
        }
    }
}
