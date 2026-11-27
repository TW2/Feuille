package feuille.scripting.xfx;

import feuille.module.editor.base.voyager.Voyager;

import java.util.List;

public class MirrorComplex extends XfxAbstract {
    public MirrorComplex() {
        super("MirrorComplex");
    }

    @Override
    public XfxType getType() {
        return XfxType.MirrorComplex;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLineComplex(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLineComplex(List<Voyager> voyagers, String preset) {
        String[] multi = preset.split("\\|");
        return List.of();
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
