package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2055;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.sound.MusicTracker;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.class_1905;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class CreditsScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MINECRAFT_TEXTURE = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier VIGNETTE_TEXTURE = new Identifier("textures/misc/vignette.png");
    private int totalTicks;
    private List credits;
    private int creditsHeight;
    private float speed = 0.5F;

    @Override
    public void tick() {
        MusicTracker var1 = this.client.getMusicTracker();
        SoundManager var2 = this.client.getSoundManager();
        if (this.totalTicks == 0) {
            var1.stop();
            var1.method_10433(class_1905.CREDITS);
            var2.resumeAll();
        }

        var2.tick();
        this.totalTicks++;
        float var3 = (this.creditsHeight + this.height + this.height + 24) / this.speed;
        if (this.totalTicks > var3) {
            this.close();
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.close();
        }
    }

    private void close() {
        this.client.player.networkHandler.sendPacket(new ClientStatusC2SPacket(class_2055.PERFORM_RESPAWN));
        this.client.setScreen(null);
    }

    @Override
    public boolean shouldPauseGame() {
        return true;
    }

    @Override
    public void init() {
        if (this.credits == null) {
            this.credits = Lists.newArrayList();

            try {
                String var1 = "";
                String var2 = "" + Formatting.WHITE + Formatting.OBFUSCATED + Formatting.GREEN + Formatting.AQUA;
                short var3 = 274;
                BufferedReader var4 = new BufferedReader(
                    new InputStreamReader(this.client.getResourceManager().getResource(new Identifier("texts/end.txt")).getInputStream(), Charsets.UTF_8)
                );
                Random var5 = new Random(8124371L);

                while ((var1 = var4.readLine()) != null) {
                    var1 = var1.replaceAll("PLAYERNAME", this.client.getSession().getUsername());

                    while (var1.contains(var2)) {
                        int var6 = var1.indexOf(var2);
                        Serializable var7 = var1.substring(0, var6);
                        String var8 = var1.substring(var6 + var2.length());
                        var1 = var7 + Formatting.WHITE + Formatting.OBFUSCATED + "XXXXXXXX".substring(0, var5.nextInt(4) + 3) + var8;
                    }

                    this.credits.addAll(this.client.textRenderer.wrapLines(var1, var3));
                    this.credits.add("");
                }

                for (int var16 = 0; var16 < 8; var16++) {
                    this.credits.add("");
                }

                var4 = new BufferedReader(
                    new InputStreamReader(this.client.getResourceManager().getResource(new Identifier("texts/credits.txt")).getInputStream(), Charsets.UTF_8)
                );

                while ((var1 = var4.readLine()) != null) {
                    var1 = var1.replaceAll("PLAYERNAME", this.client.getSession().getUsername());
                    var1 = var1.replaceAll("\t", "    ");
                    this.credits.addAll(this.client.textRenderer.wrapLines(var1, var3));
                    this.credits.add("");
                }

                this.creditsHeight = this.credits.size() * 12;
            } catch (Exception var9) {
                LOGGER.error("Couldn't load credits", var9);
            }
        }
    }

    private void renderBackground(int var1, int var2, float var3) {
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        this.client.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        var5.method_21806();
        var5.method_9731(1.0F, 1.0F, 1.0F, 1.0F);
        int var6 = this.width;
        float var7 = 0.0F - (this.totalTicks + var3) * 0.5F * this.speed;
        float var8 = this.height - (this.totalTicks + var3) * 0.5F * this.speed;
        float var9 = 0.015625F;
        float var10 = (this.totalTicks + var3 - 0.0F) * 0.02F;
        float var11 = (this.creditsHeight + this.height + this.height + 24) / this.speed;
        float var12 = (var11 - 20.0F - (this.totalTicks + var3)) * 0.005F;
        if (var12 < var10) {
            var10 = var12;
        }

        if (var10 > 1.0F) {
            var10 = 1.0F;
        }

        var10 *= var10;
        var10 = var10 * 96.0F / 255.0F;
        var5.method_21803(var10, var10, var10);
        var5.method_9728(0.0, this.height, this.zOffset, 0.0, var7 * var9);
        var5.method_9728(var6, this.height, this.zOffset, var6 * var9, var7 * var9);
        var5.method_9728(var6, 0.0, this.zOffset, var6 * var9, var8 * var9);
        var5.method_9728(0.0, 0.0, this.zOffset, 0.0, var8 * var9);
        var4.draw();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground(var1, var2, var3);
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        short var6 = 274;
        int var7 = this.width / 2 - var6 / 2;
        int var8 = this.height + 50;
        float var9 = -(this.totalTicks + var3) * this.speed;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, var9, 0.0F);
        this.client.getTextureManager().bindTexture(MINECRAFT_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexture(var7, var8, 0, 0, 155, 44);
        this.drawTexture(var7 + 155, var8, 0, 45, 155, 44);
        var5.method_21807(16777215);
        int var10 = var8 + 200;

        for (int var11 = 0; var11 < this.credits.size(); var11++) {
            if (var11 == this.credits.size() - 1) {
                float var12 = var10 + var9 - (this.height / 2 - 6);
                if (var12 < 0.0F) {
                    GlStateManager.translate(0.0F, -var12, 0.0F);
                }
            }

            if (var10 + var9 + 12.0F + 8.0F > 0.0F && var10 + var9 < this.height) {
                String var14 = (String)this.credits.get(var11);
                if (var14.startsWith("[C]")) {
                    this.textRenderer
                        .drawWithShadow(var14.substring(3), var7 + (var6 - this.textRenderer.getStringWidth(var14.substring(3))) / 2, var10, 16777215);
                } else {
                    this.textRenderer.random.setSeed(var11 * 4238972211L + this.totalTicks / 4);
                    this.textRenderer.drawWithShadow(var14, var7, var10, 16777215);
                }
            }

            var10 += 12;
        }

        GlStateManager.popMatrix();
        this.client.getTextureManager().bindTexture(VIGNETTE_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(0, 769);
        var5.method_21806();
        var5.method_9731(1.0F, 1.0F, 1.0F, 1.0F);
        int var13 = this.width;
        int var15 = this.height;
        var5.method_9728(0.0, var15, this.zOffset, 0.0, 1.0);
        var5.method_9728(var13, var15, this.zOffset, 1.0, 1.0);
        var5.method_9728(var13, 0.0, this.zOffset, 1.0, 0.0);
        var5.method_9728(0.0, 0.0, this.zOffset, 0.0, 0.0);
        var4.draw();
        GlStateManager.disableBlend();
        super.render(var1, var2, var3);
    }
}

