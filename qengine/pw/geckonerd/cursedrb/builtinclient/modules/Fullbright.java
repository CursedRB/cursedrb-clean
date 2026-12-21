package pw.geckonerd.cursedrb.builtinclient.modules;

import java.util.Arrays;

import org.lwjgl.input.Keyboard;

import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.builtinclient.Module;

public class Fullbright extends Module {
    public String getName() { return "Fullbright"; }
    public int getDefaultKey() { return Keyboard.KEY_G; }

    @Override public void onEnable() {
        ClientMain.mcInstance.gameSettings.updateWorldLightLevels();
        Arrays.fill(ClientMain.mcInstance.theWorld.worldProvider.lightBrightnessTable, 1f);
        ClientMain.mcInstance.renderGlobal.updateAllRenderers();
    }
    @Override public void onDisable() {
        ClientMain.mcInstance.gameSettings.updateWorldLightLevels();
        ClientMain.mcInstance.renderGlobal.updateAllRenderers();
    }
}
