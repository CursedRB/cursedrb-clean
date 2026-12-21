package pw.geckonerd.cursedrb.launcher.util.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class NetTool {
    public static class NetException extends Exception {
        public NetException(String message) {
            super(message);
        }
        public NetException(Throwable e) {
            super(e);
        }
    }

    public static String doNetworking(boolean post, String url, String body) throws NetException {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URI(url).toURL().openConnection();
            conn.setRequestMethod(post ? "POST" : "GET");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            if(post) {
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = conn.getResponseCode();
            if (status / 100 != 2)
                throw new NetException("HTTP " + status + " from " + url);
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                return sb.toString().trim();
            } 
        } catch(IOException | URISyntaxException e) {
            throw new NetException(e);
        }
    }

    public static void downloadFile(String url, Path dest) throws NetException {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URI(url).toURL().openConnection();
            conn.setRequestMethod("GET");
            int status = conn.getResponseCode();
            if (status / 100 != 2)
                throw new NetException("HTTP " + status + " from " + url);
            try (InputStream in = conn.getInputStream()) {
                if (dest.getParent() != null) Files.createDirectories(dest.getParent());
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | URISyntaxException e) {
            throw new NetException(e);
        }
    }
}
