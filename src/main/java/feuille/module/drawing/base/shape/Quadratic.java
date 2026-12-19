package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.util.Loader;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.List;

public class Quadratic extends AShape {

    private final Exchange exchange;

    private RPoint start;
    private RPoint end;
    private QPoint controlPoint;
    private Color color;
    private float thickness;

    public Quadratic(Exchange exchange) {
        this.exchange = exchange;
        name = "Quadratic";
        start = null;
        end = null;
        controlPoint = null;
        color = Color.black;
        thickness = 1f;
    }

    @Override
    public String getComment() {
        return "Add quadratic bézier";
    }

    @Override
    public void draw(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        QPoint q0 = end == null ? new QPoint(start.getX(), start.getY()) : controlPoint;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new QuadCurve2D.Double(
                start.getX(), start.getY(),
                q0.getX(), q0.getY(),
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
        g.draw(new Line2D.Double(start.getX(), start.getY(), q0.getX(), q0.getY()));
        g.draw(new Line2D.Double(q0.getX(), q0.getY(), rEnd.getX(), rEnd.getY()));

        start.draw(g2d);
        q0.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        QPoint q0 = end == null ? new QPoint(start.getX(), start.getY()) : controlPoint;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new QuadCurve2D.Double(
                start.getX(), start.getY(),
                q0.getX(), q0.getY(),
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
        g.draw(new Line2D.Double(start.getX(), start.getY(), q0.getX(), q0.getY()));
        g.draw(new Line2D.Double(q0.getX(), q0.getY(), rEnd.getX(), rEnd.getY()));

        start.draw(g2d);
        q0.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        return toCubic().toAssDrawingTags(useExactNumber);
    }

    // https://fontforge.org/docs/techref/bezier.html
    public Cubic toCubic(){
        Cubic c = new Cubic(exchange);

        double c1x = start.getX() + (2d / 3d * (controlPoint.getX() - start.getX()));
        double c1y = start.getY() + (2d / 3d * (controlPoint.getY() - start.getY()));
        double c2x = end.getX() + (2d / 3d * (controlPoint.getX() - end.getX()));
        double c2y = end.getY() + (2d / 3d * (controlPoint.getY() - end.getY()));

        c.setStart(start);
        c.setEnd(end);
        c.setControlPoint1(new CPoint(c1x, c1y));
        c.setControlPoint2(new CPoint(c2x, c2y));
        c.setThickness(thickness);

        return c;
    }

    public Line toLine(){
        Line l = new Line(exchange);

        l.setStart(start);
        l.setEnd(end);
        l.setThickness(thickness);

        return l;
    }

    // TODO: use Quadratic instead of Line
    public java.util.List<Line> divide(int by){
        java.util.List<Line> lines = new ArrayList<>();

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

    // TODO: use Quadratic instead of Line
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

    public QPoint getControlPoint() {
        return controlPoint;
    }

    public void setControlPoint(QPoint controlPoint) {
        this.controlPoint = controlPoint;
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
