package feuille.module.audio.base;

import feuille.io.Exchange;
import feuille.io.db.WaveDB;

import java.awt.image.BufferedImage;
import java.io.File;

public class FFAudio2 {

    private final Exchange exchange;

    public FFAudio2(Exchange exchange){
        this.exchange = exchange;
    }

    public BufferedImage getImage(long ms, boolean isSpectrum){
        File app = new File(new File("").getAbsolutePath());
        File folder = new File(app + "/settings/audio");

        WaveDB db;

        if(isSpectrum){
            db = new WaveDB(exchange, "spectrum");
        }else{
            db = new WaveDB(exchange, "audio");
        }

        return db.get(ms);
    }
}
