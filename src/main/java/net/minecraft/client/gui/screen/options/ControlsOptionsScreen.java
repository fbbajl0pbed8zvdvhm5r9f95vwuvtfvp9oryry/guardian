package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ControlsOptionsScreen extends Screen {
    private static final GameOptions.Option[] OPTIONS = new GameOptions.Option[]{
        GameOptions.Option.INVERT_MOUSE, GameOptions.Option.SENSITIVITY, GameOptions.Option.TOUCHSCREEN, GameOptions.Option.AUTO_JUMP
    };
    private final Screen parent;
    protected String title = "Controls";
    private final GameOptions options;
    public KeyBinding selectedKeyBinding;
    public long time;
    private ControlsListWidget controlsList;
    private ButtonWidget resetAllButton;

    public ControlsOptionsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    public void init() {
        this.controlsList = new ControlsListWidget(this, this.minecraft);
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 155 + 160, this.height - 29, 150, 20, I18n.translate("gui.done")));
        this.resetAllButton = this.addButton(new ButtonWidget(201, this.width / 2 - 155, this.height - 29, 150, 20, I18n.translate("controls.resetAll")));
        this.title = I18n.translate("controls.title");
        int i = 0;

        for (GameOptions.Option option : OPTIONS) {
            if (option.isFloat()) {
                this.buttons.add(new OptionSliderWidget(option.getId(), this.width / 2 - 155 + i % 2 * 160, 18 + 24 * (i >> 1), option));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(option.getId(), this.width / 2 - 155 + i % 2 * 160, 18 + 24 * (i >> 1), option, this.options.getAsString(option))
                    );
            }

            i++;
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.controlsList.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 200) {
            this.minecraft.openScreen(this.parent);
        } else if (buttonWidget.id == 201) {
            for (KeyBinding keyBinding : this.minecraft.options.keyBindings) {
                keyBinding.setKeyCode(keyBinding.getDefaultKeyCode());
            }

            KeyBinding.resetMapping();
        } else if (buttonWidget.id < 100 && buttonWidget instanceof OptionButtonWidget) {
            this.options.set(((OptionButtonWidget)buttonWidget).getOption(), 1);
            buttonWidget.message = this.options.getAsString(GameOptions.Option.byId(buttonWidget.id));
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        if (this.selectedKeyBinding != null) {
            this.options.setKeyCode(this.selectedKeyBinding, -100 + k);
            this.selectedKeyBinding = null;
            KeyBinding.resetMapping();
        } else if (k != 0 || !this.controlsList.mouseClicked(i, j, k)) {
            super.mouseClicked(i, j, k);
        }
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        if (k != 0 || !this.controlsList.mouseReleased(i, j, k)) {
            super.mouseReleased(i, j, k);
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (this.selectedKeyBinding != null) {
            if (i == 1) {
                this.options.setKeyCode(this.selectedKeyBinding, 0);
            } else if (i != 0) {
                this.options.setKeyCode(this.selectedKeyBinding, i);
            } else if (c > 0) {
                this.options.setKeyCode(this.selectedKeyBinding, c + 256);
            }

            this.selectedKeyBinding = null;
            this.time = Minecraft.getTime();
            KeyBinding.resetMapping();
        } else {
            super.keyPressed(c, i);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.controlsList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        boolean bl = false;

        for (KeyBinding keyBinding : this.options.keyBindings) {
            if (keyBinding.getKeyCode() != keyBinding.getDefaultKeyCode()) {
                bl = true;
                break;
            }
        }

        this.resetAllButton.active = bl;
        super.render(i, j, f);
    }
}

