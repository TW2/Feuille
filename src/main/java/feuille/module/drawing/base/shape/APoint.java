package feuille.module.drawing.base.shape;

import java.awt.*;
import java.awt.geom.Point2D;

public abstract class APoint extends AShape {

    protected Point2D point;
    protected Point2D pointForEditMode;
    protected double thickness;
    protected Color color;
    protected Color colorForEditMode;

    public APoint(Point2D point) {
        name = "Abstract Point";
        this.point = point;
        pointForEditMode = null;
        thickness = 10d;
        color = Color.black;
        colorForEditMode = Color.red;
    }

    public APoint(double x, double y) {
        this(new Point2D.Double(x,y));
    }

    public double getX() {
        return point.getX();
    }

    public void setX(double x) {
        point.setLocation(x, point.getY());
    }

    public double getY() {
        return point.getY();
    }

    public void setY(double y) {
        point.setLocation(point.getX(), y);
    }

    public Point2D getPoint2D() {
        return point;
    }

    public void setPoint2D(Point2D point) {
        this.point = point;
    }

    public Point2D getPointForEditMode() {
        return pointForEditMode;
    }

    public void setPointForEditMode(Point2D pointForEditMode) {
        this.pointForEditMode = pointForEditMode;
    }

    public double getThickness() {
        return thickness;
    }

    public void setThickness(double thickness) {
        this.thickness = thickness;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        return "";
    }
}
