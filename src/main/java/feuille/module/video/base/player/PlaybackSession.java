package feuille.module.video.base.player;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.IOException;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Made first by Copilot on VSCODE
 */
public class PlaybackSession implements AutoCloseable {

    private static final int EVENT_END = 0;
    private static final int EVENT_VIDEO = 1;
    private static final int EVENT_AUDIO = 2;
    private static final Object VIDEO_END = new Object();
    private static final Object AUDIO_END = new Object();

    private final NativePlayer nativePlayer;
    private final Pointer nativeHandle;
    private final boolean hasAudio;
    private final int audioRate;
    private final int audioChannels;
    private final MediaInfo mediaInfo;
    private final Consumer<BufferedImage> onFrame;
    private final Consumer<String> onError;
    private final Runnable onFinished;
    private final BlockingQueue<Object> videoFrames = new ArrayBlockingQueue<>(3);
    private final BlockingQueue<Object> audioChunks = new ArrayBlockingQueue<>(16);
    private final AtomicBoolean stopping = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final Object pauseMonitor = new Object();

    private volatile boolean paused;
    private volatile long positionUs;
    private volatile SourceDataLine audioLine;
    private long pauseStartedNanos;
    private long totalPausedNanos;
    private Thread decoderThread;
    private Thread videoThread;
    private Thread audioThread;

    public static PlaybackSession open(
            Path path,
            long startTimeUs,
            long stopTimeUs,
            Consumer<BufferedImage> onFrame,
            Consumer<String> onError,
            Runnable onFinished) throws IOException {
        NativePlayer api;
        try {
            String jnaPath = Objects.requireNonNull(PlaybackSession.class.getResource("/ffp")).getPath();
            System.setProperty("jna.library.path", jnaPath);
            api = NativePlayer.INSTANCE;
        } catch (LinkageError error) {
            throw new IOException("Could not load ffp_native; check jna.library.path", error);
        }

        byte[] errorBuffer = new byte[2048];
        Pointer handle = api.ffp_player_open(
                path.toAbsolutePath().toString(), startTimeUs, stopTimeUs, errorBuffer, errorBuffer.length);
        if (handle == null) {
            throw new IOException(Native.toString(errorBuffer));
        }
        return new PlaybackSession(api, handle, startTimeUs, onFrame, onError, onFinished);
    }

    private PlaybackSession(
            NativePlayer nativePlayer,
            Pointer nativeHandle,
            long startTimeUs,
            Consumer<BufferedImage> onFrame,
            Consumer<String> onError,
            Runnable onFinished) {
        this.nativePlayer = nativePlayer;
        this.nativeHandle = nativeHandle;
        this.positionUs = startTimeUs;
        this.hasAudio = nativePlayer.ffp_player_has_audio(nativeHandle) != 0;
        this.audioRate = nativePlayer.ffp_player_audio_sample_rate();
        this.audioChannels = nativePlayer.ffp_player_audio_channels();
        this.mediaInfo = new MediaInfo(
                nativePlayer.ffp_player_duration_us(nativeHandle),
                nativePlayer.ffp_player_video_width(nativeHandle),
                nativePlayer.ffp_player_video_height(nativeHandle),
                nativePlayer.ffp_player_video_frame_rate(nativeHandle),
                nativePlayer.ffp_player_video_codec(nativeHandle),
                nativePlayer.ffp_player_audio_codec(nativeHandle),
                nativePlayer.ffp_player_source_audio_sample_rate(nativeHandle),
                nativePlayer.ffp_player_source_audio_channels(nativeHandle),
                nativePlayer.ffp_player_bitrate(nativeHandle),
                nativePlayer.ffp_player_format(nativeHandle));
        this.onFrame = onFrame;
        this.onError = onError;
        this.onFinished = onFinished;
    }

    public void start() {
        videoThread = createThread(this::videoLoop, "ffp-video");
        videoThread.start();
        if (hasAudio) {
            audioThread = createThread(this::audioLoop, "ffp-audio");
            audioThread.start();
        }
        decoderThread = createThread(this::decodeLoop, "ffp-decoder");
        decoderThread.start();
    }

    public void setPaused(boolean value) {
        synchronized (pauseMonitor) {
            if (paused == value) {
                return;
            }
            paused = value;
            if (value) {
                pauseStartedNanos = System.nanoTime();
                if (audioLine != null) {
                    audioLine.stop();
                }
            } else {
                totalPausedNanos += System.nanoTime() - pauseStartedNanos;
                if (audioLine != null) {
                    audioLine.start();
                }
                pauseMonitor.notifyAll();
            }
        }
    }

    public boolean isPaused() {
        return paused;
    }

    public long getPositionUs() {
        return positionUs;
    }

    public MediaInfo getMediaInfo() {
        return mediaInfo;
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        stopping.set(true);
        synchronized (pauseMonitor) {
            paused = false;
            pauseMonitor.notifyAll();
        }
        SourceDataLine line = audioLine;
        if (line != null) {
            line.close();
        }
        interrupt(decoderThread);
        interrupt(videoThread);
        interrupt(audioThread);
        join(decoderThread);
        join(videoThread);
        join(audioThread);
        nativePlayer.ffp_player_close(nativeHandle);
    }

