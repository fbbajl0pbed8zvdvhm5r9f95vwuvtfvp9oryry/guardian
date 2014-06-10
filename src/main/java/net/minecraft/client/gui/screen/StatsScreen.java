package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2055;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1817;
import net.minecraft.client.class_403;
import net.minecraft.client.class_405;
import net.minecraft.client.class_406;
import net.minecraft.client.gui.StatsListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.stat.StatHandler;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsListener {
    private static ItemRenderer field_1327 = new ItemRenderer();
    protected Screen parent;
    protected String title = "Select world";
    private class_405 field_7790;
    private class_406 field_7791;
    private class_403 field_7792;
    private class_1817 field_7793;
    private StatHandler statHandler;
    private ListWidget activeList;
    private boolean downloadingStats = true;

    public StatsScreen(Screen var1, StatHandler var2) {
        this.parent = var1;
        this.statHandler = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("gui.stats");
        this.client.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(class_2055.REQUEST_STATS));
    }

    public void initButtons() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4, this.height - 28, 150, 20, I18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 160, this.height - 52, 80, 20, I18n.translate("stat.generalButton")));
        ButtonWidget var1;
        this.buttons.add(var1 = new ButtonWidget(2, this.width / 2 - 80, this.height - 52, 80, 20, I18n.translate("stat.blocksButton")));
        ButtonWidget var2;
        this.buttons.add(var2 = new ButtonWidget(3, this.width / 2, this.height - 52, 80, 20, I18n.translate("stat.itemsButton")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(4, this.width / 2 + 80, this.height - 52, 80, 20, I18n.translate("stat.mobsButton")));
        if (this.field_7792.getEntryCount() == 0) {
            var1.active = false;
        }

        if (this.field_7791.getEntryCount() == 0) {
            var2.active = false;
        }

        if (this.field_7793.getEntryCount() == 0) {
            var3.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.client.setScreen(this.parent);
            } else if (var1.id == 1) {
                this.activeList = this.field_7790;
            } else if (var1.id == 3) {
                this.activeList = this.field_7791;
            } else if (var1.id == 2) {
                this.activeList = this.field_7792;
            } else if (var1.id == 4) {
                this.activeList = this.field_7793;
            } else {
                this.activeList.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (this.downloadingStats) {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
            this.drawCenteredString(
                this.textRenderer,
                PROGRESS_BAR_STAGES[(int)(MinecraftClient.getTime() / 150L % PROGRESS_BAR_STAGES.length)],
                this.width / 2,
                this.height / 2 + this.textRenderer.fontHeight * 2,
                16777215
            );
        } else {
            this.activeList.render(var1, var2, var3);
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
            super.render(var1, var2, var3);
        }
    }

    @Override
    public void onStatsReady() {
        if (this.downloadingStats) {
            this.field_7790 = new class_405(this);
            this.field_7790.setButtonIds(1, 1);
            this.field_7791 = new class_406(this);
            this.field_7791.setButtonIds(1, 1);
            this.field_7792 = new class_403(this);
            this.field_7792.setButtonIds(1, 1);
            this.field_7793 = new class_1817(this);
            this.field_7793.setButtonIds(1, 1);
            this.activeList = this.field_7790;
            this.initButtons();
            this.downloadingStats = false;
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
    }

    private void renderStatItem(int var1, int var2, Item var3) {
        this.renderIcon(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        DiffuseLighting.enable();
        field_1327.method_5762(this.textRenderer, this.client.getTextureManager(), new ItemStack(var3, 1, 0), var1 + 2, var2 + 2);
        DiffuseLighting.disable();
        GL11.glDisable(32826);
    }

    private void renderIcon(int var1, int var2) {
        this.renderIcon(var1, var2, 0, 0);
    }

    private void renderIcon(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(STATS_ICON_TEXTURE);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, this.zOffset, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, this.zOffset, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, this.zOffset, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, this.zOffset, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }
}

