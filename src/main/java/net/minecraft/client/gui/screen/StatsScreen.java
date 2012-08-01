package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_403;
import net.minecraft.client.class_405;
import net.minecraft.client.class_406;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.Item;
import net.minecraft.stat.StatHandler;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen {
    private static ItemRenderer field_1327 = new ItemRenderer();
    protected Screen parent;
    protected String title = "Select world";
    private class_405 field_1328;
    private class_406 field_1329;
    private class_403 field_1330;
    private StatHandler statHandler;
    private ListWidget activeList = null;

    public StatsScreen(Screen var1, StatHandler var2) {
        this.parent = var1;
        this.statHandler = var2;
    }

    @Override
    public void init() {
        this.title = CommonI18n.translate("gui.stats");
        this.field_1328 = new class_405(this);
        this.field_1328.method_1059(this.buttons, 1, 1);
        this.field_1329 = new class_406(this);
        this.field_1329.method_1059(this.buttons, 1, 1);
        this.field_1330 = new class_403(this);
        this.field_1330.method_1059(this.buttons, 1, 1);
        this.activeList = this.field_1328;
        this.method_1110();
    }

    public void method_1110() {
        Language var1 = Language.getInstance();
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4, this.height - 28, 150, 20, var1.translate("gui.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, var1.translate("stat.generalButton")));
        ButtonWidget var2;
        this.buttons.add(var2 = new ButtonWidget(2, this.width / 2 - 46, this.height - 52, 100, 20, var1.translate("stat.blocksButton")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(3, this.width / 2 + 62, this.height - 52, 100, 20, var1.translate("stat.itemsButton")));
        if (this.field_1330.getEntryCount() == 0) {
            var2.active = false;
        }

        if (this.field_1329.getEntryCount() == 0) {
            var3.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.mc.openScreen(this.parent);
            } else if (var1.id == 1) {
                this.activeList = this.field_1328;
            } else if (var1.id == 3) {
                this.activeList = this.field_1329;
            } else if (var1.id == 2) {
                this.activeList = this.field_1330;
            } else {
                this.activeList.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.activeList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }

    private void method_1104(int var1, int var2, int var3) {
        this.renderIcon(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        DiffuseLighting.enable();
        field_1327.method_1545(this.textRenderer, this.mc.textureManager, var3, 0, Item.ITEMS[var3].method_3343(0), var1 + 2, var2 + 2);
        DiffuseLighting.disable();
        GL11.glDisable(32826);
    }

    private void renderIcon(int var1, int var2) {
        this.renderIcon(var1, var2, 0, 0);
    }

    private void renderIcon(int var1, int var2, int var3, int var4) {
        int var5 = this.mc.textureManager.getTextureFromPath("/gui/slot.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var5);
        Tessellator var10 = Tessellator.INSTANCE;
        var10.begin();
        var10.vertex(var1 + 0, var2 + 18, this.zOffset, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 18, this.zOffset, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 0, this.zOffset, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.vertex(var1 + 0, var2 + 0, this.zOffset, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.end();
    }
}

