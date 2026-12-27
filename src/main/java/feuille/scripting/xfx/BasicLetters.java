package feuille.scripting.xfx;

import feuille.io.assa.AssEvent;
import feuille.module.editor.base.voyager.Voyager;

import java.util.ArrayList;
import java.util.List;

public class BasicLetters extends XfxAbstract {

    public BasicLetters() {
        super("BasicLetters");
    }

    @Override
    public XfxType getType() {
        return XfxType.BasicLet;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLetter(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLetter(List<Voyager> voyagers, String preset) {
        List<Voyager> newVoyagers = new ArrayList<>();
        for(Voyager v : voyagers){
            setup(v);
            for(int i=0; i<syllables.size(); i++){
                XfxSyllable syl = syllables.get(i);
                for(int j=0; j<syl.getLetters().size(); j++){
                    String s = preset;
                    s = replaceVariables(s, i, j);
//                    s = doCalculation(s);
                    Voyager nVoyager = new Voyager();
                    nVoyager.setLanguage(v.getLanguage());
                    AssEvent ae = v.getEvent();
                    ae.setText("{"+s+"}"+syl.getLetters().get(j).getCharacter());
                    nVoyager.setEvent(ae);
                    newVoyagers.add(nVoyager);
                }
            }
        }
        return newVoyagers;
    }
}
