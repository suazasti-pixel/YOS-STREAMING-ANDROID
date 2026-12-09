package com.yos.streaming.xtream;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.C;
import androidx.media3.common.Tracks;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.TrackSelectionDialogBuilder;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

@UnstableApi
public final class PlayerActivity extends Activity {
    public static final String EXTRA_URL = "stream_url";
    public static final String EXTRA_TITLE = "stream_title";
    public static final String EXTRA_QUEUE = "stream_queue";
    public static final String EXTRA_INDEX = "stream_index";
    public static final String EXTRA_RESUME_MS = "stream_resume_ms";
    public static final String RESULT_URL = "result_url";
    public static final String RESULT_TITLE = "result_title";
    public static final String RESULT_DATA = "playback_data";

    private ExoPlayer player;
    private PlayerView playerView;
    private View errorPanel;
    private TextView errorText;
    private Button retryButton;
    private Button pauseButton;
    private JSONArray queue;
    private int startIndex;
    private String selectedUrl;
    private String selectedTitle;
    private final Handler recoveryHandler = new Handler(Looper.getMainLooper());
    private int automaticRetryAttempts;
    private Runnable recoveryTask;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xff000000);
        playerView = new PlayerView(this);
        playerView.setUseController(true);
        playerView.setControllerAutoShow(true);
        playerView.setControllerShowTimeoutMs(4000);
        playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING);
        root.addView(playerView, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(10), dp(16), dp(10));
        top.setBackgroundColor(0x99000000);
        Button back = new Button(this);
        back.setText("‹  CATÁLOGO");
        back.setContentDescription("Volver a las secciones de TV, películas y series");
        back.setOnClickListener(view -> finish());
        TextView title = new TextView(this);
        title.setTextColor(0xffffffff);
        title.setTextSize(18);
        title.setMaxLines(1);
        title.setText(getIntent().getStringExtra(EXTRA_TITLE));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1);
        titleParams.leftMargin = dp(14);
        top.addView(back);
        top.addView(title, titleParams);
        Button rewindButton = new Button(this);
        rewindButton.setText("⏪ 10 s");
        rewindButton.setContentDescription("Retroceder 10 segundos");
        rewindButton.setOnClickListener(view -> seekBy(-10_000));
        top.addView(rewindButton);
        pauseButton = new Button(this);
        pauseButton.setText("PAUSAR");
        pauseButton.setContentDescription("Pausar o reanudar reproducción");
        pauseButton.setOnClickListener(view -> togglePlayback());
        top.addView(pauseButton);
        Button forwardButton = new Button(this);
        forwardButton.setText("10 s ⏩");
        forwardButton.setContentDescription("Avanzar 10 segundos");
        forwardButton.setOnClickListener(view -> seekBy(10_000));
        top.addView(forwardButton);
        Button trackButton = new Button(this);
        trackButton.setText("AUDIO / CC");
        trackButton.setContentDescription("Elegir audio, calidad de video o subtítulos");
        trackButton.setOnClickListener(view -> showTrackMenu());
        top.addView(trackButton);
        FrameLayout.LayoutParams topParams = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        root.addView(top, topParams);
        // Keep the custom playback bar in step with Media3's controls so the
        // AUDIO / CC action does not stay pinned over the video.
        playerView.setControllerVisibilityListener(new PlayerView.ControllerVisibilityListener() {
            @Override public void onVisibilityChanged(int visibility) { top.setVisibility(visibility); }
        });

        LinearLayout errorPanel = new LinearLayout(this);
        this.errorPanel = errorPanel;
        errorPanel.setOrientation(LinearLayout.VERTICAL);
        errorPanel.setGravity(Gravity.CENTER);
        errorPanel.setPadding(dp(20), dp(16), dp(20), dp(16));
        errorPanel.setBackgroundColor(0xdd101820);
        errorText = new TextView(this);
        errorText.setTextColor(0xffffffff);
        errorText.setTextSize(16);
        errorText.setGravity(Gravity.CENTER);
        errorText.setText("No se pudo abrir este canal. Revisa el enlace o vuelve a intentarlo.");
        retryButton = new Button(this);
        retryButton.setText("REINTENTAR");
        retryButton.setOnClickListener(view -> retry());
        errorPanel.addView(errorText);
        errorPanel.addView(retryButton);
        errorPanel.setVisibility(View.GONE);
        FrameLayout.LayoutParams errorParams = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        root.addView(errorPanel, errorParams);
        setContentView(root);

        queue = parseQueue(getIntent().getStringExtra(EXTRA_QUEUE));
        startIndex = getIntent().getIntExtra(EXTRA_INDEX, 0);
        selectedUrl = getIntent().getStringExtra(EXTRA_URL);
        selectedTitle = getIntent().getStringExtra(EXTRA_TITLE);
        DefaultLoadControl loadControl = new DefaultLoadControl.Builder()
            // A deeper buffer absorbs short Wi-Fi and provider hiccups, especially on live TV.
            .setBufferDurationsMs(35000, 105000, 1400, 2800)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build();
        DefaultHttpDataSource.Factory dataSource = new DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(12000)
            .setReadTimeoutMs(25000)
            .setAllowCrossProtocolRedirects(true)
            .setUserAgent("YOS-Xtream/2.35");
        DefaultMediaSourceFactory mediaSourceFactory = new DefaultMediaSourceFactory(dataSource)
            .setLoadErrorHandlingPolicy(new DefaultLoadErrorHandlingPolicy(4));
        player = new ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .build();
        playerView.setPlayer(player);
        player.addListener(new Player.Listener() {
            @Override public void onIsPlayingChanged(boolean isPlaying) { updatePauseButton(isPlaying); }

            @Override public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY) {
                    automaticRetryAttempts = 0;
                    cancelAutomaticRecovery();
                    errorPanel.setVisibility(View.GONE);
                }
            }

            @Override public void onMediaItemTransition(@Nullable MediaItem item, int reason) {
                if (item == null) return;
                selectedUrl = item.localConfiguration == null ? selectedUrl : item.localConfiguration.uri.toString();
                selectedTitle = item.mediaMetadata.title == null ? selectedTitle : item.mediaMetadata.title.toString();
                title.setText(selectedTitle);
            }

            @Override public void onPlayerError(PlaybackException error) {
                if (scheduleAutomaticRecovery(error)) return;
                errorPanel.setVisibility(View.VISIBLE);
                errorText.setText(playbackErrorMessage(error));
                retryButton.requestFocus();
            }
        });
        loadQueue();
    }

    private JSONArray parseQueue(String raw) {
        try { return new JSONArray(raw); }
        catch (Exception ignored) { return new JSONArray(); }
    }

    private void loadQueue() {
        if (queue.length() == 0) {
            queue.put(new JSONObject());
            try { queue.put(0, new JSONObject().put("url", selectedUrl).put("name", selectedTitle)); }
            catch (Exception ignored) { }
            startIndex = 0;
        }
        List<MediaItem> mediaItems = new ArrayList<>(queue.length());
        for (int i = 0; i < queue.length(); i++) {
            JSONObject item = queue.optJSONObject(i);
            if (item == null) continue;
            String url = item.optString("url", "");
            if (!(url.startsWith("http://") || url.startsWith("https://"))) continue;
            String name = item.optString("name", "YOS STREAMING");
            MediaItem.Builder media = new MediaItem.Builder()
                .setUri(Uri.parse(url))
                .setMediaMetadata(new MediaMetadata.Builder().setTitle(name).build());
            String lower = url.toLowerCase();
            if (lower.contains("output=m3u8") || lower.matches(".*\\.m3u8([?#].*)?$")) media.setMimeType(MimeTypes.APPLICATION_M3U8);
            else if (lower.matches(".*\\.mpd([?#].*)?$")) media.setMimeType(MimeTypes.APPLICATION_MPD);
            mediaItems.add(media.build());
        }
        if (mediaItems.isEmpty()) {
            errorPanelFallback("El enlace del canal no es válido.");
            return;
        }
        int safeStartIndex = Math.max(0, Math.min(startIndex, mediaItems.size() - 1));
        long resumePosition = getIntent().getLongExtra(EXTRA_RESUME_MS, 0L);
        player.setMediaItems(mediaItems, safeStartIndex, Math.max(0L, resumePosition));
        player.prepare();
        player.play();
    }

    private void errorPanelFallback(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    private void retry() {
        if (player == null) return;
        automaticRetryAttempts = 0;
        cancelAutomaticRecovery();
        if (errorPanel != null) errorPanel.setVisibility(View.GONE);
        player.prepare();
        player.play();
    }

    private boolean scheduleAutomaticRecovery(PlaybackException error) {
        if (player == null || !isRecoverableNetworkError(error) || automaticRetryAttempts >= 3) return false;
        automaticRetryAttempts++;
        long delay = 1200L * automaticRetryAttempts;
        if (errorPanel != null) errorPanel.setVisibility(View.GONE);
        Toast.makeText(this, "Reconectando transmisión (" + automaticRetryAttempts + "/3)…", Toast.LENGTH_SHORT).show();
        cancelAutomaticRecovery();
        recoveryTask = () -> {
            if (player == null || isFinishing() || isDestroyed()) return;
            if (player.isCurrentMediaItemLive()) player.seekToDefaultPosition();
            player.prepare();
            player.play();
        };
        recoveryHandler.postDelayed(recoveryTask, delay);
        return true;
    }

    private boolean isRecoverableNetworkError(PlaybackException error) {
        if (error == null) return false;
        String code = error.getErrorCodeName();
        return code != null && (code.contains("NETWORK") || code.contains("TIMEOUT") || code.contains("IO_UNSPECIFIED"));
    }

    private void cancelAutomaticRecovery() {
        if (recoveryTask != null) recoveryHandler.removeCallbacks(recoveryTask);
        recoveryTask = null;
    }

    private void togglePlayback() {
        if (player == null) return;
        if (player.isPlaying()) player.pause(); else player.play();
        updatePauseButton(player.isPlaying());
    }

    private void updatePauseButton(boolean isPlaying) {
        if (pauseButton == null) return;
        pauseButton.setText(isPlaying ? "PAUSAR" : "REANUDAR");
        pauseButton.setContentDescription(isPlaying ? "Pausar reproducción" : "Reanudar reproducción");
    }

    private void seekBy(long offsetMs) {
        if (player == null || !canSeekCurrentItem()) {
            Toast.makeText(this, "El avance y retroceso no están disponibles en canales en vivo.", Toast.LENGTH_SHORT).show();
            return;
        }
        long duration = player.getDuration();
        long target = Math.max(0L, player.getCurrentPosition() + offsetMs);
        if (duration != C.TIME_UNSET) target = Math.min(target, duration);
        player.seekTo(target);
    }

    private boolean canSeekCurrentItem() {
        if (player == null || player.isCurrentMediaItemLive()) return false;
        JSONObject item = queue == null ? null : queue.optJSONObject(player.getCurrentMediaItemIndex());
        return item != null && !"live".equalsIgnoreCase(item.optString("kind", "live"));
    }

    private String playbackErrorMessage(PlaybackException error) {
        String code = error == null ? "UNKNOWN" : error.getErrorCodeName();
        Throwable cause = error == null ? null : error.getCause();
        String detail = cause == null ? "" : cause.getMessage();
        if (detail == null || detail.trim().isEmpty()) detail = "";
        else {
            // Avoid showing account URLs or long server responses in the TV UI.
            detail = detail.replaceAll("https?://\\S+", "[enlace]").replaceAll("[\\r\\n\\t]+", " ").trim();
            if (detail.length() > 110) detail = detail.substring(0, 107) + "…";
        }
        String hint;
        if (code.startsWith("ERROR_CODE_DECODING") || code.contains("DECODING")) {
            hint = "El formato o códec de este episodio no es compatible con el dispositivo.";
        } else if (code.contains("NETWORK") || code.contains("TIMEOUT") || code.contains("IO")) {
            hint = "El servidor no entregó el episodio. Revisa la conexión, la cuenta o el enlace.";
        } else if (code.contains("PARSING") || code.contains("MANIFEST")) {
            hint = "El enlace no parece tener un formato de video reconocido.";
        } else {
            hint = "Revisa la cuenta y el enlace del episodio.";
        }
        return "No se pudo reproducir este episodio. " + hint + "\nDiagnóstico: " + code +
            (detail.isEmpty() ? "" : " · " + detail);
    }

    private void showTrackMenu() {
        new AlertDialog.Builder(this)
            .setTitle("Audio, imagen y subtítulos")
            .setItems(new String[] { "Audio", "Calidad de video", "Subtítulos" }, (dialog, which) ->
                showTrackSelection(which == 0 ? C.TRACK_TYPE_AUDIO : which == 1 ? C.TRACK_TYPE_VIDEO : C.TRACK_TYPE_TEXT))
            .setNegativeButton("Cerrar", null)
            .show();
    }

    private void showTrackSelection(int trackType) {
        if (player == null) return;
        // Audio and video selection should also clear any subtitle overlay. Re-enable text
        // tracks when the user explicitly opens the subtitles picker.
        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, trackType != C.TRACK_TYPE_TEXT)
            .build());
        boolean found = false;
        for (Tracks.Group group : player.getCurrentTracks().getGroups()) {
            if (group.getType() == trackType && group.isSupported()) { found = true; break; }
        }
        if (!found) {
            String message = trackType == C.TRACK_TYPE_AUDIO ? "Esta señal no informa otras pistas de audio." :
                trackType == C.TRACK_TYPE_VIDEO ? "Esta señal no ofrece varias calidades de video." :
                "Esta señal no incluye subtítulos seleccionables.";
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            return;
        }
        Dialog dialog = new TrackSelectionDialogBuilder(this,
            trackType == C.TRACK_TYPE_AUDIO ? "Pista de audio" : trackType == C.TRACK_TYPE_VIDEO ? "Calidad de video" : "Subtítulos", player, trackType)
            .setShowDisableOption(trackType == C.TRACK_TYPE_TEXT)
            .setAllowAdaptiveSelections(trackType == C.TRACK_TYPE_VIDEO)
            .build();
        dialog.setOnDismissListener(ignored -> {
            if (playerView != null) playerView.hideController();
        });
        dialog.show();
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (player != null) {
            if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_PAGE_UP || keyCode == KeyEvent.KEYCODE_MEDIA_PREVIOUS) {
                if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN || keyCode == KeyEvent.KEYCODE_PAGE_DOWN || keyCode == KeyEvent.KEYCODE_MEDIA_NEXT) {
                if (player.hasNextMediaItem()) player.seekToNextMediaItem();
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && player != null &&
            (event.getKeyCode() == KeyEvent.KEYCODE_CHANNEL_UP || event.getKeyCode() == KeyEvent.KEYCODE_PAGE_UP || event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_PREVIOUS)) {
            if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem();
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && player != null &&
            (event.getKeyCode() == KeyEvent.KEYCODE_CHANNEL_DOWN || event.getKeyCode() == KeyEvent.KEYCODE_PAGE_DOWN || event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_NEXT)) {
            if (player.hasNextMediaItem()) player.seekToNextMediaItem();
            return true;
        }
        if (playerView != null && playerView.dispatchKeyEvent(event)) return true;
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() { finish(); }

    @Override
    protected void onDestroy() {
        cancelAutomaticRecovery();
        if (playerView != null) playerView.setPlayer(null);
        if (player != null) { player.release(); player = null; }
        super.onDestroy();
    }

    @Override
    public void finish() {
        if (selectedUrl != null) {
            Intent result = new Intent();
            result.putExtra(RESULT_URL, selectedUrl).putExtra(RESULT_TITLE, selectedTitle);
            int currentIndex = player == null ? startIndex : player.getCurrentMediaItemIndex();
            JSONObject item = queue == null ? null : queue.optJSONObject(currentIndex);
            long position = player == null ? 0L : Math.max(0L, player.getCurrentPosition());
            long duration = player == null ? 0L : Math.max(0L, player.getDuration());
            try {
                JSONObject playback = new JSONObject()
                    .put("url", selectedUrl).put("title", selectedTitle)
                    .put("position", position).put("duration", duration)
                    .put("kind", item == null ? "live" : item.optString("kind", "live"))
                    .put("id", item == null ? "" : item.optString("id", ""))
                    .put("category", item == null ? "" : item.optString("category", ""))
                    .put("extension", item == null ? "" : item.optString("extension", ""))
                    .put("cover", item == null ? "" : item.optString("cover", ""));
                result.putExtra(RESULT_DATA, playback.toString());
            } catch (Exception ignored) { }
            setResult(RESULT_OK, result);
        }
        super.finish();
    }
}
