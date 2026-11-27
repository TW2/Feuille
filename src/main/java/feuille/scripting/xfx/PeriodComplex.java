package feuille.scripting.xfx;

import feuille.module.editor.base.voyager.Voyager;

import java.util.List;

public class PeriodComplex extends XfxAbstract {

    private int counter = 0;

    public PeriodComplex() {
        super("PeriodComplex");
    }

    @Override
    public XfxType getType() {
        return XfxType.PeriodComplex;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLineComplex(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLineComplex(List<Voyager> voyagers, String preset) {
        String[] multi = preset.split("\\|");
        return List.of();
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
