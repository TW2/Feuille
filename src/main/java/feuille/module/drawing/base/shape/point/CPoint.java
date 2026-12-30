package feuille.module.drawing.base.shape.point;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

public class CPoint extends AbstractPoint {

    public CPoint(double x, double y, PointType pointType) {
        this(new Point2D.Double(x,y), pointType);
    }

    public CPoint(Point2D point, PointType pointType) {
        name = "Cubic Control Point";
        userName = "Control Point";
        this.pointType = pointType;
        realPoint = point;
        constructionPoint = point;
        realColor = Color.magenta;
        constructionColor = Color.black;
        thickness = 10f;
    }

    @Override
    public void draw(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(realColor);
        g.fill(new Ellipse2D.Double(
                realPoint.getX() - thickness / 2d,
                realPoint.getY() - thickness / 2d,
                thickness,
                thickness
        ));

        g.dispose();
    }

    @Override
    public void drawConstruction(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(constructionColor);
        g.fill(new Ellipse2D.Double(
                constructionPoint.getX() - thickness / 2d,
                constructionPoint.getY() - thickness / 2d,
                thickness,
                thickness
        ));

        g.dispose();
    }
}
