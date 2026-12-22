package feuille.module.drawing.base.tool;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;
import feuille.io.Exchange;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class LayersList extends JPanel {

    private static Exchange exchange;

    private int offset = 0;
    private final List<Item> layers = new ArrayList<>();

    public LayersList(Exchange exchange) {
        LayersList.exchange = exchange;
        setDoubleBuffered(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);

                if(e.getClickCount() == 1 && e.getButton() == MouseEvent.BUTTON1){
                    int yItems = 0;
                    for(Item item : layers) {
                        Point point = new Point(e.getX(), e.getY());
                        item.changeLayerColor(point, new Rectangle(3, 3 + (25 * yItems), 40, 19));
                        boolean selected = item.isItemSelected(point, new Rectangle(3, 25 * yItems, 230, 25));
                        item.setSelected(selected);
                        if(selected) exchange.getHistoricPanel().setCurrentLayer(item.getLayer());

                        yItems++;
                    }

                    repaint();
                }else if(e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1){
                    int yItems = 0;
                    for(Item item : layers) {
                        Point point = new Point(e.getX(), e.getY());
                        boolean selected = item.isItemSelected(point, new Rectangle(3, 25 * yItems, 230, 25));
                        if(selected){
                            String newText = JOptionPane.showInputDialog("Enter a new name: ");
                            if(newText != null && !newText.isEmpty()){
                                item.setText(newText);
                            }
                        }

                        yItems++;
                    }

                    repaint();
                }

            }
        });

        addMouseWheelListener(e -> {
            offset = e.getWheelRotation() > 0 ? offset - 25 : offset + 25;
            for(Item item : layers) {
                item.setOffsetY(offset);
            }
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        //----------------------------------------------------------------

        g2d.setColor(UIManager.getColor("List.background"));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        int yItems = 0;
        for(Item item : layers) {
            item.draw(g2d, 0, 25 * yItems, getWidth(), 25);
            yItems++;
        }

        //----------------------------------------------------------------
        g2d.dispose();
    }

    public static class Item {
        private Layer layer;
        private Color color;
        private String text;
        private boolean selected;
        private boolean visible;
        private boolean locked;

        private int offsetY = 0;
        private final SVGDocument eyeOpened;
        private final SVGDocument eyeClosed;
        private final SVGDocument linkOff;
        private final SVGDocument linkOn;

        public Item(Color color, String text) {
            layer = new Layer(exchange);
            this.color = color;
            this.text = text;
            selected = false;
            visible = true;
            locked = false;

            SVGLoader loader = new SVGLoader();

            URL urlOpened = Item.class.getResource("/images/LucideEye.svg");
            eyeOpened = loader.load(urlOpened);

            URL urlClosed = Item.class.getResource("/images/LucideEyeOff.svg");
            eyeClosed = loader.load(urlClosed);

            URL urlLinkOff = Item.class.getResource("/images/LucideLinkOff.svg");
            linkOff = loader.load(urlLinkOff);

            URL urlLinkOn = Item.class.getResource("/images/LucideLink.svg");
            linkOn = loader.load(urlLinkOn);
        }

        public Item(String text) {
            this(Color.green, text);
        }

        public Item() {
            this(Color.green, "Default layer");
        }

        public void draw(Graphics2D g2d, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) g2d.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            //------------------------------------------------------

            if(selected) {
                g.setColor(UIManager.getColor("List.selectionBackground"));
                g.fillRect(x, y+offsetY, width, height);
            }

            g.setColor(color);
            g.fillRect(x+3, y+3+offsetY, 40, height - 6);
            g.setColor(selected ? UIManager.getColor("List.selectionForeground") : UIManager.getColor("List.foreground"));
            g.drawRect(x+3, y+3+offsetY, 40, height - 6);

            if(visible) {
                eyeOpened.render(null, g, new ViewBox(x+50, y+3+offsetY, height - 6, height - 6));
            }else{
                eyeClosed.render(null, g, new ViewBox(x+50, y+3+offsetY, height - 6, height - 6));
            }

            if(!locked) {
                linkOff.render(null, g, new ViewBox(x+75, y+3+offsetY, height - 6, height - 6));
            }else{
                linkOn.render(null, g, new ViewBox(x+75, y+3+offsetY, height - 6, height - 6));
            }

            g.drawString(text, x+100, y+18+offsetY);
            //------------------------------------------------------
            g.dispose();
        }

        public int getOffsetY() {
            return offsetY;
        }

        public void setOffsetY(int offsetY){
            this.offsetY = offsetY;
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

        public Color getColor() {
            return color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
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

        public boolean isLocked() {
            return locked;
        }

        public void setLocked(boolean locked) {
            this.locked = locked;
        }

        public Layer getLayer() {
            return layer;
        }

        public void setLayer(Layer layer) {
            this.layer = layer;
        }
    }

    public List<Item> getLayers() {
        return layers;
    }

    public void upSelection(){
        int index = -1;
        Item selectedItem = null;
        for(Item item : layers) {
            index++;
            if(item.isSelected()) {
                selectedItem = item;
                break;
            }
        }

        if(index > 0) {
            layers.remove(index);
            layers.add(index - 1, selectedItem);
        }
    }

    public void downSelection(){
        int index = -1;
        Item selectedItem = null;
        for(Item item : layers) {
            index++;
            if(item.isSelected()) {
                selectedItem = item;
                break;
            }
        }

        if(index < layers.size() - 1) {
            layers.remove(index);
            layers.add(index + 1, selectedItem);
        }
    }
}
