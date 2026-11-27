package feuille.document;

import feuille.component.XfxMethod;
import feuille.scripting.xfx.XfxType;
import feuille.util.Loader;

import javax.swing.text.*;

public class XfxStyledDocument extends DefaultStyledDocument {

    public XfxStyledDocument(){

        Style def = StyleContext.getDefaultStyleContext()
                .getStyle(StyleContext.DEFAULT_STYLE);

        Style basicLineStyle = addStyle("basicFxLine", def);
        StyleConstants.setComponent(basicLineStyle,
                new XfxMethod(
                        basicLineStyle,
                        Loader.fromResource("/images/16-line-sfx.png", 16, 16),
                        Loader.language("basicfx.text1", "Basic effect using line")
                )
        );

        Style basicComplexStyle = addStyle("basicFxComplex", def);
        StyleConstants.setComponent(basicComplexStyle,
                new XfxMethod(
                        basicComplexStyle,
                        Loader.fromResource("/images/16-line-sfx.png", 16, 16),
                        Loader.language("basicfx.text2", "Basic effect using complex line")
                )
        );

        Style basicSylStyle = addStyle("basicFxSyllable", def);
        StyleConstants.setComponent(basicSylStyle,
                new XfxMethod(
                        basicSylStyle,
                        Loader.fromResource("/images/16-line-sfx.png", 16, 16),
                        Loader.language("basicfx.text3", "Basic effect using syllables")
                )
        );

        Style basicLetStyle = addStyle("basicFxLetter", def);
        StyleConstants.setComponent(basicLetStyle,
                new XfxMethod(
                        basicLetStyle,
                        Loader.fromResource("/images/16-line-sfx.png", 16, 16),
                        Loader.language("basicfx.text4", "Basic effect using letters")
                )
        );

        Style randomLineStyle = addStyle("randomFxLine", def);
        StyleConstants.setComponent(randomLineStyle,
                new XfxMethod(
                        randomLineStyle,
                        Loader.fromResource("/images/16-dice-sfx.png", 16, 16),
                        Loader.language("randomfx.text1", "Random effect using line")
                )
        );

        Style randomComplexStyle = addStyle("randomFxComplex", def);
        StyleConstants.setComponent(randomComplexStyle,
                new XfxMethod(
                        randomComplexStyle,
                        Loader.fromResource("/images/16-dice-sfx.png", 16, 16),
                        Loader.language("randomfx.text2", "Random effect using complex line")
                )
        );

        Style randomSylStyle = addStyle("randomFxSyllable", def);
        StyleConstants.setComponent(randomSylStyle,
                new XfxMethod(
                        randomSylStyle,
                        Loader.fromResource("/images/16-dice-sfx.png", 16, 16),
                        Loader.language("randomfx.text3", "Random effect using syllables")
                )
        );

        Style randomLetStyle = addStyle("randomFxLetter", def);
        StyleConstants.setComponent(randomLetStyle,
                new XfxMethod(
                        randomLetStyle,
                        Loader.fromResource("/images/16-dice-sfx.png", 16, 16),
                        Loader.language("randomfx.text4", "Random effect using letters")
                )
        );

        Style periodLineStyle = addStyle("periodFxLine", def);
        StyleConstants.setComponent(periodLineStyle,
                new XfxMethod(
                        periodLineStyle,
                        Loader.fromResource("/images/16-cycle-sfx.png", 16, 16),
                        Loader.language("periodfx.text1", "Period effect using line")
                )
        );

        Style periodComplexStyle = addStyle("periodFxComplex", def);
        StyleConstants.setComponent(periodComplexStyle,
                new XfxMethod(
                        periodComplexStyle,
                        Loader.fromResource("/images/16-cycle-sfx.png", 16, 16),
                        Loader.language("periodfx.text2", "Period effect using complex line")
                )
        );

        Style periodSylStyle = addStyle("periodFxSyllable", def);
        StyleConstants.setComponent(periodSylStyle,
                new XfxMethod(
                        periodSylStyle,
                        Loader.fromResource("/images/16-cycle-sfx.png", 16, 16),
                        Loader.language("periodfx.text3", "Period effect using syllables")
                )
        );

        Style periodLetStyle = addStyle("periodFxLetter", def);
        StyleConstants.setComponent(periodLetStyle,
                new XfxMethod(
                        periodLetStyle,
                        Loader.fromResource("/images/16-cycle-sfx.png", 16, 16),
                        Loader.language("periodfx.text4", "Period effect using letters")
                )
        );

        Style mirrorLineStyle = addStyle("mirrorFxLine", def);
        StyleConstants.setComponent(mirrorLineStyle,
                new XfxMethod(
                        mirrorLineStyle,
                        Loader.fromResource("/images/16-mirror.png", 16, 16),
                        Loader.language("mirrorfx.text1", "Mirror effect using line")
                )
        );

        Style mirrorComplexStyle = addStyle("mirrorFxComplex", def);
        StyleConstants.setComponent(mirrorComplexStyle,
                new XfxMethod(
                        mirrorComplexStyle,
                        Loader.fromResource("/images/16-mirror.png", 16, 16),
                        Loader.language("mirrorfx.text2", "Mirror effect using complex line")
                )
        );

        Style mirrorSylStyle = addStyle("mirrorFxSyllable", def);
        StyleConstants.setComponent(mirrorSylStyle,
                new XfxMethod(
                        mirrorSylStyle,
                        Loader.fromResource("/images/16-mirror.png", 16, 16),
                        Loader.language("mirrorfx.text3", "Mirror effect using syllables")
                )
        );

        Style mirrorLetStyle = addStyle("mirrorFxLetter", def);
        StyleConstants.setComponent(mirrorLetStyle,
                new XfxMethod(
                        mirrorLetStyle,
                        Loader.fromResource("/images/16-mirror.png", 16, 16),
                        Loader.language("mirrorfx.text4", "Mirror effect using letters")
                )
        );
    }

