package feuille.module.drawing;

import feuille.io.Exchange;
import feuille.module.drawing.base.tool.*;

import javax.swing.*;
import java.awt.*;

public class AssSketchpad extends JPanel {

    private final Exchange exchange;

    // Panels
    private final CanvasPanel canvasPanel;
    private final ToolsPanel toolsPanel;
    private final DonePanel donePanel;
    private final HistoricPanel historicPanel;
    private final LayersPanel layersPanel;

    public AssSketchpad(Exchange exchange) {
        this.exchange = exchange;
        setSize(exchange.getMainFrameSize().width, exchange.getMainFrameSize().height - 60);

        setLayout(new BorderLayout());

        canvasPanel = new CanvasPanel(exchange);
        exchange.setCanvasPanel(canvasPanel);
        add(canvasPanel, BorderLayout.CENTER);

        JPanel leftPanel = new JPanel(new GridLayout(1, 1));
        leftPanel.setPreferredSize(new Dimension(100, leftPanel.getHeight()));
        toolsPanel = new ToolsPanel(exchange);
        exchange.setToolsPanel(toolsPanel);
        leftPanel.add(toolsPanel);
        add(leftPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new GridLayout(3, 1));
        rightPanel.setPreferredSize(new Dimension(230, rightPanel.getHeight()));
        donePanel = new DonePanel(exchange);
        exchange.setDonePanel(donePanel);
        rightPanel.add(donePanel);
        historicPanel = new HistoricPanel(exchange);
        exchange.setHistoricPanel(historicPanel);
        rightPanel.add(historicPanel);
        layersPanel = new LayersPanel(exchange);
        exchange.setLayersPanel(layersPanel);
        rightPanel.add(layersPanel);
        add(rightPanel, BorderLayout.EAST);

        canvasPanel.setLayers(exchange.getLayersPanel().getLayersList().getLayers());
    }

    public void forceResize(int w, int h) {
        setSize(w, h - 60);
        updateUI();
    }

    public CanvasPanel getCanvasPanel() {
        return canvasPanel;
    }

    public ToolsPanel getToolsPanel() {
        return toolsPanel;
    }

    public DonePanel getDonePanel() {
        return donePanel;
    }

    public HistoricPanel getHistoricPanel() {
        return historicPanel;
    }

    public LayersPanel getLayersPanel() {
        return layersPanel;
    }
}
