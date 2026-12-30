package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.module.drawing.base.shape.*;
import feuille.module.drawing.base.shape.point.AbstractPoint;
import feuille.module.drawing.base.shape.screw.Layer;
import feuille.util.DrawColor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class CanvasPanel extends JPanel {

    private final Exchange exchange;

    private List<Layer> layers;

    private boolean editMode = false;
    private Point2D pointForEditMode = null;
    // 1 start, 2 end, 3 qp, 4 cp1, 5 cp2
    private int changeRange = -1;

    private int units;
    private Point offsetPoint;
    private Point mousePoint;

    private Color backColor;
    private Color foreColor;
    private Color axisColor;
    private Color unitsColor;
    private Color cursorColor;

    public CanvasPanel(Exchange exchange) {
        this.exchange = exchange;
        setDoubleBuffered(true);

        layers = new ArrayList<>();

        units = 50;
        offsetPoint = new Point(0, 0);
        mousePoint = new Point(0, 0);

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

        for(Layer layer : layers){
            if(layer.isVisible()){
                if(editMode){
                    layer.drawConstruction(g2d);
                }else{
                    layer.draw(g2d);
                }
            }
        }

        //---------------------------------------------------------
        g2d.dispose();
        return img;
    }

    public void setLayers(List<Layer> layers) {
        this.layers = layers;
    }

    private void onClickCursor(Point currentPoint){
        if(layers.isEmpty()) return;

        editMode = !editMode;

        if(editMode){
            for(Layer layer : layers){
                if(layer.isSelected()){
                    for(AShape shape : layer.getShapes()){
                        if(shape.hasEdition(currentPoint)){
                            layer.getEditModePoints().add(shape.getSelectedPoint(currentPoint));
                            System.out.println("Shape starting: " + shape.hashCode());
                            shape.isOnEdit(true);
                        }
                    }
                }
            }
        }else{
            for(Layer layer : layers){
                if(layer.isSelected()){
                    for(AShape shape : layer.getShapes()){
                        if(shape.isOnEdit()){
                            List<Integer> subjectsToDelete = new ArrayList<>();
                            for(int i=0; i<layer.getEditModePoints().size(); i++){
                                subjectsToDelete.add(i);
                                AbstractPoint ap = layer.getEditModePoints().get(i);
                                shape.changeSelectedPoint(ap, currentPoint);
                                System.out.println("Shape finish: " + shape.hashCode());
                            }
                            for(int i=subjectsToDelete.size()-1; i>=0; i--){
                                layer.getEditModePoints().remove((int)subjectsToDelete.get(i));
                            }
                            shape.isOnEdit(false);
                        }
                    }
                }
            }
        }

    }

    private void onClickMoveM(Point currentPoint){
        for (Layer layer : layers) {
            if (layer.isSelected()) {
                Point2D insert = layer.getLastPoint() == null ? currentPoint : layer.getLastPoint();
                layer.setLastPoint(insert);
                layer.addMove(Move.Type.M, insert, insert);
                break;
            }
        }
    }

    private void onClickMoveN(Point currentPoint){
        for (Layer layer : layers) {
            if (layer.isSelected()) {
                Point2D insert = layer.getLastPoint() == null ? currentPoint : layer.getLastPoint();
                layer.setLastPoint(insert);
                layer.addMove(Move.Type.N, insert, currentPoint);
                layer.setLastPoint(currentPoint);
                break;
            }
        }
    }

    private void onClickLine(Point currentPoint){
        for (Layer layer : layers) {
            if (layer.isSelected()) {
                Point2D insert = layer.getLastPoint() == null ? currentPoint : layer.getLastPoint();
                layer.setLastPoint(insert);
                layer.addLine(insert, currentPoint);
                layer.setLastPoint(currentPoint);
                break;
            }
        }
    }

    private void onClickQuadratic(Point currentPoint){
        for (Layer layer : layers) {
            if (layer.isSelected()) {
                Point2D insert = layer.getLastPoint() == null ? currentPoint : layer.getLastPoint();
                layer.setLastPoint(insert);
                layer.addQuadratic(insert, currentPoint);
                layer.setLastPoint(currentPoint);
                break;
            }
        }
    }

    private void onClickCubic(Point currentPoint){
        for (Layer layer : layers) {
            if (layer.isSelected()) {
                Point2D insert = layer.getLastPoint() == null ? currentPoint : layer.getLastPoint();
                layer.setLastPoint(insert);
                layer.addCubic(insert, currentPoint);
                layer.setLastPoint(currentPoint);
                break;
            }
        }
    }

    private void onClickSpline(Point currentPoint){
        for (Layer layer : layers) {
            if (layer.isSelected()) {
                Point2D insert = layer.getLastPoint() == null ? currentPoint : layer.getLastPoint();
                layer.setLastPoint(insert);
                layer.addSplinePoint(insert, currentPoint);
                layer.setLastPoint(currentPoint);
                break;
            }
        }
    }

    /**
     * To enable cleaning of drawing, this is the only way to reset the first point (initial move point)
     */
    public void resetInsertPoint(){
        for(Layer layer : layers){
            if(layer.isSelected()){
                layer.setLastPoint(null);
                break;
            }
        }
    }

    public boolean isEditMode() {
        return editMode;
    }
}
