package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CreditsScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier VIGNETTE_LOCATION = new Identifier("textures/misc/vignette.png");
    private int ticksOpen;
    private List creditTextLines;
    private int creditsHeight;
    private float speed = 0.5F;

    @Override
    public void tick() {
        this.ticksOpen++;
        float var1 = (this.creditsHeight + this.height + this.height + 24) / this.speed;
        if (this.ticksOpen > var1) {
            this.respawn();
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.respawn();
        }
    }

    private void respawn() {
        this.minecraft.player.networkHandler.sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket__Status.PERFORM_RESPAWN));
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

            try {
                String var1 = "";
                String var2 = "" + Formatting.WHITE + Formatting.OBFUSCATED + Formatting.GREEN + Formatting.AQUA;
                short var3 = 274;
                BufferedReader var4 = new BufferedReader(
                    new InputStreamReader(this.minecraft.getResourceManager().getResource(new Identifier("texts/end.txt")).asStream(), Charsets.UTF_8)
                );
                Random var5 = new Random(8124371L);

                while ((var1 = var4.readLine()) != null) {
                    var1 = var1.replaceAll("PLAYERNAME", this.minecraft.getSession().getUsername());

                    while (var1.contains(var2)) {
                        int var6 = var1.indexOf(var2);
                        Serializable var7 = var1.substring(0, var6);
                        String var8 = var1.substring(var6 + var2.length());
                        var1 = var7 + Formatting.WHITE + Formatting.OBFUSCATED + "XXXXXXXX".substring(0, var5.nextInt(4) + 3) + var8;
                    }

                    this.creditTextLines.addAll(this.minecraft.textRenderer.split(var1, var3));
                    this.creditTextLines.add("");
                }

                for (int var16 = 0; var16 < 8; var16++) {
                    this.creditTextLines.add("");
                }

                var4 = new BufferedReader(
                    new InputStreamReader(this.minecraft.getResourceManager().getResource(new Identifier("texts/credits.txt")).asStream(), Charsets.UTF_8)
                );

                while ((var1 = var4.readLine()) != null) {
                    var1 = var1.replaceAll("PLAYERNAME", this.minecraft.getSession().getUsername());
                    var1 = var1.replaceAll("\t", "    ");
                    this.creditTextLines.addAll(this.minecraft.textRenderer.split(var1, var3));
                    this.creditTextLines.add("");
                }

                this.creditsHeight = this.creditTextLines.size() * 12;
            } catch (Exception var9) {
                LOGGER.error("Couldn't load credits", var9);
            }
        }
    }

    private void renderBackground(int var1, int var2, float var3) {
        Tesselator var4 = Tesselator.getInstance();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        var4.begin();
        var4.color(1.0F, 1.0F, 1.0F, 1.0F);
        int var5 = this.width;
        float var6 = 0.0F - (this.ticksOpen + var3) * 0.5F * this.speed;
        float var7 = this.height - (this.ticksOpen + var3) * 0.5F * this.speed;
        float var8 = 0.015625F;
        float var9 = (this.ticksOpen + var3 - 0.0F) * 0.02F;
        float var10 = (this.creditsHeight + this.height + this.height + 24) / this.speed;
        float var11 = (var10 - 20.0F - (this.ticksOpen + var3)) * 0.005F;
        if (var11 < var9) {
            var9 = var11;
        }

        if (var9 > 1.0F) {
            var9 = 1.0F;
        }

        var9 *= var9;
        var9 = var9 * 96.0F / 255.0F;
        var4.color(var9, var9, var9);
        var4.vertex(0.0, this.height, this.drawOffset, 0.0, var6 * var8);
        var4.vertex(var5, this.height, this.drawOffset, var5 * var8, var6 * var8);
        var4.vertex(var5, 0.0, this.drawOffset, var5 * var8, var7 * var8);
        var4.vertex(0.0, 0.0, this.drawOffset, 0.0, var7 * var8);
        var4.end();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground(var1, var2, var3);
        Tesselator var4 = Tesselator.getInstance();
        short var5 = 274;
        int var6 = this.width / 2 - var5 / 2;
        int var7 = this.height + 50;
        float var8 = -(this.ticksOpen + var3) * this.speed;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var8, 0.0F);
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexture(var6, var7, 0, 0, 155, 44);
        this.drawTexture(var6 + 155, var7, 0, 45, 155, 44);
        var4.color(16777215);
        int var9 = var7 + 200;

        for (int var10 = 0; var10 < this.creditTextLines.size(); var10++) {
            if (var10 == this.creditTextLines.size() - 1) {
                float var11 = var9 + var8 - (this.height / 2 - 6);
                if (var11 < 0.0F) {
                    GL11.glTranslatef(0.0F, -var11, 0.0F);
                }
            }

            if (var9 + var8 + 12.0F + 8.0F > 0.0F && var9 + var8 < this.height) {
                String var13 = (String)this.creditTextLines.get(var10);
                if (var13.startsWith("[C]")) {
                    this.textRenderer.drawWithShadow(var13.substring(3), var6 + (var5 - this.textRenderer.getWidth(var13.substring(3))) / 2, var9, 16777215);
                } else {
                    this.textRenderer.random.setSeed(var10 * 4238972211L + this.ticksOpen / 4);
                    this.textRenderer.drawWithShadow(var13, var6, var9, 16777215);
                }
            }

            var9 += 12;
        }

        GL11.glPopMatrix();
        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(0, 769);
        var4.begin();
        var4.color(1.0F, 1.0F, 1.0F, 1.0F);
        int var12 = this.width;
        int var14 = this.height;
        var4.vertex(0.0, var14, this.drawOffset, 0.0, 1.0);
        var4.vertex(var12, var14, this.drawOffset, 1.0, 1.0);
        var4.vertex(var12, 0.0, this.drawOffset, 1.0, 0.0);
        var4.vertex(0.0, 0.0, this.drawOffset, 0.0, 0.0);
        var4.end();
        GlStateManager.disableBlend();
        super.render(var1, var2, var3);
    }
}

