package net.minecraft.client.gui.screens.controls;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Option;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MouseSettingsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class ControlsScreen extends Screen {
    private static final Option[] OPTIONS;
    private final Screen lastScreen;
    private final Options options;
    public KeyMapping selectedKey;
    public long lastKeySelection;
    private ControlList controlList;
    private Button resetButton;

    public ControlsScreen(Screen screen, Options options) {
        super(new TranslatableComponent("controls.title", new Object[0]));
        this.lastScreen = screen;
        this.options = options;
    }

    protected void init() {
        this.addButton(new Button(this.width / 2 - 155, 18, 150, 20, I18n.get("options.mouse_settings"), (button) -> {
            this.minecraft.setScreen(new MouseSettingsScreen(this));
        }));
        this.addButton(Option.AUTO_JUMP.createButton(this.minecraft.options, this.width / 2 - 155 + 160, 18, 150));
        this.controlList = new ControlList(this, this.minecraft);
        this.children.add(this.controlList);
        this.resetButton = (Button)this.addButton(new Button(this.width / 2 - 155, this.height - 29, 150, 20, I18n.get("controls.resetAll"), (button) -> {
            KeyMapping[] var2 = this.minecraft.options.keyMappings;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                KeyMapping keyMapping = var2[var4];
                keyMapping.setKey(keyMapping.getDefaultKey());
            }

            KeyMapping.resetMapping();
        }));
        this.addButton(new Button(this.width / 2 - 155 + 160, this.height - 29, 150, 20, I18n.get("gui.done"), (button) -> {
            this.minecraft.setScreen(this.lastScreen);
        }));
    }

    public boolean mouseClicked(double d, double e, int i) {
        if (this.selectedKey != null) {
            this.options.setKey(this.selectedKey, InputConstants.Type.MOUSE.getOrCreate(i));
            this.selectedKey = null;
            KeyMapping.resetMapping();
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    public boolean keyPressed(int i, int j, int k) {
        if (this.selectedKey != null) {
            if (i == 256) {
                this.options.setKey(this.selectedKey, InputConstants.UNKNOWN);
            } else {
                this.options.setKey(this.selectedKey, InputConstants.getKey(i, j));
            }

            this.selectedKey = null;
            this.lastKeySelection = Util.getMillis();
            KeyMapping.resetMapping();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    public void render(int i, int j, float f) {
        this.renderBackground();
        this.controlList.render(i, j, f);
        this.drawCenteredString(this.font, this.title.getColoredString(), this.width / 2, 8, 16777215);
        boolean bl = false;
        KeyMapping[] var5 = this.options.keyMappings;
        int var6 = var5.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            KeyMapping keyMapping = var5[var7];
            if (!keyMapping.isDefault()) {
                bl = true;
                break;
            }
        }

        this.resetButton.active = bl;
        super.render(i, j, f);
    }

    static {
        OPTIONS = new Option[]{Option.INVERT_MOUSE, Option.SENSITIVITY, Option.TOUCHSCREEN, Option.AUTO_JUMP};
    }
}

