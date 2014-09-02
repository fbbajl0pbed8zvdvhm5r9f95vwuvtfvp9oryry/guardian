package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.class_868;

@Environment(EnvType.CLIENT)
class class_1817 extends ListWidget {
    private final List field_7796;

    public class_1817(StatsScreen var1, MinecraftClient var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 64, StatsScreen.method_9598(var1).fontHeight * 4);
        this.field_7795 = var1;
        this.field_7796 = Lists.newArrayList();
        this.setRenderSelection(false);

        for (class_868 var4 : EntityType.SPAWN_EGGS.values()) {
            if (StatsScreen.method_1106(var1).getStatLevel(var4.field_9082) > 0 || StatsScreen.method_1106(var1).getStatLevel(var4.field_9083) > 0) {
                this.field_7796.add(var4);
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
        return this.getEntryCount() * StatsScreen.method_1119(this.field_7795).fontHeight * 4;
    }

    @Override
    protected void renderBackground() {
        this.field_7795.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        class_868 var7 = (class_868)this.field_7796.get(var1);
        String var8 = I18n.translate("entity." + EntityType.getEntityName(var7.field_3273) + ".name");
        int var9 = StatsScreen.method_1106(this.field_7795).getStatLevel(var7.field_9082);
        int var10 = StatsScreen.method_1106(this.field_7795).getStatLevel(var7.field_9083);
        String var11 = I18n.translate("stat.entityKills", var9, var8);
        String var12 = I18n.translate("stat.entityKilledBy", var8, var10);
        if (var9 == 0) {
            var11 = I18n.translate("stat.entityKills.none", var8);
        }

        if (var10 == 0) {
            var12 = I18n.translate("stat.entityKilledBy.none", var8);
        }

        this.field_7795.drawWithShadow(StatsScreen.method_9599(this.field_7795), var8, var2 + 2 - 10, var3 + 1, 16777215);
        this.field_7795
            .drawWithShadow(
                StatsScreen.method_6768(this.field_7795),
                var11,
                var2 + 2,
                var3 + 1 + StatsScreen.method_6765(this.field_7795).fontHeight,
                var9 == 0 ? 6316128 : 9474192
            );
        this.field_7795
            .drawWithShadow(
                StatsScreen.method_6766(this.field_7795),
                var12,
                var2 + 2,
                var3 + 1 + StatsScreen.method_6767(this.field_7795).fontHeight * 2,
                var10 == 0 ? 6316128 : 9474192
            );
    }
}

