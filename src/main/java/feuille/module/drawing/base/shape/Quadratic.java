package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.point.*;
import feuille.util.Loader;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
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
        QPoint q0 = end == null ? new QPoint(start.getRealPoint().getX(), start.getRealPoint().getY()) : controlPoint;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new QuadCurve2D.Double(
                start.getRealPoint().getX(), start.getRealPoint().getY(),
                q0.getRealPoint().getX(), q0.getRealPoint().getY(),
                rEnd.getRealPoint().getX(), rEnd.getRealPoint().getY()
        ));

        g.setStroke(new BasicStroke(
                thickness,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1f,
                new float[]{1.5f, 0.5f},
                0f
        ));
        g.draw(new Line2D.Double(start.getRealPoint().getX(), start.getRealPoint().getY(), q0.getRealPoint().getX(), q0.getRealPoint().getY()));
        g.draw(new Line2D.Double(q0.getRealPoint().getX(), q0.getRealPoint().getY(), rEnd.getRealPoint().getX(), rEnd.getRealPoint().getY()));

        start.draw(g2d);
        q0.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        if(start == null) return;
        RPoint rEnd = end == null ? start : end;
        QPoint q0 = end == null ? new QPoint(start.getConstructionPoint().getX(), start.getConstructionPoint().getY()) : controlPoint;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new QuadCurve2D.Double(
                start.getConstructionPoint().getX(), start.getConstructionPoint().getY(),
                q0.getConstructionPoint().getX(), q0.getConstructionPoint().getY(),
                rEnd.getConstructionPoint().getX(), rEnd.getConstructionPoint().getY()
        ));

        g.setStroke(new BasicStroke(
                thickness,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1f,
                new float[]{1.5f, 0.5f},
                0f
        ));
        g.draw(new Line2D.Double(start.getConstructionPoint().getX(), start.getConstructionPoint().getY(), q0.getConstructionPoint().getX(), q0.getConstructionPoint().getY()));
        g.draw(new Line2D.Double(q0.getConstructionPoint().getX(), q0.getConstructionPoint().getY(), rEnd.getConstructionPoint().getX(), rEnd.getConstructionPoint().getY()));

        start.drawConstruction(g2d);
        q0.drawConstruction(g2d);
        rEnd.drawConstruction(g2d);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        return toCubic().toAssDrawingTags(useExactNumber);
    }

    // https://fontforge.org/docs/techref/bezier.html
    public Cubic toCubic(){
        Cubic c = new Cubic(exchange);

        double c1x = start.getRealPoint().getX() + (2d / 3d * (controlPoint.getRealPoint().getX() - start.getRealPoint().getX()));
        double c1y = start.getRealPoint().getY() + (2d / 3d * (controlPoint.getRealPoint().getY() - start.getRealPoint().getY()));
        double c2x = end.getRealPoint().getX() + (2d / 3d * (controlPoint.getRealPoint().getX() - end.getRealPoint().getX()));
        double c2y = end.getRealPoint().getY() + (2d / 3d * (controlPoint.getRealPoint().getY() - end.getRealPoint().getY()));

        c.setStart(start);
        c.setEnd(end);
        c.setControlPoint1(new CPoint(new Point2D.Double(c1x, c1y), PointType.ControlPoint1));
        c.setControlPoint2(new CPoint(new Point2D.Double(c2x, c2y), PointType.ControlPoint2));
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
                rStartX = i == 0 ? start.getRealPoint().getX() : rEndX;
                rStartY = i == 0 ? start.getRealPoint().getY() : rEndY;
                rEndX = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) * (i+1) / by);
                rEndY = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) * (i+1) / by);
                line.setStart(new RPoint(new Point2D.Double(rStartX, rStartY), PointType.Start));
                line.setEnd(new RPoint(new Point2D.Double(rEndX, rEndY), PointType.End));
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

    public void initControlPoint(){
        double x = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) / 2);
        double y = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) / 2);
        setControlPoint(new QPoint(x, y));
    }

    @Override
    public boolean hasEdition(Point mouse) {
        return start.getRealPoint().distance(mouse) <= 10
                || controlPoint.getRealPoint().distance(mouse) <= 10
                || end.getRealPoint().distance(mouse) <= 10;
    }

    @Override
    public AbstractPoint getSelectedPoint(Point mouse) {
        AbstractPoint a = null;

        if(start.getRealPoint().distance(mouse) <= 10){
            a = start;
        }else if(controlPoint.getRealPoint().distance(mouse) <= 10){
            a = controlPoint;
        }else if(end.getRealPoint().distance(mouse) <= 10){
            a = end;
        }

        return a;
    }

    @Override
    public void changeSelectedPoint(AbstractPoint selectedPoint, Point mouse) {
        switch(selectedPoint.getPointType()){
            case Start -> start = new RPoint(mouse, PointType.Start);
            case ControlPoint0 -> controlPoint = new QPoint(mouse);
            case End -> end = new RPoint(mouse, PointType.End);
        }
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
