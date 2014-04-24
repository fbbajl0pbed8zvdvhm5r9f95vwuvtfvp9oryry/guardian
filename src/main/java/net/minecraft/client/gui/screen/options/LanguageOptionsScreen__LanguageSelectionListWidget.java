package net.minecraft.client.gui.screen.options;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;

@Environment(EnvType.CLIENT)
class LanguageOptionsScreen__LanguageSelectionListWidget extends ListWidget {
    private final List languageCodes;
    private final Map languages;

    public LanguageOptionsScreen__LanguageSelectionListWidget(LanguageOptionsScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.f_5260448 = var1;
        this.languageCodes = Lists.newArrayList();
        this.languages = Maps.newHashMap();

        for (Language var4 : LanguageOptionsScreen.getLanguageManager(var1).getLanguages()) {
            this.languages.put(var4.getCode(), var4);
            this.languageCodes.add(var4.getCode());
        }
    }

    @Override
    protected int size() {
        return this.languageCodes.size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        Language var5 = (Language)this.languages.get(this.languageCodes.get(var1));
        LanguageOptionsScreen.getLanguageManager(this.f_5260448).setLanguage(var5);
        LanguageOptionsScreen.m_3452067(this.f_5260448).language = var5.getCode();
        this.minecraft.reloadResources();
        this.f_5260448
            .textRenderer
            .setUnicode(
                LanguageOptionsScreen.getLanguageManager(this.f_5260448).isUnicode() || LanguageOptionsScreen.m_3452067(this.f_5260448).forceUnicodeFont
            );
        this.f_5260448.textRenderer.setBidirectional(LanguageOptionsScreen.getLanguageManager(this.f_5260448).isBidirectional());
        LanguageOptionsScreen.m_6562712(this.f_5260448).message = I18n.translate("gui.done");
        LanguageOptionsScreen.getOptionButtonWidget(this.f_5260448).message = LanguageOptionsScreen.m_3452067(this.f_5260448)
            .getAsString(GameOptions__Option.FORCE_UNICODE_FONT);
        LanguageOptionsScreen.m_3452067(this.f_5260448).save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((String)this.languageCodes.get(var1)).equals(LanguageOptionsScreen.getLanguageManager(this.f_5260448).getLanguage().getCode());
    }

    @Override
    protected int getHeight() {
        return this.size() * 18;
    }

    @Override
    protected void renderBackground() {
        this.f_5260448.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        this.f_5260448.textRenderer.setBidirectional(true);
        this.f_5260448
            .drawCenteredString(
                this.f_5260448.textRenderer, ((Language)this.languages.get(this.languageCodes.get(var1))).toString(), this.width / 2, var3 + 1, 16777215
            );
        this.f_5260448.textRenderer.setBidirectional(LanguageOptionsScreen.getLanguageManager(this.f_5260448).getLanguage().isBidirectional());
    }
}

