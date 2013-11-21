package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/furnace.png");
    private FurnaceBlockEntity field_1402;

    public FurnaceScreen(PlayerInventory var1, FurnaceBlockEntity var2) {
        super(new FurnaceScreenHandler(var1, var2));
        this.field_1402 = var2;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        String var3 = this.field_1402.hasCustomName() ? this.field_1402.getInvName() : I18n.translate(this.field_1402.getInvName());
        this.field_22540.draw(var3, this.backgroundWidth / 2 - this.field_22540.getStringWidth(var3) / 2, 6, 4210752);
        this.field_22540.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.field_1402.isFueled()) {
            int var6 = this.field_1402.method_522(13);
            this.method_21883(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
            var6 = this.field_1402.method_521(24);
            this.method_21883(var4 + 79, var5 + 34, 176, 14, var6 + 1, 16);
        }
    }
}

