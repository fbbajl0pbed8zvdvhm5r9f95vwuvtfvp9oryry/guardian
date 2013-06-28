package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + var1, I18n.method_5933("menu.returnToMenu")));
        if (!this.client.isIntegratedServerRunning()) {
            ((ButtonWidget)this.buttons.get(0)).message = I18n.method_5933("menu.disconnect");
        }

        this.buttons.add(new ButtonWidget(4, this.width / 2 - 100, this.height / 4 + 24 + var1, I18n.method_5933("menu.returnToGame")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + var1, 98, 20, I18n.method_5933("menu.options")));
        ButtonWidget var3;
        this.buttons.add(var3 = new ButtonWidget(7, this.width / 2 + 2, this.height / 4 + 96 + var1, 98, 20, I18n.method_5933("menu.shareToLan")));
        this.buttons.add(new ButtonWidget(5, this.width / 2 - 100, this.height / 4 + 48 + var1, 98, 20, I18n.method_5933("gui.achievements")));
        this.buttons.add(new ButtonWidget(6, this.width / 2 + 2, this.height / 4 + 48 + var1, 98, 20, I18n.method_5933("gui.stats")));
        var3.active = this.client.isInSingleplayer() && !this.client.getServer().isPublished();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.client.setScreen(new SettingsScreen(this, this.client.options));
                break;
            case 1:
                var1.active = false;
                this.client.field_3763.method_1730(Stats.GAMES_LEFT, 1);
                this.client.world.disconnect();
                this.client.connect(null);
                this.client.setScreen(new TitleScreen());
            case 2:
            case 3:
            default:
                break;
            case 4:
                this.client.setScreen(null);
                this.client.closeScreen();
                this.client.field_3759.method_4376();
                break;
            case 5:
                this.client.setScreen(new AchievementsScreen(this.client.field_3763));
                break;
            case 6:
                this.client.setScreen(new StatsScreen(this, this.client.field_3763));
                break;
            case 7:
                this.client.setScreen(new OpenToLanScreen(this));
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

