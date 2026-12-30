package feuille.module.drawing.base.tool;

import feuille.module.drawing.base.shape.screw.Layer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class LayersList extends JPanel {

    private final List<Layer> layers;
    private int offset = 0;

    public LayersList() {
        setDoubleBuffered(true);
        layers = new ArrayList<>();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);

                if(e.getClickCount() == 1 && e.getButton() == MouseEvent.BUTTON1){
                    int yItems = 0;
                    for(Layer item : layers) {
                        Point point = new Point(e.getX(), e.getY());
                        item.changeLayerColor(point, new Rectangle(3, 3 + (25 * yItems), 40, 19));
                        boolean selected = item.isItemSelected(point, new Rectangle(3, 25 * yItems, 230, 25));
                        item.setSelected(selected);

                        yItems++;
                    }

                    repaint();
                }else if(e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1){
                    int yItems = 0;
                    for(Layer item : layers) {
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
            for(Layer item : layers) {
                item.setYOffset(offset);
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
        for(Layer item : layers) {
            item.drawLayer(g2d, 0, 25 * yItems, getWidth(), 25);
            yItems++;
        }

        //----------------------------------------------------------------
        g2d.dispose();
    }

    public List<Layer> getLayers() {
        return layers;
    }

    public void upSelection(){
        int index = -1;
        Layer selectedItem = null;
        for(Layer item : layers) {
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
        Layer selectedItem = null;
        for(Layer item : layers) {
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
