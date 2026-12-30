package feuille.module.drawing.base.shape.screw;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;
import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;
import feuille.module.drawing.base.shape.point.AbstractPoint;
import feuille.module.drawing.base.shape.point.PointType;
import feuille.module.drawing.base.shape.point.RPoint;
import feuille.module.drawing.base.shape.spline.BezierCurve;
import feuille.util.DrawColor;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class Layer {

    private final Exchange exchange;

    private final List<AShape> shapes;
    private Point2D lastPoint;
    private final List<AbstractPoint> editModePoints;

    private boolean selected;
    private boolean visible;
    private boolean frozen;
    private boolean locked;

    private String text;
    private String comment;

    private Color color;
    private Color constructionColor;

    private final SVGDocument eyeOpened;
    private final SVGDocument eyeClosed;
    private final SVGDocument linkOff;
    private final SVGDocument linkOn;

    private int yOffset;

    public Layer(Exchange exchange, List<AShape> shapes){
        this.exchange = exchange;
        this.shapes = shapes;
        lastPoint = null;
        editModePoints = new ArrayList<>();

        selected = false;
        visible = true;
        frozen = false;
        locked = false;

        text = "Default layer";
        comment = "";

        color = DrawColor.lime.getColor(0.3f); // GeneralPath
        constructionColor = DrawColor.yellow.getColor(0.3f);

        SVGLoader loader = new SVGLoader();

        URL urlOpened = Layer.class.getResource("/images/LucideEye.svg");
        eyeOpened = loader.load(urlOpened);

        URL urlClosed = Layer.class.getResource("/images/LucideEyeOff.svg");
        eyeClosed = loader.load(urlClosed);

        URL urlLinkOff = Layer.class.getResource("/images/LucideLinkOff.svg");
        linkOff = loader.load(urlLinkOff);

        URL urlLinkOn = Layer.class.getResource("/images/LucideLink.svg");
        linkOn = loader.load(urlLinkOn);

        yOffset = 0;
    }

    public Layer(Exchange exchange){
        this(exchange, new ArrayList<>());
    }

    public List<AShape> getShapes(){
        return shapes;
    }

    public Point2D getLastPoint() {
        return lastPoint;
    }

    public void setLastPoint(Point2D lastPoint){
        this.lastPoint = lastPoint;
    }

    public List<AbstractPoint> getEditModePoints() {
        return editModePoints;
    }

    public void addMove(Move.Type type, Point2D startPoint, Point2D endPoint){
        Move move = new Move(exchange, type);
        move.setStart(new RPoint(lastPoint != null ? lastPoint : startPoint, PointType.Start));
        move.setEnd(new RPoint(endPoint, PointType.End));
        shapes.add(move);

        lastPoint = endPoint;
    }

    public void addLine(Point2D startPoint, Point2D endPoint){
        Line line = new Line(exchange);
        line.setStart(new RPoint(lastPoint != null ? lastPoint : startPoint, PointType.Start));
        line.setEnd(new RPoint(endPoint, PointType.End));
        shapes.add(line);

        lastPoint = endPoint;
    }

    public void addQuadratic(Point2D startPoint, Point2D endPoint){
        Quadratic quadratic = new Quadratic(exchange);
        quadratic.setStart(new RPoint(lastPoint != null ? lastPoint : startPoint, PointType.Start));
        quadratic.setEnd(new RPoint(endPoint, PointType.End));
        quadratic.initControlPoint();
        shapes.add(quadratic);

        lastPoint = endPoint;
    }

    public void addCubic(Point2D startPoint, Point2D endPoint){
        Cubic cubic = new Cubic(exchange);
        cubic.setStart(new RPoint(lastPoint != null ? lastPoint : startPoint, PointType.Start));
        cubic.setEnd(new RPoint(endPoint, PointType.End));
        cubic.initControlPoints();
        shapes.add(cubic);

        lastPoint = endPoint;
    }

    public void addSplinePoint(Point2D startPoint, Point2D endPoint){
        Spline spline = shapes.getLast() instanceof Spline ? (Spline)shapes.getLast() : new Spline(exchange);
        boolean doNotAdd = shapes.getLast() instanceof Spline;
        Point2D last = lastPoint != null ? lastPoint : startPoint;
        if(last.distance(endPoint) > 0){
            spline.addPoint(last.getX(),  last.getY());
        }
        spline.addPoint(endPoint.getX(),  endPoint.getY());
        if(!doNotAdd){
            shapes.add(spline);
        }

        lastPoint = endPoint;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Color getConstructionColor() {
        return constructionColor;
    }

    public void setConstructionColor(Color constructionColor) {
        this.constructionColor = constructionColor;
    }

    public void draw(Graphics2D g){
        if(shapes.isEmpty()) return;
        if(visible){
            g.setColor(color);
            g.fill(getPath(false));
            for(AShape shape : shapes){
                shape.draw(g);
            }
        }
    }

    public void drawConstruction(Graphics2D g){
        if(shapes.isEmpty()) return;
        g.setColor(constructionColor);
        g.fill(getPath(true));
        for(AShape shape : shapes){
            shape.drawEditMode(g);
        }
    }

    public GeneralPath getPath(boolean useConstruction){
        GeneralPath path = new GeneralPath();
        for(AShape shape : shapes){
            switch(shape){
                case Move v -> {
                    if(useConstruction){
                        path.moveTo(v.getEnd().getConstructionPoint().getX(), v.getEnd().getConstructionPoint().getY());
                    }else{
                        path.moveTo(v.getEnd().getRealPoint().getX(), v.getEnd().getRealPoint().getY());
                    }
                }
                case Line v -> {
                    if(useConstruction){
                        path.lineTo(v.getEnd().getConstructionPoint().getX(), v.getEnd().getConstructionPoint().getY());
                    }else{
                        path.lineTo(v.getEnd().getRealPoint().getX(), v.getEnd().getRealPoint().getY());
                    }
                }
                case Quadratic v -> {
                    if(useConstruction){
                        path.quadTo(v.getControlPoint().getConstructionPoint().getX(), v.getControlPoint().getConstructionPoint().getY(), v.getEnd().getConstructionPoint().getX(), v.getEnd().getConstructionPoint().getY());
                    }else{
                        path.quadTo(v.getControlPoint().getRealPoint().getX(), v.getControlPoint().getRealPoint().getY(), v.getEnd().getRealPoint().getX(), v.getEnd().getRealPoint().getY());
                    }
                }
                case Cubic v -> {
                    if(useConstruction){
                        path.curveTo(v.getControlPoint1().getConstructionPoint().getX(), v.getControlPoint1().getConstructionPoint().getY(), v.getControlPoint2().getConstructionPoint().getX(), v.getControlPoint2().getConstructionPoint().getY(), v.getEnd().getConstructionPoint().getX(), v.getEnd().getConstructionPoint().getY());
                    }else{
                        path.curveTo(v.getControlPoint1().getRealPoint().getX(), v.getControlPoint1().getRealPoint().getY(), v.getControlPoint2().getRealPoint().getX(), v.getControlPoint2().getRealPoint().getY(), v.getEnd().getRealPoint().getX(), v.getEnd().getRealPoint().getY());
                    }
                }
                case Spline v -> {
                    if(useConstruction){
                        try{
                            for(int i=0, z=0; i<v.getBSplineCurve().extractAllBezierCurves().size(); i++, z+=4){
                                Point2D pEnd = v.getPoints().get(z+3).getConstructionPoint();
                                Point2D pC1 = v.getPoints().get(z+1).getConstructionPoint();
                                Point2D pC2 = v.getPoints().get(z+2).getConstructionPoint();
                                path.curveTo(pC1.getX(), pC1.getY(), pC2.getX(), pC2.getY(), pEnd.getX(), pEnd.getY());
                            }
                        }catch(Exception e){
                            System.err.println(e.getMessage());
                        }
                    }else{
                        for(BezierCurve bc : v.getBSplineCurve().extractAllBezierCurves()){
                            Point2D pEnd = bc.getControlPoints().get(3);
                            Point2D pC1 = bc.getControlPoints().get(1);
                            Point2D pC2 = bc.getControlPoints().get(2);
                            path.curveTo(pC1.getX(), pC1.getY(), pC2.getX(), pC2.getY(), pEnd.getX(), pEnd.getY());
                        }
                    }
                }
                default -> {}
            }
        }
        path.closePath();
        return path;
    }

    public void drawLayer(Graphics2D g2d, int x, int y, int width, int height){
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        //------------------------------------------------------

        if(selected) {
            g.setColor(UIManager.getColor("List.selectionBackground"));
            g.fillRect(x, y+yOffset, width, height);
        }

        g.setColor(locked ? new Color(200, 200, 200) : color);
        g.fillRect(x+3, y+3+yOffset, 40, height - 6);
        Color selColor = selected ? UIManager.getColor("List.selectionForeground") : UIManager.getColor("List.foreground");
        g.setColor(frozen ? DrawColor.getClosest(selColor, 0.5f) : selColor);
        g.drawRect(x+3, y+3+yOffset, 40, height - 6);

        if(visible) {
            eyeOpened.render(null, g, new ViewBox(x+50, y+3+yOffset, height - 6, height - 6));
        }else{
            eyeClosed.render(null, g, new ViewBox(x+50, y+3+yOffset, height - 6, height - 6));
        }

        if(!locked) {
            linkOff.render(null, g, new ViewBox(x+75, y+3+yOffset, height - 6, height - 6));
        }else{
            linkOn.render(null, g, new ViewBox(x+75, y+3+yOffset, height - 6, height - 6));
        }

        g.drawString(text, x+100, y+18+yOffset);
        //------------------------------------------------------
        g.dispose();
    }

    public boolean isItemSelected(Point mouse, Rectangle rect){
        return rect.contains(mouse);
    }

    public void changeLayerColor(Point mouse, Rectangle rect){
        if(rect.contains(mouse)){
            Color newColor = JColorChooser.showDialog(null, "Choose color", color);
            if(newColor != null){
                color = newColor;
            }
        }
    }

    public int getYOffset() {
        return yOffset;
    }

    public void setYOffset(int yOffset) {
        this.yOffset = yOffset;
    }
}
