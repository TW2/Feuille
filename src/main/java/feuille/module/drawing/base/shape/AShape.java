package feuille.module.drawing.base.shape;

import feuille.module.drawing.base.shape.point.AbstractPoint;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Map;

public abstract class AShape implements IShape {

    protected String name;

    protected boolean hasChanges;

    protected double scale = 1d;
    protected Point2D shiftPos = new Point2D.Double();
    protected Point2D centerPos = new Point2D.Double();

    // key: index, value: abstractPoint
    protected Map<Integer, AbstractPoint> points = new HashMap<Integer, AbstractPoint>();

    public AShape(){
        name = "Unknown shape";
        hasChanges = false;
    }

    @Override
    public String getName() {
        return name;
    }

    public void isOnEdit(boolean isOnEdit){
        hasChanges = isOnEdit;
    }

    public boolean isOnEdit(){
        return hasChanges;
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
}
