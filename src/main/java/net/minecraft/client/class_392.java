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
    protected void method_1057(int var1, boolean var2) {
        SelectWorldScreen.method_1074(this.field_1275, var1);
        boolean var3 = SelectWorldScreen.method_1075(this.field_1275) >= 0 && SelectWorldScreen.method_1075(this.field_1275) < this.getEntryCount();
        SelectWorldScreen.method_1076(this.field_1275).active = var3;
        SelectWorldScreen.method_1078(this.field_1275).active = var3;
        SelectWorldScreen.method_1080(this.field_1275).active = var3;
        SelectWorldScreen.method_4260(this.field_1275).active = var3;
        if (var2 && var3) {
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
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        LevelSummary var6 = (LevelSummary)SelectWorldScreen.method_1073(this.field_1275).get(var1);
        String var7 = var6.getDisplayName();
        if (var7 == null || MathHelper.isEmpty(var7)) {
            var7 = SelectWorldScreen.method_1081(this.field_1275) + " " + (var1 + 1);
        }

        String var8 = var6.getFileName();
        var8 = var8 + " (" + SelectWorldScreen.method_1083(this.field_1275).format(new Date(var6.getLastPlayed()));
        var8 = var8 + ")";
        String var9 = "";
        if (var6.requiresConversion()) {
            var9 = SelectWorldScreen.method_1085(this.field_1275) + " " + var9;
        } else {
            var9 = SelectWorldScreen.method_1086(this.field_1275)[var6.method_261().getGameModeId()];
            if (var6.isHardcore()) {
                var9 = Formatting.DARK_RED + I18n.method_5933("gameMode.hardcore") + Formatting.RESET;
            }

            if (var6.cheatsEnabled()) {
                var9 = var9 + ", " + I18n.method_5933("selectWorld.cheats");
            }
        }

        this.field_1275.drawWithShadow(this.field_1275.textRenderer, var7, var2 + 2, var3 + 1, 16777215);
        this.field_1275.drawWithShadow(this.field_1275.textRenderer, var8, var2 + 2, var3 + 12, 8421504);
        this.field_1275.drawWithShadow(this.field_1275.textRenderer, var9, var2 + 2, var3 + 12 + 10, 8421504);
    }
}

