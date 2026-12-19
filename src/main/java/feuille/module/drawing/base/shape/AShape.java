package feuille.module.drawing.base.shape;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public abstract class AShape implements IShape {

    protected String name;

    protected double scale = 1d;
    protected Point2D shiftPos = new Point2D.Double();
    protected Point2D centerPos = new Point2D.Double();


    protected Point2D changedStart = null;
    protected Point2D changedEnd = null;
    protected Point2D changedControlPoint = null;
    protected Point2D changedControlPoint1 = null;
    protected Point2D changedControlPoint2 = null;

    public AShape(){
        name = "Unknown shape";
    }

    @Override
    public String getName() {
        return name;
    }

    public static boolean isSame(Point2D cursor, Point2D p, double errorThreshold){
        Rectangle2D searchArea = new Rectangle2D.Double(
                p.getX() - errorThreshold,
                p.getY() - errorThreshold,
                errorThreshold * 2,
                errorThreshold * 2
        );
        return searchArea.contains(cursor);
    }

    public void updateSettings(double scale, Point2D shiftPos, Point2D centerPos){
        this.scale = scale;
        this.shiftPos = shiftPos;
        this.centerPos = centerPos;
    }

    public Point2D getChangedStart() {
        return changedStart;
    }

    public void setChangedStart(Point2D changedStart) {
        this.changedStart = changedStart;
    }

    public Point2D getChangedEnd() {
        return changedEnd;
    }

    public void setChangedEnd(Point2D changedEnd) {
        this.changedEnd = changedEnd;
    }

    public Point2D getChangedControlPoint() {
        return changedControlPoint;
    }

    public void setChangedControlPoint(Point2D changedControlPoint) {
        this.changedControlPoint = changedControlPoint;
    }

    public Point2D getChangedControlPoint1() {
        return changedControlPoint1;
    }

    public void setChangedControlPoint1(Point2D changedControlPoint1) {
        this.changedControlPoint1 = changedControlPoint1;
    }

    public Point2D getChangedControlPoint2() {
        return changedControlPoint2;
    }

    public void setChangedControlPoint2(Point2D changedControlPoint2) {
        this.changedControlPoint2 = changedControlPoint2;
    }
}
