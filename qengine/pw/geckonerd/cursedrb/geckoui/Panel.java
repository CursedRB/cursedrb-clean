package pw.geckonerd.cursedrb.geckoui;

import net.minecraft.src.FontRenderer;

/**
 * Draggable, collapsible panel. Hosts a single content {@link Container}
 * (a {@link ListPanel} by default) below a header bar.
 */
public class Panel extends Container {
    public String title;
    public Theme theme = Theme.DEFAULT;
    public int headerHeight = 16;
    public boolean open = true;

    public final Container content;

    private boolean dragging;
    private int dragOffX, dragOffY;

    public Panel(String title, int x, int y, int width) {
        this(title, x, y, width, new ListPanel());
    }

    public Panel(String title, int x, int y, int width, Container content) {
        super(x, y, width, 0);
        this.title = title;
        this.content = content;
        content.parent = this;
        children.add(content);
        layout();
    }

    @Override
    public void layout() {
        if (content == null) return;
        content.setBounds(x, y + headerHeight, width, 0);
        content.layout();
        height = headerHeight + (open ? content.height : 0);
    }

    private boolean inHeader(int mx, int my) {
        return mx >= x && mx < x + width && my >= y && my < y + headerHeight;
    }

    @Override
    public void draw(int mouseX, int mouseY, FontRenderer fr) {
        if (!visible) return;

        if (dragging) {
            x = mouseX - dragOffX;
            y = mouseY - dragOffY;
            layout();
        }

        // Header
        UIRender.rect(x, y, x + width, y + headerHeight, theme.header);
        String label = title + (open ? " [-]" : " [+]");
        fr.drawStringWithShadow(label, x + 4, y + (headerHeight - 8) / 2, theme.textAccent);

        if (!open) return;

        // Body background
        UIRender.rect(x, y + headerHeight, x + width, y + height, theme.body);

        content.draw(mouseX, mouseY, fr);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible) return;

        if (inHeader(mouseX, mouseY)) {
            if (button == 0) {
                dragging = true;
                dragOffX = mouseX - x;
                dragOffY = mouseY - y;
            } else if (button == 1) {
                open = !open;
                layout();
            }
            return;
        }

        if (open) content.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0) dragging = false;
        if (open) content.mouseReleased(mouseX, mouseY, state);
    }
}
