package feuille.module.editor.base.bookmark;

import feuille.util.DrawColor;

public class KaraokeBookmark extends Bookmark {
    public KaraokeBookmark(String name) {
        super(name);
        bookmarkType = "Karaoke bookmark";
        color = DrawColor.chocolate.getColor();
    }
}
