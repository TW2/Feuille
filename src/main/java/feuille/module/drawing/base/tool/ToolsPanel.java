package feuille.module.drawing.base.tool;

import feuille.io.Exchange;
import feuille.util.Loader;

import javax.swing.*;
import java.awt.*;

public class ToolsPanel extends JPanel {

    private final Exchange exchange;

    private SelectedTool tool = SelectedTool.Cursor;

    public ToolsPanel(Exchange exchange) {
        this.exchange = exchange;

        setLayout(new FlowLayout(FlowLayout.LEFT));
        setBackground(Color.WHITE);

        JToggleButton btnCursor = new JToggleButton();
        JToggleButton btnMoveM = new JToggleButton();
        JToggleButton btnMoveN = new JToggleButton();
        JToggleButton btnLine = new JToggleButton();
        JToggleButton btnQuadratic = new JToggleButton();
        JToggleButton btnCubic = new JToggleButton();
        JToggleButton btnSpline = new JToggleButton();

        btnCursor.setIcon(Loader.fromResource("/images/32_cur.png", 32, 32));
        btnMoveM.setIcon(Loader.fromResource("/images/move m.png", 32, 32));
        btnMoveN.setIcon(Loader.fromResource("/images/move n.png", 32, 32));
        btnLine.setIcon(Loader.fromResource("/images/AFM-DrawingLine.png", 32, 32));
        btnQuadratic.setIcon(Loader.fromResource("/images/afm splines 02.png", 32, 32));
        btnCubic.setIcon(Loader.fromResource("/images/AFM-DrawingBezier.png", 32, 32));
        btnSpline.setIcon(Loader.fromResource("/images/AFM-DrawingBSpline.png", 32, 32));

        btnCursor.addActionListener(e -> { tool = SelectedTool.Cursor; });
        btnMoveM.addActionListener(e -> { tool = SelectedTool.MoveM; });
        btnMoveN.addActionListener(e -> { tool = SelectedTool.MoveN; });
        btnLine.addActionListener(e -> { tool = SelectedTool.Line; });
        btnQuadratic.addActionListener(e -> { tool = SelectedTool.Quadratic; });
        btnCubic.addActionListener(e -> { tool = SelectedTool.Cubic; });
        btnSpline.addActionListener(e -> { tool = SelectedTool.Spline; });

        ButtonGroup toolsButtonGroup = new ButtonGroup();
        toolsButtonGroup.add(btnCursor);
        toolsButtonGroup.add(btnMoveM);
        toolsButtonGroup.add(btnMoveN);
        toolsButtonGroup.add(btnLine);
        toolsButtonGroup.add(btnQuadratic);
        toolsButtonGroup.add(btnCubic);
        toolsButtonGroup.add(btnSpline);

        btnCursor.setSelected(true);

        add(btnCursor);
        add(btnMoveM);
        add(btnMoveN);
        add(btnLine);
        add(btnQuadratic);
        add(btnCubic);
        add(btnSpline);

    }

    public SelectedTool getTool() {
        return tool;
    }

    public void setTool(SelectedTool tool) {
        this.tool = tool;
    }
}
