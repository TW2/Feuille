package feuille.module.editor.base.bookmark;

import java.awt.*;

public class CompletedBookmark extends Bookmark {
    public CompletedBookmark(String name) {
        super(name);
        bookmarkType = "Completed bookmark";
        color = Color.green;
    }
}
