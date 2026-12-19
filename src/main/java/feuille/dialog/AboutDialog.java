package feuille.dialog;

import feuille.io.Exchange;
import feuille.io.Settings;
import feuille.util.DialogResult;
import feuille.util.Loader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AboutDialog extends JDialog {

    private final Exchange exchange;

    private DialogResult dialogResult;

    public AboutDialog(Exchange exchange) {
        super(exchange.getMainFrame());
        this.exchange = exchange;

        setTitle("About");
        setModal(true);
        setResizable(false);
        setSize(800, 700);

        dialogResult = DialogResult.None;

        JPanel contentPane = new JPanel(new BorderLayout());

        JButton btnOK = new JButton(Loader.language("dialog.ok", "OK"));
        btnOK.addActionListener(this::btnOKActionPerformed);
        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        buttonPane.add(btnOK);

        JPanel mainPanel = new JPanel(new BorderLayout());

        setContentPane(contentPane);
        getRootPane().setDefaultButton(btnOK);

        JLabel lblLogo = new JLabel(Loader.fromResource("/images/Feuille2026.png", 800, 300));
        mainPanel.add(lblLogo, BorderLayout.NORTH);

        JTextArea taText = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(taText);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        contentPane.add(mainPanel, BorderLayout.CENTER);
        contentPane.add(buttonPane, BorderLayout.SOUTH);

        taText.setText("""
                This software has been developed with these libraries:
                
                Flatlaf - From FormDev
                (https://www.formdev.com/ - Apache 2.0 License)
                
                SQLite JDBC Driver - From Xerial
                (https://github.com/xerial/sqlite-jdbc - Apache 2.0 License, BSD-2-Clause License)
                
                JNA
                (https://github.com/java-native-access/jna - Apache-2.0 OR LGPL-2.1-or-later)
                
                OpenJFX
                (https://openjfx.io/ - GPL with the class path exception)
                
                GraalVM - From Oracle
                (https://www.graalvm.org/ - GraalVM Free Terms and Conditions (GFTC) including License for Early Adopter Versions)
                
                GraalVM Community - From Oracle
                (https://www.graalvm.org/ - version 2 of the GNU General Public License with the “Classpath” Exception)
                
                JRuby
                (https://www.jruby.org/ - EPL/GPL/LGPL license - see repository for details)
                
                Groovy - From Apache
                (https://groovy.apache.org/ - Apache 2.0 License)
                
                LuaJava
                (https://luajava.iroiro.party/ - multiple license, see repository for details)
                
                RSyntaxTextArea
                (https://github.com/bobbylight/RSyntaxTextArea - BSD-3-Clause license - see repository for details)
                
                JSVG
                (https://github.com/weisJ/jsvg - MIT license - see repository for details)
                
                libass
                (https://github.com/libass/libass - ISC license - see repository for details)
                
                ffmpeg
                (https://ffmpeg.org/ - GNU/LGPL2.1 or with artefacts GNU/GPLv2)
                
                Artificial Intelligence by ChatGPT and GitHub Copilot has been used in this project for few elements.
                
                This software is itself licensed under GPLv3 or compatible dependencies license
                """);

        taText.setEditable(false);
        taText.setCaretPosition(0);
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
}
