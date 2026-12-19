package feuille.module.drawing.base.shape;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;

public interface IShape {

    String getName();
    String getComment();
    void draw(Graphics2D g2d);
    void drawEditMode(Graphics2D g2d);
    String toAssDrawingTags(boolean useExactNumber);


}
