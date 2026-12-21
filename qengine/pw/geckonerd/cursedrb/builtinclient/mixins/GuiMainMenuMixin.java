package pw.geckonerd.cursedrb.builtinclient.mixins;

import net.minecraft.src.GuiButton;
import net.minecraft.src.GuiMainMenu;
import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.builtinclient.gui.GuiCursedSettings;
import pw.geckonerd.cursedrb.qe.QEngineMain;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;

@GMixin(of = "net.minecraft.src.GuiMainMenu")
public class GuiMainMenuMixin {
    @MethodInjection(at = InjectSpot.After, descriptor = "drawScreen(IIF)V")
    public static void renderLogo(RuntimeContext ctx, Object inst) {
        GuiMainMenu instance = (GuiMainMenu)inst;
        instance.drawString(instance.fontRenderer, "CursedRB Client v" + QEngineMain.VERSION, 2, 14, 16777215);
    }

    @MethodInjection(at = InjectSpot.After, descriptor = "initGui()V")
    public static void injectButton(RuntimeContext ctx, GuiMainMenu inst) {
        inst.controlList.add(new GuiButton(67, inst.width / 2 - 100, inst.height / 4 + 24, "CursedRB Settings"));
    }

    @MethodInjection(at = InjectSpot.Before, descriptor = "actionPerformed(Lnet/minecraft/src/GuiButton;)V")
    public static void injectButtonHandler(RuntimeContext ctx, GuiMainMenu inst) {
        if(((GuiButton)ctx.args[0]).id == 67) {
            ClientMain.mcInstance.displayGuiScreen(new GuiCursedSettings(inst));
        }
    }
}
