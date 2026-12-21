package pw.geckonerd.cursedrb.geckoui;

import net.minecraft.src.FontRenderer;

public class Label extends UIComponent {
    public String text;
    public int color = Theme.DEFAULT.text;

    public Label(String text) {
        this.text = text;
        this.height = 10;
    }

    @Override
    public void draw(int mouseX, int mouseY, FontRenderer fr) {
        fr.drawStringWithShadow(text, x, y, color);
    }
}
