package pw.geckonerd.cursedrb.geckoui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.src.GuiScreen;

/**
 * Convenience GuiScreen that hosts a list of root UI components and forwards
 * Minecraft input events to them. Extend it and add your panels in
 * {@link #buildUi()}.
 */
public abstract class UIScreen extends GuiScreen {

    protected final List<UIComponent> roots = new ArrayList<>();
    public Theme theme = Theme.DEFAULT;
    public boolean dimBackground = true;

    @Override
    public void initGui() {
        roots.clear();
        buildUi();
        for (UIComponent c : roots) c.onLayout();
    }

    /** Populate {@link #roots} with top-level components. */
    protected abstract void buildUi();

    protected <T extends UIComponent> T addRoot(T component) {
        roots.add(component);
        return component;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (dimBackground) drawRect(0, 0, width, height, theme.screenDim);
        for (UIComponent c : roots) {
            if (c.visible) c.draw(mouseX, mouseY, fontRenderer);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        for (int i = roots.size() - 1; i >= 0; i--) {
            UIComponent c = roots.get(i);
            if (c.visible) c.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        for (UIComponent c : roots) {
            if (c.visible) c.mouseReleased(mouseX, mouseY, state);
        }
    }

    @Override
    public void keyTyped(char c, int keyCode) {
        super.keyTyped(c, keyCode);
        for (UIComponent comp : roots) {
            if (comp.visible) comp.keyTyped(c, keyCode);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
