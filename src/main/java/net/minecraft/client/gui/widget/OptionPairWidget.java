package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1805;
import net.minecraft.client.option.GameOption;

@Environment(EnvType.CLIENT)
public class OptionPairWidget extends EntryListWidget {
    private final List entries = Lists.newArrayList();

    public OptionPairWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6, GameOption... var7) {
        super(var1, var2, var3, var4, var5, var6);
        this.centerListVertically = false;

        for (byte var8 = 0; var8 < var7.length; var8 += 2) {
            GameOption var9 = var7[var8];
            GameOption var10 = var8 < var7.length - 1 ? var7[var8 + 1] : null;
            ButtonWidget var11 = this.method_6702(var1, var2 / 2 - 155, 0, var9);
            ButtonWidget var12 = this.method_6702(var1, var2 / 2 - 155 + 160, 0, var10);
            this.entries.add(new class_1805(var11, var12));
        }
    }

    private ButtonWidget method_6702(MinecraftClient var1, int var2, int var3, GameOption var4) {
        if (var4 == null) {
            return null;
        }

        int var5 = var4.method_882();
        return var4.method_879()
            ? new OptionSliderWidget(var5, var2, var3, var4)
            : new OptionButtonWidget(var5, var2, var3, var4, var1.options.getStringOption(var4));
    }

    public class_1805 method_6703(int var1) {
        return (class_1805)this.entries.get(var1);
    }

    @Override
    protected int getEntryCount() {
        return this.entries.size();
    }

    @Override
    public int getRowWidth() {
        return 400;
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 32;
    }
}

