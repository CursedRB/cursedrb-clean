package pw.geckonerd.cursedrb.builtinclient.mixins;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.src.GameSettings;
import net.minecraft.src.KeyBinding;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.ConstructorInjection;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;

@GMixin(of = "net.minecraft.src.GameSettings")
public class GameSettingsMixin {
    public static List<KeyBinding> bindingsToInject = new ArrayList<>();

    @ConstructorInjection(at = InjectSpot.After, descriptor = "()V")
    public static void injectKeybinds(RuntimeContext ctx, Object inst) {
        GameSettings gs = (GameSettings)inst;
        KeyBinding[] oldBinds = gs.keyBindings;
        gs.keyBindings = new KeyBinding[oldBinds.length + bindingsToInject.size()];
        for (int i = 0; i < oldBinds.length; i++) {
            gs.keyBindings[i] = oldBinds[i];
        }
        for(int i = 0; i < bindingsToInject.size(); i++) {
            gs.keyBindings[i + oldBinds.length] = bindingsToInject.get(i);
        }
    }
}
