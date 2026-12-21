package pw.geckonerd.cursedrb.geckoui;

import org.lwjgl.opengl.GL11;

import net.minecraft.src.Tessellator;

/** Static drawing helpers — Minecraft's {@code Gui.drawRect} is non-static in this version. */
public class UIRender {
    private UIRender() {}

    public static void rect(int x1, int y1, int x2, int y2, int argb) {
        if (x1 > x2) { int t = x1; x1 = x2; x2 = t; }
        if (y1 > y2) { int t = y1; y1 = y2; y2 = t; }

        float a = ((argb >> 24) & 0xFF) / 255.0F;
        float r = ((argb >> 16) & 0xFF) / 255.0F;
        float g = ((argb >> 8)  & 0xFF) / 255.0F;
        float b = ( argb        & 0xFF) / 255.0F;

        Tessellator t = Tessellator.instance;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(r, g, b, a);
        t.startDrawingQuads();
        t.addVertex(x1, y2, 0.0D);
        t.addVertex(x2, y2, 0.0D);
        t.addVertex(x2, y1, 0.0D);
        t.addVertex(x1, y1, 0.0D);
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
