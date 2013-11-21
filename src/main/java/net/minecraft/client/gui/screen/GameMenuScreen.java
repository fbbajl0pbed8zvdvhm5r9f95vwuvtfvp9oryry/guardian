package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class GameMenuScreen extends Screen {
    private int saveStep;
    private int ticks;

    @Override
    public void method_21947() {
        this.saveStep = 0;
        this.field_22537.clear();
        byte var1 = -16;
        byte var2 = 98;
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + var1, I18n.translate("menu.returnToMenu")));
        if (!this.field_22534.isIntegratedServerRunning()) {
            ((ButtonWidget)this.field_22537.get(0)).field_22510 = I18n.translate("menu.disconnect");
        }

        this.field_22537.add(new ButtonWidget(4, this.field_22535 / 2 - 100, this.field_22536 / 4 + 24 + var1, I18n.translate("menu.returnToGame")));
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96 + var1, 98, 20, I18n.translate("menu.options")));
        ButtonWidget var3;
        this.field_22537.add(var3 = new ButtonWidget(7, this.field_22535 / 2 + 2, this.field_22536 / 4 + 96 + var1, 98, 20, I18n.translate("menu.shareToLan")));
        this.field_22537.add(new ButtonWidget(5, this.field_22535 / 2 - 100, this.field_22536 / 4 + 48 + var1, 98, 20, I18n.translate("gui.achievements")));
        this.field_22537.add(new ButtonWidget(6, this.field_22535 / 2 + 2, this.field_22536 / 4 + 48 + var1, 98, 20, I18n.translate("gui.stats")));
        var3.field_22511 = this.field_22534.isInSingleplayer() && !this.field_22534.getServer().isPublished();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.field_22534.setScreen(new SettingsScreen(this, this.field_22534.options));
                break;
            case 1:
                var1.field_22511 = false;
                this.field_22534.world.disconnect();
                this.field_22534.connect(null);
                this.field_22534.setScreen(new TitleScreen());
            case 2:
            case 3:
            default:
                break;
            case 4:
                this.field_22534.setScreen(null);
                this.field_22534.closeScreen();
                break;
            case 5:
                this.field_22534.setScreen(new AchievementsScreen(this, this.field_22534.field_3805.method_6844()));
                break;
            case 6:
                this.field_22534.setScreen(new StatsScreen(this, this.field_22534.field_3805.method_6844()));
                break;
            case 7:
                this.field_22534.setScreen(new OpenToLanScreen(this));
        }
    }

    @Override
    public void method_21936() {
        super.method_21936();
        this.ticks++;
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("menu.game"), this.field_22535 / 2, 40, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

