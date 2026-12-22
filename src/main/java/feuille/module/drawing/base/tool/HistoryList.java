package feuille.module.drawing.base.tool;

import javax.swing.*;
import java.awt.*;

public class HistoryList extends JPanel {

    public HistoryList() {
        setDoubleBuffered(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        //----------------------------------------------------------

        g2d.setColor(UIManager.getColor("List.background"));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        //----------------------------------------------------------
        g2d.dispose();
    }
}
