package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.menu.StatsListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;
import net.minecraft.stat.PlayerStats;

@Environment(EnvType.CLIENT)
public class StatsScreen extends Screen implements StatsListener {
    protected Screen parent;
    protected String title = "Select world";
    private StatsScreen__GeneralStatsListWidget generalStats;
    private StatsScreen__ItemStatsListWidget itemStats;
    private StatsScreen__StatsListWidget blockStats;
    private StatsScreen__EntityStatsListWidget mobStats;
    private PlayerStats stats;
    private ListWidget selectedStatsList;
    private boolean downloadingStats = true;

    public StatsScreen(Screen var1, PlayerStats var2) {
        this.parent = var1;
        this.stats = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("gui.stats");
        this.downloadingStats = true;
        this.minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket__Status.REQUEST_STATS));
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        if (this.selectedStatsList != null) {
            this.selectedStatsList.handleMouse();
        }
    }

    public void createLists() {
        this.generalStats = new StatsScreen__GeneralStatsListWidget(this, this.minecraft);
        this.generalStats.setScrollButtonIds(1, 1);
        this.itemStats = new StatsScreen__ItemStatsListWidget(this, this.minecraft);
        this.itemStats.setScrollButtonIds(1, 1);
        this.blockStats = new StatsScreen__StatsListWidget(this, this.minecraft);
        this.blockStats.setScrollButtonIds(1, 1);
        this.mobStats = new StatsScreen__EntityStatsListWidget(this, this.minecraft);
        this.mobStats.setScrollButtonIds(1, 1);
    }

    public void createButtons() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4, this.height - 28, 150, 20, I18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 160, this.height - 52, 80, 20, I18n.translate("stat.generalButton")));
        ButtonWidget var1;
        this.buttons.add(var1 = new ButtonWidget(2, this.width / 2 - 80, this.height - 52, 80, 20, I18n.translate("stat.blocksButton")));
        ButtonWidget var2;
        this.buttons.add(var2 = new ButtonWidget(3, this.width / 2, this.height - 52, 80, 20, I18n.translate("stat.itemsButton")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(4, this.width / 2 + 80, this.height - 52, 80, 20, I18n.translate("stat.mobsButton")));
        if (this.blockStats.size() == 0) {
            var1.active = false;
        }

        if (this.itemStats.size() == 0) {
            var2.active = false;
        }

        if (this.mobStats.size() == 0) {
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
            } else if (var1.id == 4) {
                this.selectedStatsList = this.mobStats;
            } else {
                this.selectedStatsList.buttonClicked(var1);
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
                PROGRESS_BAR_STAGES[(int)(Minecraft.getTime() / 150L % PROGRESS_BAR_STAGES.length)],
                this.width / 2,
                this.height / 2 + this.textRenderer.fontHeight * 2,
                16777215
            );
        } else {
            this.selectedStatsList.render(var1, var2, var3);
            this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
            super.render(var1, var2, var3);
        }
    }

    @Override
    public void onStatsReady() {
        if (this.downloadingStats) {
            this.createLists();
            this.createButtons();
            this.selectedStatsList = this.generalStats;
            this.downloadingStats = false;
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
    }

    private void renderStatIcon(int var1, int var2, Item var3) {
        this.renderSlot(var1 + 1, var2 + 1);
        GlStateManager.enableRescaleNormal();
        Lighting.turnOnGui();
        this.itemRenderer.renderGuiItemModel(new ItemStack(var3, 1, 0), var1 + 2, var2 + 2);
        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
    }

    private void renderSlot(int var1, int var2) {
        this.renderSlot(var1, var2, 0, 0);
    }

    private void renderSlot(int var1, int var2, int var3, int var4) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(STATS_ICONS_LOCATION);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tesselator var9 = Tesselator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.begin();
        var10.vertex(var1 + 0, var2 + 18, this.drawOffset, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 18, this.drawOffset, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 0, this.drawOffset, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.vertex(var1 + 0, var2 + 0, this.drawOffset, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }
}

