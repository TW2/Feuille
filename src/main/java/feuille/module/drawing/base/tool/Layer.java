package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Layer {

    private final Exchange exchange;

    private final List<AShape> shapes;
    private final List<MemoryPoint> points;
    private int index; // Marche de concert avec MemoryPoint
    private boolean visible;
    private boolean frozen;

    public Layer(Exchange exchange) {
        this.exchange = exchange;

        shapes = new ArrayList<>();
        points = new ArrayList<>();
        index = -1;

        visible = true;
        frozen = false;
    }

    public void add(AShape shape) {
        shapes.add(shape);

        switch(shape){
            case Move v -> {
                points.add(new MemoryPoint(MemoryPoint.Type.Start, shape, ++index, v.getStart().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.End, shape, ++index, v.getEnd().getPoint2D()));
            }
            case Line v -> {
                points.add(new MemoryPoint(MemoryPoint.Type.Start, shape, ++index, v.getStart().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.End, shape, ++index, v.getEnd().getPoint2D()));
            }
            case Quadratic v -> {
                points.add(new MemoryPoint(MemoryPoint.Type.Start, shape, ++index, v.getStart().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.CP0, shape, ++index, v.getControlPoint().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.End, shape, ++index, v.getEnd().getPoint2D()));
            }
            case Cubic v -> {
                points.add(new MemoryPoint(MemoryPoint.Type.Start, shape, ++index, v.getStart().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.CP1, shape, ++index, v.getControlPoint1().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.CP2, shape, ++index, v.getControlPoint2().getPoint2D()));
                points.add(new MemoryPoint(MemoryPoint.Type.End, shape, ++index, v.getEnd().getPoint2D()));
            }
            case Spline v -> {
                // TODO
            }
            default -> { /* Nothing */ }
        }
    }

    public void remove(AShape shape) {
        int count = 0;
        switch(shape){
            case Move v -> count = 2;
            case Line v -> count = 2;
            case Quadratic v -> count = 3;
            case Cubic v -> count = 4;
            default -> { /* Nothing here, TODO Spline */ }
        }

        int counter = 0;
        for(int i=points.size()-1; i>=0; i--) {
            MemoryPoint point = points.get(i);
            if(point.getPointOf().hashCode() == shape.hashCode() && counter < count){
                points.remove(point);
                counter++;
            }
        }

        shapes.remove(shape);
    }

    public List<AShape> getShapes() {
        return shapes;
    }

    public List<MemoryPoint> getPoints() {
        return points;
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

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

}
