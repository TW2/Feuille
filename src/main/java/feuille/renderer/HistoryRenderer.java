package feuille.renderer;

import feuille.module.drawing.base.tool.History;
import feuille.util.DrawColor;

import javax.swing.*;
import java.awt.*;

public class HistoryRenderer extends DefaultListCellRenderer {

    public HistoryRenderer() {

    }

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

        if(value instanceof History history) {
            if(index < history.getShapes().size()){
                setText(history.getShapes().get(index).getComment());
            }else{
                setText(history.toString());
            }

            if(isSelected) {
                setBackground(DrawColor.olive.getColor(0.37f));
            }else{
                setBackground(list.getBackground());
            }
        }

        return this;
    }
}
