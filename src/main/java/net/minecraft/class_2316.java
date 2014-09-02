package net.minecraft;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.CustomizedWorldPresetsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_2316 extends ListWidget {
    public int field_10430;

    public class_2316(CustomizedWorldPresetsScreen var1) {
        super(var1.client, var1.width, var1.height, 80, var1.height - 32, 38);
        this.field_10431 = var1;
        this.field_10430 = -1;
    }

    @Override
    protected int getEntryCount() {
        return CustomizedWorldPresetsScreen.method_9558().size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        this.field_10430 = var1;
        this.field_10431.updateSelectButton();
        CustomizedWorldPresetsScreen.method_9554(this.field_10431)
            .setText(
                ((class_2315)CustomizedWorldPresetsScreen.method_9558().get(CustomizedWorldPresetsScreen.method_9552(this.field_10431).field_10430))
                    .field_10429
                    .toString()
            );
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.field_10430;
    }

    @Override
    protected void renderBackground() {
    }

    private void method_9560(int var1, int var2, Identifier var3) {
        int var4 = var1 + 5;
        int var5 = var2;
        CustomizedWorldPresetsScreen.method_9553(this.field_10431, var4 - 1, var4 + 32, var5 - 1, -2039584);
        CustomizedWorldPresetsScreen.method_9555(this.field_10431, var4 - 1, var4 + 32, var5 + 32, -6250336);
        CustomizedWorldPresetsScreen.method_9556(this.field_10431, var4 - 1, var5 - 1, var5 + 32, -2039584);
        CustomizedWorldPresetsScreen.method_9557(this.field_10431, var4 + 32, var5 - 1, var5 + 32, -6250336);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(var3);
        byte var6 = 32;
        byte var7 = 32;
        Tessellator var8 = Tessellator.getInstance();
        BufferBuilder var9 = var8.getBuffer();
        var9.method_21806();
        var9.method_9728(var4 + 0, var5 + 32, 0.0, 0.0, 1.0);
        var9.method_9728(var4 + 32, var5 + 32, 0.0, 1.0, 1.0);
        var9.method_9728(var4 + 32, var5 + 0, 0.0, 1.0, 0.0);
        var9.method_9728(var4 + 0, var5 + 0, 0.0, 0.0, 0.0);
        var8.method_9927();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        class_2315 var7 = (class_2315)CustomizedWorldPresetsScreen.method_9558().get(var1);
        this.method_9560(var2, var3, var7.field_10428);
        this.field_10431.textRenderer.draw(var7.field_10427, var2 + 32 + 10, var3 + 14, 16777215);
    }
}

