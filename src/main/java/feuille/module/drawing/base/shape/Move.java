package feuille.module.drawing.base.shape;

import feuille.io.Exchange;

import java.awt.*;

public class Move extends AShape {

    public enum Type {
        M, N
    }

    private final Exchange exchange;

    private RPoint start;
    private RPoint end;
    private final Type type;

    public Move(Exchange exchange, Type type) {
        this.exchange = exchange;
        name = type == Type.M ? "MoveM" : "MoveN";
        this.type = type;
        start = null;
        end = null;
    }

    @Override
    public String getComment() {
        return type == Type.M ? "Add M movement" : "Add N movement";
    }

    @Override
    public void draw(Graphics2D g2d) {
        start.draw(g2d);
        end.draw(g2d);
    }

    @Override
    public void drawEditMode(Graphics2D g2d) {
        start.drawEditMode(g2d);
        end.drawEditMode(g2d);
    }

    @Override
    public String toAssDrawingTags(boolean useExactNumber) {
        int midX = exchange.getCanvasPanel().getWidth() / 2;
        int midY = exchange.getCanvasPanel().getHeight() / 2;

        if(useExactNumber){
            return String.format("%s %d %d", type == Type.M ? "m" : "n", Math.round(end.getX()) - midX, Math.round(end.getY()) - midY);
        }else{
            return String.format("%s %.03f %.03f", type == Type.M ? "m" : "n", end.getX() - midX, end.getY() - midY);
        }
    }

    public Type getType() {
        return type;
    }

    public RPoint getStart() {
        return start;
    }

    public void setStart(RPoint start) {
        this.start = start;
    }

    public RPoint getEnd() {
        return end;
    }

    public void setEnd(RPoint end) {
        this.end = end;
    }

}
