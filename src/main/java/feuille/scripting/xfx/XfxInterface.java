package feuille.scripting.xfx;

import feuille.module.editor.base.voyager.Voyager;

import java.util.List;

public interface XfxInterface {
    String getName();
    XfxType getType();
    List<Voyager> doKaraoke(List<Voyager> voyagers, String preset);
}
