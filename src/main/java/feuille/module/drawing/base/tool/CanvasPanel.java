package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;
import feuille.util.DrawColor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public class CanvasPanel extends JPanel {

    private final Exchange exchange;

    private boolean editMode = false;
    private Point2D pointForEditMode = null;
    // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
    private int changeRange = -1;

    private int units;
    private Point offsetPoint;
    private Point mousePoint;

    private Point insertPoint;

    private Color backColor;
    private Color foreColor;
    private Color axisColor;
    private Color unitsColor;
    private Color cursorColor;

    public CanvasPanel(Exchange exchange) {
        this.exchange = exchange;
        setDoubleBuffered(true);

        units = 50;
        offsetPoint = new Point(0, 0);
        mousePoint = new Point(0, 0);
        insertPoint = null;

        backColor = Color.white;
        foreColor = Color.black;
        axisColor = DrawColor.tomato.getColor();
        unitsColor = DrawColor.cyan.getColor(0.5f);
        cursorColor = DrawColor.hot_pink.getColor(0.5f);

        addMouseMotionListener(new MouseMotionListener() {
            @Override
            public void mouseDragged(MouseEvent e) {
//                Point p = new Point(e.getX() - offsetPoint.x,  e.getY() - offsetPoint.y);
//                offsetPoint.setLocation(p);
//                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mousePoint.setLocation(e.getPoint());
                if(editMode){
                    if(exchange.getHistoricPanel().getHistories().isEmpty()) return;
                    if(exchange.getHistoricPanel().getHistories().getLast().getShapes().isEmpty()) return;
                    for(AShape shape : exchange.getHistoricPanel().getHistories().getLast().getShapes()) {
                        if(shape.getChangedStart() != null) shape.setChangedStart(e.getPoint());
                        if(shape.getChangedEnd() != null) shape.setChangedEnd(e.getPoint());
                        if(shape.getChangedControlPoint() != null) shape.setChangedControlPoint(e.getPoint());
                        if(shape.getChangedControlPoint1() != null) shape.setChangedControlPoint1(e.getPoint());
                        if(shape.getChangedControlPoint2() != null) shape.setChangedControlPoint2(e.getPoint());
                    }
                }
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getButton() == MouseEvent.BUTTON1) {
                    // Left
                    switch(exchange.getToolsPanel().getTool()) {
                        case Cursor -> onClickCursor(e.getPoint());
                        case MoveM -> onClickMoveM(e.getPoint());
                        case MoveN -> onClickMoveN(e.getPoint());
                        case Line -> onClickLine(e.getPoint());
                        case Quadratic -> onClickQuadratic(e.getPoint());
                        case Cubic -> onClickCubic(e.getPoint());
                        case Spline -> onClickSpline(e.getPoint());
                    }
                    exchange.getHistoricPanel().updateHistories();
                    repaint();
                }else if(e.getButton() == MouseEvent.BUTTON2) {
                    // Middle

                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        //------------------------------------------------------------
        g2d.setColor(backColor);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.drawImage(getImage(getWidth(), getHeight()), 0, 0, null);

        //------------------------------------------------------------
        g2d.dispose();
    }

    private BufferedImage getImage(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = (Graphics2D) img.getGraphics();
        //---------------------------------------------------------
        g2d.setColor(unitsColor);
        for(int i = width/2 + offsetPoint.x; i >= 0; i -= units) {
            g2d.drawLine(i, 0, i, height);
        }
        for(int i = width/2 + offsetPoint.x; i < width; i += units) {
            g2d.drawLine(i, 0, i, height);
        }
        for(int i = height/2 + offsetPoint.y; i >= 0; i -= units) {
            g2d.drawLine(0, i, width, i);
        }
        for(int i = height/2 + offsetPoint.y; i < height; i += units) {
            g2d.drawLine(0, i, width, i);
        }

        g2d.setColor(axisColor);
        g2d.drawLine(offsetPoint.x, height / 2, width - offsetPoint.x, height / 2);
        g2d.drawLine(width / 2, offsetPoint.y, width / 2, height - offsetPoint.y);

        Graphics2D ctx = (Graphics2D) g2d.create();
        ctx.setColor(foreColor);
        for(int i = width/2 + offsetPoint.x; i >= 0; i -= units) {
            String u = Integer.toString(i - width / 2);
            AffineTransform transform = new AffineTransform();
            transform.rotate(Math.toRadians(90));
            ctx.setTransform(transform);
            ctx.drawString(u, 5, -i - 5);
            transform.rotate(Math.toRadians(-90));
            ctx.setTransform(transform);
        }
        for(int i = width/2 + offsetPoint.x + units; i < width; i += units) {
            String u = Integer.toString(i - width / 2);
            AffineTransform transform = new AffineTransform();
            transform.rotate(Math.toRadians(90));
            ctx.setTransform(transform);
            ctx.drawString(u, 5, -i - 5);
            transform.rotate(Math.toRadians(-90));
            ctx.setTransform(transform);
        }
        for(int i = height/2 + offsetPoint.y; i >= 0; i -= units) {
            String u = Integer.toString(i - height / 2);
            ctx.drawString(u, 10, i - 5);
        }
        for(int i = height/2 + offsetPoint.y + units; i < height; i += units) {
            String u = Integer.toString(i - height / 2);
            ctx.drawString(u, 10, i - 5);
        }
        ctx.dispose();

        Graphics2D r2d2 = (Graphics2D) g2d.create();
        FontMetrics mtx = r2d2.getFontMetrics(r2d2.getFont());
        r2d2.setColor(cursorColor);
        r2d2.drawLine(mousePoint.x, 0, mousePoint.x, getHeight());
        r2d2.drawLine(0, mousePoint.y, getWidth(), mousePoint.y);
        String sPointerX = "X: " + (mousePoint.x - width / 2);
        int sPointerXWidth = mtx.stringWidth(sPointerX);
        int sPointerXHeight = mtx.getHeight();
        String sPointerY = "Y: " + (mousePoint.y - height / 2);
        int sPointerYWidth = mtx.stringWidth(sPointerY);
        int sPointerYHeight = mtx.getHeight();
        r2d2.drawString(sPointerX, mousePoint.x < width / 2 ? mousePoint.x + 15 : mousePoint.x - 5 - sPointerXWidth, mousePoint.y < height / 2 ? mousePoint.y + 5 + sPointerXHeight : mousePoint.y - 25);
        r2d2.drawString(sPointerY, mousePoint.x < width / 2 ? mousePoint.x + 15 : mousePoint.x - 5 - sPointerYWidth, mousePoint.y < height / 2 ? mousePoint.y + 25 + sPointerYHeight : mousePoint.y - 5);
        r2d2.dispose();

        if(insertPoint != null && !exchange.getHistoricPanel().getHistories().isEmpty()) {
            g2d.setColor(editMode ? DrawColor.yellow.getColor(0.3f) : DrawColor.green.getColor(0.3f));
            g2d.fill(exchange.getHistoricPanel().getPath());

            for(AShape sh : exchange.getHistoricPanel().getHistories().getLast().getShapes()) {
                if(editMode){
                    sh.drawEditMode(g2d);
                }else{
                    sh.draw(g2d);
                }
            }
        }

        //---------------------------------------------------------
        g2d.dispose();
        return img;
    }

    private void onClickCursor(Point currentPoint){
        editMode = !editMode;
        try{
            for(int i=0; i<exchange.getHistoricPanel().getHistories().getLast().getShapes().size(); i++) {
                AShape shape = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i);
                switch(shape){
                    case Move v -> {
                        if(AShape.isSame(currentPoint, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20) && editMode) {
                            pointForEditMode = currentPoint;
                            v.setChangedStart(currentPoint);
                        }else if(!editMode && AShape.isSame(pointForEditMode, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20)) {
                            v.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            v.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i+1 < exchange.getHistoricPanel().getHistories().getLast().getShapes().size()) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i+1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedStart(null);
                        }
                    }
                    case Line v -> {
                        if(AShape.isSame(currentPoint, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 1;
                            pointForEditMode = currentPoint;
                            v.setChangedStart(currentPoint);
                        }else if(AShape.isSame(currentPoint, new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 2;
                            pointForEditMode = currentPoint;
                            v.setChangedEnd(currentPoint);
                        }else if(!editMode && changeRange == 1 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20)) {
                            v.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i-1 >= 0) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i-1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedStart(null);
                        }else if(!editMode && changeRange == 2 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()), 20)) {
                            v.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i+1 < exchange.getHistoricPanel().getHistories().getLast().getShapes().size()) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i+1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedEnd(null);
                        }
                    }
                    case Quadratic v -> {
                        if(AShape.isSame(currentPoint, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 1;
                            pointForEditMode = currentPoint;
                            v.setChangedStart(currentPoint);
                        }else if(AShape.isSame(currentPoint, new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 2;
                            pointForEditMode = currentPoint;
                            v.setChangedEnd(currentPoint);
                        }else if(AShape.isSame(currentPoint, new Point2D.Double(v.getControlPoint().getX(), v.getControlPoint().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 3;
                            pointForEditMode = currentPoint;
                            v.setChangedControlPoint(currentPoint);
                        }else if(!editMode && changeRange == 1 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20)) {
                            v.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i-1 >= 0) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i-1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedStart(null);
                        }else if(!editMode && changeRange == 3 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getControlPoint().getX(), v.getControlPoint().getY()), 20)) {
                            v.setControlPoint(new QPoint(currentPoint.getX(), currentPoint.getY()));
                            v.setChangedControlPoint(null);
                        }else if(!editMode && changeRange == 2 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()), 20)) {
                            v.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i+1 < exchange.getHistoricPanel().getHistories().getLast().getShapes().size()) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i+1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedEnd(null);
                        }
                    }
                    case Cubic v -> {
                        if(AShape.isSame(currentPoint, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 1;
                            pointForEditMode = currentPoint;
                            v.setChangedStart(currentPoint);
                        }else if(AShape.isSame(currentPoint, new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 2;
                            pointForEditMode = currentPoint;
                            v.setChangedEnd(currentPoint);
                        }else if(AShape.isSame(currentPoint, new Point2D.Double(v.getControlPoint1().getX(), v.getControlPoint1().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 4;
                            pointForEditMode = currentPoint;
                            v.setChangedControlPoint1(currentPoint);
                        }else if(AShape.isSame(currentPoint, new Point2D.Double(v.getControlPoint2().getX(), v.getControlPoint2().getY()), 20) && editMode) {
                            // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
                            changeRange = 5;
                            pointForEditMode = currentPoint;
                            v.setChangedControlPoint2(currentPoint);
                        }else if(!editMode && changeRange == 1 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getStart().getX(), v.getStart().getY()), 20)) {
                            v.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i-1 >= 0) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i-1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedStart(null);
                        }else if(!editMode && changeRange == 4 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getControlPoint1().getX(), v.getControlPoint1().getY()), 20)) {
                            v.setControlPoint1(new CPoint(currentPoint.getX(), currentPoint.getY()));
                            v.setChangedControlPoint1(null);
                        }else if(!editMode && changeRange == 5 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getControlPoint2().getX(), v.getControlPoint2().getY()), 20)) {
                            v.setControlPoint2(new CPoint(currentPoint.getX(), currentPoint.getY()));
                            v.setChangedControlPoint2(null);
                        }else if(!editMode && changeRange == 2 && AShape.isSame(pointForEditMode, new Point2D.Double(v.getEnd().getX(), v.getEnd().getY()), 20)) {
                            v.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY()));
                            if(i+1 < exchange.getHistoricPanel().getHistories().getLast().getShapes().size()) {
                                AShape sh = exchange.getHistoricPanel().getHistories().getLast().getShapes().get(i+1);
                                switch(sh){
                                    case Move w -> { w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY())); w.setEnd(new RPoint(currentPoint.getX(), currentPoint.getY())); }
                                    case Line w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Quadratic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    case Cubic w -> w.setStart(new RPoint(currentPoint.getX(), currentPoint.getY()));
                                    default -> { /* Nothing */ }
                                }
                            }
                            v.setChangedEnd(null);
                        }
                    }
                    default -> { /* Nothing */ }
                }
            }
        }catch(Exception _){

        }
    }

    private void onClickMoveM(Point currentPoint){
        try{
            insertPoint = insertPoint == null ? currentPoint : insertPoint;
            Move v = new Move(exchange, Move.Type.M);
            v.setStart(new RPoint(currentPoint.x, currentPoint.y));
            v.setEnd(new RPoint(currentPoint.x, currentPoint.y));
            History h = new History(exchange);
            h.add(v);
            exchange.getHistoricPanel().getHistories().add(h);
        }catch(Exception _){

        }
    }

    private void onClickMoveN(Point currentPoint){
        try{
            Move v = new Move(exchange, Move.Type.N);
            v.setStart(new RPoint(insertPoint.x, insertPoint.y));
            v.setEnd(new RPoint(currentPoint.x, currentPoint.y));
            History h = exchange.getHistoricPanel().getHistories().getLast();
            h.add(v);
            exchange.getHistoricPanel().getHistories().add(h);
            insertPoint = currentPoint;
        }catch(Exception _){

        }
    }

    private void onClickLine(Point currentPoint){
        try{
            Line v = new Line(exchange);
            v.setStart(new RPoint(insertPoint.x, insertPoint.y));
            v.setEnd(new RPoint(currentPoint.x, currentPoint.y));
            History h = exchange.getHistoricPanel().getHistories().getLast();
            h.add(v);
            exchange.getHistoricPanel().getHistories().add(h);
            insertPoint = currentPoint;
        }catch(Exception _){

        }
    }

    private void onClickQuadratic(Point currentPoint){
        try{
            Quadratic v = new Quadratic(exchange);
            v.setStart(new RPoint(insertPoint.x, insertPoint.y));
            v.setEnd(new RPoint(currentPoint.x, currentPoint.y));
            v.setControlPoint(new QPoint(insertPoint.x - ((insertPoint.x - currentPoint.x) / 2d), insertPoint.y - ((insertPoint.y - currentPoint.y) / 2d)));
            History h = exchange.getHistoricPanel().getHistories().getLast();
            h.add(v);
            exchange.getHistoricPanel().getHistories().add(h);
            insertPoint = currentPoint;
        }catch(Exception _){

        }
    }

    private void onClickCubic(Point currentPoint){
        try{
            Cubic v = new Cubic(exchange);
            v.setStart(new RPoint(insertPoint.x, insertPoint.y));
            v.setEnd(new RPoint(currentPoint.x, currentPoint.y));
            v.setControlPoint1(new CPoint(insertPoint.x - ((insertPoint.x - currentPoint.x) / 3d), insertPoint.y - ((insertPoint.y - currentPoint.y) / 3d)));
            v.setControlPoint2(new CPoint(insertPoint.x - ((insertPoint.x - currentPoint.x) * 2 / 3d), insertPoint.y - ((insertPoint.y - currentPoint.y) * 2 / 3d)));
            History h = exchange.getHistoricPanel().getHistories().getLast();
            h.add(v);
            exchange.getHistoricPanel().getHistories().add(h);
            insertPoint = currentPoint;
        }catch(Exception _){

        }
    }

    private void onClickSpline(Point currentPoint){
        try{
            // TODO
            //insertPoint = currentPoint;
        }catch(Exception _){

        }
    }

    /**
     * To enable cleaning of drawing, this is the only way to reset the first point (initial move point)
     */
    public void resetInsertPoint(){
        insertPoint = null;
    }

    public boolean isEditMode() {
        return editMode;
    }
}