    private void decodeLoop() {
        try {
            while (!stopping.get()) {
                int event = nativePlayer.ffp_player_next(nativeHandle);
                if (event == EVENT_END) {
                    signalEnd();
                    SwingUtilities.invokeLater(onFinished);
                    return;
                }
                if (event < 0) {
                    throw new IOException(nativePlayer.ffp_player_error(nativeHandle));
                }
                if (event == EVENT_VIDEO) {
                    videoFrames.put(readVideoFrame());
                } else if (event == EVENT_AUDIO) {
                    audioChunks.put(readAudioChunk());
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception error) {
            if (!stopping.get()) {
                stopping.set(true);
                stopWorkers();
                SwingUtilities.invokeLater(() -> onError.accept(error.getMessage()));
            }
        }
    }

    private VideoFrame readVideoFrame() throws IOException {
        IntByReference width = new IntByReference();
        IntByReference height = new IntByReference();
        LongByReference timestampUs = new LongByReference();
        LongByReference size = new LongByReference();
        Pointer data = nativePlayer.ffp_player_video_data(
                nativeHandle, width, height, timestampUs, size);
        int expectedSize;
        try {
            expectedSize = Math.multiplyExact(Math.multiplyExact(width.getValue(), height.getValue()), 3);
        } catch (ArithmeticException error) {
            throw new IOException("Video frame is too large", error);
        }
        if (data == null || size.getValue() != expectedSize) {
            throw new IOException("Native decoder returned an invalid video frame");
        }

        byte[] pixels = data.getByteArray(0, expectedSize);
        BufferedImage image = new BufferedImage(width.getValue(), height.getValue(), BufferedImage.TYPE_3BYTE_BGR);
        byte[] imagePixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(pixels, 0, imagePixels, 0, pixels.length);
        return new VideoFrame(image, timestampUs.getValue());
    }

    private AudioChunk readAudioChunk() throws IOException {
        LongByReference timestampUs = new LongByReference();
        LongByReference size = new LongByReference();
        Pointer data = nativePlayer.ffp_player_audio_data(nativeHandle, timestampUs, size);
        if (data == null || size.getValue() <= 0 || size.getValue() > Integer.MAX_VALUE) {
            throw new IOException("Native decoder returned invalid audio data");
        }
        return new AudioChunk(data.getByteArray(0, (int) size.getValue()));
    }

    private void videoLoop() {
        long firstTimestampUs = 0;
        boolean firstFrame = true;
        long startNanos = 0;
        try {
            while (!stopping.get()) {
                Object item = videoFrames.take();
                if (item == VIDEO_END) {
                    return;
                }
                VideoFrame frame = (VideoFrame) item;
                if (firstFrame) {
                    firstTimestampUs = frame.timestampUs();
                    startNanos = System.nanoTime();
                    firstFrame = false;
                }
                awaitVideoTime(startNanos + (frame.timestampUs() - firstTimestampUs) * 1_000L);
                if (!stopping.get()) {
                    positionUs = frame.timestampUs();
                    onFrame.accept(frame.image());
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void awaitVideoTime(long targetNanos) throws InterruptedException {
        synchronized (pauseMonitor) {
            while (!stopping.get()) {
                while (paused && !stopping.get()) {
                    pauseMonitor.wait();
                }
                long due = targetNanos + totalPausedNanos;
                long remaining = due - System.nanoTime();
                if (remaining <= 0) {
                    return;
                }
                TimeUnit.NANOSECONDS.timedWait(pauseMonitor, remaining);
            }
        }
    }

    private void audioLoop() {
        SourceDataLine line = null;
        try {
            AudioFormat format = new AudioFormat(
                    audioRate, 16, audioChannels, true, ByteOrder.nativeOrder() == ByteOrder.BIG_ENDIAN);
            line = AudioSystem.getSourceDataLine(format);
            line.open(format);
            audioLine = line;
            synchronized (pauseMonitor) {
                if (!paused) {
                    line.start();
                }
            }

            while (!stopping.get()) {
                Object item = audioChunks.take();
                if (item == AUDIO_END) {
                    line.drain();
                    return;
                }
                byte[] bytes = ((AudioChunk) item).bytes();
                int offset = 0;
                while (offset < bytes.length && !stopping.get()) {
                    int written = line.write(bytes, offset, bytes.length - offset);
                    if (written <= 0) {
                        throw new IOException("Java Sound stopped accepting audio data");
                    }
                    offset += written;
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (LineUnavailableException | IllegalArgumentException | IOException error) {
            if (!stopping.get()) {
                stopping.set(true);
                stopWorkers();
                SwingUtilities.invokeLater(() -> onError.accept("Java Sound output failed: " + error.getMessage()));
            }
        } finally {
            audioLine = null;
            if (line != null) {
                line.close();
            }
        }
    }

    private void signalEnd() throws InterruptedException {
        videoFrames.put(VIDEO_END);
        if (hasAudio) {
            audioChunks.put(AUDIO_END);
        }
    }

    private void stopWorkers() {
        SourceDataLine line = audioLine;
        if (line != null) {
            line.close();
        }
        interrupt(decoderThread);
        interrupt(videoThread);
        interrupt(audioThread);
    }

    private static Thread createThread(Runnable task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        return thread;
    }

    private static void interrupt(Thread thread) {
        if (thread != null) {
            thread.interrupt();
        }
    }

    private static void join(Thread thread) {
        if (thread == null || thread == Thread.currentThread()) {
            return;
        }
        boolean interrupted = false;
        while (thread.isAlive()) {
            try {
                thread.join();
            } catch (InterruptedException exception) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private record VideoFrame(BufferedImage image, long timestampUs) {
    }

    private record AudioChunk(byte[] bytes) {
    }

    public record MediaInfo(
            long durationUs,
            int videoWidth,
            int videoHeight,
            double videoFrameRate,
            String videoCodec,
            String audioCodec,
            int audioSampleRate,
            int audioChannels,
            long bitrate,
            String format) {
    }
}
