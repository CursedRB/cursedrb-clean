package pw.geckonerd.cursedrb.builtinclient.mixins;

import org.lwjgl.input.Keyboard;

import net.minecraft.src.KeyBinding;
import pw.geckonerd.cursedrb.builtinclient.util.KeyboardUtil;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;

@GMixin(of = "net.minecraft.src.EntityRenderer")
public class EntityRendererMixin {
    public static KeyBinding keyZoom = new KeyBinding("key.zoom", Keyboard.KEY_V);
    static {
        GameSettingsMixin.bindingsToInject.add(keyZoom);
    }

    @MethodInjection(at = InjectSpot.Before, descriptor = "getFOVModifier(FZ)F")
    public static void injectFovMod(RuntimeContext ctx, Object inst) {
        if(KeyboardUtil.isKeyDown(keyZoom.WC)) {
            ctx.setEarlyReturn(true);
            ctx.setEarlyReturnObject(15F);
        }
    }
}