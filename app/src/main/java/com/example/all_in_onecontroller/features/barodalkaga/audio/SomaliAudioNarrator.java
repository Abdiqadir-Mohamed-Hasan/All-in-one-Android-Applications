package com.example.all_in_onecontroller.features.barodalkaga.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

import com.example.all_in_onecontroller.BuildConfig;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Neural Somali Text-to-Speech narrator powered by Microsoft Azure AI Speech
 * (default voice: so-SO-MuuseNeural — Male native Somali) with automatic
 * local MP3 caching for instant offline replay.
 */
public class SomaliAudioNarrator {

    public static final String VOICE_MUUSE = "so-SO-MuuseNeural";
    public static final String VOICE_UBAX = "so-SO-UbaxNeural";

    public interface Callback {
        void onLoading();
        void onPlaying();
        void onCompleted();
        void onError(String message);
    }

    private final Context appContext;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private MediaPlayer mediaPlayer;
    private volatile boolean cancelled = false;

    public SomaliAudioNarrator(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    /**
     * Plays Somali narration using so-SO-MuuseNeural (Male).
     * Uses cached MP3 on disk if already synthesized; otherwise fetches from Azure Speech REST API.
     */
    public void play(String articleKey, String somaliText, Callback callback) {
        play(articleKey, somaliText, VOICE_MUUSE, callback);
    }

    public void play(String articleKey, String somaliText, String voiceName, Callback callback) {
        stop();
        cancelled = false;

        if (somaliText == null || somaliText.trim().isEmpty()) {
            if (callback != null) callback.onError("No Somali text available to narrate.");
            return;
        }

        String safeVoice = (voiceName == null || voiceName.isEmpty()) ? VOICE_MUUSE : voiceName;
        File cacheFile = getCacheFile(articleKey, safeVoice);

        if (cacheFile.exists() && cacheFile.length() > 1024) {
            playFile(cacheFile, callback);
            return;
        }

        String apiKey = BuildConfig.AZURE_SPEECH_KEY;
        String region = BuildConfig.AZURE_SPEECH_REGION;
        if (apiKey == null || apiKey.trim().isEmpty()) {
            if (callback != null) {
                callback.onError("Add AZURE_SPEECH_KEY and AZURE_SPEECH_REGION in local.properties to enable Muuse (Somali AI voice).");
            }
            return;
        }
        if (region == null || region.trim().isEmpty()) {
            region = "eastus";
        }

        if (callback != null) {
            mainHandler.post(callback::onLoading);
        }

        final String finalRegion = region.trim();
        final String finalKey = apiKey.trim();
        final String cleanText = sanitizeForSsml(somaliText);

        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String endpoint = "https://" + finalRegion
                        + ".tts.speech.microsoft.com/cognitiveservices/v1";
                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Ocp-Apim-Subscription-Key", finalKey);
                conn.setRequestProperty("Content-Type", "application/ssml+xml");
                conn.setRequestProperty("X-Microsoft-OutputFormat", "audio-24khz-48kbitrate-mono-mp3");
                conn.setRequestProperty("User-Agent", "BaroDalkagaAndroid/1.0");

                String ssml = "<speak version='1.0' xml:lang='so-SO'>"
                        + "<voice xml:lang='so-SO' name='" + safeVoice + "'>"
                        + "<prosody rate='-4%'>" + escapeXml(cleanText) + "</prosody>"
                        + "</voice></speak>";

                byte[] payload = ssml.getBytes(StandardCharsets.UTF_8);
                conn.setFixedLengthStreamingMode(payload.length);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload);
                }

                int code = conn.getResponseCode();
                if (cancelled) return;

                if (code == 200) {
                    File parent = cacheFile.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }
                    File tmpFile = new File(cacheFile.getAbsolutePath() + ".tmp");
                    try (InputStream is = conn.getInputStream();
                         FileOutputStream fos = new FileOutputStream(tmpFile)) {
                        byte[] buf = new byte[8192];
                        int read;
                        while ((read = is.read(buf)) != -1) {
                            if (cancelled) {
                                tmpFile.delete();
                                return;
                            }
                            fos.write(buf, 0, read);
                        }
                    }
                    if (cacheFile.exists()) cacheFile.delete();
                    tmpFile.renameTo(cacheFile);

                    mainHandler.post(() -> {
                        if (!cancelled) {
                            playFile(cacheFile, callback);
                        }
                    });
                } else {
                    String errBody = readStreamSafe(conn.getErrorStream());
                    String msg = (code == 401 || code == 403)
                            ? "Azure Speech key or region is invalid (" + code + "). Check local.properties."
                            : "Somali voice service error (" + code + "). " + errBody;
                    mainHandler.post(() -> {
                        if (callback != null && !cancelled) callback.onError(msg.trim());
                    });
                }
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null && !cancelled) {
                        callback.onError("Unable to reach Somali AI voice service. Check internet connection.");
                    }
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private void playFile(File mp3File, Callback callback) {
        releasePlayer();
        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build());
            mediaPlayer.setDataSource(mp3File.getAbsolutePath());
            mediaPlayer.setOnPreparedListener(mp -> {
                if (cancelled) {
                    releasePlayer();
                    return;
                }
                mp.start();
                if (callback != null) callback.onPlaying();
            });
            mediaPlayer.setOnCompletionListener(mp -> {
                releasePlayer();
                if (callback != null) callback.onCompleted();
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                releasePlayer();
                mp3File.delete();
                if (callback != null) callback.onError("Audio playback error. Tap Listen to retry.");
                return true;
            });
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            releasePlayer();
            if (callback != null) callback.onError("Could not play cached Somali audio.");
        }
    }

    public void stop() {
        cancelled = true;
        releasePlayer();
    }

    public void release() {
        stop();
        executor.shutdownNow();
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            } catch (Exception ignored) {
            }
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
    }

    private File getCacheFile(String articleKey, String voiceName) {
        String safeKey = (articleKey == null ? "story" : articleKey)
                .replaceAll("[^a-zA-Z0-9_-]", "_");
        String safeVoice = voiceName.replaceAll("[^a-zA-Z0-9_-]", "_");
        File dir = new File(appContext.getCacheDir(), "somali_tts");
        return new File(dir, safeKey + "_" + safeVoice + ".mp3");
    }

    private static String sanitizeForSsml(String text) {
        String cleaned = text.replaceAll("\\s+", " ").trim();
        // Keep well within Azure single-request SSML length limits
        if (cleaned.length() > 7500) {
            cleaned = cleaned.substring(0, 7500);
        }
        return cleaned;
    }

    private static String escapeXml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String readStreamSafe(InputStream is) {
        if (is == null) return "";
        try (InputStream in = is; ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            return bos.toString("UTF-8");
        } catch (Exception ignored) {
            return "";
        }
    }
}
