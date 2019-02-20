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
    private final Predicate<GameOptions> f_55346398;
    private final BiConsumer<GameOptions, Boolean> f_42704037;

    public BooleanOption(String string, Predicate<GameOptions> predicate, BiConsumer<GameOptions, Boolean> biConsumer) {
        super(string);
        this.f_55346398 = predicate;
        this.f_42704037 = biConsumer;
    }

    public void m_66195980(GameOptions gameOptions, String string) {
        this.m_31755908(gameOptions, "true".equals(string));
    }

    public void m_79837481(GameOptions gameOptions) {
        this.m_31755908(gameOptions, !this.m_23193452(gameOptions));
        gameOptions.save();
    }

    private void m_31755908(GameOptions gameOptions, boolean bl) {
        this.f_42704037.accept(gameOptions, bl);
    }

    public boolean m_23193452(GameOptions gameOptions) {
        return this.f_55346398.test(gameOptions);
    }

    @Override
    public ButtonWidget createButton(final GameOptions gameOptions, int i, int j, int k) {
        return new OptionButtonWidget(i, j, k, 20, this, this.m_71416015(gameOptions)) {
            @Override
            public void click(double d, double e) {
                BooleanOption.this.m_79837481(gameOptions);
                this.setMessage(BooleanOption.this.m_71416015(gameOptions));
            }
        };
    }

    public String m_71416015(GameOptions gameOptions) {
        return this.getDisplayPrefix() + I18n.translate(this.m_23193452(gameOptions) ? "options.on" : "options.off");
    }
}

