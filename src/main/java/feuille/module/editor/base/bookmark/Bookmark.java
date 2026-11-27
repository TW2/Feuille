package feuille.module.editor.base.bookmark;

import java.awt.*;
import java.awt.geom.Rectangle2D;

public abstract class Bookmark {
    protected String bookmarkType;
    protected String name;
    protected Color color;

    Bookmark(String name) {
        bookmarkType = "Generic bookmark";
        this.name = name;
        color = Color.black;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return bookmarkType + (name.isEmpty() ? "" : " | " + name);
    }

    public void draw(Graphics2D g2d, int x, int y, int w, int h){
        Graphics2D ctx = (Graphics2D) g2d.create();
        ctx.setColor(color);
        ctx.fill(new Rectangle2D.Float(x+1, y+3, w-2, h-7));
        ctx.dispose();
    }
}
