package pw.geckonerd.cursedrb.builtinclient.mixins;

import java.lang.reflect.Field;
import java.nio.IntBuffer;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import net.minecraft.src.RenderEngine;
import net.minecraft.src.RuBetaUTextureManager;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;

@GMixin(of="net.minecraft.src.RenderEngine")
public class RenderEngineMixin {
    static Field singleIntBuffer;
    static Field textureMap;
    static {
        try {
            textureMap = RenderEngine.class.getDeclaredField("textureMap");
            textureMap.setAccessible(true);
            singleIntBuffer = RenderEngine.class.getDeclaredField("singleIntBuffer");
            singleIntBuffer.setAccessible(true);
        } catch(Exception e) {e.printStackTrace();}
    }

    @MethodInjection(at = InjectSpot.Before, descriptor = "getTexture(Ljava/lang/String;)I")
    public static void injectGetTexture(RuntimeContext ctx, RenderEngine inst) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Integer> tmap = (Map<String, Integer>)textureMap.get(inst);
        if(tmap.containsKey(ctx.args[0])) {
            ctx.setEarlyReturn(true);
            ctx.setEarlyReturnObject(tmap.get(ctx.args[0]));
            return;
        }

        if(RuBetaTextureManagerMixin.overrides.containsKey((String)ctx.args[0])) {
            IntBuffer buf = (IntBuffer)singleIntBuffer.get(inst);
            GL11.glGenTextures(buf);
            int texId = buf.get(0);
            inst.setupTexture(RuBetaUTextureManager.readTextureByPath((String)ctx.args[0]), texId);
            tmap.put((String)ctx.args[0], texId);
            ctx.setEarlyReturn(true);
            ctx.setEarlyReturnObject(texId);
        }
    }
}
