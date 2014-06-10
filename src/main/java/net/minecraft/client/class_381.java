package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageDefinition;

@Environment(EnvType.CLIENT)
class class_381 extends ListWidget {
    private final List field_6294;
    private final Map field_6295;

    public class_381(LanguageOptionsScreen var1) {
        super(var1.client, var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.field_1208 = var1;
        this.field_6294 = Lists.newArrayList();
        this.field_6295 = Maps.newHashMap();

        for (LanguageDefinition var3 : LanguageOptionsScreen.method_5590(var1).getAllLanguages()) {
            this.field_6295.put(var3.getCode(), var3);
            this.field_6294.add(var3.getCode());
        }
    }

    @Override
    protected int getEntryCount() {
        return this.field_6294.size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        LanguageDefinition var5 = (LanguageDefinition)this.field_6295.get(this.field_6294.get(var1));
        LanguageOptionsScreen.method_5590(this.field_1208).setLanguage(var5);
        LanguageOptionsScreen.method_1021(this.field_1208).language = var5.getCode();
        this.field_1208.client.reloadResources();
        this.field_1208
            .textRenderer
            .setUnicode(
                LanguageOptionsScreen.method_5590(this.field_1208).forcesUnicodeFont() || LanguageOptionsScreen.method_1021(this.field_1208).forcesUnicodeFont
            );
        this.field_1208.textRenderer.setRightToLeft(LanguageOptionsScreen.method_5590(this.field_1208).isRightToLeft());
        LanguageOptionsScreen.method_1022(this.field_1208).message = I18n.translate("gui.done");
        LanguageOptionsScreen.method_6747(this.field_1208).message = LanguageOptionsScreen.method_1021(this.field_1208)
            .getStringOption(GameOption.FORCE_UNICODE_FONT);
        LanguageOptionsScreen.method_1021(this.field_1208).save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((String)this.field_6294.get(var1)).equals(LanguageOptionsScreen.method_5590(this.field_1208).getLanguage().getCode());
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 18;
    }

    @Override
    protected void renderBackground() {
        this.field_1208.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        this.field_1208.textRenderer.setRightToLeft(true);
        this.field_1208
            .drawCenteredString(
                this.field_1208.textRenderer,
                ((LanguageDefinition)this.field_6295.get(this.field_6294.get(var1))).toString(),
                this.width / 2,
                var3 + 1,
                16777215
            );
        this.field_1208.textRenderer.setRightToLeft(LanguageOptionsScreen.method_5590(this.field_1208).getLanguage().isRightToLeft());
    }
}

