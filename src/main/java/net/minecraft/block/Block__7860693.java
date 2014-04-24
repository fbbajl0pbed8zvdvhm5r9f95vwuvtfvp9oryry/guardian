package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.AbstractBlockState;
import net.minecraft.block.state.property.Property;

@Environment(EnvType.CLIENT)
class Block__7860693 extends AbstractBlockState {
    Block__7860693(Block var1) {
        this.f_5658109 = var1;
    }

    @Override
    public Collection properties() {
        return Collections.emptyList();
    }

    @Override
    public Object get(Property var1) {
        throw new IllegalArgumentException("Cannot get property " + var1 + " as it does not exist!");
    }

    @Override
    public Map values() {
        return Maps.newHashMap();
    }

    @Override
    public Block getBlock() {
        return this.f_5658109;
    }
}

