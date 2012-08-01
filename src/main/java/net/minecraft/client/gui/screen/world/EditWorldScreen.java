package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Language;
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
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("selectWorld.renameButton")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        LevelStorageAccess var2 = this.mc.getCurrentSave();
        LevelProperties var3 = var2.getLevelProperties(this.levelName);
        String var4 = var3.getLevelName();
        this.searchField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.searchField.setFocused(true);
        this.searchField.setText(var4);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.mc.openScreen(this.parent);
            } else if (var1.id == 0) {
                LevelStorageAccess var2 = this.mc.getCurrentSave();
                var2.renameLevel(this.levelName, this.searchField.getText().trim());
                this.mc.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.searchField.keyPressed(var1, var2);
        ((ButtonWidget)this.buttons.get(0)).active = this.searchField.getText().trim().length() > 0;
        if (var1 == '\r') {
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
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("selectWorld.renameTitle"), this.width / 2, this.height / 4 - 60 + 20, 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
        this.searchField.render();
        super.render(var1, var2, var3);
    }
}

