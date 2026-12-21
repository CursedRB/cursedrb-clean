package pw.geckonerd.cursedrb.builtinclient.modules;

import org.lwjgl.input.Keyboard;

import net.minecraft.src.ImprovedChatUClass1;
import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.builtinclient.Module;
import pw.geckonerd.cursedrb.builtinclient.util.Color;

public class RainbowNick extends Module {
    @Override public String getName() { return "RainbowNick"; }
    @Override public int getDefaultKey() { return Keyboard.KEY_COMMA; }

    public RainbowNick() {
        super();
        new Thread(() -> {
            try {
                int state = 0;
                while(true) {
                    Thread.sleep(10000);
                    if(ClientMain.mcInstance.ingameGUI == null) continue;
                    if(!ClientMain.getModule("RainbowNick").getActive()) continue;
                    ImprovedChatUClass1.sendStringU("/name &" + Color.RAINBOW[state].charAt(1) + ClientMain.mcInstance.thePlayer.username);
                    state = (state + 1) % Color.RAINBOW.length;
                }
            } catch(InterruptedException e) {}
        }).start();
    }
}
