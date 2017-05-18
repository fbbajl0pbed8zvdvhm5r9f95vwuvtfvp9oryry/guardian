package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.MoreObjects;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.FaceShape;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.IterableBuilder;
import net.minecraft.util.MapBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StateDefinition {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
    private static final Function<Property<?>, String> PROPERTY_TO_STRING = new Function<Property<?>, String>() {
        @Nullable
        public String apply(@Nullable Property<?> property) {
            return property == null ? "<NULL>" : property.getName();
        }
    };
    private final Block block;
    private final ImmutableSortedMap<String, Property<?>> properties;
    private final ImmutableList<BlockState> states;

    public StateDefinition(Block block, Property<?>... propertys) {
        this.block = block;
        Map<String, Property<?>> map = Maps.newHashMap();

        for (Property<?> property : propertys) {
            validateProperty(block, property);
            map.put(property.getName(), property);
        }

        this.properties = ImmutableSortedMap.copyOf(map);
        Map<Map<Property<?>, Comparable<?>>, StateDefinition.BlockStateImpl> map2 = Maps.newLinkedHashMap();
        List<StateDefinition.BlockStateImpl> list = Lists.newArrayList();

        for (List<Comparable<?>> list2 : IterableBuilder.iterableIterableToListIterable(this.collectValues())) {
            Map<Property<?>, Comparable<?>> map3 = MapBuilder.linkedHashMap(this.properties.values(), list2);
            StateDefinition.BlockStateImpl blockStateImpl = new StateDefinition.BlockStateImpl(block, ImmutableMap.copyOf(map3));
            map2.put(map3, blockStateImpl);
            list.add(blockStateImpl);
        }

        for (StateDefinition.BlockStateImpl blockStateImpl2 : list) {
            blockStateImpl2.findNeighbors(map2);
        }

        this.states = ImmutableList.copyOf(list);
    }

    public static <T extends Comparable<T>> String validateProperty(Block block, Property<T> property) {
        String string = property.getName();
        if (!NAME_PATTERN.matcher(string).matches()) {
            throw new IllegalArgumentException("Block: " + block.getClass() + " has invalidly named property: " + string);
        }

        for (T comparable : property.values()) {
            String string2 = property.getName(comparable);
            if (!NAME_PATTERN.matcher(string2).matches()) {
                throw new IllegalArgumentException("Block: " + block.getClass() + " has property: " + string + " with invalidly named value: " + string2);
            }
        }

        return string;
    }

    public ImmutableList<BlockState> all() {
        return this.states;
    }

    private List<Iterable<Comparable<?>>> collectValues() {
        List<Iterable<Comparable<?>>> list = Lists.newArrayList();

        for (Property<?> property : this.properties.values()) {
            list.add((Iterable<Comparable<?>>)property.values());
        }

        return list;
    }

    public BlockState any() {
        return this.states.get(0);
    }

    public Block getBlock() {
        return this.block;
    }

    public Collection<Property<?>> properties() {
        return this.properties.values();
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("block", Block.REGISTRY.getKey(this.block))
            .add("properties", Iterables.transform(this.properties.values(), PROPERTY_TO_STRING))
            .toString();
    }

    @Nullable
    public Property<?> getProperty(String string) {
        return this.properties.get(string);
    }

    static class BlockStateImpl extends AbstractBlockState {
        private final Block block;
        private final ImmutableMap<Property<?>, Comparable<?>> values;
        private ImmutableTable<Property<?>, Comparable<?>, BlockState> neighbors;

        private BlockStateImpl(Block block, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
            this.block = block;
            this.values = immutableMap;
        }

        @Override
        public Collection<Property<?>> properties() {
            return Collections.unmodifiableCollection(this.values.keySet());
        }

        @Override
        public <T extends Comparable<T>> T get(Property<T> property) {
            Comparable<?> comparable = this.values.get(property);
            if (comparable == null) {
                throw new IllegalArgumentException("Cannot get property " + property + " as it does not exist in " + this.block.stateDefinition());
            } else {
                return property.getType().cast(comparable);
            }
        }

        @Override
        public <T extends Comparable<T>, V extends T> BlockState set(Property<T> property, V comparable) {
            Comparable<?> comparable2 = this.values.get(property);
            if (comparable2 == null) {
                throw new IllegalArgumentException("Cannot set property " + property + " as it does not exist in " + this.block.stateDefinition());
            } else if (comparable2 == comparable) {
                return this;
            } else {
                BlockState blockState = (BlockState)this.neighbors.get(property, comparable);
                if (blockState == null) {
                    throw new IllegalArgumentException(
                        "Cannot set property "
                            + property
                            + " to "
                            + comparable
                            + " on block "
                            + Block.REGISTRY.getKey(this.block)
                            + ", it is not an allowed value"
                    );
                } else {
                    return blockState;
                }
            }
        }

        @Override
        public ImmutableMap<Property<?>, Comparable<?>> values() {
            return this.values;
        }

        @Override
        public Block getBlock() {
            return this.block;
        }

        @Override
        public boolean equals(Object object) {
            return this == object;
        }

        @Override
        public int hashCode() {
            return this.values.hashCode();
        }

        public void findNeighbors(Map<Map<Property<?>, Comparable<?>>, StateDefinition.BlockStateImpl> map) {
            if (this.neighbors != null) {
                throw new IllegalStateException();
            }

            Table<Property<?>, Comparable<?>, BlockState> table = HashBasedTable.create();

            for (Entry<Property<?>, Comparable<?>> entry : this.values.entrySet()) {
                Property<?> property = entry.getKey();

                for (Comparable<?> comparable : property.values()) {
                    if (comparable != entry.getValue()) {
                        table.put(property, comparable, map.get(this.getNeighborValues(property, comparable)));
                    }
                }
            }

            this.neighbors = ImmutableTable.copyOf(table);
        }

        private Map<Property<?>, Comparable<?>> getNeighborValues(Property<?> property, Comparable<?> comparable) {
            Map<Property<?>, Comparable<?>> map = Maps.newHashMap(this.values);
            map.put(property, comparable);
            return map;
        }

        @Override
        public Material getMaterial() {
            return this.block.getMaterial(this);
        }

        @Override
        public boolean isOpaque() {
            return this.block.isOpaque(this);
        }

        @Override
        public boolean canSpawn(Entity entity) {
            return this.block.canSpawn(this, entity);
        }

        @Override
        public int getOpacity() {
            return this.block.getOpacity(this);
        }

        @Override
        public int getLight() {
            return this.block.getLight(this);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public boolean isTranslucent() {
            return this.block.isTranslucent(this);
        }

        @Override
        public boolean usesNeighborLight() {
            return this.block.usesNeighborLight(this);
        }

        @Override
        public MapColor getMapColor(WorldView worldView, BlockPos blockPos) {
            return this.block.getMapColor(this, worldView, blockPos);
        }

        @Override
        public BlockState rotate(BlockRotation blockRotation) {
            return this.block.rotate(this, blockRotation);
        }

        @Override
        public BlockState mirror(BlockMirror blockMirror) {
            return this.block.mirror(this, blockMirror);
        }

        @Override
        public boolean isCube() {
            return this.block.isCube(this);
        }

        @Override
        public RenderType getRenderType() {
            return this.block.getRenderType(this);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public boolean hasCustomMiningProgress() {
            return this.block.hasCustomMiningProgress(this);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public int getLightColor(WorldView worldView, BlockPos blockPos) {
            return this.block.getLightColor(this, worldView, blockPos);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public float getAmbientOcclusionLight() {
            return this.block.getAmbientOcclusionLightLevel(this);
        }

        @Override
        public boolean blocksAmbientLight() {
            return this.block.blocksAmbientLight(this);
        }

        @Override
        public boolean isSolid() {
            return this.block.isSolid(this);
        }

        @Override
        public boolean isSignalSource() {
            return this.block.isSignalSource(this);
        }

        @Override
        public int getSignal(WorldView worldView, BlockPos blockPos, Direction direction) {
            return this.block.getSignal(this, worldView, blockPos, direction);
        }

        @Override
        public boolean isAnalogSignalSource() {
            return this.block.isAnalogSignalSource(this);
        }

        @Override
        public int getAnalogSignal(World world, BlockPos blockPos) {
            return this.block.getAnalogSignal(this, world, blockPos);
        }

        @Override
        public float getMiningSpeed(World world, BlockPos blockPos) {
            return this.block.getMiningTime(this, world, blockPos);
        }

        @Override
        public float getMiningSpeed(PlayerEntity playerEntity, World world, BlockPos blockPos) {
            return this.block.getMiningSpeed(this, playerEntity, world, blockPos);
        }

        @Override
        public int getDirectSignal(WorldView worldView, BlockPos blockPos, Direction direction) {
            return this.block.getDirectSignal(this, worldView, blockPos, direction);
        }

        @Override
        public PistonMoveBehavior getPistonMoveBehavior() {
            return this.block.getPistonMoveBehavior(this);
        }

        @Override
        public BlockState resolveVirtualProperties(WorldView worldView, BlockPos blockPos) {
            return this.block.resolveVirtualProperties(this, worldView, blockPos);
        }

        @Override
        public boolean isSolidRender() {
            return this.block.isSolidRender(this);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public Box getOutlineShape(World world, BlockPos blockPos) {
            return this.block.getOutlineShape(this, world, blockPos);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
            return this.block.shouldRenderFace(this, worldView, blockPos, direction);
        }

        @Nullable
        @Override
        public Box getCollisionShape(WorldView worldView, BlockPos blockPos) {
            return this.block.getCollisionShape(this, worldView, blockPos);
        }

        @Override
        public void addCollisions(World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
            this.block.addCollisions(this, world, blockPos, box, list, entity, bl);
        }

        @Override
        public Box getShape(WorldView worldView, BlockPos blockPos) {
            return this.block.getShape(this, worldView, blockPos);
        }

        @Override
        public HitResult rayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
            return this.block.rayTrace(this, world, blockPos, vec3d, vec3d2);
        }

        @Override
        public boolean isFullBlock() {
            return this.block.isFullBlock(this);
        }

        @Override
        public Vec3d getOffset(WorldView worldView, BlockPos blockPos) {
            return this.block.getOffset(this, worldView, blockPos);
        }

        @Override
        public boolean doEvent(World world, BlockPos blockPos, int i, int j) {
            return this.block.doEvent(this, world, blockPos, i, j);
        }

        @Override
        public void neighborChanged(World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
            this.block.neighborChanged(this, world, blockPos, block, blockPos2);
        }

        @Override
        public boolean isViewBlocking() {
            return this.block.isViewBlocking(this);
        }

        @Override
        public FaceShape getFaceShape(WorldView worldView, BlockPos blockPos, Direction direction) {
            return this.block.getFaceShape(worldView, this, blockPos, direction);
        }
    }
}

