package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;

@Environment(EnvType.CLIENT)
class Block__68420429 implements BlockState {
    Block__68420429(Block var1) {
        this.f_35858714 = var1;
    }

    @Override
    public Object get(Property var1) {
        throw new IllegalArgumentException("Cannot get property " + var1 + " as it does not exist!");
    }

    @Override
    public Map values() {
        return Maps.newHashMap();
    }
}

