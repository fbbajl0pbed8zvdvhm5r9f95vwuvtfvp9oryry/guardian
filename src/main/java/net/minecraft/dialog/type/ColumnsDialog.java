package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;

public interface ColumnsDialog extends Dialog {
    @Override
    MapCodec<? extends ColumnsDialog> getCodec();

    int columns();
}

