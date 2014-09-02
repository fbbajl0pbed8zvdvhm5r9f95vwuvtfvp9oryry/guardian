package net.minecraft.client.gui.screen.resourcepack;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ResourcePackScreen;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackWidget implements class_1803 {
    private static final Identifier RESOURCE_PACKS_TEX = new Identifier("textures/gui/resource_packs.png");
    protected final MinecraftClient client;
    protected final ResourcePackScreen screen;

    public ResourcePackWidget(ResourcePackScreen var1) {
        this.screen = var1;
        this.client = MinecraftClient.getInstance();
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
        this.bindIcon();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        DrawableHelper.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        if ((this.client.options.touchscreen || var8) && this.isVisible()) {
            this.client.getTextureManager().bindTexture(RESOURCE_PACKS_TEX);
            DrawableHelper.fill(var2, var3, var2 + 32, var3 + 32, -1601138544);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int var9 = var6 - var2;
            int var10 = var7 - var3;
            if (this.isNotSelected()) {
                if (var9 < 32) {
                    DrawableHelper.drawTexture(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    DrawableHelper.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.isSelected()) {
                    if (var9 < 16) {
                        DrawableHelper.drawTexture(var2, var3, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        DrawableHelper.drawTexture(var2, var3, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canSortUp()) {
                    if (var9 < 32 && var9 > 16 && var10 < 16) {
                        DrawableHelper.drawTexture(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        DrawableHelper.drawTexture(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canSortDown()) {
                    if (var9 < 32 && var9 > 16 && var10 > 16) {
                        DrawableHelper.drawTexture(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        DrawableHelper.drawTexture(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        String var13 = this.getName();
        int var14 = this.client.textRenderer.getStringWidth(var13);
        if (var14 > 157) {
            var13 = this.client.textRenderer.trimToWidth(var13, 157 - this.client.textRenderer.getStringWidth("...")) + "...";
        }

        this.client.textRenderer.drawWithShadow(var13, var2 + 32 + 2, var3 + 1, 16777215);
        List var11 = this.client.textRenderer.wrapLines(this.getDescription(), 157);

        for (int var12 = 0; var12 < 2 && var12 < var11.size(); var12++) {
            this.client.textRenderer.drawWithShadow((String)var11.get(var12), var2 + 32 + 2, var3 + 12 + 10 * var12, 8421504);
        }
    }

    protected abstract String getDescription();

    protected abstract String getName();

    protected abstract void bindIcon();

    protected boolean isVisible() {
        return true;
    }

    protected boolean isNotSelected() {
        return !this.screen.isPackSelected(this);
    }

    protected boolean isSelected() {
        return this.screen.isPackSelected(this);
    }

    protected boolean canSortUp() {
        List var1 = this.screen.getContainingList(this);
        int var2 = var1.indexOf(this);
        return var2 > 0 && ((ResourcePackWidget)var1.get(var2 - 1)).isVisible();
    }

    protected boolean canSortDown() {
        List var1 = this.screen.getContainingList(this);
        int var2 = var1.indexOf(this);
        return var2 >= 0 && var2 < var1.size() - 1 && ((ResourcePackWidget)var1.get(var2 + 1)).isVisible();
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.isVisible() && var5 <= 32) {
            if (this.isNotSelected()) {
                this.screen.getContainingList(this).remove(this);
                this.screen.getSelectedPacks().add(0, this);
                this.screen.markDirty();
                return true;
            }

            if (var5 < 16 && this.isSelected()) {
                this.screen.getContainingList(this).remove(this);
                this.screen.getAvailablePacks().add(0, this);
                this.screen.markDirty();
                return true;
            }

            if (var5 > 16 && var6 < 16 && this.canSortUp()) {
                List var9 = this.screen.getContainingList(this);
                int var10 = var9.indexOf(this);
                var9.remove(this);
                var9.add(var10 - 1, this);
                this.screen.markDirty();
                return true;
            }

            if (var5 > 16 && var6 > 16 && this.canSortDown()) {
                List var7 = this.screen.getContainingList(this);
                int var8 = var7.indexOf(this);
                var7.remove(this);
                var7.add(var8 + 1, this);
                this.screen.markDirty();
                return true;
            }
        }

        return false;
    }

    @Override
    public void method_9473(int var1, int var2, int var3) {
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

