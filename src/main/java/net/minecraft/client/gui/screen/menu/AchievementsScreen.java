package net.minecraft.client.gui.screen.menu;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class AchievementsScreen extends Screen implements StatsListener {
    private static final int MIN_COLUMN = Achievements.minColumn * 24 - 112;
    private static final int MIN_ROW = Achievements.minRow * 24 - 112;
    private static final int MAX_COLUMN = Achievements.maxColumn * 24 - 77;
    private static final int MAX_ROW = Achievements.maxRow * 24 - 77;
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/achievement/achievement_background.png");
    protected Screen parent;
    protected int iconWidth = 256;
    protected int iconHeight = 202;
    protected int prevMouseX;
    protected int prevMouseY;
    protected float scale = 1.0F;
    protected double mouseX;
    protected double mouseY;
    protected double scaledMouseDx;
    protected double scaledMouseDy;
    protected double scrollX;
    protected double scrollY;
    private int scroll;
    private final PlayerStats stats;
    private boolean downloading = true;

    public AchievementsScreen(Screen screen, PlayerStats playerStats) {
        this.parent = screen;
        this.stats = playerStats;
        int i = 141;
        int j = 141;
        this.scrollX = Achievements.OPEN_INVENTORY.column * 24 - 70 - 12;
        this.mouseX = this.scrollX;
        this.scaledMouseDx = this.scrollX;
        this.scrollY = Achievements.OPEN_INVENTORY.row * 24 - 70;
        this.mouseY = this.scrollY;
        this.scaledMouseDy = this.scrollY;
    }

    @Override
    public void init() {
        this.minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.REQUEST_STATS));
        this.buttons.clear();
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (!this.downloading) {
            if (buttonWidget.id == 1) {
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == this.minecraft.options.inventoryKey.getKeyCode()) {
            this.minecraft.openScreen(null);
            this.minecraft.lockMouse();
        } else {
            super.keyPressed(c, i);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.downloading) {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
            this.drawCenteredString(
                this.textRenderer,
                PROGRESS_BAR_STAGES[(int)(Minecraft.getTime() / 150L % PROGRESS_BAR_STAGES.length)],
                this.width / 2,
                this.height / 2 + this.textRenderer.fontHeight * 2,
                16777215
            );
        } else {
            if (Mouse.isButtonDown(0)) {
                int k = (this.width - this.iconWidth) / 2;
                int l = (this.height - this.iconHeight) / 2;
                int m = k + 8;
                int n = l + 17;
                if ((this.scroll == 0 || this.scroll == 1) && i >= m && i < m + 224 && j >= n && j < n + 155) {
                    if (this.scroll == 0) {
                        this.scroll = 1;
                    } else {
                        this.scaledMouseDx = this.scaledMouseDx - (i - this.prevMouseX) * this.scale;
                        this.scaledMouseDy = this.scaledMouseDy - (j - this.prevMouseY) * this.scale;
                        this.mouseX = this.scaledMouseDx;
                        this.mouseY = this.scaledMouseDy;
                        this.scrollX = this.scaledMouseDx;
                        this.scrollY = this.scaledMouseDy;
                    }

                    this.prevMouseX = i;
                    this.prevMouseY = j;
                }
            } else {
                this.scroll = 0;
            }

            int o = Mouse.getDWheel();
            float g = this.scale;
            if (o < 0) {
                this.scale += 0.25F;
            } else if (o > 0) {
                this.scale -= 0.25F;
            }

            this.scale = MathHelper.clamp(this.scale, 1.0F, 2.0F);
            if (this.scale != g) {
                float h = g * this.iconWidth;
                float p = g * this.iconHeight;
                float q = this.scale * this.iconWidth;
                float r = this.scale * this.iconHeight;
                this.scaledMouseDx -= (q - h) * 0.5F;
                this.scaledMouseDy -= (r - p) * 0.5F;
                this.mouseX = this.scaledMouseDx;
                this.mouseY = this.scaledMouseDy;
                this.scrollX = this.scaledMouseDx;
                this.scrollY = this.scaledMouseDy;
            }

            if (this.scrollX < MIN_COLUMN) {
                this.scrollX = MIN_COLUMN;
            }

            if (this.scrollY < MIN_ROW) {
                this.scrollY = MIN_ROW;
            }

            if (this.scrollX >= MAX_COLUMN) {
                this.scrollX = MAX_COLUMN - 1;
            }

            if (this.scrollY >= MAX_ROW) {
                this.scrollY = MAX_ROW - 1;
            }

            this.renderBackground();
            this.renderIcons(i, j, f);
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            this.setTitle();
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
        }
    }

    @Override
    public void onStatsReady() {
        if (this.downloading) {
            this.downloading = false;
        }
    }

    @Override
    public void tick() {
        if (!this.downloading) {
            this.mouseX = this.scaledMouseDx;
            this.mouseY = this.scaledMouseDy;
            double d = this.scrollX - this.scaledMouseDx;
            double e = this.scrollY - this.scaledMouseDy;
            if (d * d + e * e < 4.0) {
                this.scaledMouseDx += d;
                this.scaledMouseDy += e;
            } else {
                this.scaledMouseDx += d * 0.85;
                this.scaledMouseDy += e * 0.85;
            }
        }
    }

    protected void setTitle() {
        int i = (this.width - this.iconWidth) / 2;
        int j = (this.height - this.iconHeight) / 2;
        this.textRenderer.draw(I18n.translate("gui.achievements"), i + 15, j + 5, 4210752);
    }

    protected void renderIcons(int i, int j, float f) {
        int k = MathHelper.floor(this.mouseX + (this.scaledMouseDx - this.mouseX) * f);
        int l = MathHelper.floor(this.mouseY + (this.scaledMouseDy - this.mouseY) * f);
        if (k < MIN_COLUMN) {
            k = MIN_COLUMN;
        }

        if (l < MIN_ROW) {
            l = MIN_ROW;
        }

        if (k >= MAX_COLUMN) {
            k = MAX_COLUMN - 1;
        }

        if (l >= MAX_ROW) {
            l = MAX_ROW - 1;
        }

        int m = (this.width - this.iconWidth) / 2;
        int n = (this.height - this.iconHeight) / 2;
        int o = m + 16;
        int p = n + 17;
        this.drawOffset = 0.0F;
        GlStateManager.depthFunc(518);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(o, p, -200.0F);
        GlStateManager.scalef(1.0F / this.scale, 1.0F / this.scale, 0.0F);
        GlStateManager.enableTexture();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();
        int q = k + 288 >> 4;
        int r = l + 288 >> 4;
        int s = (k + 288) % 16;
        int t = (l + 288) % 16;
        int u = 4;
        int v = 8;
        int w = 10;
        int x = 22;
        int y = 37;
        Random random = new Random();
        float g = 16.0F / this.scale;
        float h = 16.0F / this.scale;

        for (int z = 0; z * g - t < 155.0F; z++) {
            float ab = 0.6F - (r + z) / 25.0F * 0.3F;
            GlStateManager.color4f(ab, ab, ab, 1.0F);

            for (int bb = 0; bb * h - s < 224.0F; bb++) {
                random.setSeed(this.minecraft.getSession().getUuid().hashCode() + q + bb + (r + z) * 16);
                int cb = random.nextInt(1 + r + z) + (r + z) / 2;
                TextureAtlasSprite textureAtlasSprite = this.getParticleIcon(Blocks.SAND);
                if (cb > 37 || r + z == 35) {
                    Block block = Blocks.BEDROCK;
                    textureAtlasSprite = this.getParticleIcon(block);
                } else if (cb == 22) {
                    if (random.nextInt(2) == 0) {
                        textureAtlasSprite = this.getParticleIcon(Blocks.DIAMOND_ORE);
                    } else {
                        textureAtlasSprite = this.getParticleIcon(Blocks.REDSTONE_ORE);
                    }
                } else if (cb == 10) {
                    textureAtlasSprite = this.getParticleIcon(Blocks.IRON_ORE);
                } else if (cb == 8) {
                    textureAtlasSprite = this.getParticleIcon(Blocks.COAL_ORE);
                } else if (cb > 4) {
                    textureAtlasSprite = this.getParticleIcon(Blocks.STONE);
                } else if (cb > 0) {
                    textureAtlasSprite = this.getParticleIcon(Blocks.DIRT);
                }

                this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                this.drawSprite(bb * 16 - s, z * 16 - t, textureAtlasSprite, 16, 16);
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);

        for (int db = 0; db < Achievements.ALL.size(); db++) {
            AchievementStat achievementStat = Achievements.ALL.get(db);
            if (achievementStat.parent != null) {
                int eb = achievementStat.column * 24 - k + 11;
                int fb = achievementStat.row * 24 - l + 11;
                int gb = achievementStat.parent.column * 24 - k + 11;
                int hb = achievementStat.parent.row * 24 - l + 11;
                boolean bl = this.stats.hasAchievement(achievementStat);
                boolean bl2 = this.stats.hasParentAchievement(achievementStat);
                int ib = this.stats.get(achievementStat);
                if (ib <= 4) {
                    int jb = -16777216;
                    if (bl) {
                        jb = -6250336;
                    } else if (bl2) {
                        jb = -16711936;
                    }

                    this.drawHorizontalLine(eb, gb, fb, jb);
                    this.drawVerticalLine(gb, fb, hb, jb);
                    if (eb > gb) {
                        this.drawTexture(eb - 11 - 7, fb - 5, 114, 234, 7, 11);
                    } else if (eb < gb) {
                        this.drawTexture(eb + 11, fb - 5, 107, 234, 7, 11);
                    } else if (fb > hb) {
                        this.drawTexture(eb - 5, fb - 11 - 7, 96, 234, 11, 7);
                    } else if (fb < hb) {
                        this.drawTexture(eb - 5, fb + 11, 96, 241, 11, 7);
                    }
                }
            }
        }

        AchievementStat achievementStat2 = null;
        float kb = (i - o) * this.scale;
        float lb = (j - p) * this.scale;
        Lighting.turnOnGui();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();

        for (int mb = 0; mb < Achievements.ALL.size(); mb++) {
            AchievementStat achievementStat3 = Achievements.ALL.get(mb);
            int nb = achievementStat3.column * 24 - k;
            int ob = achievementStat3.row * 24 - l;
            if (nb >= -24 && ob >= -24 && nb <= 224.0F * this.scale && ob <= 155.0F * this.scale) {
                int pb = this.stats.get(achievementStat3);
                if (this.stats.hasAchievement(achievementStat3)) {
                    float qb = 0.75F;
                    GlStateManager.color4f(0.75F, 0.75F, 0.75F, 1.0F);
                } else if (this.stats.hasParentAchievement(achievementStat3)) {
                    float rb = 1.0F;
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                } else if (pb < 3) {
                    float sb = 0.3F;
                    GlStateManager.color4f(0.3F, 0.3F, 0.3F, 1.0F);
                } else if (pb == 3) {
                    float tb = 0.2F;
                    GlStateManager.color4f(0.2F, 0.2F, 0.2F, 1.0F);
                } else {
                    if (pb != 4) {
                        continue;
                    }

                    float ub = 0.1F;
                    GlStateManager.color4f(0.1F, 0.1F, 0.1F, 1.0F);
                }

                this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
                if (achievementStat3.isChallenge()) {
                    this.drawTexture(nb - 2, ob - 2, 26, 202, 26, 26);
                } else {
                    this.drawTexture(nb - 2, ob - 2, 0, 202, 26, 26);
                }

                if (!this.stats.hasParentAchievement(achievementStat3)) {
                    float vb = 0.1F;
                    GlStateManager.color4f(0.1F, 0.1F, 0.1F, 1.0F);
                    this.itemRenderer.setUseCustomDisplayColor(false);
                }

                GlStateManager.enableLighting();
                GlStateManager.enableCull();
                this.itemRenderer.renderGuiItem(achievementStat3.icon, nb + 3, ob + 3);
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                GlStateManager.disableLighting();
                if (!this.stats.hasParentAchievement(achievementStat3)) {
                    this.itemRenderer.setUseCustomDisplayColor(true);
                }

                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                if (kb >= nb && kb <= nb + 22 && lb >= ob && lb <= ob + 22) {
                    achievementStat2 = achievementStat3;
                }
            }
        }

        GlStateManager.disableDepthTest();
        GlStateManager.enableBlend();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        this.drawTexture(m, n, 0, 0, this.iconWidth, this.iconHeight);
        this.drawOffset = 0.0F;
        GlStateManager.depthFunc(515);
        GlStateManager.disableDepthTest();
        GlStateManager.enableTexture();
        super.render(i, j, f);
        if (achievementStat2 != null) {
            String string = achievementStat2.getDecoratedName().getString();
            String string2 = achievementStat2.getDescription();
            int wb = i + 12;
            int xb = j - 4;
            int yb = this.stats.get(achievementStat2);
            if (this.stats.hasParentAchievement(achievementStat2)) {
                int zb = Math.max(this.textRenderer.getWidth(string), 120);
                int ac = this.textRenderer.splitAndGetHeight(string2, zb);
                if (this.stats.hasAchievement(achievementStat2)) {
                    ac += 12;
                }

                this.fillGradient(wb - 3, xb - 3, wb + zb + 3, xb + ac + 3 + 12, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(string2, wb, xb + 12, zb, -6250336);
                if (this.stats.hasAchievement(achievementStat2)) {
                    this.textRenderer.drawWithShadow(I18n.translate("achievement.taken"), wb, xb + ac + 4, -7302913);
                }
            } else if (yb == 3) {
                string = I18n.translate("achievement.unknown");
                int bc = Math.max(this.textRenderer.getWidth(string), 120);
                String string3 = new TranslatableText("achievement.requires", achievementStat2.parent.getDecoratedName()).getString();
                int cc = this.textRenderer.splitAndGetHeight(string3, bc);
                this.fillGradient(wb - 3, xb - 3, wb + bc + 3, xb + cc + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(string3, wb, xb + 12, bc, -9416624);
            } else if (yb < 3) {
                int dc = Math.max(this.textRenderer.getWidth(string), 120);
                String string4 = new TranslatableText("achievement.requires", achievementStat2.parent.getDecoratedName()).getString();
                int ec = this.textRenderer.splitAndGetHeight(string4, dc);
                this.fillGradient(wb - 3, xb - 3, wb + dc + 3, xb + ec + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(string4, wb, xb + 12, dc, -9416624);
            } else {
                string = null;
            }

            if (string != null) {
                this.textRenderer
                    .drawWithShadow(
                        string,
                        wb,
                        xb,
                        this.stats.hasParentAchievement(achievementStat2)
                            ? (achievementStat2.isChallenge() ? -128 : -1)
                            : (achievementStat2.isChallenge() ? -8355776 : -8355712)
                    );
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.enableLighting();
        Lighting.turnOff();
    }

    private TextureAtlasSprite getParticleIcon(Block block) {
        return Minecraft.getInstance().getBlockRenderDispatcher().getModelShaper().getParticleIcon(block.defaultState());
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloading;
    }
}

