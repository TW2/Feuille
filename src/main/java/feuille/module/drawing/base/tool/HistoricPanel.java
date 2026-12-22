package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.GeneralPath;

public class HistoricPanel extends JPanel {

    private final Exchange exchange;

    private Layer currentLayer;
    private final HistoryList historyList;

    public HistoricPanel(Exchange exchange) {
        this.exchange = exchange;
        currentLayer = null;

        historyList = new HistoryList();

        setLayout(new BorderLayout());
        add(createToolBar(), BorderLayout.NORTH);
        add(historyList, BorderLayout.CENTER);
    }

    private JToolBar createToolBar(){
        JToolBar toolBar = new JToolBar();

        JButton btnPrevious = new JButton("Previous");
        btnPrevious.addActionListener(this::btnPreviousActionPerformed);
        toolBar.add(btnPrevious);

        JButton btnNext = new JButton("Next");
        btnNext.addActionListener(this::btnNextActionPerformed);
        toolBar.add(btnNext);

        return toolBar;
    }

    public void historiesListActionPerformed(ListSelectionEvent evt) {

    }

    public void btnPreviousActionPerformed(ActionEvent evt) {

    }

    public void btnNextActionPerformed(ActionEvent evt) {

    }

    public GeneralPath getPath(Layer layer){
        if(!layer.getShapes().isEmpty()){
            GeneralPath path = new GeneralPath();

            for(AShape shape : layer.getShapes()){
                switch(shape){
                    case Move v -> path.moveTo(v.getEnd().getX(), v.getEnd().getY());
                    case Line v -> path.lineTo(v.getEnd().getX(), v.getEnd().getY());
                    case Quadratic v -> path.quadTo(v.getControlPoint().getX(), v.getControlPoint().getY(), v.getEnd().getX(), v.getEnd().getY());
                    case Cubic v -> path.curveTo(v.getControlPoint1().getX(), v.getControlPoint1().getY(), v.getControlPoint2().getX(), v.getControlPoint2().getY(), v.getEnd().getX(), v.getEnd().getY());
                    default -> { /* Nothing */ }
                }
            }

            path.closePath();

            return path;
        }

        return null;
    }

    public Layer getCurrentLayer(){
        return currentLayer;
    }

    public void setCurrentLayer(Layer currentLayer) {
        this.currentLayer = currentLayer;
    }

    public HistoryList getHistoryList() {
        return historyList;
    }
}
