package feuille.component;

import javax.swing.*;
import javax.swing.text.Style;
import java.awt.*;

public class XfxMethod extends JComponent {

    private final Style myStyle;

    public XfxMethod(Style myStyle, ImageIcon icon, String text){
        this.myStyle = myStyle;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        JLabel lblIcon = new JLabel(icon);
        JLabel lblText = new JLabel(text);
        add(lblIcon);
        add(lblText);

        setPreferredSize(new Dimension(270, 22));
        setMaximumSize((new Dimension(270, 22)));
    }

    public Style getMyStyle() {
        return myStyle;
    }
}
