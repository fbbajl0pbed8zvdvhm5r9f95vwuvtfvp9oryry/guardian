package net.minecraft.client.gui.screen.resourcepack;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackEntry implements EntryListWidget__Entry {
    private static final Identifier RESOURCE_PACKS_LOCATION = new Identifier("textures/gui/resource_packs.png");
    protected final Minecraft minecraft;
    protected final ResourcePacksScreen parent;

    public ResourcePackEntry(ResourcePacksScreen var1) {
        this.parent = var1;
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        this.bindIcon();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        if ((this.minecraft.options.touchscreen || var9) && this.canMove()) {
            this.minecraft.getTextureManager().bind(RESOURCE_PACKS_LOCATION);
            GuiElement.fill(var2, var3, var2 + 32, var3 + 32, -1601138544);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            int var10 = var7 - var2;
            int var11 = var8 - var3;
            if (this.canMoveRight()) {
                if (var10 < 32) {
                    GuiElement.drawTexture(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.canMoveLeft()) {
                    if (var10 < 16) {
                        GuiElement.drawTexture(var2, var3, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(var2, var3, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveUp()) {
                    if (var10 < 32 && var10 > 16 && var11 < 16) {
                        GuiElement.drawTexture(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveDown()) {
                    if (var10 < 32 && var10 > 16 && var11 > 16) {
                        GuiElement.drawTexture(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        String var14 = this.getName();
        int var15 = this.minecraft.textRenderer.getWidth(var14);
        if (var15 > 157) {
            var14 = this.minecraft.textRenderer.trim(var14, 157 - this.minecraft.textRenderer.getWidth("...")) + "...";
        }

        this.minecraft.textRenderer.drawWithShadow(var14, var2 + 32 + 2, var3 + 1, 16777215);
        List var12 = this.minecraft.textRenderer.split(this.getDescription(), 157);

        for (int var13 = 0; var13 < 2 && var13 < var12.size(); var13++) {
            this.minecraft.textRenderer.drawWithShadow((String)var12.get(var13), var2 + 32 + 2, var3 + 12 + 10 * var13, 8421504);
        }
    }

    protected abstract String getDescription();

    protected abstract String getName();

    protected abstract void bindIcon();

    protected boolean canMove() {
        return true;
    }

    protected boolean canMoveRight() {
        return !this.parent.isApplied(this);
    }

    protected boolean canMoveLeft() {
        return this.parent.isApplied(this);
    }

    protected boolean canMoveUp() {
        List var1 = this.parent.getSiblingPacks(this);
        int var2 = var1.indexOf(this);
        return var2 > 0 && ((ResourcePackEntry)var1.get(var2 - 1)).canMove();
    }

    protected boolean canMoveDown() {
        List var1 = this.parent.getSiblingPacks(this);
        int var2 = var1.indexOf(this);
        return var2 >= 0 && var2 < var1.size() - 1 && ((ResourcePackEntry)var1.get(var2 + 1)).canMove();
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.canMove() && var5 <= 32) {
            if (this.canMoveRight()) {
                this.parent.getSiblingPacks(this).remove(this);
                this.parent.getAppliedPacks().add(0, this);
                return true;
            }

            if (var5 < 16 && this.canMoveLeft()) {
                this.parent.getSiblingPacks(this).remove(this);
                this.parent.getAvailablePacks().add(0, this);
                return true;
            }

            if (var5 > 16 && var6 < 16 && this.canMoveUp()) {
                List var9 = this.parent.getSiblingPacks(this);
                int var10 = var9.indexOf(this);
                var9.remove(this);
                var9.add(var10 - 1, this);
                return true;
            }

            if (var5 > 16 && var6 > 16 && this.canMoveDown()) {
                List var7 = this.parent.getSiblingPacks(this);
                int var8 = var7.indexOf(this);
                var7.remove(this);
                var7.add(var8 + 1, this);
                return true;
            }
        }

        return false;
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

