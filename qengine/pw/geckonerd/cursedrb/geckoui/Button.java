package pw.geckonerd.cursedrb.geckoui;

import net.minecraft.src.FontRenderer;

public class Button extends UIComponent {
    public String label;
    public Theme theme = Theme.DEFAULT;
    public Runnable onClick;

    public Button(String label, Runnable onClick) {
        this.label = label;
        this.onClick = onClick;
        this.height = 14;
    }

    protected int backgroundColor(boolean hover) {
        return hover ? theme.buttonHover : theme.buttonIdle;
    }

    @Override
    public void draw(int mouseX, int mouseY, FontRenderer fr) {
        boolean hover = contains(mouseX, mouseY);
        UIRender.rect(x, y, x + width, y + height, backgroundColor(hover));
        fr.drawStringWithShadow(label, x + 4, y + (height - 8) / 2, theme.text);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY) && onClick != null) {
            onClick.run();
        }
    }
}
