package feuille.module.drawing.base.shape;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

public class QPoint extends APoint {

    public QPoint(double x, double y) {
        this(new Point2D.Double(x,y));
    }

    public QPoint(Point2D point) {
        super(point);
        name = "Quadratic Control Point";
        color = Color.red;
    }

    @Override
    public String getComment() {
        return "Add quadratic control point";
    }

    @Override
    public void draw(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(color);
        g.fill(new Ellipse2D.Double(
                point.getX() - thickness / 2d,
                point.getY() - thickness / 2d,
                thickness,
                thickness
        ));

        g.dispose();
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        Point2D p = pointForEditMode == null ? point : pointForEditMode;

        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(colorForEditMode);
        g.fill(new Ellipse2D.Double(
                p.getX() - thickness / 2d,
                p.getY() - thickness / 2d,
                thickness,
                thickness
        ));

        g.dispose();
    }
}
