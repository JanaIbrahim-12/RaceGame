package audio;

import app.Settings;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class AudioManager {
    private static final AudioManager INSTANCE = new AudioManager();
    public static AudioManager get() { return INSTANCE; }

    private static final int POOL = 3;

    private final Map<String, Sfx> sfx = new HashMap<>();
    private final EngineSynth engine = new EngineSynth();
    private MediaPlayer music;
    private boolean clipsAvailable = true;

    private AudioManager() {}

    public void initialize() {
        engine.setVolume(Settings.getSfxVolume() * 0.6);
    }

    public double getMusicVolume() { return Settings.getMusicVolume(); }
    public double getSfxVolume() { return Settings.getSfxVolume(); }
    public boolean isMuted() { return Settings.isMuted(); }

    public void setMusicVolume(double v) {
        Settings.setMusicVolume(v);
        if (music != null) music.setVolume(Settings.getMusicVolume());
    }

    public void setSfxVolume(double v) {
        Settings.setSfxVolume(v);
        engine.setVolume(Settings.getSfxVolume() * 0.6);
    }

    public void setMuted(boolean m) {
        Settings.setMuted(m);
        if (music != null) music.setMute(m);
        engine.setSilent(m);
    }

    public void playSfx(String name) {
        if (name == null || name.isEmpty() || Settings.isMuted()) return;
        Sfx s = sfx.computeIfAbsent(name, this::load);
        if (s != null) s.play(Settings.getSfxVolume());
    }

    private Sfx load(String name) {
        URL url = getClass().getResource("/audio/sfx/" + name + ".wav");
        if (url != null) {
            try { return new Sfx(new AudioClip(url.toExternalForm()), null); } catch (RuntimeException ignored) { }
        }
        byte[] pcm = SoundSynth.build(name);
        if (pcm == null || !clipsAvailable) return null;
        try {
            AudioFormat fmt = new AudioFormat(SoundSynth.RATE, 16, 1, true, false);
            Clip[] clips = new Clip[POOL];
            for (int i = 0; i < POOL; i++) {
                clips[i] = AudioSystem.getClip();
                clips[i].open(fmt, pcm, 0, pcm.length);
            }
            return new Sfx(null, clips);
        } catch (Exception | LinkageError e) {
            clipsAvailable = false;
            return null;
        }
    }

    public void startEngine() { engine.setSilent(Settings.isMuted()); engine.start(); }
    public void stopEngine() { engine.stop(); }

    public void setEngine(int voice, double speedRatio, double throttle) { engine.setVoice(voice, speedRatio, throttle); }
    public void setEnginePaused(boolean paused) { engine.setSilent(paused || Settings.isMuted()); }

    public void playMusic(String name) {
        stopMusic();
        URL url = getClass().getResource("/audio/music/" + name + ".wav");
        if (url == null) return;
        try {
            music = new MediaPlayer(new Media(url.toExternalForm()));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(Settings.getMusicVolume());
            music.setMute(Settings.isMuted());
            music.play();
        } catch (RuntimeException ignored) { music = null; }
    }

    public void stopMusic() {
        if (music != null) { music.stop(); music.dispose(); music = null; }
    }

    private static final class Sfx {
        private final AudioClip file;
        private final Clip[] clips;
        private int next;

        Sfx(AudioClip file, Clip[] clips) { this.file = file; this.clips = clips; }

        void play(double volume) {
            if (file != null) { file.play(volume); return; }
            Clip c = clips[next];
            next = (next + 1) % clips.length;
            c.stop();
            c.setFramePosition(0);
            if (c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl g = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                float db = (float) (20 * Math.log10(Math.max(volume, 0.0001)));
                g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), db)));
            }
            c.start();
        }
    }
}
