package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class C_01279039 extends Screen {
    private final Screen f_64431677;
    private OptionListWidget f_02686120;
    private static final Option[] f_48967957 = new Option[]{
        Option.SENSITIVITY, Option.INVERT_MOUSE, Option.MOUSE_WHEEL_SENSITIVITY, Option.DISCRETE_MOUSE_SCROLL, Option.TOUCHSCREEN
    };

    public C_01279039(Screen screen) {
        super(new TranslatableText("options.mouse_settings.title"));
        this.f_64431677 = screen;
    }

    @Override
    protected void init() {
        this.f_02686120 = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25);
        if (InputConstants.m_62022325()) {
            this.f_02686120.m_91865538(Stream.concat(Arrays.stream(f_48967957), Stream.of(Option.RAW_MOUSE_INPUT)).toArray(Option[]::new));
        } else {
            this.f_02686120.m_91865538(f_48967957);
        }

        this.children.add(this.f_02686120);
        this.addButton(new C_01559903(this.width / 2 - 100, this.height - 27, 200, 20, I18n.translate("gui.done"), c_01559903 -> {
            this.minecraft.options.save();
            this.minecraft.openScreen(this.f_64431677);
        }));
    }

    @Override
    public void removed() {
        this.minecraft.options.save();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_02686120.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 5, 16777215);
        super.render(i, j, f);
    }
}

