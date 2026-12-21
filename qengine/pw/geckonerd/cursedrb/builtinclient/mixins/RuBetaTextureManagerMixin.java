package pw.geckonerd.cursedrb.builtinclient.mixins;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.src.ScaledResolution;
import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;

@GMixin(of = "net.minecraft.src.RuBetaUTextureManager")
public class RuBetaTextureManagerMixin {
    public static Map<String, BufferedImage> overrides = new HashMap<>();
    static {
        try {
            overrides.put("/title/mclogo.png", ImageIO.read(RuBetaTextureManagerMixin.class.getResourceAsStream("/mclogo.png")));
        } catch(Exception e) { e.printStackTrace(); }
    }
    
    @MethodInjection(at=InjectSpot.Before, descriptor = "readTextureByPath(Ljava/lang/String;)Ljava/awt/image/BufferedImage;")
    public static void logoInjection(RuntimeContext ctx, Object inst) throws Exception {
        String name = (String) ctx.args[0];
        if(overrides.containsKey(name)) {
            ctx.setEarlyReturn(true);
            ctx.setEarlyReturnObject(overrides.get(name));
        }

        // get minecraft instance and run sc thread
        if(((String)ctx.args[0]).equals("/title/mclogo.png")) {
            Field f = Minecraft.class.getDeclaredField("theMinecraft");
            f.setAccessible(true);
            ClientMain.mcInstance = (Minecraft)f.get(null);

            new Thread(() -> {
                try {
                    while(true) {
                        ClientMain.sc = new ScaledResolution(ClientMain.mcInstance.gameSettings, ClientMain.mcInstance.displayWidth, ClientMain.mcInstance.displayHeight);
                        Thread.sleep(1000);
                    }
                } catch(InterruptedException e) {e.printStackTrace();}
            }).start(); 
        }
    }
}