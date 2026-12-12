package app.stlviewer;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal host for the offline STL viewer: a WebView that serves the bundled
 * web app from assets under a virtual https origin. No network permission is
 * declared, and every request to any other host is answered with an empty body.
 */
public class MainActivity extends Activity {
    private static final String HOST = "appassets.local";
    private static final int REQ_PICK = 1;

    private WebView web;
    private ValueCallback<Uri[]> chooserCallback;
    private volatile Uri pendingUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        web = new WebView(this);
        web.setBackgroundColor(0xFF14171C);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return serve(request.getUrl());
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (chooserCallback != null) {
                    chooserCallback.onReceiveValue(null);
                }
                chooserCallback = callback;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try {
                    startActivityForResult(i, REQ_PICK);
                } catch (Exception e) {
                    chooserCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
                return true;
            }
        });

        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        rememberIntentFile(getIntent());
        web.loadUrl("https://" + HOST + "/index.html");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (rememberIntentFile(intent)) {
            web.evaluateJavascript("window.checkIntent && window.checkIntent()", null);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_PICK && chooserCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                result = new Uri[] { data.getData() };
            }
            chooserCallback.onReceiveValue(result);
            chooserCallback = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
        }
        super.onDestroy();
    }

    /** Brücke für die Web-App: speichert ein PNG in Bilder/CAD Viewer (kein Speicherzugriff nötig ab Android 10). */
    private class Bridge {
        private Uri lastImage;

        @JavascriptInterface
        public boolean openImage() {
            Uri u = lastImage;
            return u != null && openInEditor(u);
        }

        @JavascriptInterface
        public boolean saveImage(String base64, String name) {
            try {
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                ContentValues v = new ContentValues();
                v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                v.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CAD Viewer");
                v.put(MediaStore.Images.Media.IS_PENDING, 1);
                ContentResolver r = getContentResolver();
                Uri uri = r.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (uri == null) {
                    return false;
                }
                OutputStream os = r.openOutputStream(uri);
                if (os == null) {
                    return false;
                }
                os.write(data);
                os.close();
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                r.update(uri, done, null, null);
                lastImage = uri;
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }

    /** Öffnet das zuletzt gespeicherte Bild in einem Bearbeitungsprogramm (Fallback: Bildbetrachter). */
    private boolean openInEditor(Uri uri) {
        for (String action : new String[] { Intent.ACTION_EDIT, Intent.ACTION_VIEW }) {
            try {
                Intent i = new Intent(action);
                i.setDataAndType(uri, "image/png");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                startActivity(i);
                return true;
            } catch (ActivityNotFoundException ignored) {
                // nächste Möglichkeit probieren
            }
        }
        return false;
    }

    /** Stores the file passed via "open with" / "share" so the web app can fetch it. */
    private boolean rememberIntentFile(Intent intent) {
        if (intent == null) {
            return false;
        }
        String action = intent.getAction();
        Uri uri = null;
        if (Intent.ACTION_VIEW.equals(action)) {
            uri = intent.getData();
        } else if (Intent.ACTION_SEND.equals(action)) {
            uri = (Uri) intent.getParcelableExtra(Intent.EXTRA_STREAM);
        }
        if (uri == null) {
            return false;
        }
        pendingUri = uri;
        return true;
    }

    private String displayName(Uri uri) {
        String name = null;
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null);
            if (c != null && c.moveToFirst()) {
                name = c.getString(0);
            }
        } catch (Exception ignored) {
            // fall through to the path-based name
        } finally {
            if (c != null) {
                c.close();
            }
        }
        if (name == null || name.length() == 0) {
            name = uri.getLastPathSegment();
        }
        return (name == null || name.length() == 0) ? "Modell.stl" : name;
    }

    private WebResourceResponse serve(Uri url) {
        if (url == null || !HOST.equals(url.getHost())) {
            return status(403, "Forbidden");
        }
        String path = url.getPath();
        if (path == null || path.equals("/")) {
            path = "/index.html";
        }
        try {
            if (path.equals("/__intent__")) {
                Uri uri = pendingUri;
                if (uri == null) {
                    return status(404, "No file");
                }
                pendingUri = null;
                InputStream in = getContentResolver().openInputStream(uri);
                if (in == null) {
                    return status(404, "No file");
                }
                Map<String, String> headers = new HashMap<String, String>();
                headers.put("X-File-Name", URLEncoder.encode(displayName(uri), "UTF-8").replace("+", "%20"));
                headers.put("Cache-Control", "no-store");
                return new WebResourceResponse("application/octet-stream", null, 200, "OK", headers, in);
            }
            InputStream in = getAssets().open(path.substring(1));
            return new WebResourceResponse(mimeFor(path), "utf-8", in);
        } catch (IOException e) {
            return status(404, "Not found");
        }
    }

    private static WebResourceResponse status(int code, String reason) {
        return new WebResourceResponse("text/plain", "utf-8", code, reason, null, new ByteArrayInputStream(new byte[0]));
    }

    private static String mimeFor(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".wasm")) return "application/wasm";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }
}
