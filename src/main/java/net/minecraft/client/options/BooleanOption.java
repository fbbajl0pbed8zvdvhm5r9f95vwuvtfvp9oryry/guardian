package net.minecraft.client.options;

import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class BooleanOption extends Option {
    private final Predicate<GameOptions> f_1256122;
    private final BiConsumer<GameOptions, Boolean> f_4083605;

    public BooleanOption(String string, Predicate<GameOptions> predicate, BiConsumer<GameOptions, Boolean> biConsumer) {
        super(string);
        this.f_1256122 = predicate;
        this.f_4083605 = biConsumer;
    }

    public void m_8149437(GameOptions gameOptions, String string) {
        this.m_4090802(gameOptions, "true".equals(string));
    }

    public void m_4316885(GameOptions gameOptions) {
        this.m_4090802(gameOptions, !this.m_6072350(gameOptions));
        gameOptions.save();
    }

    private void m_4090802(GameOptions gameOptions, boolean bl) {
        this.f_4083605.accept(gameOptions, bl);
    }

    public boolean m_6072350(GameOptions gameOptions) {
        return this.f_1256122.test(gameOptions);
    }

    @Override
    public ButtonWidget createButton(final GameOptions gameOptions, int i, int j, int k) {
        return new OptionButtonWidget(i, j, k, 20, this, this.m_1698520(gameOptions)) {
            @Override
            public void click(double d, double e) {
                BooleanOption.this.m_4316885(gameOptions);
                this.setMessage(BooleanOption.this.m_1698520(gameOptions));
            }
        };
    }

    public String m_1698520(GameOptions gameOptions) {
        return this.getDisplayPrefix() + I18n.translate(this.m_6072350(gameOptions) ? "options.on" : "options.off");
    }
}

