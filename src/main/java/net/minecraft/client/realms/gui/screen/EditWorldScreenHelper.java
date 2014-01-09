package net.minecraft.client.realms.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class EditWorldScreenHelper {
    private final int width;
    private final int height;
    private final int x;
    private final int y;
    List buttonList = Lists.newArrayList();
    String[] difficultyNameTranslations;
    String[] gamemodeNameTranslations;
    String[][] gamemodeDescriptionTranslations;
    int difficulty;
    int gameMode;

    public EditWorldScreenHelper(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.width = var1;
        this.height = var2;
        this.x = var3;
        this.y = var4;
        this.difficulty = var5;
        this.gameMode = var6;
        this.createButtons();
    }

    private void createButtons() {
        this.populateTranslationArrays();
        this.buttonList.add(new ButtonWidget(5005, this.x, this.y + 1, 212, 20, this.getTranslatedDifficulty()));
        this.buttonList.add(new ButtonWidget(5006, this.x, this.y + 25, 212, 20, this.getTranslatedGameMode()));
    }

    private void populateTranslationArrays() {
        this.difficultyNameTranslations = new String[]{
            I18n.translate("options.difficulty.peaceful"),
            I18n.translate("options.difficulty.easy"),
            I18n.translate("options.difficulty.normal"),
            I18n.translate("options.difficulty.hard")
        };
        this.gamemodeNameTranslations = new String[]{
            I18n.translate("selectWorld.gameMode.survival"), I18n.translate("selectWorld.gameMode.creative"), I18n.translate("selectWorld.gameMode.adventure")
        };
        this.gamemodeDescriptionTranslations = new String[][]{
            {I18n.translate("selectWorld.gameMode.survival.line1"), I18n.translate("selectWorld.gameMode.survival.line2")},
            {I18n.translate("selectWorld.gameMode.creative.line1"), I18n.translate("selectWorld.gameMode.creative.line2")},
            {I18n.translate("selectWorld.gameMode.adventure.line1"), I18n.translate("selectWorld.gameMode.adventure.line2")}
        };
    }

    private String getTranslatedDifficulty() {
        String var1 = I18n.translate("options.difficulty");
        return var1 + ": " + this.difficultyNameTranslations[this.difficulty];
    }

    private String getTranslatedGameMode() {
        String var1 = I18n.translate("selectWorld.gameMode");
        return var1 + ": " + this.gamemodeNameTranslations[this.gameMode];
    }

    void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 5005) {
                this.difficulty = (this.difficulty + 1) % this.difficultyNameTranslations.length;
                var1.message = this.getTranslatedDifficulty();
            } else if (var1.id == 5006) {
                this.gameMode = (this.gameMode + 1) % this.gamemodeNameTranslations.length;
                var1.message = this.getTranslatedGameMode();
            }
        }
    }

    public void drawGamemodeDescription(Screen var1, TextRenderer var2) {
        var1.drawString(var2, this.gamemodeDescriptionTranslations[this.gameMode][0], this.x, this.y + 50, 10526880);
        var1.drawString(var2, this.gamemodeDescriptionTranslations[this.gameMode][1], this.x, this.y + 60, 10526880);
    }
}

