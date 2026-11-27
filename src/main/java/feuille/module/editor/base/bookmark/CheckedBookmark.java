package feuille.module.editor.base.bookmark;

import feuille.util.DrawColor;

public class CheckedBookmark extends Bookmark {
    public CheckedBookmark(String name) {
        super(name);
        bookmarkType = "Checked bookmark";
        color = DrawColor.gold.getColor();
    }
}
