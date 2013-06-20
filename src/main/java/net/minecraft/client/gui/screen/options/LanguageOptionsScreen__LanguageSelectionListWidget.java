package net.minecraft.client.gui.screen.options;

import java.util.ArrayList;
import java.util.TreeMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
class LanguageOptionsScreen__LanguageSelectionListWidget extends ListWidget {
    private ArrayList languageCodes;
    private TreeMap languages;

    public LanguageOptionsScreen__LanguageSelectionListWidget(LanguageOptionsScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.f_29342237 = var1;
        this.languages = Language.getInstance().getLanguageNames();
        this.languageCodes = new ArrayList();

        for (String var3 : this.languages.keySet()) {
            this.languageCodes.add(var3);
        }
    }

    @Override
    protected int size() {
        return this.languageCodes.size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
        Language.getInstance().loadLanguage((String)this.languageCodes.get(var1), false);
        this.f_29342237.minecraft.textRenderer.setUnicode(Language.getInstance().isUnicode());
        LanguageOptionsScreen.m_37254811(this.f_29342237).language = (String)this.languageCodes.get(var1);
        this.f_29342237.textRenderer.setBidirectional(Language.isRightToLeft(LanguageOptionsScreen.m_37254811(this.f_29342237).language));
        LanguageOptionsScreen.m_28472367(this.f_29342237).message = I18n.translate("gui.done");
        LanguageOptionsScreen.m_37254811(this.f_29342237).save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((String)this.languageCodes.get(var1)).equals(Language.getInstance().getCurrentCode());
    }

    @Override
    protected int getHeight() {
        return this.size() * 18;
    }

    @Override
    protected void renderBackground() {
        this.f_29342237.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        this.f_29342237.textRenderer.setBidirectional(true);
        this.f_29342237
            .drawCenteredString(
                this.f_29342237.textRenderer, (String)this.languages.get(this.languageCodes.get(var1)), this.f_29342237.width / 2, var3 + 1, 16777215
            );
        this.f_29342237.textRenderer.setBidirectional(Language.isRightToLeft(LanguageOptionsScreen.m_37254811(this.f_29342237).language));
    }
}

