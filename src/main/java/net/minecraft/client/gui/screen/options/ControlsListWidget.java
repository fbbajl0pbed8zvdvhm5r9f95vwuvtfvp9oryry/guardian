package net.minecraft.client.gui.screen.options;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class ControlsListWidget extends EntryListWidget {
    private final ControlsOptionsScreen parent;
    private final Minecraft minecraft;
    private final EntryListWidget__Entry[] entries;
    private int maxKeyNameLength = 0;

    public ControlsListWidget(ControlsOptionsScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 63, var1.height - 32, 20);
        this.parent = var1;
        this.minecraft = var2;
        KeyBinding[] var3 = ArrayUtils.clone(var2.options.keyBindings);
        this.entries = new EntryListWidget__Entry[var3.length + KeyBinding.getCategories().size()];
        Arrays.sort(var3);
        int var4 = 0;
        String var5 = null;

        for (KeyBinding var9 : var3) {
            String var10 = var9.getCategory();
            if (!var10.equals(var5)) {
                var5 = var10;
                this.entries[var4++] = new ControlsListWidget__CategoryEntry(this, var10);
            }

            int var11 = var2.textRenderer.getWidth(I18n.translate(var9.getName()));
            if (var11 > this.maxKeyNameLength) {
                this.maxKeyNameLength = var11;
            }

            this.entries[var4++] = new ControlsListWidget__KeyBindingEntry(this, var9, null);
        }
    }

    @Override
    protected int size() {
        return this.entries.length;
    }

    @Override
    public EntryListWidget__Entry getEntry(int var1) {
        return this.entries[var1];
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 32;
    }
}

