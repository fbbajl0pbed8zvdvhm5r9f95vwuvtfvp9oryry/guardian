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
    public void method_21936() {
        this.searchField.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96 + 12, I18n.translate("selectWorld.renameButton")));
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.cancel")));
        LevelStorageAccess var1 = this.field_22534.getCurrentSave();
        LevelProperties var2 = var1.getLevelProperties(this.levelName);
        String var3 = var2.getLevelName();
        this.searchField = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 60, 200, 20);
        this.searchField.setFocused(true);
        this.searchField.setText(var3);
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.field_22534.setScreen(this.parent);
            } else if (var1.id == 0) {
                LevelStorageAccess var2 = this.field_22534.getCurrentSave();
                var2.renameLevel(this.levelName, this.searchField.getText().trim());
                this.field_22534.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.searchField.keyPressed(var1, var2);
        ((ButtonWidget)this.field_22537.get(0)).field_22511 = this.searchField.getText().trim().length() > 0;
        if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.searchField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("selectWorld.renameTitle"), this.field_22535 / 2, 20, 16777215);
        this.method_21884(this.field_22540, I18n.translate("selectWorld.enterName"), this.field_22535 / 2 - 100, 47, 10526880);
        this.searchField.render();
        super.method_21925(var1, var2, var3);
    }
}

