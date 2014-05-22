package net.minecraft.client.gui;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.overlay.DebugOverlay;
import net.minecraft.client.gui.overlay.StreamOverlay;
import net.minecraft.client.gui.spectator.SpectatorGui;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.HungerManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion__RenderType;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.border.WorldBorder;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GameGui extends GuiElement {
    private static final Identifier VIGNETTE_LOCATION = new Identifier("textures/misc/vignette.png");
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private static final Identifier PUMPKIN_BLUR_LOCATION = new Identifier("textures/misc/pumpkinblur.png");
    private static final ItemRenderer ITEM_RENDERER = new ItemRenderer(null);
    private final Random random = new Random();
    private final Minecraft minecraft;
    private final ChatGui chat;
    private final StreamOverlay streamOverlay;
    private int ticks;
    private String overlayMessage = "";
    private int overlayMessageCooldown;
    private boolean overlayMessageTinted;
    public float vignetteBrightness = 1.0F;
    private int mainHandMessageTimer;
    private ItemStack itemInMainHand;
    private final DebugOverlay debugOverlay;
    private final SpectatorGui spectatorGui;
    private int titleTime;
    private String title = "";
    private String subtitle = "";
    private int titleFadeInTime;
    private int titleDuration;
    private int titleFadeOutTime;

    public GameGui(Minecraft var1) {
        this.minecraft = var1;
        this.debugOverlay = new DebugOverlay(var1);
        this.spectatorGui = new SpectatorGui(var1);
        this.chat = new ChatGui(var1);
        this.streamOverlay = new StreamOverlay(var1);
        this.resetTitleTimes();
    }

    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleDuration = 70;
        this.titleFadeOutTime = 20;
    }

    public void render(float var1) {
        Window var2 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
        int var3 = var2.getWidth();
        int var4 = var2.getHeight();
        this.minecraft.gameRenderer.setupGuiState();
        GL11.glEnable(3042);
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.minecraft.player.getBrightness(var1), var2);
        } else {
            GLX.blendFuncSeparate(770, 771, 1, 0);
        }

        ItemStack var5 = this.minecraft.player.inventory.getArmor(3);
        if (this.minecraft.options.perspective == 0 && var5 != null && var5.getItem() == Item.byBlock(Blocks.PUMPKIN)) {
            this.renderPumpkinOverlay(var2);
        }

        if (!this.minecraft.player.hasStatusEffect(StatusEffect.NAUSEA)) {
            float var6 = this.minecraft.player.lastPortalTime + (this.minecraft.player.portalTime - this.minecraft.player.lastPortalTime) * var1;
            if (var6 > 0.0F) {
                this.renderNauseaOverlay(var6, var2);
            }
        }

        if (this.minecraft.interactionManager.hidesGui()) {
            this.spectatorGui.renderHotbar(var2, var1);
        } else {
            this.renderHotbar(var2, var1);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        GL11.glEnable(3042);
        if (this.hasCrosshair()) {
            GLX.blendFuncSeparate(775, 769, 1, 0);
            this.drawTexture(var3 / 2 - 7, var4 / 2 - 7, 0, 0, 16, 16);
        }

        GLX.blendFuncSeparate(770, 771, 1, 0);
        this.minecraft.profiler.push("bossHealth");
        this.renderBossBars();
        this.minecraft.profiler.pop();
        if (this.minecraft.interactionManager.hasStatusBars()) {
            this.renderStatusBars(var2);
        }

        GL11.glDisable(3042);
        if (this.minecraft.player.getSleepingTime() > 0) {
            this.minecraft.profiler.push("sleep");
            GL11.glDisable(2929);
            GL11.glDisable(3008);
            int var11 = this.minecraft.player.getSleepingTime();
            float var7 = var11 / 100.0F;
            if (var7 > 1.0F) {
                var7 = 1.0F - (var11 - 100) / 10.0F;
            }

            int var8 = (int)(220.0F * var7) << 24 | 1052704;
            fill(0, 0, var3, var4, var8);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.minecraft.profiler.pop();
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var12 = var3 / 2 - 91;
        if (this.minecraft.player.isRidingRideableMob()) {
            this.renderJumpBar(var2, var12);
        } else if (this.minecraft.interactionManager.hasXpBar()) {
            this.renderXpBar(var2, var12);
        }

        if (this.minecraft.options.itemInHandTooltips && !this.minecraft.interactionManager.hidesGui()) {
            this.renderMainHandMessage(var2);
        } else if (this.minecraft.player.isSpectator()) {
            this.spectatorGui.renderTooltip(var2);
        }

        if (this.minecraft.isDemo()) {
            this.renderDemoMessage(var2);
        }

        if (this.minecraft.options.debugEnabled) {
            this.debugOverlay.render(var2);
        }

        if (this.overlayMessageCooldown > 0) {
            this.minecraft.profiler.push("overlayMessage");
            float var13 = this.overlayMessageCooldown - var1;
            int var16 = (int)(var13 * 255.0F / 20.0F);
            if (var16 > 255) {
                var16 = 255;
            }

            if (var16 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var3 / 2, var4 - 68, 0.0F);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                int var9 = 16777215;
                if (this.overlayMessageTinted) {
                    var9 = Color.HSBtoRGB(var13 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                this.getTextRenderer()
                    .draw(this.overlayMessage, -this.getTextRenderer().getWidth(this.overlayMessage) / 2, -4, var9 + (var16 << 24 & 0xFF000000));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.minecraft.profiler.pop();
        }

        if (this.titleTime > 0) {
            this.minecraft.profiler.push("titleAndSubtitle");
            float var14 = this.titleTime - var1;
            int var17 = 255;
            if (this.titleTime > this.titleFadeOutTime + this.titleDuration) {
                float var20 = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime - var14;
                var17 = (int)(var20 * 255.0F / this.titleFadeInTime);
            }

            if (this.titleTime <= this.titleFadeOutTime) {
                float var21 = var14;
                var17 = (int)(var21 * 255.0F / this.titleFadeOutTime);
            }

            var17 = MathHelper.clamp(var17, 0, 255);
            if (var17 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var3 / 2, var4 / 2, 0.0F);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                GL11.glPushMatrix();
                GL11.glScalef(4.0F, 4.0F, 4.0F);
                int var22 = var17 << 24 & 0xFF000000;
                this.getTextRenderer().draw(this.title, -this.getTextRenderer().getWidth(this.title) / 2, -10, 16777215 | var22, true);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(2.0F, 2.0F, 2.0F);
                this.getTextRenderer().draw(this.subtitle, -this.getTextRenderer().getWidth(this.subtitle) / 2, 5, 16777215 | var22, true);
                GL11.glPopMatrix();
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.minecraft.profiler.pop();
        }

        Scoreboard var15 = this.minecraft.world.getScoreboard();
        ScoreboardObjective var19 = null;
        Team var23 = var15.getTeamOfMember(this.minecraft.player.getName());
        if (var23 != null) {
            int var10 = var23.getColor().getId();
            if (var10 >= 0) {
                var19 = var15.getDisplayObjective(3 + var10);
            }
        }

        ScoreboardObjective var24 = var19 != null ? var19 : var15.getDisplayObjective(1);
        if (var24 != null) {
            this.renderScoreboardObjective(var24, var2);
        }

        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glDisable(3008);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var4 - 48, 0.0F);
        this.minecraft.profiler.push("chat");
        this.chat.render(this.ticks);
        this.minecraft.profiler.pop();
        GL11.glPopMatrix();
        var24 = var15.getDisplayObjective(0);
        if (this.minecraft.options.playerListKey.isPressed()
            && (!this.minecraft.isIntegratedServerRunning() || this.minecraft.player.networkHandler.getOnlinePlayers().size() > 1 || var24 != null)) {
            this.renderPlayerList(var3, var15, var24);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    protected void renderPlayerList(int var1, Scoreboard var2, ScoreboardObjective var3) {
        this.minecraft.profiler.push("playerList");
        ClientPlayNetworkHandler var4 = this.minecraft.player.networkHandler;
        List var5 = Ordering.from(new GameGui__19132546(this, var2)).sortedCopy(var4.getOnlinePlayers());
        int var6 = var5.size();
        int var7 = var6;

        int var8;
        for (var8 = 1; var7 > 20; var7 = (var6 + var8 - 1) / var8) {
            var8++;
        }

        int var9 = 300 / var8;
        if (var9 > 150) {
            var9 = 150;
        }

        int var10 = (var1 - var8 * var9) / 2;
        byte var11 = 10;
        fill(var10 - 1, var11 - 1, var10 + var9 * var8, var11 + 9 * var7, Integer.MIN_VALUE);
        int var12 = 0;

        for (PlayerInfo var14 : var5) {
            String var15 = var14.getProfile().getName();
            Team var16 = var2.getTeamOfMember(var15);
            int var17 = this.getTextRenderer().getWidth(Team.getMemberDisplayName(var16, var15));
            var12 = Math.max(var12, var17);
        }

        for (int var22 = 0; var22 < var6; var22++) {
            int var23 = var10 + var22 / var8 * var9;
            int var24 = var11 + var22 % var8 * 9;
            fill(var23, var24, var23 + var9 - 1, var24 + 8, 553648127);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3008);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            if (var22 < var5.size()) {
                PlayerInfo var25 = (PlayerInfo)var5.get(var22);
                Team var26 = var2.getTeamOfMember(var25.getProfile().getName());
                String var18 = var25.getProfile().getName();
                boolean var19 = true;
                if (var25.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var18 = Formatting.ITALIC + var18;
                    this.getTextRenderer().drawWithShadow(var18, var23, var24, -1862270977);
                } else {
                    var18 = Team.getMemberDisplayName(var26, var18);
                    this.getTextRenderer().drawWithShadow(var18, var23, var24, 16777215);
                }

                if (var3 != null && var25.getGameMode() != WorldSettings__GameMode.SPECTATOR) {
                    int var20 = var23 + var12 + 5;
                    int var21 = var23 + var9 - 6;
                    if (var3.getRenderType() == ScoreboardCriterion__RenderType.HEARTS) {
                        var19 = false;
                    } else {
                        var21 -= 13;
                    }

                    if (var21 - var20 > 5) {
                        this.renderPlayerListEntry(var3, var24, var25.getProfile().getName(), var20, var21);
                    }
                }

                if (var19) {
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.minecraft.getTextureManager().bind(ICONS_LOCATION);
                    byte var29 = 0;
                    byte var30 = 0;
                    if (var25.getPing() < 0) {
                        var30 = 5;
                    } else if (var25.getPing() < 150) {
                        var30 = 0;
                    } else if (var25.getPing() < 300) {
                        var30 = 1;
                    } else if (var25.getPing() < 600) {
                        var30 = 2;
                    } else if (var25.getPing() < 1000) {
                        var30 = 3;
                    } else {
                        var30 = 4;
                    }

                    this.drawOffset += 100.0F;
                    this.drawTexture(var23 + var9 - 11, var24, 0 + var29 * 10, 176 + var30 * 8, 10, 8);
                    this.drawOffset -= 100.0F;
                }
            }
        }
    }

    private void renderPlayerListEntry(ScoreboardObjective var1, int var2, String var3, int var4, int var5) {
        ScoreboardScore var6 = var1.getScoreboard().getScore(var3, var1);
        if (var1.getRenderType() == ScoreboardCriterion__RenderType.HEARTS) {
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            int var7 = var6.get() / 2;
            int var8 = Math.max(MathHelper.ceil(var6.get() / 2), 10);
            boolean var9 = var6.get() % 2 != 0;
            if (var7 > 0 || var9) {
                var4 -= 5;
                float var10 = Math.min((float)(var5 - var4) / var8, 9.0F);
                if (var10 > 3.0F) {
                    for (int var11 = var7; var11 < var8; var11++) {
                        this.drawTexture(var4 + var11 * var10, var2, 16, 0, 9, 9);
                    }

                    for (int var17 = 0; var17 < var7; var17++) {
                        this.drawTexture(var4 + var17 * var10, var2, 16, 0, 9, 9);
                        this.drawTexture(var4 + var17 * var10, var2, 52, 0, 9, 9);
                    }

                    if (var9) {
                        this.drawTexture(var4 + var7 * var10, var2, 16, 0, 9, 9);
                        this.drawTexture(var4 + var7 * var10, var2, 61, 0, 9, 9);
                    }
                } else {
                    var5 += 5;
                    float var18 = MathHelper.clamp(var6.get() / 20.0F, 0.0F, 1.0F);
                    int var12 = (int)((1.0F - var18) * 255.0F) << 16 | (int)(var18 * 255.0F) << 8;
                    String var13 = "" + var6.get() / 2.0F;
                    if (var5 - this.getTextRenderer().getWidth(var13 + "hp") >= var4) {
                        var13 = var13 + "hp";
                    }

                    this.getTextRenderer().drawWithShadow(var13, var5 - this.getTextRenderer().getWidth(var13), var2, var12);
                }
            }
        } else {
            String var16 = Formatting.YELLOW + "" + var6.get();
            this.getTextRenderer().drawWithShadow(var16, var5 - this.getTextRenderer().getWidth(var16), var2, 16777215);
        }
    }

    protected void renderHotbar(Window var1, float var2) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            PlayerEntity var3 = (PlayerEntity)this.minecraft.getCamera();
            int var4 = var1.getWidth() / 2;
            float var5 = this.drawOffset;
            this.drawOffset = -90.0F;
            this.drawTexture(var4 - 91, var1.getHeight() - 22, 0, 0, 182, 22);
            this.drawTexture(var4 - 91 - 1 + var3.inventory.selectedSlot * 20, var1.getHeight() - 22 - 1, 0, 22, 24, 22);
            this.drawOffset = var5;
            GL11.glEnable(32826);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            Lighting.turnOnGui();

            for (int var6 = 0; var6 < 9; var6++) {
                int var7 = var1.getWidth() / 2 - 90 + var6 * 20 + 2;
                int var8 = var1.getHeight() - 16 - 3;
                this.renderItemSlot(var6, var7, var8, var2, var3);
            }

            Lighting.turnOff();
            GL11.glDisable(32826);
            GL11.glDisable(3042);
        }
    }

    public void renderJumpBar(Window var1, int var2) {
        this.minecraft.profiler.push("jumpBar");
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        float var3 = this.minecraft.player.getRidingJumpProgress();
        short var4 = 182;
        int var5 = (int)(var3 * (var4 + 1));
        int var6 = var1.getHeight() - 32 + 3;
        this.drawTexture(var2, var6, 0, 84, var4, 5);
        if (var5 > 0) {
            this.drawTexture(var2, var6, 0, 89, var5, 5);
        }

        this.minecraft.profiler.pop();
    }

    public void renderXpBar(Window var1, int var2) {
        this.minecraft.profiler.push("expBar");
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        int var3 = this.minecraft.player.getNextLevelExperience();
        if (var3 > 0) {
            short var4 = 182;
            int var5 = (int)(this.minecraft.player.xpProgress * (var4 + 1));
            int var6 = var1.getHeight() - 32 + 3;
            this.drawTexture(var2, var6, 0, 64, var4, 5);
            if (var5 > 0) {
                this.drawTexture(var2, var6, 0, 69, var5, 5);
            }
        }

        this.minecraft.profiler.pop();
        if (this.minecraft.player.xpLevel > 0) {
            this.minecraft.profiler.push("expLevel");
            int var9 = 8453920;
            String var10 = "" + this.minecraft.player.xpLevel;
            int var11 = (var1.getWidth() - this.getTextRenderer().getWidth(var10)) / 2;
            int var7 = var1.getHeight() - 31 - 4;
            boolean var8 = false;
            this.getTextRenderer().draw(var10, var11 + 1, var7, 0);
            this.getTextRenderer().draw(var10, var11 - 1, var7, 0);
            this.getTextRenderer().draw(var10, var11, var7 + 1, 0);
            this.getTextRenderer().draw(var10, var11, var7 - 1, 0);
            this.getTextRenderer().draw(var10, var11, var7, var9);
            this.minecraft.profiler.pop();
        }
    }

    public void renderMainHandMessage(Window var1) {
        this.minecraft.profiler.push("toolHighlight");
        if (this.mainHandMessageTimer > 0 && this.itemInMainHand != null) {
            String var2 = this.itemInMainHand.getHoverName();
            int var3 = (var1.getWidth() - this.getTextRenderer().getWidth(var2)) / 2;
            int var4 = var1.getHeight() - 59;
            if (!this.minecraft.interactionManager.hasStatusBars()) {
                var4 += 14;
            }

            int var5 = (int)(this.mainHandMessageTimer * 256.0F / 10.0F);
            if (var5 > 255) {
                var5 = 255;
            }

            if (var5 > 0) {
                GL11.glPushMatrix();
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                this.getTextRenderer().drawWithShadow(var2, var3, var4, 16777215 + (var5 << 24));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }
        }

        this.minecraft.profiler.pop();
    }

    public void renderDemoMessage(Window var1) {
        this.minecraft.profiler.push("demo");
        String var2 = "";
        if (this.minecraft.world.getTime() >= 120500L) {
            var2 = I18n.translate("demo.demoExpired");
        } else {
            var2 = I18n.translate("demo.remainingTime", StringUtils.getDurationString((int)(120500L - this.minecraft.world.getTime())));
        }

        int var3 = this.getTextRenderer().getWidth(var2);
        this.getTextRenderer().drawWithShadow(var2, var1.getWidth() - var3 - 10, 5, 16777215);
        this.minecraft.profiler.pop();
    }

    protected boolean hasCrosshair() {
        if (this.minecraft.options.debugEnabled) {
            return false;
        }

        if (this.minecraft.interactionManager.hidesGui()) {
            if (this.minecraft.targetEntity != null) {
                return true;
            }

            if (this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK) {
                BlockPos var1 = this.minecraft.crosshairTarget.getPos();
                if (this.minecraft.world.getBlockEntity(var1) instanceof Inventory) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    public void renderStreamOverlay(Window var1) {
        this.streamOverlay.render(var1.getWidth() - 10, 10);
    }

    private void renderScoreboardObjective(ScoreboardObjective var1, Window var2) {
        Scoreboard var3 = var1.getScoreboard();
        ArrayList var4 = var3.getScores(var1);
        Iterable var5 = Iterables.filter(var4, new GameGui__92330985(this));
        var4 = Lists.newArrayList(Iterables.limit(var5, 15));
        int var6 = this.getTextRenderer().getWidth(var1.getDisplayName());

        for (ScoreboardScore var8 : var4) {
            Team var9 = var3.getTeamOfMember(var8.getOwner());
            String var10 = Team.getMemberDisplayName(var9, var8.getOwner()) + ": " + Formatting.RED + var8.get();
            var6 = Math.max(var6, this.getTextRenderer().getWidth(var10));
        }

        int var22 = var4.size() * this.getTextRenderer().fontHeight;
        int var23 = var2.getHeight() / 2 + var22 / 3;
        byte var24 = 3;
        int var25 = var2.getWidth() - var6 - var24;
        int var11 = 0;

        for (ScoreboardScore var13 : var4) {
            var11++;
            Team var14 = var3.getTeamOfMember(var13.getOwner());
            String var15 = Team.getMemberDisplayName(var14, var13.getOwner());
            String var16 = Formatting.RED + "" + var13.get();
            int var17 = var25;
            int var18 = var23 - var11 * this.getTextRenderer().fontHeight;
            int var19 = var2.getWidth() - var24 + 2;
            fill(var17 - 2, var18, var19, var18 + this.getTextRenderer().fontHeight, 1342177280);
            this.getTextRenderer().draw(var15, var17, var18, 553648127);
            this.getTextRenderer().draw(var16, var19 - this.getTextRenderer().getWidth(var16), var18, 553648127);
            if (var11 == var4.size()) {
                String var20 = var1.getDisplayName();
                fill(var17 - 2, var18 - this.getTextRenderer().fontHeight - 1, var19, var18 - 1, 1610612736);
                fill(var17 - 2, var18 - 1, var19, var18, 1342177280);
                this.getTextRenderer()
                    .draw(var20, var17 + var6 / 2 - this.getTextRenderer().getWidth(var20) / 2, var18 - this.getTextRenderer().fontHeight, 553648127);
            }
        }
    }

    private void renderStatusBars(Window var1) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)this.minecraft.getCamera();
            boolean var3 = var2.invulnerableTimer / 3 % 2 == 1;
            if (var2.invulnerableTimer < 10) {
                var3 = false;
            }

            int var4 = MathHelper.ceil(var2.getHealth());
            int var5 = MathHelper.ceil(var2.prevHealth);
            this.random.setSeed(this.ticks * 312871);
            boolean var6 = false;
            HungerManager var7 = var2.getHungerManager();
            int var8 = var7.getFoodLevel();
            int var9 = var7.getLastFoodLevel();
            EntityAttributeInstance var10 = var2.getAttribute(EntityAttributes.MAX_HEALTH);
            int var11 = var1.getWidth() / 2 - 91;
            int var12 = var1.getWidth() / 2 + 91;
            int var13 = var1.getHeight() - 39;
            float var14 = (float)var10.get();
            float var15 = var2.getAbsorption();
            int var16 = MathHelper.ceil((var14 + var15) / 2.0F / 10.0F);
            int var17 = Math.max(10 - (var16 - 2), 3);
            int var18 = var13 - (var16 - 1) * var17 - 10;
            float var19 = var15;
            int var20 = var2.getArmorProtection();
            int var21 = -1;
            if (var2.hasStatusEffect(StatusEffect.REGENERATION)) {
                var21 = this.ticks % MathHelper.ceil(var14 + 5.0F);
            }

            this.minecraft.profiler.push("armor");

            for (int var22 = 0; var22 < 10; var22++) {
                if (var20 > 0) {
                    int var23 = var11 + var22 * 8;
                    if (var22 * 2 + 1 < var20) {
                        this.drawTexture(var23, var18, 34, 9, 9, 9);
                    }

                    if (var22 * 2 + 1 == var20) {
                        this.drawTexture(var23, var18, 25, 9, 9, 9);
                    }

                    if (var22 * 2 + 1 > var20) {
                        this.drawTexture(var23, var18, 16, 9, 9, 9);
                    }
                }
            }

            this.minecraft.profiler.swap("health");

            for (int var34 = MathHelper.ceil((var14 + var15) / 2.0F) - 1; var34 >= 0; var34--) {
                byte var36 = 16;
                if (var2.hasStatusEffect(StatusEffect.POISON)) {
                    var36 += 36;
                } else if (var2.hasStatusEffect(StatusEffect.WITHER)) {
                    var36 += 72;
                }

                byte var24 = 0;
                if (var3) {
                    var24 = 1;
                }

                int var25 = MathHelper.ceil((var34 + 1) / 10.0F) - 1;
                int var26 = var11 + var34 % 10 * 8;
                int var27 = var13 - var25 * var17;
                if (var4 <= 4) {
                    var27 += this.random.nextInt(2);
                }

                if (var34 == var21) {
                    var27 -= 2;
                }

                byte var28 = 0;
                if (var2.world.getData().isHardcore()) {
                    var28 = 5;
                }

                this.drawTexture(var26, var27, 16 + var24 * 9, 9 * var28, 9, 9);
                if (var3) {
                    if (var34 * 2 + 1 < var5) {
                        this.drawTexture(var26, var27, var36 + 54, 9 * var28, 9, 9);
                    }

                    if (var34 * 2 + 1 == var5) {
                        this.drawTexture(var26, var27, var36 + 63, 9 * var28, 9, 9);
                    }
                }

                if (var19 > 0.0F) {
                    if (var19 == var15 && var15 % 2.0F == 1.0F) {
                        this.drawTexture(var26, var27, var36 + 153, 9 * var28, 9, 9);
                    } else {
                        this.drawTexture(var26, var27, var36 + 144, 9 * var28, 9, 9);
                    }

                    var19 -= 2.0F;
                } else {
                    if (var34 * 2 + 1 < var4) {
                        this.drawTexture(var26, var27, var36 + 36, 9 * var28, 9, 9);
                    }

                    if (var34 * 2 + 1 == var4) {
                        this.drawTexture(var26, var27, var36 + 45, 9 * var28, 9, 9);
                    }
                }
            }

            Entity var35 = var2.vehicle;
            if (var35 == null) {
                this.minecraft.profiler.swap("food");

                for (int var37 = 0; var37 < 10; var37++) {
                    int var40 = var13;
                    byte var43 = 16;
                    byte var46 = 0;
                    if (var2.hasStatusEffect(StatusEffect.HUNGER)) {
                        var43 += 36;
                        var46 = 13;
                    }

                    if (var2.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var8 * 3 + 1) == 0) {
                        var40 += this.random.nextInt(3) - 1;
                    }

                    if (var6) {
                        var46 = 1;
                    }

                    int var49 = var12 - var37 * 8 - 9;
                    this.drawTexture(var49, var40, 16 + var46 * 9, 27, 9, 9);
                    if (var6) {
                        if (var37 * 2 + 1 < var9) {
                            this.drawTexture(var49, var40, var43 + 54, 27, 9, 9);
                        }

                        if (var37 * 2 + 1 == var9) {
                            this.drawTexture(var49, var40, var43 + 63, 27, 9, 9);
                        }
                    }

                    if (var37 * 2 + 1 < var8) {
                        this.drawTexture(var49, var40, var43 + 36, 27, 9, 9);
                    }

                    if (var37 * 2 + 1 == var8) {
                        this.drawTexture(var49, var40, var43 + 45, 27, 9, 9);
                    }
                }
            } else if (var35 instanceof LivingEntity) {
                this.minecraft.profiler.swap("mountHealth");
                LivingEntity var38 = (LivingEntity)var35;
                int var41 = (int)Math.ceil(var38.getHealth());
                float var44 = var38.getMaxHealth();
                int var47 = (int)(var44 + 0.5F) / 2;
                if (var47 > 30) {
                    var47 = 30;
                }

                int var50 = var13;

                for (byte var51 = 0; var47 > 0; var51 += 20) {
                    int var29 = Math.min(var47, 10);
                    var47 -= var29;

                    for (int var30 = 0; var30 < var29; var30++) {
                        byte var31 = 52;
                        byte var32 = 0;
                        if (var6) {
                            var32 = 1;
                        }

                        int var33 = var12 - var30 * 8 - 9;
                        this.drawTexture(var33, var50, var31 + var32 * 9, 9, 9, 9);
                        if (var30 * 2 + 1 + var51 < var41) {
                            this.drawTexture(var33, var50, var31 + 36, 9, 9, 9);
                        }

                        if (var30 * 2 + 1 + var51 == var41) {
                            this.drawTexture(var33, var50, var31 + 45, 9, 9, 9);
                        }
                    }

                    var50 -= 10;
                }
            }

            this.minecraft.profiler.swap("air");
            if (var2.isSubmergedIn(Material.WATER)) {
                int var39 = this.minecraft.player.getBreath();
                int var42 = MathHelper.ceil((var39 - 2) * 10.0 / 300.0);
                int var45 = MathHelper.ceil(var39 * 10.0 / 300.0) - var42;

                for (int var48 = 0; var48 < var42 + var45; var48++) {
                    if (var48 < var42) {
                        this.drawTexture(var12 - var48 * 8 - 9, var18, 16, 18, 9, 9);
                    } else {
                        this.drawTexture(var12 - var48 * 8 - 9, var18, 25, 18, 9, 9);
                    }
                }
            }

            this.minecraft.profiler.pop();
        }
    }

    private void renderBossBars() {
        if (BossBar.name != null && BossBar.timer > 0) {
            BossBar.timer--;
            TextRenderer var1 = this.minecraft.textRenderer;
            Window var2 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
            int var3 = var2.getWidth();
            short var4 = 182;
            int var5 = var3 / 2 - var4 / 2;
            int var6 = (int)(BossBar.health * (var4 + 1));
            byte var7 = 12;
            this.drawTexture(var5, var7, 0, 74, var4, 5);
            this.drawTexture(var5, var7, 0, 74, var4, 5);
            if (var6 > 0) {
                this.drawTexture(var5, var7, 0, 79, var6, 5);
            }

            String var8 = BossBar.name;
            this.getTextRenderer().drawWithShadow(var8, var3 / 2 - this.getTextRenderer().getWidth(var8) / 2, var7 - 10, 16777215);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        }
    }

    private void renderPumpkinOverlay(Window var1) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        this.minecraft.getTextureManager().bind(PUMPKIN_BLUR_LOCATION);
        Tesselator var2 = Tesselator.INSTANCE;
        var2.begin();
        var2.vertex(0.0, var1.getHeight(), -90.0, 0.0, 1.0);
        var2.vertex(var1.getWidth(), var1.getHeight(), -90.0, 1.0, 1.0);
        var2.vertex(var1.getWidth(), 0.0, -90.0, 1.0, 0.0);
        var2.vertex(0.0, 0.0, -90.0, 0.0, 0.0);
        var2.end();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderVignette(float var1, Window var2) {
        var1 = 1.0F - var1;
        var1 = MathHelper.clamp(var1, 0.0F, 1.0F);
        WorldBorder var3 = this.minecraft.world.getWorldBorder();
        float var4 = (float)var3.getDistanceFrom(this.minecraft.player);
        double var5 = Math.min(var3.getSizeChangeSpeed() * var3.getWarningTime() * 1000.0, Math.abs(var3.getSizeLerpTarget() - var3.getLerpSize()));
        double var7 = Math.max(var3.getWarningDistance(), var5);
        if (var4 < var7) {
            var4 = 1.0F - (float)(var4 / var7);
        } else {
            var4 = 0.0F;
        }

        this.vignetteBrightness = (float)(this.vignetteBrightness + (var1 - this.vignetteBrightness) * 0.01);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.blendFuncSeparate(0, 769, 1, 0);
        if (var4 > 0.0F) {
            GL11.glColor4f(0.0F, var4, var4, 1.0F);
        } else {
            GL11.glColor4f(this.vignetteBrightness, this.vignetteBrightness, this.vignetteBrightness, 1.0F);
        }

        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.vertex(0.0, var2.getHeight(), -90.0, 0.0, 1.0);
        var9.vertex(var2.getWidth(), var2.getHeight(), -90.0, 1.0, 1.0);
        var9.vertex(var2.getWidth(), 0.0, -90.0, 1.0, 0.0);
        var9.vertex(0.0, 0.0, -90.0, 0.0, 0.0);
        var9.end();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GLX.blendFuncSeparate(770, 771, 1, 0);
    }

    private void renderNauseaOverlay(float var1, Window var2) {
        if (var1 < 1.0F) {
            var1 *= var1;
            var1 *= var1;
            var1 = var1 * 0.8F + 0.2F;
        }

        GL11.glDisable(3008);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var1);
        Sprite var3 = Blocks.NETHER_PORTAL.getSprite(Direction.UP);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        float var4 = var3.getUMin();
        float var5 = var3.getVMin();
        float var6 = var3.getUMax();
        float var7 = var3.getVMax();
        Tesselator var8 = Tesselator.INSTANCE;
        var8.begin();
        var8.vertex(0.0, var2.getHeight(), -90.0, var4, var7);
        var8.vertex(var2.getWidth(), var2.getHeight(), -90.0, var6, var7);
        var8.vertex(var2.getWidth(), 0.0, -90.0, var6, var5);
        var8.vertex(0.0, 0.0, -90.0, var4, var5);
        var8.end();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderItemSlot(int var1, int var2, int var3, float var4, PlayerEntity var5) {
        ItemStack var6 = var5.inventory.items[var1];
        if (var6 != null) {
            float var7 = var6.popAnimationTime - var4;
            if (var7 > 0.0F) {
                GL11.glPushMatrix();
                float var8 = 1.0F + var7 / 5.0F;
                GL11.glTranslatef(var2 + 8, var3 + 12, 0.0F);
                GL11.glScalef(1.0F / var8, (var8 + 1.0F) / 2.0F, 1.0F);
                GL11.glTranslatef(-(var2 + 8), -(var3 + 12), 0.0F);
            }

            ITEM_RENDERER.renderGuiItemWithEnchantmentGlint(this.minecraft.textRenderer, this.minecraft.getTextureManager(), var6, var2, var3);
            if (var7 > 0.0F) {
                GL11.glPopMatrix();
            }

            ITEM_RENDERER.renderGuiItemDecoration(this.minecraft.textRenderer, this.minecraft.getTextureManager(), var6, var2, var3);
        }
    }

    public void tick() {
        if (this.overlayMessageCooldown > 0) {
            this.overlayMessageCooldown--;
        }

        if (this.titleTime > 0) {
            this.titleTime--;
            if (this.titleTime <= 0) {
                this.title = "";
                this.subtitle = "";
            }
        }

        this.ticks++;
        this.streamOverlay.m_61253298();
        if (this.minecraft.player != null) {
            ItemStack var1 = this.minecraft.player.inventory.getSelectedItem();
            if (var1 == null) {
                this.mainHandMessageTimer = 0;
            } else if (this.itemInMainHand != null
                && var1.getItem() == this.itemInMainHand.getItem()
                && ItemStack.matchesNbt(var1, this.itemInMainHand)
                && (var1.isDamageable() || var1.getMetadata() == this.itemInMainHand.getMetadata())) {
                if (this.mainHandMessageTimer > 0) {
                    this.mainHandMessageTimer--;
                }
            } else {
                this.mainHandMessageTimer = 40;
            }

            this.itemInMainHand = var1;
        }
    }

    public void setRecordPlayingOverlay(String var1) {
        this.setOverlayMessage(I18n.translate("record.nowPlaying", var1), true);
    }

    public void setOverlayMessage(String var1, boolean var2) {
        this.overlayMessage = var1;
        this.overlayMessageCooldown = 60;
        this.overlayMessageTinted = var2;
    }

    public void setTitles(String var1, String var2, int var3, int var4, int var5) {
        if (var1 == null && var2 == null && var3 < 0 && var4 < 0 && var5 < 0) {
            this.title = "";
            this.subtitle = "";
            this.titleTime = 0;
        } else if (var1 != null) {
            this.title = var1;
            this.titleTime = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime;
        } else if (var2 != null) {
            this.subtitle = var2;
        } else {
            if (var3 >= 0) {
                this.titleFadeInTime = var3;
            }

            if (var4 >= 0) {
                this.titleDuration = var4;
            }

            if (var5 >= 0) {
                this.titleFadeOutTime = var5;
            }

            if (this.titleTime > 0) {
                this.titleTime = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime;
            }
        }
    }

    public void setOverlayMessage(Text var1, boolean var2) {
        this.setOverlayMessage(var1.getString(), var2);
    }

    public ChatGui getChat() {
        return this.chat;
    }

    public int getTicks() {
        return this.ticks;
    }

    public TextRenderer getTextRenderer() {
        return this.minecraft.textRenderer;
    }

    public SpectatorGui getSpectatorGui() {
        return this.spectatorGui;
    }
}

