package feuille.scripting.xfx;

import feuille.module.editor.base.voyager.Voyager;

import java.util.List;

public class BasicComplex extends XfxAbstract {

    public BasicComplex() {
        super("BasicComplex");
    }

    @Override
    public XfxType getType() {
        return XfxType.BasicComplex;
    }

    @Override
    public List<Voyager> doKaraoke(List<Voyager> voyagers, String preset) {
        return doKaraokeByLineComplex(voyagers, preset);
    }

    private List<Voyager> doKaraokeByLineComplex(List<Voyager> voyagers, String preset) {
        return List.of();
    }

}
