package feuille.module.editor.base.bookmark;

import java.awt.*;

public class TimedBookmark extends Bookmark {
    public TimedBookmark(String name) {
        super(name);
        bookmarkType = "Timed bookmark";
        color = Color.blue;
    }
}
