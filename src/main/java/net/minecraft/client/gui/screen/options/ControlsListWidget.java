package net.minecraft.client.gui.screen.options;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.class_1821;
import net.minecraft.client.class_1822;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class ControlsListWidget extends EntryListWidget {
    private final ControlsOptionsScreen parent;
    private final MinecraftClient mc;
    private final class_1803[] field_7800;
    private int maxKeyNameLength = 0;

    public ControlsListWidget(ControlsOptionsScreen var1, MinecraftClient var2) {
        super(var2, var1.field_22535, var1.field_22536, 63, var1.field_22536 - 32, 20);
        this.parent = var1;
        this.mc = var2;
        KeyBinding[] var3 = ArrayUtils.clone(var2.options.allKeys);
        this.field_7800 = new class_1803[var3.length + KeyBinding.getCategories().size()];
        Arrays.sort(var3);
        int var4 = 0;
        String var5 = null;

        for (KeyBinding var9 : var3) {
            String var10 = var9.getCategory();
            if (!var10.equals(var5)) {
                var5 = var10;
                this.field_7800[var4++] = new class_1821(this, var10);
            }

            int var11 = var2.textRenderer.getStringWidth(I18n.translate(var9.getTranslationKey()));
            if (var11 > this.maxKeyNameLength) {
                this.maxKeyNameLength = var11;
            }

            this.field_7800[var4++] = new class_1822(this, var9, null);
        }
    }

    @Override
    protected int method_21905() {
        return this.field_7800.length;
    }

    @Override
    public class_1803 method_6697(int var1) {
        return this.field_7800[var1];
    }

    @Override
    protected int method_21912() {
        return super.method_21912() + 15;
    }

    @Override
    public int method_21909() {
        return super.method_21909() + 32;
    }
}

