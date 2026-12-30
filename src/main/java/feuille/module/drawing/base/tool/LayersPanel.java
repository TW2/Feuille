package feuille.module.drawing.base.tool;

import feuille.component.SVGButton;
import feuille.io.Exchange;
import feuille.module.drawing.base.shape.screw.Layer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class LayersPanel extends JPanel {

    private final Exchange exchange;

    private final LayersList layersList;

    public LayersPanel(Exchange exchange) {
        this.exchange = exchange;

        layersList = new LayersList();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.lightGray));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        SVGButton btnAddLayer = new SVGButton(32, 32, "/images/LucidePlus.svg");
        btnAddLayer.addActionListener(this::btnAddLayerActionPerformed);
        controlPanel.add(btnAddLayer);

        SVGButton btnRemoveLayer = new SVGButton(32, 32, "/images/LucideMinus.svg");
        btnRemoveLayer.addActionListener(this::btnRemoveLayerActionPerformed);
        controlPanel.add(btnRemoveLayer);

        SVGButton btnGroup = new SVGButton(32, 32, "/images/LucideCopy.svg");
        btnGroup.addActionListener(this::btnGroupActionPerformed);
        controlPanel.add(btnGroup);

        SVGButton btnDivide = new SVGButton(32, 32, "/images/LucideSquaresSubtract.svg");
        btnDivide.addActionListener(this::btnDivideActionPerformed);
        controlPanel.add(btnDivide);

        SVGButton btnUp = new SVGButton(32, 32, "/images/LucideUp.svg");
        btnUp.addActionListener(this::btnUpActionPerformed);
        controlPanel.add(btnUp);

        SVGButton btnDown = new SVGButton(32, 32, "/images/LucideDown.svg");
        btnDown.addActionListener(this::btnDownActionPerformed);
        controlPanel.add(btnDown);

        add(controlPanel, BorderLayout.NORTH);
        add(layersList, BorderLayout.CENTER);
    }

    public void btnAddLayerActionPerformed(ActionEvent evt) {
        Layer item = new Layer(exchange);

        layersList.getLayers().add(item);
        layersList.repaint();
    }

    public void btnRemoveLayerActionPerformed(ActionEvent evt) {
        List<Layer> layers = layersList.getLayers();
        List<Integer> indices = new ArrayList<>();
        for(int i=0; i<layers.size(); i++) {
            if (layers.get(i).isSelected()) {
                indices.add(i);
            }
        }
        for(int i=indices.size()-1; i>=0; i--) {
            layersList.getLayers().remove((int)indices.get(i));
        }
        layersList.repaint();
    }

    public void btnGroupActionPerformed(ActionEvent evt) {

    }

    public void btnDivideActionPerformed(ActionEvent evt) {

    }

    public void btnUpActionPerformed(ActionEvent evt) {
        layersList.upSelection();
        layersList.repaint();
    }

    public void btnDownActionPerformed(ActionEvent evt) {
        layersList.downSelection();
        layersList.repaint();
    }

    public LayersList getLayersList() {
        return layersList;
    }
}
