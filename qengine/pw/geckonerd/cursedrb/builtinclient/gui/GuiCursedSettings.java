package pw.geckonerd.cursedrb.builtinclient.gui;

import net.minecraft.src.GuiButton;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.RuBetaUGraphicsWrapper;
import net.minecraft.src.Tessellator;
import pw.geckonerd.cursedrb.builtinclient.mixins.RuBetaTextureManagerMixin;

import java.awt.Desktop;
import java.net.URI;

import javax.imageio.ImageIO;

import org.lwjgl.opengl.GL11;

public class GuiCursedSettings extends GuiScreen {
    public GuiScreen parent;

    private static final String OPENJDK_TEXTURE = "/ui/openjdk.png";
    private static final String KAZAKHSTAN_FLAG_TEXTURE = "/ui/kz.png";
    private static final String BESHBARMAK_TEXTURE = "/ui/besh.png";
    static {
        try {
            RuBetaTextureManagerMixin.overrides.put(
                OPENJDK_TEXTURE, ImageIO.read(GuiCursedSettings.class.getResourceAsStream(OPENJDK_TEXTURE)));
            RuBetaTextureManagerMixin.overrides.put(
                BESHBARMAK_TEXTURE, ImageIO.read(GuiCursedSettings.class.getResourceAsStream(BESHBARMAK_TEXTURE)));
            RuBetaTextureManagerMixin.overrides.put(
                KAZAKHSTAN_FLAG_TEXTURE, ImageIO.read(GuiCursedSettings.class.getResourceAsStream(KAZAKHSTAN_FLAG_TEXTURE)));
        } catch(Exception e) {e.printStackTrace();}
    }

    public GuiCursedSettings(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.controlList.add(new GuiButton(0, 4, this.height - 24, 50, 20, "Close"));
        this.controlList.add(new GuiButton(1, this.width - 125, this.height / 2 - 40, 100, 20, "SKIBIDI TOILETZ"));
        this.controlList.add(new GuiButton(2, this.width - 125, this.height / 2 - 10, 100, 20, "Crash"));
    }

    @Override
    public void actionPerformed(GuiButton btn) {
        if(btn.id == 0) {
            this.mc.displayGuiScreen(this.parent);
        } else if(btn.id == 2) {
            throw new RuntimeException("Test crash");
        } else if(btn.id == 1) {
            try {Desktop.getDesktop().browse(new URI("https://google.com/search?q=porno+studentki"));}
            catch(Exception e) {e.printStackTrace();}
        }
    }

    public void drawModalRectWithCustomSizedTexture(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight) {
        float var8 = 1.0F / textureWidth;
        float var9 = 1.0F / textureHeight;
        Tessellator var11 = Tessellator.instance;
        var11.startDrawingQuads();
        var11.addVertexWithUV((double)x, (double)(y + height), 0.0D, (double)(u * var8), (double)((v + (float)height) * var9));
        var11.addVertexWithUV((double)(x + width), (double)(y + height), 0.0D, (double)((u + (float)width) * var8), (double)((v + (float)height) * var9));
        var11.addVertexWithUV((double)(x + width), (double)y, 0.0D, (double)((u + (float)width) * var8), (double)(v * var9));
        var11.addVertexWithUV((double)x, (double)y, 0.0D, (double)(u * var8), (double)(v * var9));
        var11.draw();
    }

    private void drawImage(String texture, int x, int y, int imgWidth, int imgHeight) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        int texId = this.mc.renderEngine.getTexture(texture);
        RuBetaUGraphicsWrapper.bindTexture(texId);
        this.drawModalRectWithCustomSizedTexture(x, y, 0, 0, imgWidth, imgHeight, imgWidth, imgHeight);
        GL11.glDisable(3042);
    }

    @Override
    public void drawScreen(int a, int b, float c) {
        this.drawWorldBackground(0);

        int centerX = this.width / 2;

        // Draw images across the top
        int imgSize = 64;
        int spacing = 20;
        int totalWidth = imgSize * 3 + spacing * 2;
        int startX = centerX - totalWidth / 2;
        int imgY = 10;

        drawImage(OPENJDK_TEXTURE, startX, imgY, imgSize, imgSize);
        drawImage(KAZAKHSTAN_FLAG_TEXTURE, startX + imgSize + spacing, imgY, imgSize, imgSize);
        drawImage(BESHBARMAK_TEXTURE, startX + (imgSize + spacing) * 2, imgY, imgSize, imgSize);

        GL11.glPushMatrix();
        GL11.glScalef(3.0F, 3.0F, 1.0F);
        this.drawCenteredString(this.fontRenderer, "ALĞA QAZAQSTAN", centerX/4, (imgY + imgSize + 60) / 4, 0x00AEEF);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glScalef(2.0F, 2.0F, 1.0F);
        this.drawCenteredString(this.fontRenderer, "Skibidi Furry Certified™ Software", centerX/4, (imgY + imgSize + 200) / 4, 0x00AEEF);
        GL11.glPopMatrix();

        super.drawScreen(a, b, c);
    }
}
