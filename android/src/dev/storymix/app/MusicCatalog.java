package dev.storymix.app;

import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

final class MusicCatalog {
    private MusicCatalog() {}

    static String read(InputStream input, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int count;
        while ((count = input.read(chunk)) != -1) {
            if (out.size() + count > limit) throw new IOException("Response too large");
            out.write(chunk, 0, count);
        }
        return out.toString("UTF-8");
    }

    static JSONArray artists(String term) throws Exception {
        Uri endpoint = Uri.parse("https://itunes.apple.com/search").buildUpon()
            .appendQueryParameter("country", "US").appendQueryParameter("term", term)
            .appendQueryParameter("entity", "musicArtist").appendQueryParameter("limit", "18").build();
        LinkedHashMap<String, JSONObject> unique = new LinkedHashMap<>();
        JSONArray results = fetch(endpoint);
        for (int i = 0; i < results.length(); i++) {
            JSONObject row = results.getJSONObject(i);
            String name = row.optString("artistName").trim();
            if (row.optLong("artistId") > 0 && !name.isEmpty()) {
                unique.putIfAbsent(name.toLowerCase(Locale.ROOT), row);
            }
        }
        return new JSONArray(unique.values());
    }

    static JSONArray searchTracks(String term) throws Exception {
        Uri endpoint = Uri.parse("https://itunes.apple.com/search").buildUpon()
            .appendQueryParameter("country","US").appendQueryParameter("term",term)
            .appendQueryParameter("entity","song").appendQueryParameter("explicit","No")
            .appendQueryParameter("limit","20").build();
        JSONArray rows=fetch(endpoint);
        LinkedHashMap<String, JSONObject> unique=new LinkedHashMap<>();
        for(int i=0;i<rows.length();i++){
            JSONObject row=rows.getJSONObject(i);
            String name=row.optString("trackName"), artist=row.optString("artistName");
            if(!name.isEmpty()&&!artist.isEmpty()&&!"explicit".equals(row.optString("trackExplicitness")))
                unique.putIfAbsent((name+" / "+artist).toLowerCase(Locale.ROOT),row);
        }
        return new JSONArray(unique.values());
    }

    static JSONArray tracks(long artistId) throws Exception {
        Uri endpoint = Uri.parse("https://itunes.apple.com/lookup").buildUpon()
            .appendQueryParameter("country", "US").appendQueryParameter("id", Long.toString(artistId))
            .appendQueryParameter("entity", "song").appendQueryParameter("explicit", "No")
            .appendQueryParameter("limit", "24").build();
        JSONArray results = fetch(endpoint), tracks = new JSONArray();
        for (int i = 0; i < results.length(); i++) {
            JSONObject row = results.getJSONObject(i);
            if (row.optLong("artistId") == artistId && "song".equals(row.optString("kind"))
                && !"explicit".equals(row.optString("trackExplicitness"))
                && !row.optString("trackName").isEmpty()) tracks.put(row);
        }
        return tracks;
    }

    static android.graphics.Bitmap artwork(String address) {
        Uri uri=Uri.parse(address);
        String host=uri.getHost();
        if(!"https".equals(uri.getScheme()) || host==null || !host.endsWith(".mzstatic.com"))return null;
        HttpURLConnection connection=null;
        try{
            connection=(HttpURLConnection)new URL(address).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(3000);connection.setReadTimeout(3500);
            if(connection.getResponseCode()!=200)return null;
            try(InputStream input=connection.getInputStream()){
                return android.graphics.BitmapFactory.decodeStream(input);
            }
        }catch(IOException failure){return null;}
        finally{if(connection!=null)connection.disconnect();}
    }

    private static JSONArray fetch(Uri endpoint) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(endpoint.toString()).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(4500);
        connection.setReadTimeout(5000);
        try {
            if (connection.getResponseCode() != 200) throw new IOException("Catalog unavailable");
            try (InputStream input = connection.getInputStream()) {
                return new JSONObject(read(input, 512000)).getJSONArray("results");
            }
        } finally { connection.disconnect(); }
    }
}
