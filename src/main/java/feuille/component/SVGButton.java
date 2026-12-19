package feuille.component;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

public class SVGButton extends JButton {

    private SVGDocument svgDocument;

    private SVGDocument mainSVGDocument;
    private SVGDocument pressedSVGDocument;
    private SVGDocument onOverSVGDocument;

    /**
     * Load a SVG resources on top of button
     * @param w wanted width
     * @param h wanted height
     * @param res res[0] is the main resource, res[1] is the pressed resource and res[2] is the on over resource
     */
    public SVGButton(int w, int h, String... res) {
        super();

        setPreferredSize(new Dimension(w, h));

        SVGLoader loader = new SVGLoader();

        if(res != null && res.length > 0) {
            try{
                URL urlNormal = SVGButton.class.getResource(res[0]);
                mainSVGDocument = loader.load(urlNormal);
            }catch(Exception _){
                mainSVGDocument = null;
            }
        }else{
            mainSVGDocument = null;
        }

        if(res != null && res.length > 1){
            try{
                URL urlPressed = SVGButton.class.getResource(res[1]);
                pressedSVGDocument = loader.load(urlPressed);
            }catch(Exception _){
                pressedSVGDocument = null;
            }
        }else{
            pressedSVGDocument = null;
        }

        if(res != null && res.length > 2){
            try{
                URL urlOver = SVGButton.class.getResource(res[2]);
                onOverSVGDocument = loader.load(urlOver);
            }catch(Exception _){
                onOverSVGDocument = null;
            }
        }else{
            onOverSVGDocument = null;
        }

        svgDocument = mainSVGDocument;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);

                if(pressedSVGDocument != null){
                    svgDocument = pressedSVGDocument;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                super.mouseReleased(e);

                if(pressedSVGDocument != null){
                    svgDocument = mainSVGDocument;
                    repaint();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                super.mouseEntered(e);

                if(onOverSVGDocument != null){
                    svgDocument = onOverSVGDocument;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                super.mouseExited(e);

                if(onOverSVGDocument != null){
                    svgDocument = mainSVGDocument;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if(svgDocument != null){
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            svgDocument.render(this, g2d, new ViewBox(3, 3, getWidth() - 6, getHeight() - 6));
        }
    }

    public void setMainSVGFromResource(String resource){
        try{
            SVGLoader loader = new SVGLoader();
            URL url = SVGButton.class.getResource(resource);
            mainSVGDocument = loader.load(url);
            repaint();
        }catch(Exception _) {

        }
    }

    public void setPressedStateSVGFromResource(String resource){
        try{
            SVGLoader loader = new SVGLoader();
            URL url = SVGButton.class.getResource(resource);
            pressedSVGDocument = loader.load(url);
            repaint();
        }catch(Exception _) {

        }
    }

    public void setOnOverStateSVGFromResource(String resource){
        try{
            SVGLoader loader = new SVGLoader();
            URL url = SVGButton.class.getResource(resource);
            onOverSVGDocument = loader.load(url);
            repaint();
        }catch(Exception _) {

        }
    }
}
