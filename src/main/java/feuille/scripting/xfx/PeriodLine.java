package feuille.scripting.xfx;

import feuille.io.assa.AssEvent;
import feuille.module.editor.base.voyager.Voyager;

import java.util.ArrayList;
import java.util.List;

public class PeriodLine extends XfxAbstract {

    private int counter = 0;

    public PeriodLine() {
        super("PeriodLine");
    }

    @Override
    public XfxType getType() {
        return XfxType.PeriodLine;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLine(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLine(List<Voyager> voyagers, String preset) {
        List<Voyager> newVoyagers = new ArrayList<>();
        String[] multi = preset.split("\\|");
        for(Voyager v : voyagers){
            setup(v);
            StringBuilder sb = new StringBuilder();
            for(int i=0; i<syllables.size(); i++){
                XfxSyllable syl = syllables.get(i);
                String s1 = getCurrent(multi);
                for(int j=0; j<syl.getLetters().size(); j++){
                    s1 = replaceVariables(s1, i, j);
                }
//                String s2 = doCalculation(s1);
//                sb.append("{").append(s2).append("}").append(syl.getSyllable());
            }
            Voyager nVoyager = new Voyager();
            nVoyager.setLanguage(v.getLanguage());
            AssEvent ae = v.getEvent();
            ae.setText(sb.toString());
            nVoyager.setEvent(ae);
            newVoyagers.add(nVoyager);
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
