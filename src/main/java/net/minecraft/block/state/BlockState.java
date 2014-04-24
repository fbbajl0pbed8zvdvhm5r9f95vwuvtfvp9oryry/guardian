package net.minecraft.block.state;

import java.util.Collection;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public interface BlockState {
    @Environment(EnvType.CLIENT)
    Collection properties();

    Object get(Property property);

    Map values();

    Block getBlock();
}

