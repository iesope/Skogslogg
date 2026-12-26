package no.skogslogg.app;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import org.json.*;

public class Main extends Activity {
    static final String BASE = "https://app.skogslogg.invalid/";
    static final int PICK = 1, SAVE = 2, LOAD = 3;
    WebView web;
    ValueCallback<Uri[]> chooser;
    Uri shot;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBlockNetworkLoads(true);
        s.setAllowFileAccess(false);
        web.addJavascriptInterface(new Store(), "Native");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return serve(r.getUrl());
            }
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !r.getUrl().toString().startsWith(BASE);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                return pick(cb);
            }
        });
        setContentView(web);
        web.loadUrl(BASE + "index.html");
    }

    WebResourceResponse serve(Uri u) {
        try {
            String p = u.getPath().substring(1);
            InputStream in;
            if (p.startsWith("_blob/")) in = new FileInputStream(photo(p.substring(6)));
            else in = getAssets().open(p);
            String type = p.endsWith(".html") ? "text/html" : p.endsWith(".woff2") ? "font/woff2" : "image/jpeg";
            return new WebResourceResponse(type, type.startsWith("text") ? "utf-8" : null, in);
        } catch (Exception e) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not found", null, new ByteArrayInputStream(new byte[0]));
        }
    }

    boolean pick(ValueCallback<Uri[]> cb) {
        if (chooser != null) chooser.onReceiveValue(null);
        chooser = cb;
        Intent get = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
        Intent all = Intent.createChooser(get, t("Add a photo", "Legg til bilde"));
        try {
            ContentValues c = new ContentValues();
            c.put(MediaStore.Images.Media.DISPLAY_NAME, "skogslogg-" + System.currentTimeMillis() + ".jpg");
            c.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            shot = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c);
            Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, shot);
            cam.setClipData(ClipData.newRawUri("", shot));
            cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            all.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cam});
        } catch (Exception e) { shot = null; }
        try { startActivityForResult(all, PICK); }
        catch (Exception e) { chooser = null; return false; }
        return true;
    }

    boolean hasData(Uri u) {
        try (InputStream in = getContentResolver().openInputStream(u)) { return in.read() != -1; }
        catch (Exception e) { return false; }
    }

    @Override protected void onActivityResult(int req, int result, Intent data) {
        Uri u = data == null ? null : data.getData();
        if (req == PICK) {
            Uri use = null;
            if (result == RESULT_OK) use = u != null ? u : (shot != null && hasData(shot) ? shot : null);
            if (shot != null && !shot.equals(use) && !hasData(shot)) getContentResolver().delete(shot, null, null);
            if (chooser != null) chooser.onReceiveValue(use == null ? null : new Uri[]{use});
            chooser = null;
            shot = null;
        } else if (result == RESULT_OK && u != null) {
            try {
                if (req == SAVE) { backupTo(u); say(t("Backup saved.", "Sikkerhetskopien er lagret.")); }
                if (req == LOAD) { restoreFrom(u); say(t("Backup restored.", "Sikkerhetskopien er gjenopprettet.")); web.reload(); }
            } catch (Exception e) {
                say(req == SAVE ? t("Couldn't save the backup.", "Kunne ikke lagre sikkerhetskopien.") : t("That file isn't a Skogslogg backup.", "Filen er ikke en Skogslogg-sikkerhetskopi."));
            }
        }
    }

    String t(String en, String no) { return "no".equals(getSharedPreferences("app", MODE_PRIVATE).getString("lang", "en")) ? no : en; }

    void say(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }

    @Override public void onBackPressed() {
        web.evaluateJavascript("(()=>{const d=document.querySelector('dialog[open]');if(d){d.close();return true}return false})()",
            new ValueCallback<String>() {
                @Override public void onReceiveValue(String v) { if (!"true".equals(v)) finish(); }
            });
    }

    // storage
    File records() { return new File(getFilesDir(), "records.json"); }
    File photo(String id) {
        if (!id.matches("[A-Za-z0-9-]+")) throw new IllegalArgumentException();
        File dir = new File(getFilesDir(), "photos");
        dir.mkdirs();
        return new File(dir, id);
    }
    static byte[] bytes(InputStream in) throws IOException {
        try (InputStream i = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[65536];
            for (int n; (n = i.read(b)) > 0; ) out.write(b, 0, n);
            return out.toByteArray();
        }
    }
    static void write(File f, byte[] b) throws IOException {
        File tmp = new File(f.getPath() + ".tmp");
        try (FileOutputStream o = new FileOutputStream(tmp)) { o.write(b); o.getFD().sync(); }
        if (!tmp.renameTo(f)) throw new IOException("rename");
    }
    synchronized JSONObject read() throws Exception {
        if (!records().exists()) return new JSONObject();
        return new JSONObject(new String(bytes(new FileInputStream(records())), "UTF-8"));
    }
    synchronized void store(JSONObject o) throws Exception { write(records(), o.toString().getBytes("UTF-8")); }

    synchronized void backupTo(Uri u) throws Exception {
        JSONObject photos = new JSONObject();
        File[] files = new File(getFilesDir(), "photos").listFiles();
        if (files != null) for (File f : files)
            photos.put(f.getName(), Base64.encodeToString(bytes(new FileInputStream(f)), Base64.NO_WRAP));
        JSONObject all = new JSONObject().put("app", "skogslogg").put("records", read()).put("photos", photos);
        try (OutputStream o = getContentResolver().openOutputStream(u, "wt")) { o.write(all.toString().getBytes("UTF-8")); }
    }
    synchronized void restoreFrom(Uri u) throws Exception {
        JSONObject all = new JSONObject(new String(bytes(getContentResolver().openInputStream(u)), "UTF-8"));
        if (!"skogslogg".equals(all.getString("app"))) throw new IOException("other");
        JSONObject now = read(), rec = all.getJSONObject("records"), photos = all.getJSONObject("photos");
        for (java.util.Iterator<String> k = photos.keys(); k.hasNext(); ) {
            String id = k.next();
            write(photo(id), Base64.decode(photos.getString(id), Base64.DEFAULT));
        }
        for (java.util.Iterator<String> k = rec.keys(); k.hasNext(); ) {
            String id = k.next();
            now.put(id, rec.getJSONObject(id));
        }
        store(now);
    }

    class Store {
        @JavascriptInterface public void setLang(String l) { getSharedPreferences("app", MODE_PRIVATE).edit().putString("lang", l).apply(); }
        @JavascriptInterface public String load() throws Exception { return read().toString(); }
        @JavascriptInterface public void put(String key, String json) throws Exception {
            synchronized (Main.this) { store(read().put(key, new JSONObject(json))); }
        }
        @JavascriptInterface public void remove(String key) throws Exception {
            synchronized (Main.this) { JSONObject o = read(); o.remove(key); store(o); }
        }
        @JavascriptInterface public void addPhoto(String id, String base64) throws Exception {
            write(photo(id), Base64.decode(base64, Base64.DEFAULT));
        }
        @JavascriptInterface public void removePhoto(String id) { photo(id).delete(); }
        @JavascriptInterface public void backup() {
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json").putExtra(Intent.EXTRA_TITLE, "skogslogg-backup.json"), SAVE);
        }
        @JavascriptInterface public void restore() {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), LOAD);
        }
    }
}
