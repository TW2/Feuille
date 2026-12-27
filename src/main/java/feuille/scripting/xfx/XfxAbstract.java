package feuille.scripting.xfx;

import feuille.module.editor.base.voyager.Voyager;
//import feuille.scripting.Calculation;

import java.util.ArrayList;
import java.util.List;

public abstract class XfxAbstract implements XfxInterface {

    protected final String name;
    protected final List<XfxSyllable> syllables;

    public XfxAbstract(String name) {
        this.name = name.isEmpty() ? "Unknown Xfx Effects Maker" : name;
        syllables = new ArrayList<>();
    }

    @Override
    public String getName() {
        return name;
    }

    public void setup(Voyager voyager){
        if(!voyager.getEvent().getText().toLowerCase().contains("\\k")) return;
        String[] t = voyager.getEvent().getText().split("\\{");

        for(int i=1; i<t.length; i++){
            XfxSyllable syllable = new XfxSyllable();
            syllable.setup(t[i]);
            syllables.add(syllable);
        }
    }

//    public String doCalculation(String expression){
//        return Calculation.calculate(expression);
//    }

    public String replaceVariables(String expression, int sylIndex, int letIndex){
        String n = expression;
        // Syllable
        n = n.replace("%ssK", Integer.toString(syllables.get(sylIndex).getMsStart() / 10));
        n = n.replace("%seK", Integer.toString(syllables.get(sylIndex).getMsEnd() / 10));
        n = n.replace("%sdK", Integer.toString(syllables.get(sylIndex).getMsDuration() / 10));
        // Letter
        n = n.replace("%lsK", Integer.toString(syllables.get(sylIndex).getLetters().get(letIndex).getStartMs() / 10));
        n = n.replace("%leK", Integer.toString(syllables.get(sylIndex).getLetters().get(letIndex).getEndMs() / 10));
        n = n.replace("%ldK", Integer.toString(syllables.get(sylIndex).getLetters().get(letIndex).getDurationMs() / 10));

        return n;
    }
}
