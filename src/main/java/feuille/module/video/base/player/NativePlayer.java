package feuille.module.video.base.player;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;

import java.io.File;
import java.util.Objects;

/**
 * Made first by Copilot on VSCODE
 */
public interface NativePlayer extends Library {

    NativePlayer INSTANCE = Loader.loadPlayer();

    Pointer ffp_player_open(String path, long startTimeUs, long stopTimeUs, byte[] error, int errorCapacity);

    int ffp_player_has_audio(Pointer player);

    long ffp_player_duration_us(Pointer player);

    int ffp_player_video_width(Pointer player);

    int ffp_player_video_height(Pointer player);

    double ffp_player_video_frame_rate(Pointer player);

    String ffp_player_video_codec(Pointer player);

    String ffp_player_audio_codec(Pointer player);

    int ffp_player_source_audio_sample_rate(Pointer player);

    int ffp_player_source_audio_channels(Pointer player);

    long ffp_player_bitrate(Pointer player);

    String ffp_player_format(Pointer player);

    int ffp_player_audio_sample_rate();

    int ffp_player_audio_channels();

    int ffp_player_next(Pointer player);

    long ffp_player_position_us(Pointer player);

    Pointer ffp_player_video_data(
            Pointer player,
            IntByReference width,
            IntByReference height,
            LongByReference timestampUs,
            LongByReference size);

    Pointer ffp_player_audio_data(
            Pointer player,
            LongByReference timestampUs,
            LongByReference size);

    String ffp_player_error(Pointer player);

    void ffp_player_close(Pointer player);

    class Loader {
        // The raw library
        private final NativePlayer player;

        private Loader() {
            // OS choices
            String osName = System.getProperty("os.name");
            int platform = Platform.getOSType();
            switch(platform) {
                case Platform.LINUX -> osName = "linux-x86-64";
                case Platform.WINDOWS -> osName = "win32-x86-64";
                case Platform.MAC -> osName = "mac";
            }

            // External path
            File app = new File(new File("").getAbsolutePath());
            File folder = new File(app + File.separator + "settings" +  File.separator + "ext");

            // The path where the shared library is
            String libPath = new File(folder, osName).getPath();

            // The linkage
            System.setProperty("jna.library.path", libPath);

            // The instance
            player = Native.load("ffp_native", NativePlayer.class);
        }

        static NativePlayer loadPlayer() {
            return new NativePlayer.Loader().player;
        }
    }
}
