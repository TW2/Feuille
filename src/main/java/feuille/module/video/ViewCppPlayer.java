package feuille.module.video;

import feuille.io.Exchange;
import feuille.module.video.base.image.AssSubtitleController;
import feuille.module.video.base.image.VideoSurface;
import feuille.module.video.base.player.PlaybackSession;
import feuille.module.video.base.subs.LibassSubtitleRenderer;
import feuille.module.video.base.wave.Playground;
import feuille.util.Loader;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Asked Copilot on VSCODE and adapted by TW2 (Chien-Rouge)
 * -
 * This class represents a video main panel.
 * This panel calls two entities which are:
 * - ASS JComponent to display on a separated component the subtitles
 * - Audio (playground)
 * This panel works only with FFP library
 * (C++ CMAKE cross-platform code targeting Windows, Linux and macOS)
 */
public class ViewCppPlayer extends JPanel {

    private final Exchange exchange;
    private final LibassSubtitleRenderer renderer;
    private final AssSubtitleController subtitles;
    private final Playground playground;
    private final VideoPanel videoPanel;

    // Specific to video player:
    private final ExecutorService lifecycle = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "ffp-session-manager");
        thread.setDaemon(true);
        return thread;
    });
    private volatile PlaybackSession session;
    private volatile long generation;
    private volatile boolean closing;
    private Path path = null;
    private final Timer positionTimer = new Timer(100, event -> updatePosition());
    private long currentUs = 0L;
    private long soundHasCrashedUs = 0L;
    private long durationUs = 0L;
    private boolean soundHasCrashed = false;

    public ViewCppPlayer(Exchange exchange) {
        this.exchange = exchange;
        playground = new Playground(exchange);

        //------------------------------ UI
        int videoWidth = 1920;
        int videoHeight = 1080;

        videoPanel = new VideoPanel();

        renderer = new LibassSubtitleRenderer(videoWidth, videoHeight);
        VideoSurface surface = new VideoSurface(videoPanel);

        subtitles = new AssSubtitleController(
                renderer,
                surface.getSubtitleOverlay(),
                this::getMsPosition
        );

        positionTimer.start();

        setLayout(new BorderLayout());
        add(surface, BorderLayout.CENTER);
    }

    public long getMsPosition() {
        PlaybackSession current = session;
        if (current == null) return 0;
        long us = current.getPositionUs();
        return us < 0 ? -1L : us / 1_000L;
    }

    public void free(){
        shutdown();
        subtitles.close();
        renderer.close();
    }

    public void updatePosition(){
        PlaybackSession current = session;
        if (current == null) return;
        currentUs = current.getPositionUs();
        durationUs = current.getMediaInfo().durationUs();
    }

    public AssSubtitleController getSubtitles() {
        return subtitles;
    }

    public void openMedia(String mediaPath) {
        path = Paths.get(mediaPath);
    }

    public void play(long startUs, long endUs){
        long request = ++generation;
        videoPanel.setImage(null);

        lifecycle.execute(() -> {
            closeCurrentSession();
            if (closing || request != generation) {
                return;
            }
            try {
                PlaybackSession next = PlaybackSession.open(
                        path,
                        startUs >= 0 ? startUs : 0,
                        endUs > startUs ? endUs : -1,
                        image -> SwingUtilities.invokeLater(() -> {
                            if (request == generation) {
                                videoPanel.setImage(image);
                            }
                        }),
                        message -> {
                            Loader.consoleInfo(message);
                            soundHasCrashedUs = currentUs;
                            if (!closing) {
                                lifecycle.execute(() -> {
                                    if (request == generation) {
                                        closeCurrentSession();
                                    }
                                });
                            }
                            soundHasCrashed = message.equals("Java Sound output failed: Java Sound stopped accepting audio data");
                        },
                        () -> Loader.consoleInfo("Playback finished"));
                session = next;
                next.start(); // Play
            } catch (Exception error) {
                Loader.dialogErr("Could not open media: " + error.getMessage());
            }
        });

        // Start a count thread
        playground.usDiscovered(startUs, endUs);
        playground.play(); // Thread for drawing
    }

    public void pause(){
        if(soundHasCrashed){
            soundHasCrashed = false;
            play(soundHasCrashedUs, durationUs);
        }else{
            // Playback
            PlaybackSession current = session;
            if (current == null) {
                return;
            }

            boolean pause = !current.isPaused();
            current.setPaused(pause);

            playground.pause(); // Thread for drawing
        }
    }

    public void stop(){
        // Playback
        ++generation;
        videoPanel.setImage(null);
        lifecycle.execute(this::closeCurrentSession);

        playground.stop(); // Thread for drawing
    }

    private static final class VideoPanel extends JComponent {
        private BufferedImage image;

        void setImage(BufferedImage image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (image == null) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.min(
                    (double) getWidth() / image.getWidth(),
                    (double) getHeight() / image.getHeight());
            int width = (int) (image.getWidth() * scale);
            int height = (int) (image.getHeight() * scale);
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;
            g.drawImage(image, x, y, width, height, null);
            g.dispose();
        }
    }

    private void shutdown() {
        if (closing) {
            return;
        }
        closing = true;
        ++generation;
        positionTimer.stop();
        lifecycle.execute(() -> {
            closeCurrentSession();
            lifecycle.shutdown();
        });
    }

    private void closeCurrentSession() {
        PlaybackSession current = session;
        session = null;
        if (current != null) {
            current.close();
        }
    }
}
