package feuille.module.editor.base.bookmark;

import feuille.util.DrawColor;

public class TranslatedBookmark extends Bookmark {
    public TranslatedBookmark(String name) {
        super(name);
        bookmarkType = "Translated bookmark";
        color = DrawColor.deep_pink.getColor();
    }
}
