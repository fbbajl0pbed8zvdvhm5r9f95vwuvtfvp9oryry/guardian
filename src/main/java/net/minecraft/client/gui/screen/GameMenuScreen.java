package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.menu.AchievementsScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
public class GameMenuScreen extends Screen {
    private int saveStep;
    private int ticks;

    @Override
    public void init() {
        this.saveStep = 0;
        this.buttons.clear();
        byte var1 = -16;
        byte var2 = 98;
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + var1, I18n.translate("menu.returnToMenu")));
        if (!this.minecraft.isIntegratedServerRunning()) {
            ((ButtonWidget)this.buttons.get(0)).message = I18n.translate("menu.disconnect");
        }

        this.buttons.add(new ButtonWidget(4, this.width / 2 - 100, this.height / 4 + 24 + var1, I18n.translate("menu.returnToGame")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + var1, 98, 20, I18n.translate("menu.options")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(7, this.width / 2 + 2, this.height / 4 + 96 + var1, 98, 20, I18n.translate("menu.shareToLan")));
        this.buttons.add(new ButtonWidget(5, this.width / 2 - 100, this.height / 4 + 48 + var1, 98, 20, I18n.translate("gui.achievements")));
        this.buttons.add(new ButtonWidget(6, this.width / 2 + 2, this.height / 4 + 48 + var1, 98, 20, I18n.translate("gui.stats")));
        var3.active = this.minecraft.isSingleplayer() && !this.minecraft.getServer().isPublished();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.minecraft.openScreen(new OptionsScreen(this, this.minecraft.options));
                break;
            case 1:
                var1.active = false;
                this.minecraft.stats.increment(Stats.GAMES_LEFT, 1);
                this.minecraft.world.disconnect();
                this.minecraft.setWorld(null);
                this.minecraft.openScreen(new TitleScreen());
            case 2:
            case 3:
            default:
                break;
            case 4:
                this.minecraft.openScreen(null);
                this.minecraft.lockMouse();
                this.minecraft.soundEngine.resume();
                break;
            case 5:
                this.minecraft.openScreen(new AchievementsScreen(this.minecraft.stats));
                break;
            case 6:
                this.minecraft.openScreen(new StatsScreen(this, this.minecraft.stats));
                break;
            case 7:
                this.minecraft.openScreen(new OpenToLanScreen(this));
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

