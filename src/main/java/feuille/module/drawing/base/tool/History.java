package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class History {

    private final Exchange exchange;

    private final List<AShape> shapes;

    public History(Exchange exchange) {
        this.exchange = exchange;

        shapes = new ArrayList<>();
    }

    public void add(AShape shape) {
        shapes.add(shape);
    }

    public void add(List<AShape> shapes) {
        this.shapes.addAll(shapes);
    }

    public void remove(History h) {
        getShapes().addAll(h.getShapes());
        getShapes().remove(h.getShapes().size() - 1);
    }

    public void remove(History h, int count) {
        getShapes().addAll(h.getShapes());
        getShapes().remove(h.getShapes().size() - count);
    }

    public List<AShape> getShapes() {
        return shapes;
    }

    public void draw(Graphics2D g) {
        for (AShape shape : shapes) {
            shape.draw(g);
        }
    }

    public String toAssDrawingTags(boolean useExactNumber){
        StringBuilder sb = new StringBuilder();
        for (AShape shape : shapes) {
            sb.append(shape.toAssDrawingTags(useExactNumber)).append(" ");
        }
        return sb.toString().trim();
    }

    public void parseAssDrawingTags(String tags){
        Pattern p = Pattern.compile("(?<c>[mnlbspc]*) (?<x1>\\d*.\\d*) (?<y1>\\d*.\\d*) (?<x2>\\d*.\\d*) (?<y2>\\d*.\\d*) (?<x3>\\d*.\\d*) (?<y3>\\d*.\\d*)");
        Matcher m = p.matcher(tags);

        RPoint lastPoint = new RPoint(0,0);
        SelectedTool lastTool = null;

        while(!m.find()){

            // Move (m)
            if(m.group("c").equals("m") && m.groupCount() == 4){
                lastTool = SelectedTool.MoveM;
                Move move = new Move(exchange, Move.Type.M);
                move.setStart(lastPoint);
                lastPoint = new RPoint(Double.parseDouble(m.group("x1")), Double.parseDouble(m.group("y1")));
                move.setEnd(lastPoint);
                getShapes().add(move);
            }

            // Move (n)
            if(m.group("c").equals("n") && m.groupCount() == 4){
                lastTool = SelectedTool.MoveN;
                Move move = new Move(exchange, Move.Type.N);
                move.setStart(lastPoint);
                lastPoint = new RPoint(Double.parseDouble(m.group("x1")), Double.parseDouble(m.group("y1")));
                move.setEnd(lastPoint);
                getShapes().add(move);
            }

            // Line
            if(m.group("c").equals("l") && m.groupCount() == 4){
                lastTool = SelectedTool.Line;
                Line line = new Line(exchange);
                line.setStart(lastPoint);
                lastPoint = new RPoint(Double.parseDouble(m.group("x1")), Double.parseDouble(m.group("y1")));
                line.setEnd(lastPoint);
                getShapes().add(line);
            }

            // Cubic Bézier
            if(m.group("c").equals("b") && m.groupCount() == 8){
                lastTool = SelectedTool.Cubic;
                Cubic cubic = new Cubic(exchange);
                cubic.setStart(lastPoint);
                cubic.setControlPoint1(new CPoint(Double.parseDouble(m.group("x1")), Double.parseDouble(m.group("y1"))));
                cubic.setControlPoint2(new CPoint(Double.parseDouble(m.group("x2")), Double.parseDouble(m.group("y2"))));
                lastPoint = new RPoint(Double.parseDouble(m.group("x3")), Double.parseDouble(m.group("y3")));
                cubic.setEnd(lastPoint);
                getShapes().add(cubic);
            }

            if(m.group("c").equals("s") && m.groupCount() >= 4){
                lastTool = SelectedTool.Spline;
                // TODO: Extract spline + treatment of p
            }

            // TODO: Treatment of c
        }
    }
}
