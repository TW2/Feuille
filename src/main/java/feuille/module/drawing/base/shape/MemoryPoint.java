package feuille.module.drawing.base.shape;

import java.awt.geom.Point2D;

public class MemoryPoint {

    public enum Type {
        Start, End, CP0, CP1, CP2, CPX, Unknown
    }

    private final Type type;
    private final AShape pointOf;
    private final int index;
    private final Point2D point;

    public MemoryPoint(Type type, AShape of, int index, Point2D point) {
        this.type = type;
        this.pointOf = of;
        this.index = index;
        this.point = point;
    }

    public boolean hasIndex(int index) {
        return this.index == index;
    }

    public Point2D fromIndex(int index) {
        Point2D point = null;

        if (index == this.index) {
            point = this.point;
        }

        return point;
    }

    public Type getType() {
        return type;
    }

    public AShape getPointOf() {
        return pointOf;
    }
}
