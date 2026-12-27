package feuille.scripting.xfx;

import feuille.io.assa.AssEvent;
import feuille.module.editor.base.voyager.Voyager;

import java.util.ArrayList;
import java.util.List;

public class PeriodSyllables extends XfxAbstract {

    private int counter = 0;

    public PeriodSyllables() {
        super("PeriodSyllables");
    }

    @Override
    public XfxType getType() {
        return XfxType.PeriodSyl;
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
                String s = getCurrent(multi);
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

    private String getCurrent(String[] presets){
        String result = presets[counter];
        counter++;
        if(counter >= presets.length){
            counter = 0;
        }
        return result;
    }
}
