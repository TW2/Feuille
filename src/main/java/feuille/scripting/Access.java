package feuille.scripting;

import feuille.io.Exchange;
import feuille.module.editor.base.bookmark.Bookmark;
import feuille.module.editor.base.bookmark.KaraokeBookmark;
import feuille.module.editor.base.voyager.Voyager;

import java.util.ArrayList;
import java.util.List;

public class Access {

    private final Exchange exchange;
    private final List<Voyager> karaoke;

    public Access(Exchange exchange){
        this.exchange = exchange;
        karaoke = new ArrayList<>();
    }

    public void setKaraoke(String bookmarkName){
        karaoke.clear();
        for(Voyager v : exchange.getVoyagersTable().getVoyagers()){
            for(Bookmark b : v.getBookmarks()){
                if(b instanceof KaraokeBookmark k){
                    if(k.getName().equalsIgnoreCase(bookmarkName)){
                        karaoke.add(v);
                    }
                }
            }
        }
    }
}
