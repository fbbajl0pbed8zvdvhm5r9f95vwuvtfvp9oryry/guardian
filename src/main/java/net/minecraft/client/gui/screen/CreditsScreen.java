package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Resource;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class CreditsScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier TITLE_EDITION_LOCATION = new Identifier("textures/gui/title/edition.png");
    private static final Identifier VIGNETTE_LOCATION = new Identifier("textures/misc/vignette.png");
    private final boolean poem;
    private final Runnable respawn;
    private float ticksOpen;
    private List<String> creditTextLines;
    private int creditsHeight;
    private float speed = 0.5F;

    public CreditsScreen(boolean bl, Runnable runnable) {
        this.poem = bl;
        this.respawn = runnable;
        if (!bl) {
            this.speed = 0.75F;
        }
    }

    @Override
    public void tick() {
        this.minecraft.getMusicManager().tick();
        this.minecraft.getSoundManager().tick();
        float f = (this.creditsHeight + this.height + this.height + 24) / this.speed;
        if (this.ticksOpen > f) {
            this.respawn();
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == 1) {
            this.respawn();
        }
    }

    private void respawn() {
        this.respawn.run();
        this.minecraft.openScreen(null);
    }

    @Override
    public boolean shouldPauseGame() {
        return true;
    }

    @Override
    public void init() {
        if (this.creditTextLines == null) {
            this.creditTextLines = Lists.newArrayList();
            Resource resource = null;

            try {
                String string = "" + Formatting.WHITE + Formatting.OBFUSCATED + Formatting.GREEN + Formatting.AQUA;
                int i = 274;
                if (this.poem) {
                    resource = this.minecraft.getResourceManager().getResource(new Identifier("texts/end.txt"));
                    InputStream inputStream = resource.asStream();
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                    Random random = new Random(8124371L);

                    String string2;
                    while ((string2 = bufferedReader.readLine()) != null) {
                        string2 = string2.replaceAll("PLAYERNAME", this.minecraft.getSession().getUsername());

                        while (string2.contains(string)) {
                            int j = string2.indexOf(string);
                            String string3 = string2.substring(0, j);
                            String string4 = string2.substring(j + string.length());
                            string2 = string3 + Formatting.WHITE + Formatting.OBFUSCATED + "XXXXXXXX".substring(0, random.nextInt(4) + 3) + string4;
                        }

                        this.creditTextLines.addAll(this.minecraft.textRenderer.split(string2, 274));
                        this.creditTextLines.add("");
                    }

                    inputStream.close();

                    for (int k = 0; k < 8; k++) {
                        this.creditTextLines.add("");
                    }
                }

                InputStream inputStream2 = this.minecraft.getResourceManager().getResource(new Identifier("texts/credits.txt")).asStream();
                BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(inputStream2, StandardCharsets.UTF_8));

                String string5;
                while ((string5 = bufferedReader2.readLine()) != null) {
                    string5 = string5.replaceAll("PLAYERNAME", this.minecraft.getSession().getUsername());
                    string5 = string5.replaceAll("\t", "    ");
                    this.creditTextLines.addAll(this.minecraft.textRenderer.split(string5, 274));
                    this.creditTextLines.add("");
                }

                inputStream2.close();
                this.creditsHeight = this.creditTextLines.size() * 12;
            } catch (Exception exception) {
                LOGGER.error("Couldn't load credits", exception);
            } finally {
                IOUtils.closeQuietly(resource);
            }
        }
    }

    private void renderBackground(int i, int j, float f) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        int k = this.width;
        float g = -this.ticksOpen * 0.5F * this.speed;
        float h = this.height - this.ticksOpen * 0.5F * this.speed;
        float l = 0.015625F;
        float m = this.ticksOpen * 0.02F;
        float n = (this.creditsHeight + this.height + this.height + 24) / this.speed;
        float o = (n - 20.0F - this.ticksOpen) * 0.005F;
        if (o < m) {
            m = o;
        }

        if (m > 1.0F) {
            m = 1.0F;
        }

        m *= m;
        m = m * 96.0F / 255.0F;
        bufferBuilder.vertex(0.0, this.height, this.drawOffset).texture(0.0, g * 0.015625F).color(m, m, m, 1.0F).nextVertex();
        bufferBuilder.vertex(k, this.height, this.drawOffset).texture(k * 0.015625F, g * 0.015625F).color(m, m, m, 1.0F).nextVertex();
        bufferBuilder.vertex(k, 0.0, this.drawOffset).texture(k * 0.015625F, h * 0.015625F).color(m, m, m, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, this.drawOffset).texture(0.0, h * 0.015625F).color(m, m, m, 1.0F).nextVertex();
        tesselator.end();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground(i, j, f);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        int k = 274;
        int l = this.width / 2 - 137;
        int m = this.height + 50;
        this.ticksOpen += f;
        float g = -this.ticksOpen * this.speed;
        GlStateManager.pushMatrix();
        GlStateManager.translatef(0.0F, g, 0.0F);
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.drawTexture(l, m, 0, 0, 155, 44);
        this.drawTexture(l + 155, m, 0, 45, 155, 44);
        this.minecraft.getTextureManager().bind(TITLE_EDITION_LOCATION);
        drawTexture(l + 88, m + 37, 0.0F, 0.0F, 98, 14, 128.0F, 16.0F);
        GlStateManager.disableAlphaTest();
        int n = m + 100;

        for (int o = 0; o < this.creditTextLines.size(); o++) {
            if (o == this.creditTextLines.size() - 1) {
                float h = n + g - (this.height / 2 - 6);
                if (h < 0.0F) {
                    GlStateManager.translatef(0.0F, -h, 0.0F);
                }
            }

            if (n + g + 12.0F + 8.0F > 0.0F && n + g < this.height) {
                String string = this.creditTextLines.get(o);
                if (string.startsWith("[C]")) {
                    this.textRenderer.drawWithShadow(string.substring(3), l + (274 - this.textRenderer.getWidth(string.substring(3))) / 2, n, 16777215);
                } else {
                    this.textRenderer.random.setSeed((long)((float)(o * 4238972211L) + this.ticksOpen / 4.0F));
                    this.textRenderer.drawWithShadow(string, l, n, 16777215);
                }
            }

            n += 12;
        }

        GlStateManager.popMatrix();
        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
        int p = this.width;
        int q = this.height;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, q, this.drawOffset).texture(0.0, 1.0).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(p, q, this.drawOffset).texture(1.0, 1.0).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(p, 0.0, this.drawOffset).texture(1.0, 0.0).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, this.drawOffset).texture(0.0, 0.0).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        tesselator.end();
        GlStateManager.disableBlend();
        super.render(i, j, f);
    }
}

