package feuille.scripting.xfx;

import feuille.io.assa.AssEvent;
import feuille.module.editor.base.voyager.Voyager;

import java.util.ArrayList;
import java.util.List;

public class RandomSyllables extends XfxAbstract {

    public RandomSyllables() {
        super("RandomSyllables");
    }

    @Override
    public XfxType getType() {
        return XfxType.RandomSyl;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeBySyllable(voyagers, preset);
    }

    private List<Voyager> doKaraokeBySyllable(List<Voyager> voyagers, String preset) {
        List<Voyager> newVoyagers = new ArrayList<>();
        String[] multi = preset.split("\\|");
        for(Voyager v : voyagers){
            setup(v);
            for(int i=0; i<syllables.size(); i++){
                XfxSyllable syl = syllables.get(i);
                String s = getSurprise(multi);
                for(int j=0; j<syl.getLetters().size(); j++){
                    s = replaceVariables(s, i, j);
                }
//                s = doCalculation(s);
                Voyager nVoyager = new Voyager();
                nVoyager.setLanguage(v.getLanguage());
                AssEvent ae = v.getEvent();
                ae.setText("{"+s+"}"+syl.getSyllable());
                nVoyager.setEvent(ae);
                newVoyagers.add(nVoyager);
            }
        }
        return newVoyagers;
    }

    private String getSurprise(String[] presets){
        int r = (int)(Math.random() * (presets.length + 1));
        return presets[r];
    }
}
