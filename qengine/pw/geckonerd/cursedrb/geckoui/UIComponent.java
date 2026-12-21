package pw.geckonerd.cursedrb.geckoui;

import net.minecraft.src.FontRenderer;

/**
 * Base class for all UI elements. Coordinates are absolute (screen space).
 * Containers are responsible for laying out their children's coordinates.
 */
public abstract class UIComponent {
    public int x, y, width, height;
    public boolean visible = true;
    public Container parent;

    public UIComponent() {}

    public UIComponent(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(int px, int py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /** Return the height this component wants when laid out (used by ListPanel etc). */
    public int preferredHeight() {
        return height;
    }

    public abstract void draw(int mouseX, int mouseY, FontRenderer fr);

    public void mouseClicked(int mouseX, int mouseY, int button) {}
    public void mouseReleased(int mouseX, int mouseY, int state) {}
    public void mouseDragged(int mouseX, int mouseY, int button) {}
    public void keyTyped(char c, int keyCode) {}

    /** Called by parent containers when their position changes. Override in containers. */
    public void onLayout() {}
}
