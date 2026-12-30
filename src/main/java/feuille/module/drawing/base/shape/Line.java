package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.point.*;
import feuille.util.Loader;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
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
        g.draw(new Line2D.Double(start.getRealPoint().getX(), start.getRealPoint().getY(), rEnd.getRealPoint().getX(), rEnd.getRealPoint().getY()));

        start.draw(g2d);
        rEnd.draw(g2d);

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        if(start == null) return;
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{1.5f, 0.5f}, 0));
        g.draw(new Line2D.Double(start.getConstructionPoint().getX(), start.getConstructionPoint().getY(), end.getConstructionPoint().getX(), end.getConstructionPoint().getY()));

        start.drawConstruction(g2d);
        end.drawConstruction(g2d);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        int midX = exchange.getCanvasPanel().getWidth() / 2;
        int midY = exchange.getCanvasPanel().getHeight() / 2;

        if(useExactNumber){
            return String.format("l %d %d", Math.round(end.getRealPoint().getX()) - midX, Math.round(end.getRealPoint().getY()) - midY);
        }else{
            return String.format("l %.03f %.03f", end.getRealPoint().getX() - midX, end.getRealPoint().getY() - midY);
        }
    }

    public Quadratic toQuadratic(){
        Quadratic q = new Quadratic(exchange);

        double qx = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) / 2d);
        double qy = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) / 2d);

        q.setStart(start);
        q.setEnd(end);
        q.setControlPoint(new QPoint(new Point2D.Double(qx, qy)));
        q.setThickness(thickness);

        return q;
    }

    public Cubic toCubic(){
        Cubic c = new Cubic(exchange);

        double c1x = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) / 3d);
        double c1y = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) / 3d);
        double c2x = start.getRealPoint().getX() + ((end.getRealPoint().getX() - start.getRealPoint().getX()) * 2d / 3d);
        double c2y = start.getRealPoint().getY() + ((end.getRealPoint().getY() - start.getRealPoint().getY()) * 2d / 3d);

        c.setStart(start);
        c.setEnd(end);
        c.setControlPoint1(new CPoint(new Point2D.Double(c1x, c1y), PointType.ControlPoint1));
        c.setControlPoint2(new CPoint(new Point2D.Double(c2x, c2y), PointType.ControlPoint2));
        c.setThickness(thickness);

        return c;
    }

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

    public Line simplify(List<Line> lines){
        Line line = new Line(exchange);

        line.setStart(lines.getFirst().getStart());
        line.setEnd(lines.getLast().getEnd());

        return line;
    }

    @Override
    public boolean hasEdition(Point mouse) {
        return start.getRealPoint().distance(mouse) <= 10
                || end.getRealPoint().distance(mouse) <= 10;
    }

    @Override
    public AbstractPoint getSelectedPoint(Point mouse) {
        AbstractPoint a = null;

        if(start.getRealPoint().distance(mouse) <= 10){
            a = start;
        }else if(end.getRealPoint().distance(mouse) <= 10){
            a = end;
        }

        return a;
    }

    @Override
    public void changeSelectedPoint(AbstractPoint selectedPoint, Point mouse) {
        switch(selectedPoint.getPointType()){
            case Start -> start = new RPoint(mouse, PointType.Start);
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
