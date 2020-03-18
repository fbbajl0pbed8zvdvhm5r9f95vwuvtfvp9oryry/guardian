package net.minecraft.world.level.block.state;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockState extends BlockBehaviour.BlockStateBase {
    public BlockState(Block block, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
        super(block, immutableMap);
    }

    protected BlockState asState() {
        return this;
    }

    public static <T> Dynamic<T> serialize(DynamicOps<T> dynamicOps, BlockState blockState) {
        ImmutableMap<Property<?>, Comparable<?>> immutableMap = blockState.getValues();
        Object object2;
        if (immutableMap.isEmpty()) {
            object2 = dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("Name"), dynamicOps.createString(Registry.BLOCK.getKey(blockState.getBlock()).toString())));
        } else {
            object2 = dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("Name"), dynamicOps.createString(Registry.BLOCK.getKey(blockState.getBlock()).toString()), dynamicOps.createString("Properties"), dynamicOps.createMap((Map)immutableMap.entrySet().stream().map((entry) -> {
                return Pair.of(dynamicOps.createString(((Property)entry.getKey()).getName()), dynamicOps.createString(StateHolder.getName((Property)entry.getKey(), (Comparable)entry.getValue())));
            }).collect(Collectors.toMap(Pair::getFirst, Pair::getSecond)))));
        }

        return new Dynamic(dynamicOps, object2);
    }

    public static <T> BlockState deserialize(Dynamic<T> dynamic) {
        DefaultedRegistry var10000 = Registry.BLOCK;
        Optional var10003 = dynamic.getElement("Name");
        DynamicOps var10004 = dynamic.getOps();
        var10004.getClass();
        Block block = (Block)var10000.get(new ResourceLocation((String)var10003.flatMap(var10004::getStringValue).orElse("minecraft:air")));
        Map<String, String> map = dynamic.get("Properties").asMap((dynamicx) -> {
            return dynamicx.asString("");
        }, (dynamicx) -> {
            return dynamicx.asString("");
        });
        BlockState blockState = block.defaultBlockState();
        StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
        Iterator var5 = map.entrySet().iterator();

        while(var5.hasNext()) {
            Map.Entry<String, String> entry = (Map.Entry)var5.next();
            String string = (String)entry.getKey();
            Property<?> property = stateDefinition.getProperty(string);
            if (property != null) {
                blockState = (BlockState)StateHolder.setValueHelper(blockState, property, string, dynamic.toString(), (String)entry.getValue());
            }
        }

        return blockState;
    }
}

