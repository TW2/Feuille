package feuille.module.audio.base;

import feuille.io.Exchange;
import feuille.io.db.WaveDB;

import java.awt.image.BufferedImage;

public class FFAudio2 {

    private final WaveDB forWaveform;
    private final WaveDB forSpectrum;

    public FFAudio2(Exchange exchange){
        forWaveform = new WaveDB(exchange, "audio");
        forSpectrum = new WaveDB(exchange, "spectrum");
    }

    public BufferedImage getImage(long ms, boolean isSpectrum){
        return isSpectrum ? forSpectrum.get(ms) : forWaveform.get(ms);
    }
}
