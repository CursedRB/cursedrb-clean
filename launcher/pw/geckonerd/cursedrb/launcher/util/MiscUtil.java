package pw.geckonerd.cursedrb.launcher.util;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.List;

public class MiscUtil {
    public static void runCmd(List<String> cmd) {
        int code;
        try {
            code = new ProcessBuilder(cmd).inheritIO().start().waitFor();
        } catch(Exception e) { throw new RuntimeException(e); }
        if (code != 0) throw new RuntimeException("Command exited with " + code + ": " + cmd);
    }

    public static String md5(String input) throws Exception {
        byte[] hash = MessageDigest.getInstance("MD5").digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(32);
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public static String getJava() {
        if(Config.getProps().containsKey("java_bin")) {
            return Config.getProps().getProperty("java_bin");
        }

        String javaHome = System.getProperty("java.home");

        File exe = getExeFile(javaHome, "bin");
        if (exe != null) return exe.getAbsolutePath();

        exe = getExeFile(javaHome, "../bin");
        if (exe != null) return exe.getAbsolutePath();

        throw new IllegalStateException("Could not find java executable. java.home=" + javaHome);
    }

    private static File getExeFile(String javaHome, String binDir) {
        String[] candidates = OSEnum.getOs() == OSEnum.Windows
                ? new String[]{"java.exe", "javaw.exe"}
                : new String[]{"java"};

        for (String name : candidates) {
            File f = new File(javaHome, binDir + File.separator + name);
            
            f = f.getAbsoluteFile();
            if (f.exists() && f.canExecute()) {
                return f;
            }
        }
        return null;
    }

    public static Path getWorkDir() {
        if(Boolean.getBoolean("launcher.thisbase")) return Paths.get(".");
        if(System.getProperty("launcher.setbase") != null) return Paths.get(System.getProperty("launcher.setbase"));

        switch(OSEnum.getOs()) {
            case Windows:
                String appData = System.getenv("APPDATA");
                return Paths.get(appData != null ? appData : System.getProperty("user.home")).resolve("CursedRB");
            case MacOS:
                return Paths.get(System.getProperty("user.home"), "Library", "Application Support", "CursedRB");
            default:
            case UnixLike:
                return Paths.get(System.getProperty("user.home"), ".cursedrb");
        }
    }
}
