package net.minecraft.client.gui.screen.options;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DoubleOptionSliderWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Utils;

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
    protected void init() {
        this.controlsList = new ControlsListWidget(this, this.minecraft);
        this.children.add(this.controlsList);
        this.setFocused(this.controlsList);
        this.addButton(new ButtonWidget(200, this.width / 2 - 155 + 160, this.height - 29, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                ControlsOptionsScreen.this.minecraft.openScreen(ControlsOptionsScreen.this.parent);
            }
        });
        this.resetAllButton = this.addButton(new ButtonWidget(201, this.width / 2 - 155, this.height - 29, 150, 20, I18n.translate("controls.resetAll")) {
            @Override
            public void click(double d, double e) {
                for (KeyBinding keyBinding : ControlsOptionsScreen.this.minecraft.options.keyBindings) {
                    keyBinding.setKey(keyBinding.getDefaultKey());
                }

                KeyBinding.resetMapping();
            }
        });
        this.title = I18n.translate("controls.title");
        int i = 0;

        for (GameOptions.Option option : OPTIONS) {
            if (option.isFloat()) {
                this.addButton(new DoubleOptionSliderWidget(this.minecraft, option.getId(), this.width / 2 - 155 + i % 2 * 160, 18 + 24 * (i >> 1), option));
            } else {
                this.addButton(
                    new OptionButtonWidget(option.getId(), this.width / 2 - 155 + i % 2 * 160, 18 + 24 * (i >> 1), option, this.options.getAsString(option)) {
                        @Override
                        public void click(double d, double e) {
                            ControlsOptionsScreen.this.options.set(this.getOption(), 1);
                            this.setMessage(ControlsOptionsScreen.this.options.getAsString(GameOptions.Option.byId(this.id)));
                        }
                    }
                );
            }

            i++;
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.selectedKeyBinding != null) {
            this.options.setKeyCode(this.selectedKeyBinding, InputConstants.Type.MOUSE.getOrCreate(i));
            this.selectedKeyBinding = null;
            KeyBinding.resetMapping();
            return true;
        } else if (i == 0 && this.controlsList.mouseClicked(d, e, i)) {
            this.setDragging(true);
            this.setFocused(this.controlsList);
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (i == 0 && this.controlsList.mouseReleased(d, e, i)) {
            this.setDragging(false);
            return true;
        } else {
            return super.mouseReleased(d, e, i);
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.selectedKeyBinding != null) {
            if (i == 256) {
                this.options.setKeyCode(this.selectedKeyBinding, InputConstants.UNKNOWN);
            } else {
                this.options.setKeyCode(this.selectedKeyBinding, InputConstants.getKey(i, j));
            }

            this.selectedKeyBinding = null;
            this.time = Utils.getTimeMillis();
            KeyBinding.resetMapping();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.controlsList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        boolean bl = false;

        for (KeyBinding keyBinding : this.options.keyBindings) {
            if (!keyBinding.isDefault()) {
                bl = true;
                break;
            }
        }

        this.resetAllButton.active = bl;
        super.render(i, j, f);
    }
}

