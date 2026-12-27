package feuille.scripting.xfx;

import feuille.io.assa.AssEvent;
import feuille.module.editor.base.voyager.Voyager;

import java.util.ArrayList;
import java.util.List;

public class MirrorLetters extends XfxAbstract {

    public MirrorLetters() {
        super("MirrorLetters");
    }

    @Override
    public XfxType getType() {
        return XfxType.MirrorLet;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLetter(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLetter(List<Voyager> voyagers, String preset) {
        List<Voyager> newVoyagers = new ArrayList<>();
        String[] multi = preset.split("\\|");
        for(Voyager v : voyagers){
            setup(v);
            for(int i=0; i<syllables.size(); i++){
                XfxSyllable syl = syllables.get(i);
                for(int j=0; j<syl.getLetters().size(); j++){
                    String s = getSymmetric(multi, j, syl.getLetters().size());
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

    private String getSymmetric(String[] presets, int index, int iter){
        int myIndex;
        if(iter/2 >= index){
            myIndex = Math.min(index, presets.length - 1);
        }else{
            myIndex = Math.min(iter - index - 1, presets.length - 1);
        }
        return presets[myIndex];
    }
}
