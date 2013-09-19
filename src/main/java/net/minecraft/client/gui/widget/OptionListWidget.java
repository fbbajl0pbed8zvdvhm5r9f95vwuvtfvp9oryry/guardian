package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions__Option;

@Environment(EnvType.CLIENT)
public class OptionListWidget extends EntryListWidget {
    private final List entries = Lists.newArrayList();

    public OptionListWidget(Minecraft var1, int var2, int var3, int var4, int var5, int var6, GameOptions__Option... var7) {
        super(var1, var2, var3, var4, var5, var6);
        this.centerAlongY = false;

        for (byte var8 = 0; var8 < var7.length; var8 += 2) {
            GameOptions__Option var9 = var7[var8];
            GameOptions__Option var10 = var8 < var7.length - 1 ? var7[var8 + 1] : null;
            ButtonWidget var11 = this.createWidget(var1, var2 / 2 - 155, 0, var9);
            ButtonWidget var12 = this.createWidget(var1, var2 / 2 - 155 + 160, 0, var10);
            this.entries.add(new OptionListWidget__Entry(var11, var12));
        }
    }

    private ButtonWidget createWidget(Minecraft var1, int var2, int var3, GameOptions__Option var4) {
        if (var4 == null) {
            return null;
        }

        int var5 = var4.getId();
        return var4.isFloat() ? new OptionSliderWidget(var5, var2, var3, var4) : new OptionButtonWidget(var5, var2, var3, var4, var1.options.getAsString(var4));
    }

    public OptionListWidget__Entry getEntry(int var1) {
        return (OptionListWidget__Entry)this.entries.get(var1);
    }

    @Override
    protected int size() {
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

