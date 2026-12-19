package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;
import feuille.renderer.HistoryRenderer;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class HistoricPanel extends JPanel {

    private final Exchange exchange;

    private final List<History> histories;
    private int counter;

    private final DefaultListModel<History> model;
    private final JList<History> historiesList;

    public HistoricPanel(Exchange exchange) {
        this.exchange = exchange;

        histories = new ArrayList<>();
        counter = 0;

        model = new DefaultListModel<>();
        historiesList = new JList<>(model);
        historiesList.setCellRenderer(new HistoryRenderer());
        historiesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        historiesList.addListSelectionListener(this::historiesListActionPerformed);

        JScrollPane scrollPane = new JScrollPane(historiesList);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        setLayout(new BorderLayout());
        add(createToolBar(), BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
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

    public void updateHistories(){
        model.removeAllElements();
        for(History h : histories){
            model.addElement(h);
        }
    }

    public void historiesListActionPerformed(ListSelectionEvent evt) {

    }

    public void btnPreviousActionPerformed(ActionEvent evt) {
        counter--;
        if(counter < 0){
            counter = 0;
        }
    }

    public void btnNextActionPerformed(ActionEvent evt) {
        counter++;
        if(counter > histories.size()){
            counter = histories.size();
        }
    }

    public GeneralPath getPath(){
        GeneralPath path = new GeneralPath();

        if(!histories.isEmpty()){
            History last = histories.getLast();
//            if(exchange.getCanvasPanel().isEditMode()){
//                for(AShape shape : last.getShapes()){
//                    switch(shape){
//                        case Move v -> {
//                            Point2D end = v.getChangedEnd() == null ? new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()) : v.getChangedEnd();
//                            path.moveTo(end.getX(), end.getY());
//                        }
//                        case Line v -> {
//                            Point2D end = v.getChangedEnd() == null ? new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()) : v.getChangedEnd();
//                            path.lineTo(end.getX(), end.getY());
//                        }
//                        case Quadratic v ->{
//                            Point2D cp = v.getChangedControlPoint() == null ? new Point2D.Double(v.getControlPoint().getX(), v.getControlPoint().getY()) : v.getChangedControlPoint();
//                            Point2D end = v.getChangedEnd() == null ? new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()) : v.getChangedEnd();
//                            path.quadTo(cp.getX(), cp.getY(), end.getX(), end.getY());
//                        }
//                        case Cubic v ->{
//                            Point2D cp1 = v.getChangedControlPoint1() == null ? new Point2D.Double(v.getControlPoint1().getX(), v.getControlPoint1().getY()) : v.getChangedControlPoint1();
//                            Point2D cp2 = v.getChangedControlPoint2() == null ? new Point2D.Double(v.getControlPoint2().getX(), v.getControlPoint2().getY()) : v.getChangedControlPoint2();
//                            Point2D end = v.getChangedEnd() == null ? new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()) : v.getChangedEnd();
//                            path.curveTo(cp1.getX(), cp1.getY(), cp2.getX(), cp2.getY(), end.getX(), end.getY());
//                        }
//                        default -> { /* Nothing */ }
//                    }
//                }
//            }else{
                for(AShape shape : last.getShapes()){
                    switch(shape){
                        case Move v -> path.moveTo(v.getEnd().getX(), v.getEnd().getY());
                        case Line v -> path.lineTo(v.getEnd().getX(), v.getEnd().getY());
                        case Quadratic v -> path.quadTo(v.getControlPoint().getX(), v.getControlPoint().getY(), v.getEnd().getX(), v.getEnd().getY());
                        case Cubic v -> path.curveTo(v.getControlPoint1().getX(), v.getControlPoint1().getY(), v.getControlPoint2().getX(), v.getControlPoint2().getY(), v.getEnd().getX(), v.getEnd().getY());
                        default -> { /* Nothing */ }
                    }
               // }
            }
            path.closePath();
        }

        return path;
    }

    public List<History> getHistories() {
        return histories;
    }

    public int getCounter() {
        return counter;
    }

    public void setCounter(int counter) {
        this.counter = counter;
    }

}
