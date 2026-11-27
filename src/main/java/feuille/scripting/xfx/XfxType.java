package feuille.scripting.xfx;

import java.util.ArrayList;
import java.util.List;

public enum XfxType {
    BasicLine("basicFxLine"),
    BasicComplex("basicFxComplex"),
    BasicSyl("basicFxSyllable"),
    BasicLet("basicFxLetter"),

    RandomLine("randomFxLine"),
    RandomComplex("randomFxComplex"),
    RandomSyl("randomFxSyllable"),
    RandomLet("randomFxLetter"),

    PeriodLine("periodFxLine"),
    PeriodComplex("periodFxComplex"),
    PeriodSyl("periodFxSyllable"),
    PeriodLet("periodFxLetter"),

    MirrorLine("mirrorFxLine"),
    MirrorComplex("mirrorFxComplex"),
    MirrorSyl("mirrorFxSyllable"),
    MirrorLet("mirrorFxLetter");

    final String description;

    XfxType(String description){
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static List<XfxType> of(String text){
        List<XfxType> types = new ArrayList<>();
        for(XfxType xfx : values()){
            if(text.toLowerCase().contains(xfx.getDescription().toLowerCase())){
                types.add(xfx);
            }
        }
        return types;
    }
}
