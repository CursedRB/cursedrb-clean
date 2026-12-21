package pw.geckonerd.cursedrb.builtinclient.util;

import org.lwjgl.input.Keyboard;

import pw.geckonerd.cursedrb.builtinclient.ClientMain;

public class KeyboardUtil {
    public static boolean isKeyDown(int keyCode) {
        if(ClientMain.mcInstance.currentScreen != null) return false;
        return Keyboard.isKeyDown(keyCode);
    }
}
