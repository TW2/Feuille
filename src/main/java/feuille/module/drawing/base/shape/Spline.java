package feuille.module.drawing.base.shape;

import feuille.io.Exchange;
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
    private RPoint start;
    private RPoint end;
    private BSplineCurve bsc;
    private Color color;
    private float thickness;

    public Spline(Exchange exchange){
        this.exchange = exchange;
        name = "Spline";
        this.points = new ArrayList<>();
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
                sb.append(String.format("%d %d ", Math.round(point.getX()) - midX, Math.round(point.getY()) - midY));
            }else{
                sb.append(String.format("%.03f %.03f ", point.getX() - midX, point.getY() - midY));
            }
        }

        return sb.toString().trim();
    }

    public List<CPoint> getPoints() {
        return points;
    }

    private void updateShape(){
        bsc = new BSplineCurve(new Point2D.Double(points.getFirst().getX(), points.getFirst().getY()));
        for(int i = 1; i < points.size(); i++){
            bsc.addControlPoint(new Point2D.Double(points.get(i).getX(), points.get(i).getY()));
        }
        start = new RPoint(points.getFirst().getX(), points.getFirst().getY());
        end = new RPoint(points.getLast().getX(), points.getLast().getY());
    }

    public void addPoint(double x, double y){
        points.add(new CPoint(x, y));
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
