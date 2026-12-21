package pw.geckonerd.cursedrb.launcher.util;

public enum OSEnum {
    Windows,
    UnixLike,
    MacOS;

    public static OSEnum getOs() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return Windows;
        } else if (os.contains("mac")) {
            return MacOS;
        } 
        return UnixLike;
    }
}
