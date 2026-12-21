package pw.geckonerd.cursedrb.builtinclient.mixins;

import java.util.List;

import org.lwjgl.input.Keyboard;

import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.builtinclient.Module;
import pw.geckonerd.cursedrb.builtinclient.util.Color;

import java.util.ArrayList;
import java.util.Comparator;

import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import pw.geckonerd.cursedrb.qe.QEngineMain;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.ExprEditorInjection;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;

@GMixin(of = "net.minecraft.src.GuiIngame")
public class GuiIngameMixin {
    @ExprEditorInjection(descriptor = "renderGameOverlay(FZII)V")
    public static ExprEditor injectGui = new ExprEditor() {
        @Override
        public void edit(MethodCall m) throws CannotCompileException {
            if(m.getClassName().equals("net.minecraft.src.RuBetaUGraphicsWrapper") && m.getMethodName().equals("disableBit")) {
                m.replace("{ $_ = $proceed($$);"+
                "if($1 == 32826) { " +
                "RuntimeContext ctx = new RuntimeContext($0, $args);" +
                "QEngineMain.invokeMixin(" + QEngineMain.getMixinId(GuiIngameMixin.class) + ", \"guiInject\", ctx);" +
                "} }");
            }
        }
    };


    @MethodInjection(at = InjectSpot.Before, descriptor = "addChatMessage(Ljava/lang/String;)V")
    public static void injectChatOvertake(RuntimeContext ctx, Object inst) {
        String message = (String)ctx.args[0];
        if(ClientMain.getModule("RainbowNick").getActive()) {
            if(message.contains("Никнейм установлен.")) ctx.setEarlyReturn(true);
            if(message.contains("Это сообщение вижу только я!")) ctx.setEarlyReturn(true);
        }
    }

    @MethodInjection(at = InjectSpot.Manual, descriptor = "renderGameOverlay(FZII)V")
    public static void guiInject(RuntimeContext ctx, Object inst) {
        ClientMain.onIngameUiUpdate();
        ClientMain.mcInstance.fontRendererUIngame.drawStringWithShadow(Color.RED + "CursedRB " + Color.DARK_RED + "Client " + Color.WHITE + "v" + QEngineMain.VERSION, 2, 2, 16777215);

        List<Module> mods = new ArrayList<>(ClientMain.getModules());
        mods.sort(Comparator.comparingInt((Module m) -> ClientMain.mcInstance.fontRendererUIngame.getStringWidth(m.getName() + " [" + Keyboard.getKeyName(m.getKey()) + "]")).reversed());
        int yOffset = 14;
        int col = 0;
        for(Module mod : mods) {
            if(!mod.getActive()) continue;
            ClientMain.mcInstance.fontRendererUIngame.drawStringWithShadow(Color.RAINBOW[col% Color.RAINBOW.length] + mod.getName(), 2, yOffset, 16777215);
            yOffset += 12;
            col++;
        }

        if(ClientMain.mcInstance.thePlayer.movementInput.sneak) {
            yOffset = ClientMain.sc.getScaledHeight() - 10;
            int width = ClientMain.sc.getScaledWidth();

            for (Module mod : mods) {
                if(!mod.hasButton()) continue;
                String s = (mod.getActive() ? Color.GREEN : Color.RED) + mod.getName() + " [" + Keyboard.getKeyName(mod.getKey()) + "]";
                ClientMain.mcInstance.fontRendererUIngame.drawStringWithShadow(s, width - 2 - ClientMain.mcInstance.fontRendererUIngame.getStringWidth(s), yOffset, 16777215);
                yOffset -= 12;
            }
        }
    }
}
