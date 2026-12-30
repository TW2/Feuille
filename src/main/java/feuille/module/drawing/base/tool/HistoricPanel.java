package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;
import feuille.module.drawing.base.shape.screw.Layer;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.ActionEvent;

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

    public HistoryList getHistoryList() {
        return historyList;
    }
}
