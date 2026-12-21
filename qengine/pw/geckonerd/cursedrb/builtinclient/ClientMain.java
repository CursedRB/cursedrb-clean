package pw.geckonerd.cursedrb.builtinclient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.lwjgl.input.Keyboard;

import net.minecraft.client.Minecraft;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.KeyBinding;
import net.minecraft.src.ScaledResolution;
import pw.geckonerd.cursedrb.builtinclient.gui.GuiClickGuiScreen;
import pw.geckonerd.cursedrb.builtinclient.mixins.EntityRendererMixin;
import pw.geckonerd.cursedrb.builtinclient.mixins.GameSettingsMixin;
import pw.geckonerd.cursedrb.builtinclient.mixins.GuiIngameMixin;
import pw.geckonerd.cursedrb.builtinclient.mixins.GuiMainMenuMixin;
import pw.geckonerd.cursedrb.builtinclient.mixins.ImprovedChatMixin;
import pw.geckonerd.cursedrb.builtinclient.mixins.RenderEngineMixin;
import pw.geckonerd.cursedrb.builtinclient.mixins.RuBetaTextureManagerMixin;
import pw.geckonerd.cursedrb.builtinclient.modules.Calculator;
import pw.geckonerd.cursedrb.builtinclient.modules.Fullbright;
import pw.geckonerd.cursedrb.builtinclient.modules.MiscCommands;
import pw.geckonerd.cursedrb.builtinclient.modules.RainbowNick;
import pw.geckonerd.cursedrb.builtinclient.util.KeyboardUtil;
import pw.geckonerd.cursedrb.qe.QEngineMain;

public class ClientMain {
    public static Minecraft mcInstance;
    public static ScaledResolution sc;
    public static KeyBinding openClickGui = new KeyBinding("key.crbclickgui", Keyboard.KEY_M);
    
    private static List<Module> modules = new ArrayList<>();
    public static void addModule(Module mod) {
        modules.add(mod);
    }
    public static Module getModule(String name) {
        for(Module m : modules) {
            if(m.getName().equals(name)) {
                return m;
            }
        }
        return null;
    }
    public static List<Module> getModules() {
        return modules;
    }

    public static void init() {
        Arrays.asList(
            EntityRendererMixin.class,
            GameSettingsMixin.class,
            GuiIngameMixin.class,
            GuiMainMenuMixin.class,
            ImprovedChatMixin.class,
            RenderEngineMixin.class,
            RuBetaTextureManagerMixin.class
        ).forEach(QEngineMain::addMixin);

        Arrays.asList(
            new Fullbright(),
            new RainbowNick()
        ).forEach(ClientMain::addModule);

        Calculator.init();
        MiscCommands.init();

    }

    public static GuiScreen pendingScreen;
    public static void onIngameUiUpdate() {
        if(KeyboardUtil.isKeyDown(openClickGui.WC)) {
            pendingScreen = GuiClickGuiScreen.getInstance();
        }

        if (pendingScreen != null) {
            GuiScreen screen = pendingScreen;
            pendingScreen = null;
            mcInstance.displayGuiScreen(screen);
            return;
        }
        for (Module module : modules) {
            module.updateModule();
        }
    }
}