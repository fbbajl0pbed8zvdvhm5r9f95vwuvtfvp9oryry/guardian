package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.stat.Stats;
import net.minecraft.util.CommonI18n;

@Environment(EnvType.CLIENT)
public class GameMenuScreen extends Screen {
    private int saveStep = 0;
    private int ticks = 0;

    @Override
    public void init() {
        this.saveStep = 0;
        this.buttons.clear();
        byte var1 = -16;
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + var1, CommonI18n.translate("menu.returnToMenu")));
        if (!this.mc.isIntegratedServerRunning()) {
            ((ButtonWidget)this.buttons.get(0)).message = CommonI18n.translate("menu.disconnect");
        }

        this.buttons.add(new ButtonWidget(4, this.width / 2 - 100, this.height / 4 + 24 + var1, CommonI18n.translate("menu.returnToGame")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + var1, 98, 20, CommonI18n.translate("menu.options")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(7, this.width / 2 + 2, this.height / 4 + 96 + var1, 98, 20, CommonI18n.translate("menu.shareToLan")));
        this.buttons.add(new ButtonWidget(5, this.width / 2 - 100, this.height / 4 + 48 + var1, 98, 20, CommonI18n.translate("gui.achievements")));
        this.buttons.add(new ButtonWidget(6, this.width / 2 + 2, this.height / 4 + 48 + var1, 98, 20, CommonI18n.translate("gui.stats")));
        var3.active = this.mc.isInSingleplayer() && !this.mc.getServer().isPublished();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.mc.openScreen(new SettingsScreen(this, this.mc.options));
                break;
            case 1:
                var1.active = false;
                this.mc.statHandler.method_1730(Stats.GAMES_LEFT, 1);
                this.mc.world.disconnect();
                this.mc.connect(null);
                this.mc.openScreen(new TitleScreen());
            case 2:
            case 3:
            default:
                break;
            case 4:
                this.mc.openScreen(null);
                this.mc.closeScreen();
                this.mc.soundSystem.method_4376();
                break;
            case 5:
                this.mc.openScreen(new AchievementsScreen(this.mc.statHandler));
                break;
            case 6:
                this.mc.openScreen(new StatsScreen(this, this.mc.statHandler));
                break;
            case 7:
                this.mc.openScreen(new OpenToLanScreen(this));
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.ticks++;
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, "Game menu", this.width / 2, 40, 16777215);
        super.render(var1, var2, var3);
    }
}

