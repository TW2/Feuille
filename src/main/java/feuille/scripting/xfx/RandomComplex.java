package feuille.scripting.xfx;

import feuille.module.editor.base.voyager.Voyager;

import java.util.List;

public class RandomComplex extends XfxAbstract {

    public RandomComplex() {
        super("RandomComplex");
    }

    @Override
    public XfxType getType() {
        return XfxType.RandomComplex;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLineComplex(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLineComplex(List<Voyager> voyagers, String preset) {
        String[] multi = preset.split("\\|");
        return List.of();
    }

    private String getSurprise(String[] presets){
        int r = (int)(Math.random() * (presets.length + 1));
        return presets[r];
    }
}
