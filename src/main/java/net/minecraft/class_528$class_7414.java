package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;

@Environment(EnvType.CLIENT)
public abstract class class_528$class_7414 extends AlwaysSelectedEntryListWidget.Entry<class_528$class_7414> implements AutoCloseable {
    public abstract boolean method_43465();

    @Override
    public void close() {
    }
}

