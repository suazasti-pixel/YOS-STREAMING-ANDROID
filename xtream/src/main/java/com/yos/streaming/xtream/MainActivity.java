package com.yos.streaming.xtream;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.speech.RecognizerIntent;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.webkit.WebViewAssetLoader;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.FutureTask;
import java.util.zip.GZIPInputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

public class MainActivity extends Activity {
    private static final String KEY_ALIAS = "yos_xtream_credentials_v1";
    private static final String PREFS = "yos_xtream_secure_store";
    private static final long MAX_M3U_BYTES = 50L * 1024 * 1024;
    private static final int MAX_M3U_ITEMS = 20000;
    private static final Pattern M3U_ATTRIBUTE_PATTERN = Pattern.compile("([\\w-]+)=\"([^\"]*)\"");
    private static final Pattern M3U_EPISODE_PATTERN = Pattern.compile("s\\d{1,2}\\s*e\\d{1,2}", Pattern.CASE_INSENSITIVE);
    private static final Pattern M3U_MOVIE_URL_PATTERN = Pattern.compile("\\.(mp4|mkv|avi|mov)(?:$|[?#])", Pattern.CASE_INSENSITIVE);
    private static final Pattern M3U_EXTENSION_PATTERN = Pattern.compile("[a-z0-9]{1,8}", Pattern.CASE_INSENSITIVE);
    private static final Set<String> ACTIONS = new HashSet<>(Arrays.asList(
        "", "get_live_categories", "get_live_streams", "get_vod_categories",
        "get_vod_streams", "get_vod_info", "get_series_categories", "get_series", "get_series_info", "get_short_epg"
    ));
    private final ExecutorService requests = Executors.newFixedThreadPool(3);
    private final ExecutorService m3uRequests = Executors.newSingleThreadExecutor();
    private final ConcurrentHashMap<String, FutureTask<Void>> apiTasks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, HttpURLConnection> apiConnections = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, FutureTask<Void>> m3uTasks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, HttpURLConnection> m3uConnections = new ConcurrentHashMap<>();
    private WebView webView;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private FrameLayout root;
    private static final int PLAYER_REQUEST = 41;
    private static final int VOICE_REQUEST = 42;
    private boolean playerLaunchInProgress;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        root = new FrameLayout(this);
        webView = new WebView(this);
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        // Android 15 edge-to-edge can place the WebView beneath the status bar.
        // Keep the web header below the system icons without shrinking fullscreen video.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) webView.getLayoutParams();
            int topInset = insets.getSystemWindowInsetTop();
            if (params.topMargin != topInset) {
                params.topMargin = topInset;
                webView.setLayoutParams(params);
            }
            return insets;
        });

        WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        webView.addJavascriptInterface(new NativeBridge(), "YOSXtream");
        webView.setWebViewClient(new WebViewClient() {
            @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, android.webkit.WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) { callback.onCustomViewHidden(); return; }
                customView = view;
                customViewCallback = callback;
                webView.setVisibility(View.GONE);
                root.addView(customView, new FrameLayout.LayoutParams(-1, -1));
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }
            @Override public void onHideCustomView() { hideCustomView(); }
        });
        if (state != null) webView.restoreState(state);
        else webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
    }

    @Override protected void onResume() {
        super.onResume();
        if (webView != null) webView.postDelayed(() -> {
            if (webView != null) webView.evaluateJavascript("window.yosResumeSession&&window.yosResumeSession()", null);
        }, 450);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && webView != null) {
            int code = event.getKeyCode();
            String key = null;
            if (code == KeyEvent.KEYCODE_CHANNEL_UP) key = "ChannelUp";
            else if (code == KeyEvent.KEYCODE_CHANNEL_DOWN) key = "ChannelDown";
            else if (isTelevisionDevice()) {
                if (code == KeyEvent.KEYCODE_DPAD_UP) key = "ArrowUp";
                else if (code == KeyEvent.KEYCODE_DPAD_DOWN) key = "ArrowDown";
                else if (code == KeyEvent.KEYCODE_DPAD_LEFT) key = "ArrowLeft";
                else if (code == KeyEvent.KEYCODE_DPAD_RIGHT) key = "ArrowRight";
            }
            if (key != null) {
                webView.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'" + key + "',keyCode:" + code + ",which:" + code + ",bubbles:true,cancelable:true}))", null);
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private boolean isTelevisionDevice() {
        boolean leanback = getPackageManager().hasSystemFeature("android.software.leanback");
        boolean televisionMode = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION;
        boolean noTouchscreen = !getPackageManager().hasSystemFeature("android.hardware.touchscreen");
        return leanback || televisionMode || noTouchscreen;
    }

    @Override public void onBackPressed() {
        if (customView != null) { hideCustomView(); return; }
        if (webView == null) { finish(); return; }
        webView.evaluateJavascript("window.yosHandleBack?window.yosHandleBack():false", result -> {
            if (!"true".equals(result)) {
                if (webView != null && webView.canGoBack()) webView.goBack();
                else finish();
            }
        });
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST) {
            if (webView == null) return;
            java.util.ArrayList<String> results = data == null ? null : data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            String speech = resultCode == RESULT_OK && results != null && !results.isEmpty() ? results.get(0) : null;
            String callback = speech == null ? "window.yosVoiceSearchError&&window.yosVoiceSearchError()" :
                "window.yosVoiceSearchResult&&window.yosVoiceSearchResult(" + JSONObject.quote(speech) + ")";
            webView.evaluateJavascript(callback, null);
            return;
        }
        if (requestCode != PLAYER_REQUEST) return;
        playerLaunchInProgress = false;
        if (webView == null) return;
        if (data == null || resultCode != RESULT_OK) {
            webView.evaluateJavascript("window.yosPlaybackReturned&&window.yosPlaybackReturned()", null);
            return;
        }
        String playback = data.getStringExtra(PlayerActivity.RESULT_DATA);
        if (playback != null) webView.evaluateJavascript("window.yosPlaybackFinished&&window.yosPlaybackFinished(" +
            JSONObject.quote(playback) + ")", null);
    }

    private void hideCustomView() {
        if (customView == null) return;
        root.removeView(customView);
        customView = null;
        webView.setVisibility(View.VISIBLE);
        if (customViewCallback != null) customViewCallback.onCustomViewHidden();
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        if (webView != null) webView.saveState(out);
        super.onSaveInstanceState(out);
    }

    @Override protected void onDestroy() {
        cancelAllApiRequests();
        cancelAllM3uRequests();
        requests.shutdownNow();
        m3uRequests.shutdownNow();
        if (webView != null) { webView.removeJavascriptInterface("YOSXtream"); webView.destroy(); webView = null; }
        super.onDestroy();
    }

    private final class NativeBridge {
        @JavascriptInterface public boolean supportsPersistentSession() { return true; }

        @JavascriptInterface public boolean isTelevision() {
            return isTelevisionDevice();
        }

        @JavascriptInterface public void startVoiceSearch() {
            runOnUiThread(() -> {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO");
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Busca un canal, película o serie");
                try { startActivityForResult(intent, VOICE_REQUEST); }
                catch (ActivityNotFoundException error) {
                    if (webView != null) webView.evaluateJavascript("window.yosVoiceSearchError&&window.yosVoiceSearchError()", null);
                }
            });
        }

        @JavascriptInterface public String getSavedCredentials() {
            JSONObject result = new JSONObject();
            try {
                String encrypted = getSharedPreferences(PREFS, MODE_PRIVATE).getString("credentials", null);
                if (encrypted == null) return result.put("saved", false).toString();
                byte[] packed = Base64.decode(encrypted, Base64.NO_WRAP);
                int ivLength = packed[0] & 0xff;
                if (ivLength < 12 || packed.length <= ivLength + 1) throw new Exception("Almacenamiento inválido");
                byte[] iv = Arrays.copyOfRange(packed, 1, ivLength + 1);
                byte[] cipherText = Arrays.copyOfRange(packed, ivLength + 1, packed.length);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(128, iv));
                JSONObject credentials = new JSONObject(new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8));
                result.put("saved", true).put("server", credentials.optString("server"))
                    .put("username", credentials.optString("username")).put("password", credentials.optString("password"))
                    .put("playlistUrl", credentials.optString("playlistUrl"));
            } catch (Exception e) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("credentials").apply();
                try { result.put("saved", false); } catch (Exception ignored) { }
            }
            return result.toString();
        }

        @JavascriptInterface public String saveCredentials(String server, String username, String password, String playlistUrl, boolean remember) {
            JSONObject result = new JSONObject();
            try {
                // On Android, credentials remain encrypted until the user explicitly logs out.
                JSONObject data = new JSONObject().put("server", server).put("username", username)
                    .put("password", password).put("playlistUrl", playlistUrl == null ? "" : playlistUrl);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, secretKey());
                byte[] iv = cipher.getIV();
                byte[] encrypted = cipher.doFinal(data.toString().getBytes(StandardCharsets.UTF_8));
                byte[] packed = new byte[1 + iv.length + encrypted.length];
                packed[0] = (byte) iv.length;
                System.arraycopy(iv, 0, packed, 1, iv.length);
                System.arraycopy(encrypted, 0, packed, 1 + iv.length, encrypted.length);
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("credentials", Base64.encodeToString(packed, Base64.NO_WRAP)).apply();
                result.put("ok", true);
            } catch (Exception e) {
                try { result.put("ok", false).put("error", "No se pudieron guardar las credenciales de forma segura."); }
                catch (Exception ignored) { return "{\"ok\":false}"; }
            }
            return result.toString();
        }

        @JavascriptInterface public void clearSavedCredentials() {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("credentials").apply();
        }

        @JavascriptInterface public String getMembershipSession() {
            JSONObject result = new JSONObject();
            try {
                String encrypted = getSharedPreferences(PREFS, MODE_PRIVATE).getString("membership_session", null);
                if (encrypted == null) return result.put("saved", false).toString();
                byte[] packed = Base64.decode(encrypted, Base64.NO_WRAP);
                int ivLength = packed[0] & 0xff;
                if (ivLength < 12 || packed.length <= ivLength + 1) throw new Exception("Almacenamiento inválido");
                byte[] iv = Arrays.copyOfRange(packed, 1, ivLength + 1);
                byte[] cipherText = Arrays.copyOfRange(packed, ivLength + 1, packed.length);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(128, iv));
                return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
            } catch (Exception error) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("membership_session").apply();
                try { return result.put("saved", false).toString(); } catch (Exception ignored) { return "{}"; }
            }
        }

        @JavascriptInterface public String saveMembershipSession(String sessionJson) {
            JSONObject result = new JSONObject();
            try {
                if (sessionJson == null || sessionJson.length() > 8_192) throw new Exception("Sesión inválida");
                // Parsear antes de cifrar evita guardar texto no estructurado desde la WebView.
                new JSONObject(sessionJson);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, secretKey());
                byte[] iv = cipher.getIV();
                byte[] encrypted = cipher.doFinal(sessionJson.getBytes(StandardCharsets.UTF_8));
                byte[] packed = new byte[1 + iv.length + encrypted.length];
                packed[0] = (byte) iv.length;
                System.arraycopy(iv, 0, packed, 1, iv.length);
                System.arraycopy(encrypted, 0, packed, 1 + iv.length, encrypted.length);
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("membership_session", Base64.encodeToString(packed, Base64.NO_WRAP)).apply();
                result.put("ok", true);
            } catch (Exception error) {
                try { result.put("ok", false).put("error", "No se pudo guardar la sesión YOS de forma segura."); }
                catch (Exception ignored) { return "{\"ok\":false}"; }
            }
            return result.toString();
        }

        @JavascriptInterface public void clearMembershipSession() {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("membership_session").apply();
        }

        @JavascriptInterface public void downloadM3uAsync(String requestId, String rawUrl) {
            if (requestId == null || requestId.isEmpty() || requestId.length() > 80) return;
            FutureTask<Void> task = new FutureTask<>(() -> {
                String response;
                try {
                    response = new JSONObject().put("ok", true).put("items", downloadM3uItems(rawUrl, requestId)).toString();
                } catch (Exception error) {
                    if (Thread.currentThread().isInterrupted()) return null;
                    JSONObject result = new JSONObject();
                    try { result.put("ok", false).put("error", error.getMessage() == null ? "No se pudo descargar la lista." : error.getMessage()); }
                    catch (Exception ignored) { }
                    response = result.toString();
                } finally {
                    m3uTasks.remove(requestId);
                    HttpURLConnection connection = m3uConnections.remove(requestId);
                    if (connection != null) connection.disconnect();
                }
                if (Thread.currentThread().isInterrupted()) return null;
                String finalResponse = response;
                runOnUiThread(() -> {
                    if (webView != null) webView.evaluateJavascript("window.yosM3uResponse&&window.yosM3uResponse(" +
                        JSONObject.quote(requestId) + "," + JSONObject.quote(finalResponse) + ")", null);
                });
                return null;
            });
            FutureTask<Void> previous = m3uTasks.put(requestId, task);
            if (previous != null) previous.cancel(true);
            try { m3uRequests.execute(task); }
            catch (RuntimeException error) { m3uTasks.remove(requestId, task); task.cancel(true); }
        }

        @JavascriptInterface public void cancelApiRequests() { cancelAllApiRequests(); }
        @JavascriptInterface public void cancelM3uRequests() { cancelAllM3uRequests(); }
        @JavascriptInterface public void cancelM3uRequest(String requestId) { cancelM3uRequestInternal(requestId); }

        @JavascriptInterface public void requestApi(String requestId, String server, String username, String password,
                                                    String action, String categoryId, String itemId) {
            FutureTask<Void> task = new FutureTask<>(() -> {
                String response;
                try {
                    try { response = requestXtream(requestId, server, username, password, action, categoryId, itemId); }
                    catch (Exception e) {
                        if (Thread.currentThread().isInterrupted()) return null;
                        JSONObject error = new JSONObject();
                        try { error.put("_error", safeError(e)); } catch (Exception ignored) { }
                        response = error.toString();
                    }
                } finally {
                    apiTasks.remove(requestId);
                    HttpURLConnection connection = apiConnections.remove(requestId);
                    if (connection != null) connection.disconnect();
                }
                String finalResponse = response;
                runOnUiThread(() -> {
                    if (webView != null) webView.evaluateJavascript("window.yosXtreamResponse&&window.yosXtreamResponse(" +
                        JSONObject.quote(requestId) + "," + JSONObject.quote(finalResponse) + ")", null);
                });
                return null;
            });
            FutureTask<Void> previous = apiTasks.put(requestId, task);
            if (previous != null) previous.cancel(true);
            try { requests.execute(task); }
            catch (RuntimeException error) { apiTasks.remove(requestId, task); task.cancel(true); }
        }

        @JavascriptInterface public void playNative(String url, String title, String queueJson, int index, long resumePositionMs) {
            if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return;
            runOnUiThread(() -> {
                if (playerLaunchInProgress || isFinishing() || isDestroyed()) return;
                playerLaunchInProgress = true;
                try {
                    Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
                    intent.putExtra(PlayerActivity.EXTRA_URL, url);
                    intent.putExtra(PlayerActivity.EXTRA_TITLE, title == null ? "YOS XTREAM" : title);
                    intent.putExtra(PlayerActivity.EXTRA_QUEUE, queueJson);
                    intent.putExtra(PlayerActivity.EXTRA_INDEX, index);
                    intent.putExtra(PlayerActivity.EXTRA_RESUME_MS, resumePositionMs);
                    startActivityForResult(intent, PLAYER_REQUEST);
                } catch (RuntimeException error) {
                    playerLaunchInProgress = false;
                    if (webView != null) webView.evaluateJavascript("window.yosPlaybackReturned&&window.yosPlaybackReturned()", null);
                }
            });
        }
    }

    private void cancelAllApiRequests() {
        for (String requestId : apiTasks.keySet()) {
            FutureTask<Void> task = apiTasks.remove(requestId);
            if (task != null) task.cancel(true);
            HttpURLConnection connection = apiConnections.remove(requestId);
            if (connection != null) connection.disconnect();
        }
    }

    private void cancelAllM3uRequests() {
        for (String requestId : m3uTasks.keySet()) {
            cancelM3uRequestInternal(requestId);
        }
    }

    private void cancelM3uRequestInternal(String requestId) {
        if (requestId == null) return;
        FutureTask<Void> task = m3uTasks.remove(requestId);
        if (task != null) task.cancel(true);
        HttpURLConnection connection = m3uConnections.remove(requestId);
        if (connection != null) connection.disconnect();
    }

    private JSONArray downloadM3uItems(String rawUrl) throws Exception {
        return downloadM3uItems(rawUrl, null);
    }

    private JSONArray downloadM3uItems(String rawUrl, String requestId) throws Exception {
        if (Thread.currentThread().isInterrupted()) throw new IOException("La carga de la lista fue cancelada.");
        if (rawUrl == null || rawUrl.length() > 8192) throw new IOException("La URL de la lista no es válida.");
        URL url = new URL(rawUrl);
        String originalHost = url.getHost();
        for (int redirects = 0; redirects <= 4; redirects++) {
            if (Thread.currentThread().isInterrupted()) throw new IOException("La carga de la lista fue cancelada.");
            validatePublicHttpUrl(url);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            if (requestId != null) m3uConnections.put(requestId, connection);
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(25000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/vnd.apple.mpegurl, audio/x-mpegurl, text/plain, */*");
            connection.setRequestProperty("User-Agent", "YOS-Xtream-Android/2.35");
            try {
                if (Thread.currentThread().isInterrupted()) throw new IOException("La carga de la lista fue cancelada.");
                int status = connection.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String location = connection.getHeaderField("Location");
                    if (location == null || redirects == 4) throw new IOException("La lista redirigió demasiadas veces.");
                    URL target = new URL(url, location);
                    if (!originalHost.equalsIgnoreCase(target.getHost())) throw new IOException("La lista intentó redirigir las credenciales a otro servidor.");
                    url = target;
                    continue;
                }
                if (status < 200 || status >= 300) throw new IOException("El servidor respondió HTTP " + status + " al descargar la lista M3U.");
                String contentLength = connection.getHeaderField("Content-Length");
                if (contentLength != null) {
                    try { if (Long.parseLong(contentLength) > MAX_M3U_BYTES) throw new IOException("La lista supera el límite de 50 MB."); }
                    catch (NumberFormatException ignored) { }
                }
                try (InputStream input = new BufferedInputStream(connection.getInputStream());
                     BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8), 32768)) {
                    JSONArray items = new JSONArray();
                    JSONObject current = null;
                    long bytesRead = 0;
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (Thread.currentThread().isInterrupted()) throw new IOException("La carga de la lista fue cancelada.");
                        bytesRead += line.getBytes(StandardCharsets.UTF_8).length + 1L;
                        if (bytesRead > MAX_M3U_BYTES) throw new IOException("La lista supera el límite de 50 MB.");
                        line = line.trim();
                        if (bytesRead <= 2 && line.startsWith("\uFEFF")) line = line.substring(1);
                        if (line.startsWith("#EXTINF:")) {
                            int comma = line.indexOf(',');
                            String attributesText = comma >= 0 ? line.substring(0, comma) : line;
                            Map<String, String> attributes = new HashMap<>();
                            Matcher matcher = M3U_ATTRIBUTE_PATTERN.matcher(attributesText);
                            while (matcher.find()) attributes.put(matcher.group(1).toLowerCase(Locale.ROOT), matcher.group(2));
                            String tvgName = attributes.get("tvg-name");
                            String name = comma >= 0 ? line.substring(comma + 1).trim() : (tvgName == null ? "Sin título" : tvgName);
                            String category = attributes.get("group-title");
                            if (category == null) category = attributes.get("category");
                            if (category == null) category = "General";
                            if (name.isEmpty()) name = tvgName == null ? "Sin título" : tvgName;
                            current = new JSONObject().put("name", name).put("category_name", category)
                                .put("stream_icon", attributes.containsKey("tvg-logo") ? attributes.get("tvg-logo") : "")
                                .put("_kind", classifyM3uItem(name, category, "")).put("_m3u", true);
                        } else if (current != null && (line.startsWith("http://") || line.startsWith("https://"))) {
                            String name = current.optString("name", "Sin título");
                            String category = current.optString("category_name", "General");
                            String kind = classifyM3uItem(name, category, line);
                            String id = String.valueOf(items.length() + 1);
                            String extension = "";
                            try {
                                String path = new URL(line).getPath();
                                int dot = path.lastIndexOf('.');
                                if (dot >= 0 && dot < path.length() - 1) extension = path.substring(dot + 1).toLowerCase(Locale.ROOT);
                            } catch (Exception ignored) { }
                            if (!M3U_EXTENSION_PATTERN.matcher(extension).matches()) extension = "live".equals(kind) ? "m3u8" : "mp4";
                            current.put("_kind", kind).put("stream_id", id).put("id", id)
                                .put("category_id", category).put("container_extension", extension).put("url", line);
                            if ("series".equals(kind)) current.put("series_id", id);
                            items.put(current);
                            current = null;
                            if (items.length() > MAX_M3U_ITEMS) throw new IOException("La lista contiene más de 20.000 elementos; usa una lista filtrada o la conexión Xtream.");
                        }
                    }
                    if (items.length() == 0) throw new IOException("La respuesta no contiene una lista M3U válida.");
                    return items;
                }
            } finally {
                if (requestId != null) m3uConnections.remove(requestId, connection);
                connection.disconnect();
            }
        }
        throw new IOException("No se pudo seguir la redirección de la lista.");
    }

    private static String classifyM3uItem(String name, String category, String streamUrl) {
        String text = ((name == null ? "" : name) + " " + (category == null ? "" : category) + " " + (streamUrl == null ? "" : streamUrl)).toLowerCase(Locale.ROOT);
        if (text.contains("series") || text.contains("serie") || text.contains("temporada") || text.contains("episodio") ||
            text.contains("episode") || text.contains("season") || text.contains("tv show") || M3U_EPISODE_PATTERN.matcher(text).find()) return "series";
        if (text.contains("movie") || text.contains("película") || text.contains("pelicula") || text.contains("cine") ||
            text.contains("film") || text.contains("vod") || text.contains("pelis") || M3U_MOVIE_URL_PATTERN.matcher(text).find()) return "movie";
        return "live";
    }

    private void validatePublicHttpUrl(URL url) throws Exception {
        String scheme = url.getProtocol().toLowerCase(Locale.ROOT);
        String host = url.getHost();
        if (!(scheme.equals("http") || scheme.equals("https")) || host == null || host.isEmpty() || url.getUserInfo() != null)
            throw new IOException("Solo se permiten direcciones HTTP o HTTPS válidas.");
        String normalizedHost = host.toLowerCase(Locale.ROOT);
        if (normalizedHost.equals("localhost") || normalizedHost.endsWith(".localhost") || normalizedHost.endsWith(".local") || normalizedHost.endsWith(".internal"))
            throw new IOException("No se permiten direcciones locales o privadas.");
        for (InetAddress address : InetAddress.getAllByName(host)) {
            byte[] bytes = address.getAddress();
            boolean privateIpv4 = bytes.length == 4 && (
                (bytes[0] & 0xff) == 10 || (bytes[0] & 0xff) == 127 ||
                ((bytes[0] & 0xff) == 192 && (bytes[1] & 0xff) == 168) ||
                ((bytes[0] & 0xff) == 172 && (bytes[1] & 0xff) >= 16 && (bytes[1] & 0xff) <= 31) ||
                ((bytes[0] & 0xff) == 169 && (bytes[1] & 0xff) == 254) ||
                ((bytes[0] & 0xff) == 100 && (bytes[1] & 0xc0) == 64));
            boolean privateIpv6 = bytes.length == 16 && ((bytes[0] & 0xfe) == 0xfc);
            if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress() ||
                address.isSiteLocalAddress() || address.isMulticastAddress() || privateIpv4 || privateIpv6)
                throw new IOException("No se permiten direcciones locales o privadas.");
        }
    }

    private String requestXtream(String requestId, String server, String username, String password, String action,
                                 String categoryId, String itemId) throws Exception {
        if (!ACTIONS.contains(action)) throw new Exception("Acción API no permitida.");
        Uri base = Uri.parse(server == null ? "" : server.trim().replace("\\", ""));
        String scheme = base.getScheme();
        if (!("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) ||
            base.getHost() == null || base.getUserInfo() != null || base.getQuery() != null || base.getFragment() != null)
            throw new Exception("Escribe el servidor como http://dominio:puerto o https://dominio:puerto.");
        String path = base.getEncodedPath() == null ? "" : base.getEncodedPath().replaceAll("/+$", "");
        // A provider address can be the base, player_api.php, or get.php.
        // Build the API from the base so player_api.php is never appended twice.
        path = path.replaceFirst("(?i)/(player_api|get)\\.php$", "");
        Uri.Builder builder = base.buildUpon().encodedPath(path + "/player_api.php")
            .appendQueryParameter("username", username).appendQueryParameter("password", password);
        if (action != null && !action.isEmpty()) builder.appendQueryParameter("action", action);
        if (categoryId != null && !categoryId.isEmpty()) builder.appendQueryParameter("category_id", categoryId);
        if ("get_series_info".equals(action) && itemId != null && !itemId.isEmpty()) builder.appendQueryParameter("series_id", itemId);
        if ("get_vod_info".equals(action) && itemId != null && !itemId.isEmpty()) builder.appendQueryParameter("vod_id", itemId);
        if ("get_short_epg".equals(action) && itemId != null && !itemId.isEmpty()) {
            builder.appendQueryParameter("stream_id", itemId).appendQueryParameter("limit", "8");
        }
        URL url = new URL(builder.build().toString());
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        apiConnections.put(requestId, connection);
        FutureTask<Void> task = apiTasks.get(requestId);
        if (task == null || task.isCancelled() || Thread.currentThread().isInterrupted()) {
            apiConnections.remove(requestId, connection);
            connection.disconnect();
            throw new InterruptedException("Solicitud cancelada.");
        }
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(25000);
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json, */*");
        connection.setRequestProperty("Accept-Encoding", "gzip");
        connection.setRequestProperty("User-Agent", "YOS-Xtream-Android/2.35");
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new Exception("El servidor respondió HTTP " + status + ".");
            InputStream responseStream = connection.getInputStream();
            if ("gzip".equalsIgnoreCase(connection.getContentEncoding())) responseStream = new GZIPInputStream(responseStream);
            try (InputStream input = responseStream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192]; int read;
                while ((read = input.read(buffer)) != -1) {
                    if (out.size() + read > 20 * 1024 * 1024) throw new Exception("La respuesta supera el límite de 20 MB.");
                    out.write(buffer, 0, read);
                }
                String text = new String(out.toByteArray(), StandardCharsets.UTF_8).trim();
                if (text.isEmpty()) throw new Exception("El servidor devolvió una respuesta vacía.");
                if (!(text.startsWith("{") || text.startsWith("["))) throw new Exception("El servidor no devolvió datos JSON de Xtream.");
                return text;
            }
        } finally {
            apiConnections.remove(requestId, connection);
            apiTasks.remove(requestId);
            connection.disconnect();
        }
    }

    private SecretKey secretKey() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        if (store.containsAlias(KEY_ALIAS)) return (SecretKey) store.getKey(KEY_ALIAS, null);
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build());
        return generator.generateKey();
    }

    private String safeError(Exception e) {
        String message = e.getMessage();
        if (message == null || message.isEmpty()) return "No se pudo conectar con el servidor.";
        return message.replaceAll("(?i)(username|password)=[^&\\s]+", "$1=••••");
    }
}
