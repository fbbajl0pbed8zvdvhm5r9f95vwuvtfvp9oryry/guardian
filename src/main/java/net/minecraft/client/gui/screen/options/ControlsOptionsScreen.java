package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ControlsOptionsScreen extends Screen {
    private static final GameOptions__Option[] OPTIONS = new GameOptions__Option[]{
        GameOptions__Option.INVERT_MOUSE, GameOptions__Option.SENSITIVITY, GameOptions__Option.TOUCHSCREEN
    };
    private Screen parent;
    protected String title = "Controls";
    private GameOptions options;
    public KeyBinding selectedKeyBinding = null;
    public long time;
    private ControlsListWidget controlsList;
    private ButtonWidget resetAllButton;

    public ControlsOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        this.controlsList = new ControlsListWidget(this, this.minecraft);
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 155, this.height - 29, 150, 20, I18n.translate("gui.done")));
        this.buttons
            .add(this.resetAllButton = new ButtonWidget(201, this.width / 2 - 155 + 160, this.height - 29, 150, 20, I18n.translate("controls.resetAll")));
        this.title = I18n.translate("controls.title");
        int var1 = 0;

        for (GameOptions__Option var5 : OPTIONS) {
            if (var5.isFloat()) {
                this.buttons.add(new OptionSliderWidget(var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, 18 + 24 * (var1 >> 1), var5));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, 18 + 24 * (var1 >> 1), var5, this.options.getAsString(var5))
                    );
            }

            var1++;
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.controlsList.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 200) {
            this.minecraft.openScreen(this.parent);
        } else if (var1.id == 201) {
            for (KeyBinding var5 : this.minecraft.options.keyBindings) {
                var5.setKeyCode(var5.getDefaultKeyCode());
            }

            KeyBinding.resetMapping();
        } else if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
            this.options.set(((OptionButtonWidget)var1).getOption(), 1);
            var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        if (this.selectedKeyBinding != null) {
            this.options.setKeyCode(this.selectedKeyBinding, -100 + var3);
            this.selectedKeyBinding = null;
            KeyBinding.resetMapping();
        } else if (var3 != 0 || !this.controlsList.mouseClicked(var1, var2, var3)) {
            super.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        if (var3 != 0 || !this.controlsList.mouseReleased(var1, var2, var3)) {
            super.mouseReleased(var1, var2, var3);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.selectedKeyBinding != null) {
            if (var2 == 1) {
                this.options.setKeyCode(this.selectedKeyBinding, 0);
            } else if (var2 != 0) {
                this.options.setKeyCode(this.selectedKeyBinding, var2);
            } else if (var1 > 0) {
                this.options.setKeyCode(this.selectedKeyBinding, var1 + 256);
            }

            this.selectedKeyBinding = null;
            this.time = Minecraft.getTime();
            KeyBinding.resetMapping();
        } else {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.controlsList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        boolean var4 = true;

        for (KeyBinding var8 : this.options.keyBindings) {
            if (var8.getKeyCode() != var8.getDefaultKeyCode()) {
                var4 = false;
                break;
            }
        }

        this.resetAllButton.active = !var4;
        super.render(var1, var2, var3);
    }
}

