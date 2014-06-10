package net.minecraft.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.class_868;

@Environment(EnvType.CLIENT)
class class_1817 extends ListWidget {
    private final List field_7796;

    public class_1817(StatsScreen var1) {
        super(StatsScreen.method_6764(var1), var1.width, var1.height, 32, var1.height - 64, StatsScreen.method_6765(var1).fontHeight * 4);
        this.field_7795 = var1;
        this.field_7796 = new ArrayList();
        this.setRenderSelection(false);

        for (class_868 var3 : EntityType.field_3267.values()) {
            if (StatsScreen.method_1106(var1).getStatLevel(var3.field_9082) > 0 || StatsScreen.method_1106(var1).getStatLevel(var3.field_9083) > 0) {
                this.field_7796.add(var3);
            }
        }
    }

    @Override
    protected int getEntryCount() {
        return this.field_7796.size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * StatsScreen.method_6766(this.field_7795).fontHeight * 4;
    }

    @Override
    protected void renderBackground() {
        this.field_7795.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        class_868 var8 = (class_868)this.field_7796.get(var1);
        String var9 = I18n.translate("entity." + EntityType.getEntityName(var8.field_3273) + ".name");
        int var10 = StatsScreen.method_1106(this.field_7795).getStatLevel(var8.field_9082);
        int var11 = StatsScreen.method_1106(this.field_7795).getStatLevel(var8.field_9083);
        String var12 = I18n.translate("stat.entityKills", var10, var9);
        String var13 = I18n.translate("stat.entityKilledBy", var9, var11);
        if (var10 == 0) {
            var12 = I18n.translate("stat.entityKills.none", var9);
        }

        if (var11 == 0) {
            var13 = I18n.translate("stat.entityKilledBy.none", var9);
        }

        this.field_7795.drawWithShadow(StatsScreen.method_6767(this.field_7795), var9, var2 + 2 - 10, var3 + 1, 16777215);
        this.field_7795
            .drawWithShadow(
                StatsScreen.method_6768(this.field_7795),
                var12,
                var2 + 2,
                var3 + 1 + StatsScreen.method_6769(this.field_7795).fontHeight,
                var10 == 0 ? 6316128 : 9474192
            );
        this.field_7795
            .drawWithShadow(
                StatsScreen.method_6770(this.field_7795),
                var13,
                var2 + 2,
                var3 + 1 + StatsScreen.method_6771(this.field_7795).fontHeight * 2,
                var11 == 0 ? 6316128 : 9474192
            );
    }
}

