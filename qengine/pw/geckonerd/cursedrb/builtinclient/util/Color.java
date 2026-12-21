package pw.geckonerd.cursedrb.builtinclient.util;

public class Color {
    public static final String SYMBOL       = "§";
    public static final String BLACK        = "§0";
    public static final String DARK_BLUE    = "§1";
    public static final String DARK_GREEN   = "§2";
    public static final String DARK_AQUA    = "§3";
    public static final String DARK_RED     = "§4";
    public static final String DARK_PURPLE  = "§5";
    public static final String GOLD         = "§6";
    public static final String GRAY         = "§7";
    public static final String DARK_GRAY    = "§8";
    public static final String BLUE         = "§9";
    public static final String GREEN        = "§a";
    public static final String AQUA         = "§b";
    public static final String RED          = "§c";
    public static final String LIGHT_PURPLE = "§d";
    public static final String YELLOW       = "§e";
    public static final String WHITE        = "§f";
    public static final String[] RAINBOW = {
        DARK_RED,
        RED,
        GOLD,
        YELLOW,
        GREEN,
        DARK_GREEN,
        DARK_AQUA,
        AQUA,
        DARK_BLUE,
        BLUE,
        DARK_PURPLE,
        LIGHT_PURPLE
    };
    public static String rainbowify(String input) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            out.append(Color.RAINBOW[i % Color.RAINBOW.length]);
            out.append(input.charAt(i));
        }
        return out.toString();
    }
    public static String stripColors(String input) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if(c == SYMBOL.charAt(0)) {
                i++;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
