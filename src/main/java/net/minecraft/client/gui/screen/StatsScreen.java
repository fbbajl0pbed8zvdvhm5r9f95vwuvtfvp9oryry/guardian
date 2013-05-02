package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.stat.PlayerStats;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen {
    private static ItemRenderer itemRenderer = new ItemRenderer();
    protected Screen parent;
    protected String title = "Select world";
    private StatsScreen__GeneralStatsListWidget generalStats;
    private StatsScreen__ItemStatsListWidget itemStats;
    private StatsScreen__StatsListWidget blockStats;
    private PlayerStats stats;
    private ListWidget selectedStatsList = null;

    public StatsScreen(Screen var1, PlayerStats var2) {
        this.parent = var1;
        this.stats = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("gui.stats");
        this.generalStats = new StatsScreen__GeneralStatsListWidget(this);
        this.generalStats.setScrollButtonIds(this.buttons, 1, 1);
        this.itemStats = new StatsScreen__ItemStatsListWidget(this);
        this.itemStats.setScrollButtonIds(this.buttons, 1, 1);
        this.blockStats = new StatsScreen__StatsListWidget(this);
        this.blockStats.setScrollButtonIds(this.buttons, 1, 1);
        this.selectedStatsList = this.generalStats;
        this.createButtons();
    }

    public void createButtons() {
        Language var1 = Language.getInstance();
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4, this.height - 28, 150, 20, var1.translate("gui.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, var1.translate("stat.generalButton")));
        ButtonWidget var2;
        this.buttons.add(var2 = new ButtonWidget(2, this.width / 2 - 46, this.height - 52, 100, 20, var1.translate("stat.blocksButton")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(3, this.width / 2 + 62, this.height - 52, 100, 20, var1.translate("stat.itemsButton")));
        if (this.blockStats.size() == 0) {
            var2.active = false;
        }

        if (this.itemStats.size() == 0) {
            var3.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 1) {
                this.selectedStatsList = this.generalStats;
            } else if (var1.id == 3) {
                this.selectedStatsList = this.itemStats;
            } else if (var1.id == 2) {
                this.selectedStatsList = this.blockStats;
            } else {
                this.selectedStatsList.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.selectedStatsList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }

    private void renderStatIcon(int var1, int var2, int var3) {
        this.renderSlot(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        Lighting.turnOnGui();
        itemRenderer.renderGuiItem(this.textRenderer, this.minecraft.getTextureManager(), new ItemStack(var3, 1, 0), var1 + 2, var2 + 2);
        Lighting.turnOff();
        GL11.glDisable(32826);
    }

    private void renderSlot(int var1, int var2) {
        this.renderSlot(var1, var2, 0, 0);
    }

    private void renderSlot(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind("gui/slot.png");
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, this.drawOffset, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, this.drawOffset, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, this.drawOffset, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, this.drawOffset, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }
}

