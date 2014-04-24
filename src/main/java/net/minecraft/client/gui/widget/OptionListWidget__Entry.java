package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public class OptionListWidget__Entry implements EntryListWidget__Entry {
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ButtonWidget left;
    private final ButtonWidget right;

    public OptionListWidget__Entry(ButtonWidget var1, ButtonWidget var2) {
        this.left = var1;
        this.right = var2;
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        if (this.left != null) {
            this.left.y = var3;
            this.left.render(this.minecraft, var7, var8);
        }

        if (this.right != null) {
            this.right.y = var3;
            this.right.render(this.minecraft, var7, var8);
        }
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.left.mouseClicked(this.minecraft, var2, var3)) {
            if (this.left instanceof OptionButtonWidget) {
                this.minecraft.options.set(((OptionButtonWidget)this.left).getOption(), 1);
                this.left.message = this.minecraft.options.getAsString(GameOptions__Option.byId(this.left.id));
            }

            return true;
        } else if (this.right != null && this.right.mouseClicked(this.minecraft, var2, var3)) {
            if (this.right instanceof OptionButtonWidget) {
                this.minecraft.options.set(((OptionButtonWidget)this.right).getOption(), 1);
                this.right.message = this.minecraft.options.getAsString(GameOptions__Option.byId(this.right.id));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.left != null) {
            this.left.mouseReleased(var2, var3);
        }

        if (this.right != null) {
            this.right.mouseReleased(var2, var3);
        }
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }
}

