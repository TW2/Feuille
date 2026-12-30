package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.point.AbstractPoint;
import feuille.module.drawing.base.shape.point.CPoint;
import feuille.module.drawing.base.shape.point.PointType;
import feuille.module.drawing.base.shape.point.RPoint;
import feuille.module.drawing.base.shape.spline.BSplineCurve;
import feuille.module.drawing.base.shape.spline.BezierCurve;

import java.awt.*;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class Spline extends AShape {

    private final Exchange exchange;

    private final List<CPoint> points;
    private CPoint inChange;
    private RPoint start;
    private RPoint end;
    private BSplineCurve bsc;
    private Color color;
    private float thickness;

    public Spline(Exchange exchange){
        this.exchange = exchange;
        name = "Spline";
        this.points = new ArrayList<>();
        inChange = null;
        start = null;
        end = null;
        bsc = null;
        color = Color.black;
        thickness = 1f;
    }

    @Override
    public String getComment() {
        return "Add spline";
    }

    @Override
    public void draw(Graphics2D g2d) {
        if(bsc == null) return;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        for(BezierCurve bc : bsc.extractAllBezierCurves()){
            List<Point2D> p = bc.getControlPoints();
            g2d.draw(new CubicCurve2D.Double(
                    p.getFirst().getX(), p.getFirst().getY(),
                    p.get(1).getX(), p.get(1).getY(),
                    p.get(2).getX(), p.get(2).getY(),
                    p.get(3).getX(), p.get(3).getY()
            ));

            g.setStroke(new BasicStroke(
                    thickness,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND,
                    1f,
                    new float[]{1.5f, 0.5f},
                    0f
            ));
            g.draw(new Line2D.Double(p.getFirst().getX(), p.getFirst().getY(), p.get(1).getX(), p.get(1).getY()));
            g.draw(new Line2D.Double(p.get(1).getX(), p.get(1).getY(), p.get(2).getX(), p.get(2).getY()));
            g.draw(new Line2D.Double(p.get(2).getX(), p.get(2).getY(), p.get(3).getX(), p.get(3).getY()));
        }

        for(CPoint p : points){
            p.draw(g);
        }

        start.draw(g);
        end.draw(g);

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        if(bsc == null) return;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setColor(color);
        g.setStroke(new BasicStroke(thickness));
        for(BezierCurve bc : bsc.extractAllBezierCurves()){
            List<Point2D> p = bc.getControlPoints();
            g2d.draw(new CubicCurve2D.Double(
                    p.getFirst().getX(), p.getFirst().getY(),
                    p.get(1).getX(), p.get(1).getY(),
                    p.get(2).getX(), p.get(2).getY(),
                    p.get(3).getX(), p.get(3).getY()
            ));

            g.setStroke(new BasicStroke(
                    thickness,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND,
                    1f,
                    new float[]{1.5f, 0.5f},
                    0f
            ));
            g.draw(new Line2D.Double(p.getFirst().getX(), p.getFirst().getY(), p.get(1).getX(), p.get(1).getY()));
            g.draw(new Line2D.Double(p.get(1).getX(), p.get(1).getY(), p.get(2).getX(), p.get(2).getY()));
            g.draw(new Line2D.Double(p.get(2).getX(), p.get(2).getY(), p.get(3).getX(), p.get(3).getY()));
        }

        for(CPoint p : points){
            p.draw(g);
        }

        start.draw(g);
        end.draw(g);

        g.dispose();
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        StringBuilder sb = new StringBuilder("s ");

        int midX = exchange.getCanvasPanel().getWidth() / 2;
        int midY = exchange.getCanvasPanel().getHeight() / 2;

        for(CPoint point : points){
            if(useExactNumber){
                sb.append(String.format("%d %d ", Math.round(point.getRealPoint().getX()) - midX, Math.round(point.getRealPoint().getY()) - midY));
            }else{
                sb.append(String.format("%.03f %.03f ", point.getRealPoint().getX() - midX, point.getRealPoint().getY() - midY));
            }
        }

        return sb.toString().trim();
    }

    public List<CPoint> getPoints() {
        return points;
    }

    private void updateShape(){
        bsc = new BSplineCurve(new Point2D.Double(points.getFirst().getRealPoint().getX(), points.getFirst().getRealPoint().getY()));
        for(int i = 1; i < points.size(); i++){
            bsc.addControlPoint(new Point2D.Double(points.get(i).getRealPoint().getX(), points.get(i).getRealPoint().getY()));
        }
        start = new RPoint(points.getFirst().getRealPoint().getX(), points.getFirst().getRealPoint().getY(), PointType.ControlPointX);
        end = new RPoint(points.getLast().getRealPoint().getX(), points.getLast().getRealPoint().getY(), PointType.ControlPointX);
    }

    public void addPoint(double x, double y){
        points.add(new CPoint(new Point2D.Double(x, y), PointType.ControlPointX));
        updateShape();
    }

    public void removePoint(CPoint point){
        points.remove(point);
        updateShape();
    }

    public void removeLastPoint(){
        points.removeLast();
        updateShape();
    }

    public void removeAllPoints(){
        points.clear();
        bsc = null;
        start = null;
        end = null;
    }

    @Override
    public boolean hasEdition(Point mouse) {
        for(CPoint point : points){
            if(point.getRealPoint().distance(mouse) <= 10){
                return true;
            }
        }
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
        }else{
            for (CPoint point : points) {
                if (point.getRealPoint().distance(mouse) <= 10) {
                    a = point;
                    inChange = (CPoint)a;
                    break;
                }
            }
        }

        return a;
    }

    @Override
    public void changeSelectedPoint(AbstractPoint selectedPoint, Point mouse) {
        switch(selectedPoint.getPointType()){
            case Start -> start = new RPoint(mouse, PointType.Start);
            case End -> end = new RPoint(mouse, PointType.End);
            default -> {
                if(inChange != null){
                    inChange = new CPoint(mouse, PointType.ControlPointX);
                }
            }
        }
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

    public BSplineCurve getBSplineCurve() {
        return bsc;
    }
}
