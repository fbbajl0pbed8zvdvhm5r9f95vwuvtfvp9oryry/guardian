package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class EditWorldScreen extends Screen {
    private Screen parent;
    private TextFieldWidget searchField;
    private final String worldName;

    public EditWorldScreen(Screen screen, String string) {
        this.parent = screen;
        this.worldName = string;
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
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        WorldData worldData = worldStorageSource.getData(this.worldName);
        String string = worldData.getName();
        this.searchField = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.searchField.setFocused(true);
        this.searchField.setText(string);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 1) {
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 0) {
                WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
                worldStorageSource.rename(this.worldName, this.searchField.getText().trim());
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        this.searchField.keyPressed(c, i);
        this.buttons.get(0).active = this.searchField.getText().trim().length() > 0;
        if (i == 28 || i == 156) {
            this.buttonClicked(this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.searchField.mouseClicked(i, j, k);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("selectWorld.renameTitle"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
        this.searchField.render();
        super.render(i, j, f);
    }
}

