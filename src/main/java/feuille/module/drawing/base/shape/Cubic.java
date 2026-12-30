package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.point.*;
import feuille.util.Loader;

import java.awt.*;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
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
        CPoint c1 = end == null ? new CPoint(start.getRealPoint().getX(), start.getRealPoint().getY(), PointType.ControlPoint1) : controlPoint1;
        CPoint c2 = end == null ? new CPoint(start.getRealPoint().getX(), start.getRealPoint().getY(), PointType.ControlPoint2) : controlPoint2;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new CubicCurve2D.Double(
                start.getRealPoint().getX(), start.getRealPoint().getY(),
                c1.getRealPoint().getX(), c1.getRealPoint().getY(),
                c2.getRealPoint().getX(), c2.getRealPoint().getY(),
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
        g.draw(new Line2D.Double(start.getRealPoint().getX(), start.getRealPoint().getY(), c1.getRealPoint().getX(), c1.getRealPoint().getY()));
        g.draw(new Line2D.Double(c1.getRealPoint().getX(), c1.getRealPoint().getY(), c2.getRealPoint().getX(), c2.getRealPoint().getY()));
        g.draw(new Line2D.Double(c2.getRealPoint().getX(), c2.getRealPoint().getY(), rEnd.getRealPoint().getX(), rEnd.getRealPoint().getY()));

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
        CPoint c1 = end == null ? new CPoint(start.getConstructionPoint().getX(), start.getConstructionPoint().getY(), PointType.ControlPoint1) : controlPoint1;
        CPoint c2 = end == null ? new CPoint(start.getConstructionPoint().getX(), start.getConstructionPoint().getY(), PointType.ControlPoint2) : controlPoint2;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        g.draw(new CubicCurve2D.Double(
                start.getConstructionPoint().getX(), start.getConstructionPoint().getY(),
                c1.getConstructionPoint().getX(), c1.getConstructionPoint().getY(),
                c2.getConstructionPoint().getX(), c2.getConstructionPoint().getY(),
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
        g.draw(new Line2D.Double(start.getConstructionPoint().getX(), start.getConstructionPoint().getY(), c1.getConstructionPoint().getX(), c1.getConstructionPoint().getY()));
        g.draw(new Line2D.Double(c1.getConstructionPoint().getX(), c1.getConstructionPoint().getY(), c2.getConstructionPoint().getX(), c2.getConstructionPoint().getY()));
        g.draw(new Line2D.Double(c2.getConstructionPoint().getX(), c2.getConstructionPoint().getY(), rEnd.getConstructionPoint().getX(), rEnd.getConstructionPoint().getY()));

        start.drawConstruction(g2d);
        c1.drawConstruction(g2d);
        c2.drawConstruction(g2d);
        rEnd.drawConstruction(g2d);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        int midX = exchange.getCanvasPanel().getWidth() / 2;
        int midY = exchange.getCanvasPanel().getHeight() / 2;

        if(useExactNumber) {
            return String.format("b %d %d, %d %d %d %d",
                    Math.round(controlPoint1.getRealPoint().getX()) - midX, Math.round(controlPoint1.getRealPoint().getY()) - midY,
                    Math.round(controlPoint2.getRealPoint().getX()) - midX, Math.round(controlPoint2.getRealPoint().getY()) - midY,
                    Math.round(end.getRealPoint().getX()) - midX, Math.round(end.getRealPoint().getY()) - midY);
        }else{
            return String.format("b %.03f %.03f, %.03f %.03f %.03f %.03f",
                    controlPoint1.getRealPoint().getX() - midX, controlPoint1.getRealPoint().getY() - midY,
                    controlPoint2.getRealPoint().getX() - midX, controlPoint2.getRealPoint().getY() - midY,
                    end.getRealPoint().getX() - midX, end.getRealPoint().getY() - midY);
        }
    }

    // https://fontforge.org/docs/techref/bezier.html
    public Quadratic toQuadratic(){
        Quadratic q = new Quadratic(exchange);

        double qx = start.getRealPoint().getX() + (3d / 2d * (controlPoint1.getRealPoint().getX() - start.getRealPoint().getX()));
        double qy = start.getRealPoint().getY() + (3d / 2d * (controlPoint1.getRealPoint().getY() - start.getRealPoint().getY()));

        q.setStart(start);
        q.setEnd(end);
        q.setControlPoint(new QPoint(new Point2D.Double(qx, qy)));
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

    // TODO: use Cubic instead of Line
    public Line simplify(List<Line> lines){
        Line line = new Line(exchange);

        line.setStart(lines.getFirst().getStart());
        line.setEnd(lines.getLast().getEnd());

        return line;
    }

    public void initControlPoints(){
        double x1 = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) / 3);
        double y1 = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) / 3);
        double x2 = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) * 2 / 3);
        double y2 = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) * 2 / 3);
        setControlPoint1(new CPoint(x1, y1, PointType.ControlPoint1));
        setControlPoint2(new CPoint(x2, y2, PointType.ControlPoint2));
    }

    @Override
    public boolean hasEdition(Point mouse) {
        return start.getRealPoint().distance(mouse) <= 10
                || controlPoint1.getRealPoint().distance(mouse) <= 10
                || controlPoint2.getRealPoint().distance(mouse) <= 10
                || end.getRealPoint().distance(mouse) <= 10;
    }

    @Override
    public AbstractPoint getSelectedPoint(Point mouse) {
        AbstractPoint a = null;

        if(start.getRealPoint().distance(mouse) <= 10){
            a = start;
        }else if(controlPoint1.getRealPoint().distance(mouse) <= 10){
            a = controlPoint1;
        }else if(controlPoint2.getRealPoint().distance(mouse) <= 10){
            a = controlPoint2;
        }else if(end.getRealPoint().distance(mouse) <= 10){
            a = end;
        }

        return a;
    }

    @Override
    public void changeSelectedPoint(AbstractPoint selectedPoint, Point mouse) {
        switch(selectedPoint.getPointType()){
            case Start -> start = new RPoint(mouse, PointType.Start);
            case ControlPoint1 -> controlPoint1 = new CPoint(mouse, PointType.ControlPoint1);
            case ControlPoint2 -> controlPoint2 = new CPoint(mouse, PointType.ControlPoint2);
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
