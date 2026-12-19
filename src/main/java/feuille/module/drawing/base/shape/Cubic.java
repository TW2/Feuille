package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.util.Loader;

import java.awt.*;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

public class Cubic extends AShape {

    private final Exchange exchange;

    private RPoint start;
    private RPoint end;
    private CPoint controlPoint1;
    private CPoint controlPoint2;
    private Color color;
    private float thickness;

    public Cubic(Exchange exchange) {
        this.exchange = exchange;
        name = "Cubic";
        start = null;
        end = null;
        controlPoint1 = null;
        controlPoint2 = null;
        color = Color.black;
        thickness = 1f;
    }

    @Override
    public String getComment() {
        return "Add cubic bézier";
    }

    @Override
    public void draw(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        CPoint c1 = end == null ? new CPoint(start.getX(), start.getY()) : controlPoint1;
        CPoint c2 = end == null ? new CPoint(start.getX(), start.getY()) : controlPoint2;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new CubicCurve2D.Double(
                start.getX(), start.getY(),
                c1.getX(), c1.getY(),
                c2.getX(), c2.getY(),
                rEnd.getX(), rEnd.getY()
        ));

        g.setStroke(new BasicStroke(
                thickness,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1f,
                new float[]{1.5f, 0.5f},
                0f
        ));
        g.draw(new Line2D.Double(start.getX(), start.getY(), c1.getX(), c1.getY()));
        g.draw(new Line2D.Double(c1.getX(), c1.getY(), c2.getX(), c2.getY()));
        g.draw(new Line2D.Double(c2.getX(), c2.getY(), rEnd.getX(), rEnd.getY()));

        start.draw(g2d);
        c1.draw(g2d);
        c2.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        CPoint c1 = end == null ? new CPoint(start.getX(), start.getY()) : controlPoint1;
        CPoint c2 = end == null ? new CPoint(start.getX(), start.getY()) : controlPoint2;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new CubicCurve2D.Double(
                start.getX(), start.getY(),
                c1.getX(), c1.getY(),
                c2.getX(), c2.getY(),
                rEnd.getX(), rEnd.getY()
        ));

        g.setStroke(new BasicStroke(
                thickness,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1f,
                new float[]{1.5f, 0.5f},
                0f
        ));
        g.draw(new Line2D.Double(start.getX(), start.getY(), c1.getX(), c1.getY()));
        g.draw(new Line2D.Double(c1.getX(), c1.getY(), c2.getX(), c2.getY()));
        g.draw(new Line2D.Double(c2.getX(), c2.getY(), rEnd.getX(), rEnd.getY()));

        start.draw(g2d);
        c1.draw(g2d);
        c2.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        int midX = exchange.getCanvasPanel().getWidth() / 2;
        int midY = exchange.getCanvasPanel().getHeight() / 2;

        if(useExactNumber) {
            return String.format("b %d %d, %d %d %d %d",
                    Math.round(controlPoint1.getX()) - midX, Math.round(controlPoint1.getY()) - midY,
                    Math.round(controlPoint2.getX()) - midX, Math.round(controlPoint2.getY()) - midY,
                    Math.round(end.getX()) - midX, Math.round(end.getY()) - midY);
        }else{
            return String.format("b %.03f %.03f, %.03f %.03f %.03f %.03f",
                    controlPoint1.getX() - midX, controlPoint1.getY() - midY,
                    controlPoint2.getX() - midX, controlPoint2.getY() - midY,
                    end.getX() - midX, end.getY() - midY);
        }
    }

    // https://fontforge.org/docs/techref/bezier.html
    public Quadratic toQuadratic(){
        Quadratic q = new Quadratic(exchange);

        double qx = start.getX() + (3d / 2d * (controlPoint1.getX() - start.getX()));
        double qy = start.getY() + (3d / 2d * (controlPoint1.getY() - start.getY()));

        q.setStart(start);
        q.setEnd(end);
        q.setControlPoint(new QPoint(qx, qy));
        q.setThickness(thickness);

        return q;
    }

    public Line toLine(){
        Line l = new Line(exchange);

        l.setStart(start);
        l.setEnd(end);
        l.setThickness(thickness);

        return l;
    }

    // TODO: use Cubic instead of Line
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

    // TODO: use Cubic instead of Line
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

    public CPoint getControlPoint1() {
        return controlPoint1;
    }

    public void setControlPoint1(CPoint controlPoint1) {
        this.controlPoint1 = controlPoint1;
    }

    public CPoint getControlPoint2() {
        return controlPoint2;
    }

    public void setControlPoint2(CPoint controlPoint2) {
        this.controlPoint2 = controlPoint2;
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
