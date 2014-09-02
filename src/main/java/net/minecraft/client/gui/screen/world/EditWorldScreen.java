package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.LevelStorageAccess;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class EditWorldScreen extends Screen {
    private Screen parent;
    private TextFieldWidget searchField;
    private final String levelName;

    public EditWorldScreen(Screen var1, String var2) {
        this.parent = var1;
        this.levelName = var2;
    }

    @Override
    public void tick() {
        this.searchField.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.translate("selectWorld.renameButton")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.cancel")));
        LevelStorageAccess var1 = this.client.getCurrentSave();
        LevelProperties var2 = var1.getLevelProperties(this.levelName);
        String var3 = var2.getLevelName();
        this.searchField = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.searchField.setFocused(true);
        this.searchField.setText(var3);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.client.setScreen(this.parent);
            } else if (var1.id == 0) {
                LevelStorageAccess var2 = this.client.getCurrentSave();
                var2.renameLevel(this.levelName, this.searchField.getText().trim());
                this.client.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.searchField.keyPressed(var1, var2);
        ((ButtonWidget)this.buttons.get(0)).active = this.searchField.getText().trim().length() > 0;
        if (var2 == 28 || var2 == 156) {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.searchField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("selectWorld.renameTitle"), this.width / 2, 20, 16777215);
        this.drawWithShadow(this.textRenderer, I18n.translate("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
        this.searchField.render();
        super.render(var1, var2, var3);
    }
}

