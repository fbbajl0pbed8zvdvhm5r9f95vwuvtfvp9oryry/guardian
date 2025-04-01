package net.minecraft.world.inventory;

import com.mojang.datafixers.util.Pair;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.RoomerinoComponentino;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.HubLevelSource;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class DoorMenu extends AbstractContainerMenu {
    public static final int BUTTON_NEXT = 0;
    public static final int BUTTON_PREV = 1;
    public static final int BUTTON_PLOP = 2;
    private static final int MAGIC_SLOT = 0;
    private static final int INV_SLOT_START = 1;
    private static final int INV_SLOT_END = 28;
    private static final int USE_ROW_SLOT_START = 28;
    private static final int USE_ROW_SLOT_END = 37;
    public static final DoorMenu.Layout ERROR = fromText(
        DoorMenu.FieldType.AWWW_SAD,
        "X X   X X",
        " X     X ",
        "X X   X X",
        "         ",
        "    X    ",
        "   X     ",
        "  XXXX   ",
        "         ",
        "         ",
        "  XXXX   ",
        " X    X  ",
        "X      X "
    );
    private final ContainerLevelAccess access;
    private final List<DoorMenu.Layout> displays;
    @Nullable
    private final List<DoorMenu.PlacementInfo> actualPlacements;
    private final DataSlot index = DataSlot.standalone();
    private final SimpleContainer storage = new SimpleContainer(1);

    private static DoorMenu.Layout fromText(DoorMenu.FieldType fieldType, String... strings) {
        int i = strings[0].length();
        List<DoorMenu.FieldType> list = new ArrayList<>(strings.length * i);

        for (String string : strings) {
            if (string.length() != i) {
                throw new IllegalStateException("WRONG!");
            }

            string.chars().mapToObj(ix -> ix == 32 ? DoorMenu.FieldType.EMPTY : DoorMenu.FieldType.AWWW_SAD).forEach(list::add);
        }

        return new DoorMenu.Layout(list, i);
    }

    public DoorMenu(int i, Inventory inventory, List<DoorMenu.Layout> list) {
        this(i, inventory, ContainerLevelAccess.NULL, list, null);
    }

    public DoorMenu(
        int i, Inventory inventory, ContainerLevelAccess containerLevelAccess, List<DoorMenu.Layout> list, @Nullable List<DoorMenu.PlacementInfo> list2
    ) {
        super(null, i);
        this.access = containerLevelAccess;
        this.displays = list;
        this.actualPlacements = list2;
        this.addSlot(new NonInteractiveResultSlot(this.storage, 0, 8, 8) {
            @Override
            public boolean isHighlightable() {
                return true;
            }
        });
        this.addStandardInventorySlots(inventory, 8, 165);
        this.addDataSlot(this.index);
    }

    public void setKey(ItemStack itemStack) {
        this.storage.setItem(0, itemStack);
    }

    public ItemStack getKey() {
        return this.storage.getItem(0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (i >= 1 && i < 28) {
                if (!this.moveItemStackTo(itemStack2, 28, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 28 && i < 37 && !this.moveItemStackTo(itemStack2, 1, 28, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack2);
        }

        return itemStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, Blocks.SHIMMERING_DOOR);
    }

    @Nullable
    public DoorMenu.Layout getOption() {
        return this.displays.isEmpty() ? null : this.displays.get(this.index.get());
    }

    @Override
    public boolean clickMenuButton(Player player, int i) {
        int j = this.displays.size();
        if (j == 0) {
            return false;
        }

        switch (i) {
            case 0:
                this.index.set(Math.floorMod(this.index.get() + 1, j));
                break;
            case 1:
                this.index.set(Math.floorMod(this.index.get() - 1, j));
                break;
            case 2:
                this.access
                    .execute(
                        (level, blockPos) -> {
                            if (this.actualPlacements == null) {
                                player.closeContainer();
                            } else {
                                DoorMenu.PlacementInfo placementInfo = this.actualPlacements.get(this.index.get());
                                if (level instanceof ServerLevel serverLevel) {
                                    this.storage.setItem(0, ItemStack.EMPTY);
                                    player.closeContainer();
                                    RandomSource randomSource = RandomSource.create(placementInfo.seed);
                                    placementInfo.settings.setRandom(randomSource);
                                    placementInfo.structure
                                        .placeInWorld(serverLevel, placementInfo.origin, placementInfo.origin, placementInfo.settings, level.random, 3);

                                    for (BlockPos blockPos2 : placementInfo.doorsToOpen) {
                                        BlockState blockState = serverLevel.getBlockState(blockPos2);
                                        BlockState blockState2 = blockState.trySetValue(DoorBlock.OPEN, true);
                                        serverLevel.setBlock(blockPos2, blockState2, 3);
                                    }
                                }
                            }
                        }
                    );
        }

        return super.clickMenuButton(player, i);
    }

    private static ColumnPos column(BlockPos blockPos) {
        return new ColumnPos(blockPos.getX(), blockPos.getZ());
    }

    private static List<ColumnPos> columnNeighbours(ColumnPos columnPos) {
        int i = columnPos.x();
        int j = columnPos.z();
        return List.of(
            new ColumnPos(i - 1, j - 1),
            new ColumnPos(i, j - 1),
            new ColumnPos(i + 1, j - 1),
            new ColumnPos(i - 1, j),
            new ColumnPos(i + 1, j),
            new ColumnPos(i - 1, j + 1),
            new ColumnPos(i, j + 1),
            new ColumnPos(i + 1, j + 1)
        );
    }

    public static List<Pair<DoorMenu.Layout, DoorMenu.PlacementInfo>> extractLayout(
        ServerLevel serverLevel, BlockPos blockPos, Direction direction, DoubleBlockHalf doubleBlockHalf, RoomerinoComponentino roomerinoComponentino
    ) {
        Optional<StructureTemplate> optional = serverLevel.theGame().getStructureManager().get(roomerinoComponentino.structureId());
        if (optional.isPresent()) {
            StructureTemplate structureTemplate = optional.get();
            Direction direction2 = direction.getOpposite();
            BlockPos blockPos2 = blockPos.relative(direction2);
            List<Pair<DoorMenu.Layout, DoorMenu.PlacementInfo>> list = new ArrayList<>();
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings();
            long l = serverLevel.random.nextLong();
            RandomSource randomSource = RandomSource.create(l);
            structurePlaceSettings.setRandom(randomSource);
            structurePlaceSettings.addProcessor(HubLevelSource.SKYIFIER);

            for (Rotation rotation : Rotation.values()) {
                structurePlaceSettings.setRotation(rotation);
                randomSource.setSeed(l);
                BlockPos blockPos3 = BlockPos.ZERO;
                List<StructureTemplate.StructureBlockInfo> list2 = structureTemplate.getBlocks(blockPos3, structurePlaceSettings, true);
                Map<BlockPos, BlockState> map = findInterestingDoors(list2);
                List<BlockPos> list3 = map.entrySet()
                    .stream()
                    .filter(entry -> isMatchingDoor(entry.getValue(), doubleBlockHalf, direction2))
                    .map(entry -> blockPos2.subtract(entry.getKey()))
                    .toList();
                if (!list3.isEmpty()) {
                    Map<ColumnPos, DoorMenu.FieldType> map2 = computeBaseRoomLayout(list2);
                    list3.forEach(
                        blockPos2x -> {
                            Set<BlockPos> set = new HashSet<>();
                            Map<ColumnPos, DoorMenu.FieldType> map3 = scanSurroundings(serverLevel, blockPos, blockPos2x, list2, map2, map, set);
                            if (map3 != null) {
                                DoorMenu.Layout layout = createLayout(map3);
                                if (layout != null) {
                                    DoorMenu.PlacementInfo placementInfo = new DoorMenu.PlacementInfo(
                                        structureTemplate, blockPos2x, structurePlaceSettings.copy(), l, set
                                    );
                                    list.add(Pair.of(layout, placementInfo));
                                }
                            }
                        }
                    );
                }
            }

            return list;
        } else {
            return List.of();
        }
    }

    private static List<BlockPos> wallNeighbours(BlockPos blockPos) {
        return List.of(
            blockPos.relative(Direction.NORTH), blockPos.relative(Direction.SOUTH), blockPos.relative(Direction.EAST), blockPos.relative(Direction.WEST)
        );
    }

    @Nullable
    private static Map<ColumnPos, DoorMenu.FieldType> scanSurroundings(
        ServerLevel serverLevel,
        BlockPos blockPos,
        BlockPos blockPos2,
        List<StructureTemplate.StructureBlockInfo> list,
        Map<ColumnPos, DoorMenu.FieldType> map,
        Map<BlockPos, BlockState> map2,
        Set<BlockPos> set
    ) {
        Object2ObjectMap<ColumnPos, DoorMenu.FieldType> object2ObjectMap = new Object2ObjectOpenHashMap<>();
        object2ObjectMap.defaultReturnValue(DoorMenu.FieldType.EMPTY);

        for (StructureTemplate.StructureBlockInfo structureBlockInfo : list) {
            BlockPos blockPos3 = structureBlockInfo.pos().offset(blockPos2);
            if (!serverLevel.getBlockState(blockPos3).isAir()) {
                return null;
            }
        }

        shiftAndCopyRoom(blockPos2, map, object2ObjectMap);
        markAdjacentWalls(serverLevel, blockPos2, list, object2ObjectMap);
        markMatchingDoors(serverLevel, blockPos2, map2, object2ObjectMap, set);
        object2ObjectMap.put(column(blockPos), DoorMenu.FieldType.ACTIVE_DOOR);
        return object2ObjectMap;
    }

    private static void markMatchingDoors(
        ServerLevel serverLevel,
        BlockPos blockPos,
        Map<BlockPos, BlockState> map,
        Object2ObjectMap<ColumnPos, DoorMenu.FieldType> object2ObjectMap,
        Set<BlockPos> set
    ) {
        map.forEach((blockPos2, blockState) -> {
            BlockPos blockPos3 = blockPos2.offset(blockPos);
            Direction direction = blockState.getValue(DoorBlock.FACING);
            DoubleBlockHalf doubleBlockHalf = blockState.getValue(DoorBlock.HALF);
            Direction direction2 = direction.getOpposite();
            BlockPos blockPos4 = blockPos3.relative(direction2);
            BlockState blockState2 = serverLevel.getBlockState(blockPos4);
            if (isMatchingDoor(blockState2, doubleBlockHalf, direction2)) {
                object2ObjectMap.put(column(blockPos4), DoorMenu.FieldType.EXISTING_DOOR);
                set.add(blockPos3);
                set.add(blockPos4);
            }
        });
    }

    private static void shiftAndCopyRoom(
        BlockPos blockPos, Map<ColumnPos, DoorMenu.FieldType> map, Object2ObjectMap<ColumnPos, DoorMenu.FieldType> object2ObjectMap
    ) {
        map.forEach((columnPos, fieldType) -> {
            ColumnPos columnPos2 = new ColumnPos(columnPos.x() + blockPos.getX(), columnPos.z() + blockPos.getZ());
            object2ObjectMap.put(columnPos2, fieldType);
        });
    }

    private static void markAdjacentWalls(
        ServerLevel serverLevel, BlockPos blockPos, List<StructureTemplate.StructureBlockInfo> list, Map<ColumnPos, DoorMenu.FieldType> map
    ) {
        Set<BlockPos> set = list.stream().map(structureBlockInfo -> structureBlockInfo.pos().offset(blockPos)).collect(Collectors.toSet());
        Map<BlockPos, BlockState> map2 = set.stream()
            .flatMap(blockPosx -> wallNeighbours(blockPosx).stream())
            .filter(blockPosx -> !set.contains(blockPosx))
            .distinct()
            .collect(Collectors.toMap(blockPosx -> blockPosx, serverLevel::getBlockState));
        Map<ColumnPos, List<Entry<BlockPos, BlockState>>> map3 = map2.entrySet().stream().collect(Collectors.groupingBy(entry -> column(entry.getKey())));
        map3.forEach((columnPos, listx) -> {
            boolean bl = listx.stream().anyMatch(entry -> !((BlockState)entry.getValue()).isAir());
            if (bl) {
                map.put(columnPos, DoorMenu.FieldType.EXISTING_WALL);
            }
        });
    }

    private static Map<BlockPos, BlockState> findInterestingDoors(List<StructureTemplate.StructureBlockInfo> list) {
        Map<BlockPos, BlockState> map = new HashMap<>();

        for (StructureTemplate.StructureBlockInfo structureBlockInfo : list) {
            if (isInterestingDoor(structureBlockInfo.state())) {
                map.put(structureBlockInfo.pos(), structureBlockInfo.state());
            }
        }

        return map;
    }

    private static boolean isInterestingDoor(BlockState blockState) {
        return blockState.is(Blocks.SHIMMERING_DOOR) && !blockState.getValue(DoorBlock.OPEN);
    }

    private static boolean isMatchingDoor(BlockState blockState, DoubleBlockHalf doubleBlockHalf, Direction direction) {
        return isInterestingDoor(blockState) && blockState.getValue(DoorBlock.FACING) == direction && blockState.getValue(DoorBlock.HALF) == doubleBlockHalf;
    }

    private static Object2ObjectMap<ColumnPos, DoorMenu.FieldType> computeBaseRoomLayout(List<StructureTemplate.StructureBlockInfo> list) {
        Map<ColumnPos, List<StructureTemplate.StructureBlockInfo>> map = list.stream()
            .collect(Collectors.groupingBy(structureBlockInfo -> column(structureBlockInfo.pos())));
        Object2ObjectMap<ColumnPos, DoorMenu.FieldType> object2ObjectMap = new Object2ObjectOpenHashMap<>();
        object2ObjectMap.defaultReturnValue(DoorMenu.FieldType.EMPTY);
        map.forEach((columnPos, listx) -> object2ObjectMap.put(columnPos, categorizeRoomColumn(listx)));
        Set<ColumnPos> set = object2ObjectMap.entrySet().stream().filter(entry -> isRoom(entry.getValue())).map(Entry::getKey).collect(Collectors.toSet());
        fixupWalls(object2ObjectMap, set);
        return object2ObjectMap;
    }

    @Nullable
    private static DoorMenu.Layout createLayout(Map<ColumnPos, DoorMenu.FieldType> map) {
        DoorMenu.Rect rect = DoorMenu.Rect.compute(map.keySet());
        DoorMenu.Layout layout;
        if (rect != null) {
            int i = rect.width();
            int j = rect.height();
            List<DoorMenu.FieldType> list = new ArrayList<>(i * j);

            for (int k = 0; k < i * j; k++) {
                list.add(DoorMenu.FieldType.EMPTY);
            }

            map.forEach((columnPos, fieldType) -> list.set(rect.index(columnPos), fieldType));
            layout = new DoorMenu.Layout(list, i);
        } else {
            layout = null;
        }

        return layout;
    }

    private static void fixupWalls(Object2ObjectMap<ColumnPos, DoorMenu.FieldType> object2ObjectMap, Set<ColumnPos> set) {
        for (ColumnPos columnPos : set) {
            if (object2ObjectMap.get(columnPos) == DoorMenu.FieldType.NEW_ROOM) {
                boolean bl = columnNeighbours(columnPos).stream().anyMatch(columnPosx -> shouldHaveWall(object2ObjectMap.get(columnPosx)));
                if (bl) {
                    object2ObjectMap.put(columnPos, DoorMenu.FieldType.NEW_WALL);
                }
            }
        }
    }

    private static boolean isRoom(DoorMenu.FieldType fieldType) {
        return fieldType == DoorMenu.FieldType.NEW_DOOR || fieldType == DoorMenu.FieldType.NEW_ROOM || fieldType == DoorMenu.FieldType.NEW_WALL;
    }

    private static boolean shouldHaveWall(DoorMenu.FieldType fieldType) {
        return !isRoom(fieldType);
    }

    private static DoorMenu.FieldType categorizeRoomColumn(List<StructureTemplate.StructureBlockInfo> list) {
        boolean bl = false;

        for (StructureTemplate.StructureBlockInfo structureBlockInfo : list) {
            if (structureBlockInfo.state().is(Blocks.SHIMMERING_DOOR)) {
                return DoorMenu.FieldType.NEW_DOOR;
            }

            if (!structureBlockInfo.state().isAir()) {
                bl = true;
            }
        }

        return bl ? DoorMenu.FieldType.NEW_ROOM : DoorMenu.FieldType.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, blockPos) -> this.clearContainer(player, this.storage));
    }

    public enum FieldType {
        EMPTY(0, null, ' ', null),
        NEW_ROOM(1, DyeColor.GREEN, '█', Component.translatable("gui.door.field.new_room")),
        NEW_WALL(2, DyeColor.LIME, '+', Component.translatable("gui.door.field.new_wall")),
        NEW_DOOR(3, DyeColor.PURPLE, '#', Component.translatable("gui.door.field.new_door")),
        EXISTING_WALL(4, DyeColor.GRAY, 'o', Component.translatable("gui.door.field.existing_wall")),
        EXISTING_DOOR(5, DyeColor.RED, 'x', Component.translatable("gui.door.field.existing_door")),
        ACTIVE_DOOR(6, DyeColor.YELLOW, '@', Component.translatable("gui.door.field.active_door")),
        AWWW_SAD(7, DyeColor.CYAN, '!', Component.translatable("gui.door.field.error"));

        private final int id;
        @Nullable
        public final DyeColor color;
        public final char debugChar;
        @Nullable
        public final Component tooltip;
        public static final IntFunction<DoorMenu.FieldType> BY_ID = ByIdMap.continuous(DoorMenu.FieldType::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, DoorMenu.FieldType> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, DoorMenu.FieldType::getId);

        FieldType(final int i, @Nullable final DyeColor dyeColor, final char c, @Nullable final Component component) {
            this.id = i;
            this.color = dyeColor;
            this.debugChar = c;
            this.tooltip = component;
        }

        public int getId() {
            return this.id;
        }
    }

    public record Layout(List<DoorMenu.FieldType> fields, int width) {
        public static final StreamCodec<ByteBuf, DoorMenu.Layout> STREAM_CODEC = StreamCodec.composite(
            DoorMenu.FieldType.STREAM_CODEC.apply(ByteBufCodecs.list()),
            DoorMenu.Layout::fields,
            ByteBufCodecs.VAR_INT,
            DoorMenu.Layout::width,
            DoorMenu.Layout::new
        );

        @Override
        public String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            int i = this.fields.size();

            for (int j = 0; j < i; j++) {
                stringBuilder.append(this.fields.get(j).debugChar);
                if (j % this.width == this.width - 1) {
                    stringBuilder.append("\n");
                }
            }

            return stringBuilder.toString();
        }
    }

    public record PlacementInfo(StructureTemplate structure, BlockPos origin, StructurePlaceSettings settings, long seed, Set<BlockPos> doorsToOpen) {
    }

    record Rect(int zMin, int zMax, int xMin, int xMax) {
        public static DoorMenu.Rect single(ColumnPos columnPos) {
            return new DoorMenu.Rect(columnPos.z(), columnPos.z(), columnPos.x(), columnPos.x());
        }

        public int width() {
            return this.xMax - this.xMin + 1;
        }

        public int height() {
            return this.zMax - this.zMin + 1;
        }

        public int index(ColumnPos columnPos) {
            int i = columnPos.x() - this.xMin;
            int j = columnPos.z() - this.zMin;
            return j * this.width() + i;
        }

        public DoorMenu.Rect append(DoorMenu.Rect rect) {
            return new DoorMenu.Rect(
                Math.min(this.zMin, rect.zMin), Math.max(this.zMax, rect.zMax), Math.min(this.xMin, rect.xMin), Math.max(this.xMax, rect.xMax)
            );
        }

        @Nullable
        public static DoorMenu.Rect compute(Collection<ColumnPos> collection) {
            List<DoorMenu.Rect> list = collection.stream().map(DoorMenu.Rect::single).toList();
            if (list.isEmpty()) {
                return null;
            }

            DoorMenu.Rect rect = list.getFirst();

            for (int i = 1; i < list.size(); i++) {
                rect = rect.append(list.get(i));
            }

            return rect;
        }
    }
}