    @Override
    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        if(str == null) return;
        super.insertString(offs, str, a);
    }

    public void add(XfxType type) throws BadLocationException {
        switch(type){
            case BasicLine -> insertString(getLength(), "basicFxLine;", getStyle("basicFxLine"));
            case BasicComplex -> insertString(getLength(), "basicFxComplex;", getStyle("basicFxComplex"));
            case BasicSyl -> insertString(getLength(), "basicFxSyllable;", getStyle("basicFxSyllable"));
            case BasicLet -> insertString(getLength(), "basicFxLetter;", getStyle("basicFxLetter"));
            case RandomLine -> insertString(getLength(), "randomFxLine;", getStyle("randomFxLine"));
            case RandomComplex -> insertString(getLength(), "randomFxComplex;", getStyle("randomFxComplex"));
            case RandomSyl -> insertString(getLength(), "randomFxSyllable;", getStyle("randomFxSyllable"));
            case RandomLet -> insertString(getLength(), "randomFxLetter;", getStyle("randomFxLetter"));
            case PeriodLine -> insertString(getLength(), "periodFxLine;", getStyle("periodFxLine"));
            case PeriodComplex -> insertString(getLength(), "periodFxComplex;", getStyle("periodFxComplex"));
            case PeriodSyl -> insertString(getLength(), "periodFxSyllable;", getStyle("periodFxSyllable"));
            case PeriodLet -> insertString(getLength(), "periodFxLetter;", getStyle("periodFxLetter"));
            case MirrorLine -> insertString(getLength(), "mirrorFxLine;", getStyle("mirrorFxLine"));
            case MirrorComplex -> insertString(getLength(), "mirrorFxComplex;", getStyle("mirrorFxComplex"));
            case MirrorSyl -> insertString(getLength(), "mirrorFxSyllable;", getStyle("mirrorFxSyllable"));
            case MirrorLet -> insertString(getLength(), "mirrorFxLetter;", getStyle("mirrorFxLetter"));
        }
    }
}
