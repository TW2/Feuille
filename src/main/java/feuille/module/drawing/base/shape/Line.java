package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.util.Loader;

import java.awt.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

public class Line extends AShape {

    private final Exchange exchange;

    private RPoint start;
    private RPoint end;
    private Color color;
    private float thickness;

    public Line(Exchange exchange) {
        this.exchange = exchange;
        name = "Line";
        start = null;
        end = null;
        color = Color.black;
        thickness = 1f;
    }

    @Override
    public String getComment() {
        return "Add line";
    }

    @Override
    public void draw(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new Line2D.Double(start.getX(), start.getY(), rEnd.getX(), rEnd.getY()));

        start.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        Graphics2D g = (Graphics2D) g2d.create();

        RPoint mStart = getChangedStart() == null ? start : new RPoint(getChangedStart());
        RPoint mEnd = getChangedEnd() == null ? rEnd : new RPoint(getChangedEnd());

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{1.5f, 0.5f}, 0));
        g.draw(new Line2D.Double(mStart.getX(), mStart.getY(), mEnd.getX(), mEnd.getY()));

        mStart.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        int midX = exchange.getCanvasPanel().getWidth() / 2;
        int midY = exchange.getCanvasPanel().getHeight() / 2;

        if(useExactNumber){
            return String.format("l %d %d", Math.round(end.getX()) - midX, Math.round(end.getY()) - midY);
        }else{
            return String.format("l %.03f %.03f", end.getX() - midX, end.getY() - midY);
        }
    }

    public Quadratic toQuadratic(){
        Quadratic q = new Quadratic(exchange);

        double qx = start.getX() + ((end.getX() - start.getX()) / 2d);
        double qy = start.getY() + ((end.getY() - start.getY()) / 2d);

        q.setStart(start);
        q.setEnd(end);
        q.setControlPoint(new QPoint(qx, qy));
        q.setThickness(thickness);

        return q;
    }

    public Cubic toCubic(){
        Cubic c = new Cubic(exchange);

        double c1x = start.getX() + ((end.getX() - start.getX()) / 3d);
        double c1y = start.getY() + ((end.getY() - start.getY()) / 3d);
        double c2x = start.getX() + ((end.getX() - start.getX()) * 2d / 3d);
        double c2y = start.getY() + ((end.getY() - start.getY()) * 2d / 3d);

        c.setStart(start);
        c.setEnd(end);
        c.setControlPoint1(new CPoint(c1x, c1y));
        c.setControlPoint2(new CPoint(c2x, c2y));
        c.setThickness(thickness);

        return c;
    }

    public List<Line> divide(int by){
        List<Line> lines = new ArrayList<>();

        if(by > 0){
            double rStartX, rStartY, rEndX = 0, rEndY = 0;
            for(int i=0; i<by; i++){
                Line line = new Line(exchange);
                rStartX = i == 0 ? start.getX() : rEndX;
                rStartY = i == 0 ? start.getY() : rEndY;
                rEndX = start.getX() + ((end.getX() - start.getX()) * (i+1) / by);
                rEndY = start.getY() + ((end.getY() - start.getY()) * (i+1) / by);
                line.setStart(new RPoint(rStartX, rStartY));
                line.setEnd(new RPoint(rEndX, rEndY));
                lines.add(line);
            }
        }else{
            Loader.dialogErr("Cannot divide by 0!");
            return null;
        }

        return lines;
    }

    public Line simplify(List<Line> lines){
        Line line = new Line(exchange);

        line.setStart(lines.getFirst().getStart());
        line.setEnd(lines.getLast().getEnd());

        return line;
    }

    public RPoint getStart() {
        return start;
    }

    public void setStart(RPoint start) {
        this.start = start;
    }

    public RPoint getEnd() {
        return end;
    }

    public void setEnd(RPoint end) {
        this.end = end;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public float getThickness() {
        return thickness;
    }

    public void setThickness(float thickness) {
        this.thickness = thickness;
    }
}
