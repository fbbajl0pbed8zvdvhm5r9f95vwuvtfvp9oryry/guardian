package net.minecraft.client;

import java.util.ArrayList;
import java.util.TreeMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
class class_381 extends ListWidget {
    private ArrayList field_1209;
    private TreeMap field_1210;

    public class_381(LanguageOptionsScreen var1) {
        super(var1.mc, var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.field_1208 = var1;
        this.field_1210 = Language.getInstance().method_634();
        this.field_1209 = new ArrayList();

        for (String var3 : this.field_1210.keySet()) {
            this.field_1209.add(var3);
        }
    }

    @Override
    protected int getEntryCount() {
        return this.field_1209.size();
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        Language.getInstance().method_631((String)this.field_1209.get(var1), false);
        this.field_1208.mc.textRenderer.setUnicode(Language.getInstance().method_638());
        LanguageOptionsScreen.method_1021(this.field_1208).language = (String)this.field_1209.get(var1);
        this.field_1208.textRenderer.setRightToLeft(Language.hasSpecialCharacters(LanguageOptionsScreen.method_1021(this.field_1208).language));
        LanguageOptionsScreen.method_1022(this.field_1208).message = Language.getInstance().translate("gui.done");
        LanguageOptionsScreen.method_1021(this.field_1208).save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((String)this.field_1209.get(var1)).equals(Language.getInstance().getCode());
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
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        this.field_1208.textRenderer.setRightToLeft(true);
        this.field_1208
            .drawCenteredString(
                this.field_1208.textRenderer, (String)this.field_1210.get(this.field_1209.get(var1)), this.field_1208.width / 2, var3 + 1, 16777215
            );
        this.field_1208.textRenderer.setRightToLeft(Language.hasSpecialCharacters(LanguageOptionsScreen.method_1021(this.field_1208).language));
    }
}

