package net.minecraft.client;

import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.level.storage.LevelSummary;

@Environment(EnvType.CLIENT)
class class_392 extends ListWidget {
    public class_392(SelectWorldScreen var1) {
        super(var1.client, var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_1275 = var1;
    }

    @Override
    protected int getEntryCount() {
        return SelectWorldScreen.method_1073(this.field_1275).size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        SelectWorldScreen.method_1074(this.field_1275, var1);
        boolean var5 = SelectWorldScreen.method_1075(this.field_1275) >= 0 && SelectWorldScreen.method_1075(this.field_1275) < this.getEntryCount();
        SelectWorldScreen.method_1076(this.field_1275).active = var5;
        SelectWorldScreen.method_1078(this.field_1275).active = var5;
        SelectWorldScreen.method_1080(this.field_1275).active = var5;
        SelectWorldScreen.method_4260(this.field_1275).active = var5;
        if (var2 && var5) {
            this.field_1275.joinWorld(var1);
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == SelectWorldScreen.method_1075(this.field_1275);
    }

    @Override
    protected int getMaxPosition() {
        return SelectWorldScreen.method_1073(this.field_1275).size() * 36;
    }

    @Override
    protected void renderBackground() {
        this.field_1275.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        LevelSummary var8 = (LevelSummary)SelectWorldScreen.method_1073(this.field_1275).get(var1);
        String var9 = var8.getDisplayName();
        if (var9 == null || MathHelper.isEmpty(var9)) {
            var9 = SelectWorldScreen.method_1081(this.field_1275) + " " + (var1 + 1);
        }

        String var10 = var8.getFileName();
        var10 = var10 + " (" + SelectWorldScreen.method_1083(this.field_1275).format(new Date(var8.getLastPlayed()));
        var10 = var10 + ")";
        String var11 = "";
        if (var8.requiresConversion()) {
            var11 = SelectWorldScreen.method_1085(this.field_1275) + " " + var11;
        } else {
            var11 = SelectWorldScreen.method_1086(this.field_1275)[var8.method_261().getGameModeId()];
            if (var8.isHardcore()) {
                var11 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
            }

            if (var8.cheatsEnabled()) {
                var11 = var11 + ", " + I18n.translate("selectWorld.cheats");
            }
        }

        this.field_1275.drawWithShadow(this.field_1275.textRenderer, var9, var2 + 2, var3 + 1, 16777215);
        this.field_1275.drawWithShadow(this.field_1275.textRenderer, var10, var2 + 2, var3 + 12, 8421504);
        this.field_1275.drawWithShadow(this.field_1275.textRenderer, var11, var2 + 2, var3 + 12 + 10, 8421504);
    }
}

