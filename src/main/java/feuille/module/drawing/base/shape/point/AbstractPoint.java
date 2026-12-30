package feuille.module.drawing.base.shape.point;

import java.awt.*;
import java.awt.geom.Point2D;

public abstract class AbstractPoint {

    protected String name;
    protected String userName;
    protected PointType pointType;
    protected Point2D realPoint;
    protected Point2D constructionPoint;
    protected Color realColor;
    protected Color constructionColor;
    protected float thickness;

    public abstract void draw(Graphics2D g);

    public abstract void drawConstruction(Graphics2D g);

    public String getName(){
        return name;
    }

    public PointType getPointType(){
        return pointType;
    }

    public Color getRealColor() {
        return realColor;
    }

    public Color getConstructionColor() {
        return constructionColor;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Point2D getRealPoint() {
        return realPoint;
    }

    public void setRealPoint(Point2D realPoint) {
        this.realPoint = realPoint;
    }

    public Point2D getConstructionPoint() {
        return constructionPoint;
    }

    public void setConstructionPoint(Point2D constructionPoint) {
        this.constructionPoint = constructionPoint;
    }

    public float getThickness() {
        return thickness;
    }

    public void setThickness(float thickness) {
        this.thickness = thickness;
    }
}
