package dev.storymix.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import android.view.WindowInsets;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.UUID;

public final class MainActivity extends Activity {
    private static final String HOST = "storymix.android.invalid";
    private static final String API = "https://storymix-studio.greatcrest4.chatgpt.site";
    private WebView web;
    private ValueCallback<Uri[]> picker;
    private byte[] pendingSave;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.setBackgroundColor(0xffefe3c8);
        web.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            }
            return WindowInsets.CONSUMED;
        });
        if (android.os.Build.VERSION.SDK_INT < 30) web.setFitsSystemWindows(true);
        setContentView(web);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        web.addJavascriptInterface(new AndroidActions(), "StorymixAndroid");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (local(uri)) return false;
                if (request.isForMainFrame() && "https".equals(uri.getScheme())
                        && ("music.apple.com".equals(uri.getHost()) || "open.spotify.com".equals(uri.getHost()))) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                    catch (android.content.ActivityNotFoundException failure) { notifyUser("No app can open this song link."); }
                }
                return true;
            }

            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (!local(uri) || !"GET".equals(request.getMethod())) return response(403, "Forbidden");
                String path = uri.getPath();
                if ("/api/favorites".equals(path)) return response(401, "Unauthorized");
                if ("/api/artists".equals(path) || "/api/tracks".equals(path)) return catalog(uri);
                if ("/".equals(path)) path = "/index.html";
                if (path == null || !path.matches("/(?:fonts/)?[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9]+)?")) return response(404, "Not Found");
                try {
                    String type = path.endsWith(".mjs") ? "text/javascript"
                        : path.endsWith(".webmanifest") ? "application/manifest+json"
                        : path.endsWith(".woff2") ? "font/woff2"
                        : path.endsWith(".css") ? "text/css"
                        : path.endsWith(".jpg") ? "image/jpeg"
                        : path.endsWith(".png") ? "image/png" : "text/html";
                    return new WebResourceResponse(type, "UTF-8", 200, "OK", Collections.singletonMap(
                        "Content-Security-Policy", "default-src 'self'; img-src 'self' blob: data:; object-src 'none'; frame-src 'none'; base-uri 'none'"),
                        getAssets().open("web" + path));
                } catch (IOException failure) { return response(404, "Not Found"); }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (picker != null) picker.onReceiveValue(null);
                picker = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
                try { startActivityForResult(intent, 1); }
                catch (android.content.ActivityNotFoundException failure) { picker.onReceiveValue(null); picker = null; }
                return true;
            }
        });
        web.loadUrl("https://" + HOST + "/");
    }

    private boolean local(Uri uri) {
        return "https".equals(uri.getScheme()) && HOST.equals(uri.getHost()) && uri.getPort() == -1;
    }

    private WebResourceResponse response(int status, String reason) {
        return new WebResourceResponse("application/json", "UTF-8", status, reason, Collections.emptyMap(),
            new ByteArrayInputStream(new byte[0]));
    }

    private WebResourceResponse catalog(Uri uri) {
        HttpURLConnection connection = null;
        try {
            Uri.Builder endpoint = Uri.parse(API + uri.getPath()).buildUpon();
            String param = "/api/artists".equals(uri.getPath()) ? "q" : "id";
            endpoint.appendQueryParameter(param, uri.getQueryParameter(param));
            connection = (HttpURLConnection) new URL(endpoint.toString()).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(3500);
            connection.setReadTimeout(5000);
            if (connection.getResponseCode() != 200) return response(503, "Unavailable");
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int count;
                while ((count = input.read(chunk)) != -1) {
                    if (bytes.size() + count > 262144) return response(503, "Unavailable");
                    bytes.write(chunk, 0, count);
                }
                return new WebResourceResponse("application/json", "UTF-8", new ByteArrayInputStream(bytes.toByteArray()));
            }
        } catch (IOException | RuntimeException failure) { return response(503, "Unavailable"); }
        finally { if (connection != null) connection.disconnect(); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
        if (request == 1 && picker != null) {
            picker.onReceiveValue(uri != null && "content".equals(uri.getScheme()) ? new Uri[]{uri} : null);
            picker = null;
        } else if (request == 2 && pendingSave != null) {
            byte[] bytes = pendingSave;
            pendingSave = null;
            if (uri == null) return;
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IOException("No destination");
                output.write(bytes);
                notifyUser("Story image saved.");
            } catch (IOException | SecurityException failure) { notifyUser("Could not save the Story image."); }
        }
    }

    private void notifyUser(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }

    public final class AndroidActions {
        @JavascriptInterface public void copy(String text) {
            if (text == null || text.length() > 500) return;
            runOnUiThread(() -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                .setPrimaryClip(ClipData.newPlainText("Storymix", text)));
        }

        @JavascriptInterface public void export(String data, boolean share) {
            if (data == null || !data.startsWith("data:image/jpeg;base64,") || data.length() > 12000000) return;
            try {
                byte[] image = Base64.decode(data.substring(23), Base64.NO_WRAP);
                runOnUiThread(() -> {
                    try {
                        if (share) shareImage(image);
                        else {
                            pendingSave = image;
                            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/jpeg")
                                .putExtra(Intent.EXTRA_TITLE, "storymix-story.jpg"), 2);
                        }
                    } catch (IOException | android.content.ActivityNotFoundException failure) {
                        pendingSave = null;
                        notifyUser("Could not open the Android export menu.");
                    }
                });
            } catch (IllegalArgumentException failure) { runOnUiThread(() -> notifyUser("Could not export the Story image.")); }
        }
    }

    private void shareImage(byte[] image) throws IOException {
        File folder = new File(getCacheDir(), "shared");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("No share directory");
        File[] previous = folder.listFiles();
        if (previous != null) for (File file : previous) {
            if (System.currentTimeMillis() - file.lastModified() > 86400000L) file.delete();
        }
        String name = "storymix-" + UUID.randomUUID() + ".jpg";
        try (OutputStream output = new FileOutputStream(new File(folder, name))) { output.write(image); }
        Uri uri = Uri.parse("content://dev.storymix.app.story/" + name);
        Intent send = new Intent(Intent.ACTION_SEND).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newUri(getContentResolver(), "Story image", uri));
        startActivity(Intent.createChooser(send, "Share Story image"));
    }
}
