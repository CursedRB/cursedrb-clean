package pw.geckonerd.cursedrb.geckoui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.src.FontRenderer;

/**
 * Holds a list of children and forwards events. Subclasses (e.g. {@link ListPanel})
 * are responsible for positioning children via {@link #layout()}.
 */
public abstract class Container extends UIComponent {
    protected final List<UIComponent> children = new ArrayList<>();

    public Container() {}

    public Container(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public <T extends UIComponent> T add(T child) {
        child.parent = this;
        children.add(child);
        layout();
        return child;
    }

    public void remove(UIComponent child) {
        if (children.remove(child)) {
            child.parent = null;
            layout();
        }
    }

    public void clear() {
        for (UIComponent c : children) c.parent = null;
        children.clear();
        layout();
    }

    public List<UIComponent> getChildren() {
        return children;
    }

    /** Position children. Default: no-op (absolute placement). */
    public void layout() {}

    @Override
    public void onLayout() {
        layout();
        for (UIComponent c : children) c.onLayout();
    }

    @Override
    public void draw(int mouseX, int mouseY, FontRenderer fr) {
        if (!visible) return;
        for (UIComponent c : children) {
            if (c.visible) c.draw(mouseX, mouseY, fr);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible) return;
        // Iterate in reverse so topmost (last drawn) gets first crack.
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent c = children.get(i);
            if (c.visible) c.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        for (UIComponent c : children) {
            if (c.visible) c.mouseReleased(mouseX, mouseY, state);
        }
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button) {
        for (UIComponent c : children) {
            if (c.visible) c.mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void keyTyped(char c, int keyCode) {
        for (UIComponent ch : children) {
            if (ch.visible) ch.keyTyped(c, keyCode);
        }
    }
}
