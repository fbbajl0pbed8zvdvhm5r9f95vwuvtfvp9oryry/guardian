package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public interface BlockState extends BlockBehaviors, BlockProperties {
    Collection<Property<?>> properties();

    @Environment(EnvType.CLIENT)
    <T extends Comparable<T>> boolean has(Property<T> property);

    <T extends Comparable<T>> T get(Property<T> property);

    <T extends Comparable<T>, V extends T> BlockState set(Property<T> property, V comparable);

    <T extends Comparable<T>> BlockState next(Property<T> property);

    ImmutableMap<Property<?>, Comparable<?>> values();

    Block getBlock();
}

