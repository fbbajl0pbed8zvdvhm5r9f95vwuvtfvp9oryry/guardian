package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public class OverworldGeneratorOptionsWidget__GeneratorOptionsEntry implements EntryListWidget__Entry {
    private final Minecraft minecraft = Minecraft.getInstance();
    private final GuiElement left;
    private final GuiElement right;
    private GuiElement selected;

    public OverworldGeneratorOptionsWidget__GeneratorOptionsEntry(GuiElement var1, GuiElement var2) {
        this.left = var1;
        this.right = var2;
    }

    public GuiElement getLeft() {
        return this.left;
    }

    public GuiElement getRight() {
        return this.right;
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        this.renderOption(this.left, var3, var7, var8, false);
        this.renderOption(this.right, var3, var7, var8, false);
    }

    private void renderOption(GuiElement var1, int var2, int var3, int var4, boolean var5) {
        if (var1 != null) {
            if (var1 instanceof ButtonWidget) {
                this.renderButton((ButtonWidget)var1, var2, var3, var4, var5);
            } else if (var1 instanceof TextFieldWidget) {
                this.renderTextField((TextFieldWidget)var1, var2, var5);
            } else if (var1 instanceof LabelWidget) {
                this.renderLabel((LabelWidget)var1, var2, var3, var4, var5);
            }
        }
    }

    private void renderButton(ButtonWidget var1, int var2, int var3, int var4, boolean var5) {
        var1.y = var2;
        if (!var5) {
            var1.render(this.minecraft, var3, var4);
        }
    }

    private void renderTextField(TextFieldWidget var1, int var2, boolean var3) {
        var1.y = var2;
        if (!var3) {
            var1.render();
        }
    }

    private void renderLabel(LabelWidget var1, int var2, int var3, int var4, boolean var5) {
        var1.y = var2;
        if (!var5) {
            var1.render(this.minecraft, var3, var4);
        }
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
        this.renderOption(this.left, var3, 0, 0, true);
        this.renderOption(this.right, var3, 0, 0, true);
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        boolean var7 = this.mouseClicked(this.left, var2, var3, var4);
        boolean var8 = this.mouseClicked(this.right, var2, var3, var4);
        return var7 || var8;
    }

    private boolean mouseClicked(GuiElement var1, int var2, int var3, int var4) {
        if (var1 == null) {
            return false;
        }

        if (var1 instanceof ButtonWidget) {
            return this.mouseClicked((ButtonWidget)var1, var2, var3, var4);
        }

        if (var1 instanceof TextFieldWidget) {
            this.mouseClicked((TextFieldWidget)var1, var2, var3, var4);
        }

        return false;
    }

    private boolean mouseClicked(ButtonWidget var1, int var2, int var3, int var4) {
        boolean var5 = var1.mouseClicked(this.minecraft, var2, var3);
        if (var5) {
            this.selected = var1;
        }

        return var5;
    }

    private void mouseClicked(TextFieldWidget var1, int var2, int var3, int var4) {
        var1.mouseClicked(var2, var3, var4);
        if (var1.isFocused()) {
            this.selected = var1;
        }
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.mouseReleased(this.left, var2, var3, var4);
        this.mouseReleased(this.right, var2, var3, var4);
    }

    private void mouseReleased(GuiElement var1, int var2, int var3, int var4) {
        if (var1 != null) {
            if (var1 instanceof ButtonWidget) {
                this.mouseReleased((ButtonWidget)var1, var2, var3, var4);
            }
        }
    }

    private void mouseReleased(ButtonWidget var1, int var2, int var3, int var4) {
        var1.mouseReleased(var2, var3);
    }
}

