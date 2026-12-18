package app;

import java.util.prefs.Preferences;

public final class Settings {
    private static final Preferences PREFS = Preferences.userNodeForPackage(Settings.class);

    private static double musicVolume = load("music", 0.5);
    private static double sfxVolume = load("sfx", 0.8);
    private static boolean muted = load("muted", false);
    private static boolean screenShake = load("shake", true);
    private static boolean particles = load("particles", true);
    private static boolean controlsHint = load("hint", true);

    private Settings() {}

    public static double getMusicVolume() { return musicVolume; }
    public static double getSfxVolume() { return sfxVolume; }
    public static boolean isMuted() { return muted; }
    public static boolean isScreenShake() { return screenShake; }
    public static boolean isParticles() { return particles; }
    public static boolean isControlsHint() { return controlsHint; }

    public static void setMusicVolume(double v) { musicVolume = clamp(v); save("music", musicVolume); }
    public static void setSfxVolume(double v) { sfxVolume = clamp(v); save("sfx", sfxVolume); }
    public static void setMuted(boolean v) { muted = v; save("muted", v); }
    public static void setScreenShake(boolean v) { screenShake = v; save("shake", v); }
    public static void setParticles(boolean v) { particles = v; save("particles", v); }
    public static void setControlsHint(boolean v) { controlsHint = v; save("hint", v); }

    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }

    private static double load(String key, double def) {
        try { return PREFS.getDouble(key, def); } catch (RuntimeException e) { return def; }
    }

    private static boolean load(String key, boolean def) {
        try { return PREFS.getBoolean(key, def); } catch (RuntimeException e) { return def; }
    }

    private static void save(String key, double v) {
        try { PREFS.putDouble(key, v); } catch (RuntimeException ignored) { }
    }

    private static void save(String key, boolean v) {
        try { PREFS.putBoolean(key, v); } catch (RuntimeException ignored) { }
    }
}
