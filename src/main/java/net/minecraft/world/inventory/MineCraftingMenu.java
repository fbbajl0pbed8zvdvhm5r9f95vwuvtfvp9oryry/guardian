package net.minecraft.world.inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.DimensionGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WorldModifiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.MineCrafterBlockEntity;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldEffectSet;
import net.minecraft.world.level.mines.WorldEffects;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec2;

public class MineCraftingMenu extends AbstractContainerMenu {
    public static final List<Vec2> SPIRAL_POSITIONS = List.of(
        new Vec2(93.0F, 82.0F),
        new Vec2(117.0F, 69.0F),
        new Vec2(115.0F, 41.0F),
        new Vec2(85.0F, 31.0F),
        new Vec2(57.0F, 54.0F),
        new Vec2(63.0F, 89.0F),
        new Vec2(128.0F, 96.0F),
        new Vec2(150.0F, 68.0F),
        new Vec2(148.0F, 30.0F),
        new Vec2(111.0F, 15.0F),
        new Vec2(60.0F, 15.0F),
        new Vec2(31.0F, 32.0F),
        new Vec2(22.0F, 57.0F),
        new Vec2(27.0F, 89.0F)
    );
    private final GhettoSpline ghettoSpline = new GhettoSpline(SPIRAL_POSITIONS);
    private final ContainerLevelAccess access;
    private final Consumer<ResourceKey<LevelStem>> dimensionCreatedCallback;
    private final List<MineCraftingSlot> craftingSlots = new ArrayList<>();
    private final MineCraftingResultSlot resultSlot;
    private final List<MineCraftingDrawerSlot> drawerSlots = new ArrayList<>();
    private final List<MineCraftingHintSlot> hintSlots = new ArrayList<>();
    public static final int DRAWER_NUM_COLS = 9;
    public static final int DRAWER_NUM_ROWS = 4;
    private static final int HINTS_NUM_COLS = 6;
    private static final int HINTS_NUM_ROWS = 10;
    private int nrOfSlots;
    private int nrOfRandomSlots;
    private int currentLevel;
    private int currentExp;
    private final Optional<ServerLevel> serverLevel;
    private final Optional<ServerPlayer> serverPlayer;
    private final Optional<BlockPos> pos;

    public MineCraftingMenu(int i, Inventory inventory, List<Integer> list) {
        this(i, inventory, ContainerLevelAccess.NULL, new SimpleContainer(99), resourceKey -> {}, list);
    }

    public MineCraftingMenu(
        int i,
        Inventory inventory,
        ContainerLevelAccess containerLevelAccess,
        Container container,
        Consumer<ResourceKey<LevelStem>> consumer,
        List<Integer> list
    ) {
        super(MenuType.MAP_MAKING, i);
        this.setAdditionalData(list);
        checkContainerSize(container, 99);
        this.access = containerLevelAccess;
        this.dimensionCreatedCallback = consumer;
        container.startOpen(inventory.getPlayer());
        if (inventory.getPlayer() instanceof ServerPlayer serverPlayer) {
            this.serverPlayer = Optional.of(serverPlayer);
        } else {
            this.serverPlayer = Optional.empty();
        }

        this.pos = containerLevelAccess.evaluate((level, blockPos) -> blockPos);
        this.serverLevel = containerLevelAccess.evaluate((level, blockPos) -> level instanceof ServerLevel serverLevel ? serverLevel : null);
        this.resultSlot = (MineCraftingResultSlot)this.addSlot(new MineCraftingResultSlot(container, 0, 88, 58, this));
        this.addCraftingSlots(container);
        this.updateCraftingSlots();
        this.populateRandomEffects();
        this.addMineEffectDrawer();
        this.addLockedEffectHintBox();
        this.slotsChanged(container);
    }

    private void setAdditionalData(List<Integer> list) {
        this.currentLevel = list.get(0);
        this.currentExp = list.get(1);
        this.nrOfSlots = MineCrafterBlockEntity.craftingSlotsForLevel(this.currentLevel);
        this.nrOfRandomSlots = MineCrafterBlockEntity.randomCraftingSlotsForLevel(this.currentLevel);
    }

    public int getCurrentLevel() {
        return this.currentLevel;
    }

    public int getCurrentExp() {
        return this.currentExp;
    }

    private void addCraftingSlots(Container container) {
        for (int i = 0; i < 50; i++) {
            MineCraftingSlot mineCraftingSlot = (MineCraftingSlot)this.addSlot(new MineCraftingSlot(container, 1 + i, 0, 0, this, true));
            mineCraftingSlot.setActive(false);
            this.craftingSlots.add(mineCraftingSlot);
        }
    }

    private void updateCraftingSlots() {
        float f = (float)(SPIRAL_POSITIONS.size() - 1) / this.nrOfSlots;
        int i = 0;

        for (MineCraftingSlot mineCraftingSlot : this.craftingSlots) {
            if (i >= this.nrOfSlots) {
                mineCraftingSlot.randomSlot = false;
                mineCraftingSlot.setActive(false);
            } else {
                float g = f * i;
                Vec2 vec2 = SPIRAL_POSITIONS.get((int)Math.floor(g));
                Vec2 vec22 = SPIRAL_POSITIONS.get((int)Math.floor(g) + 1);
                Vec2 vec23 = vec2.add(vec22.add(vec2.negated()).scale(g - Mth.floor(g)));
                boolean bl = i < this.nrOfRandomSlots;
                if (!mineCraftingSlot.randomSlot && bl) {
                    mineCraftingSlot.set(ItemStack.EMPTY);
                }

                mineCraftingSlot.randomSlot = bl;
                mineCraftingSlot.x = (int)vec23.x;
                mineCraftingSlot.y = (int)vec23.y;
                mineCraftingSlot.setActive(true);
                i++;
            }
        }
    }

    private void populateRandomEffects() {
        if (this.serverLevel.isPresent()) {
            if (!this.isBossMine()) {
                boolean bl = this.getCraftingEffects().findAny().isEmpty();
                if (bl && this.resultSlot.getItem().isEmpty()) {
                    Optional<SpecialMine> optional = this.serverLevel.get().getNextSpecialMine();
                    if (optional.isPresent()) {
                        ItemStack itemStack = new ItemStack(Items.MINE);
                        itemStack.set(DataComponents.WORLD_MODIFIERS, new WorldModifiers(new ArrayList<>(), false));
                        itemStack.set(DataComponents.ITEM_NAME, optional.get().name());
                        itemStack.set(DataComponents.LORE, new ItemLore(List.of(optional.get().description())));
                        itemStack.set(DataComponents.SPECIAL_MINE, optional.get());
                        this.resultSlot.set(itemStack);
                        this.broadcastChanges();
                        return;
                    }
                }

                List<WorldEffect> list = this.getMustHaveEffects();
                List<WorldEffect> list2 = new ArrayList<>();

                for (MineCraftingSlot mineCraftingSlot : this.craftingSlots) {
                    if (mineCraftingSlot.randomSlot && !mineCraftingSlot.hasItem()) {
                        if (!list.isEmpty()) {
                            int i = this.getNextLevel();
                            mineCraftingSlot.set(WorldEffects.createEffectItem(Component.translatableEscape("world.mine.base", i), false, List.copyOf(list)));
                            list2.addAll(list);
                            list.clear();
                        } else {
                            Optional<WorldEffect> optional2 = getRandomEffect(
                                this.serverLevel.get(), list2, this.getCraftingEffects().collect(Collectors.toSet())
                            );
                            optional2.ifPresent(worldEffect -> {
                                mineCraftingSlot.set(WorldEffects.createEffectItem(worldEffect, false));
                                list2.add(worldEffect);
                            });
                        }
                    }
                }
            }
        }
    }

    public boolean isBossMine() {
        return this.resultSlot.hasItem() && this.resultSlot.getItem().has(DataComponents.SPECIAL_MINE);
    }

    public static Optional<WorldEffect> getRandomEffect(ServerLevel serverLevel, List<WorldEffect> list, Set<WorldEffect> set) {
        WeightedList.Builder<WorldEffect> builder = WeightedList.builder();

        for (WorldEffect worldEffect : BuiltInRegistries.WORLD_EFFECT) {
            if (!worldEffect.inSets().stream().anyMatch(WorldEffectSet::exclusive)
                && worldEffect.randomWeight() > 0
                && worldEffect.isValidWith(list)
                && !set.contains(worldEffect)
                && worldEffect.canRandomize(serverLevel)) {
                boolean bl = serverLevel.isEffectUnlocked(worldEffect);
                if (bl) {
                    builder.add(worldEffect, worldEffect.randomWeight());
                } else {
                    builder.add(worldEffect, (int)(worldEffect.randomWeight() * 0.1F));
                }
            }
        }

        return builder.build().getRandom(serverLevel.getRandom());
    }

    private List<WorldEffect> getMustHaveEffects() {
        ServerLevel serverLevel = this.serverLevel.get();
        RandomSource randomSource = serverLevel.getRandom();
        List<WorldEffect> list = new ArrayList<>();

        for (WorldEffectSet worldEffectSet : BuiltInRegistries.WORLD_EFFECT_SET) {
            list.add(
                this.pickRandomEffect(
                    worldEffectSet.effects().stream().filter(worldEffect -> worldEffect.canRandomize(serverLevel)).toList(), list, randomSource
                )
            );
        }

        Collections.shuffle(list);
        return list;
    }

    private WorldEffect pickRandomEffect(List<WorldEffect> list, List<WorldEffect> list2, RandomSource randomSource) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Tried to pick random effect from fully incompatible sets");
        }

        WorldEffect worldEffect = Util.getRandom(list, randomSource);
        return worldEffect.isValidWith(list2)
            ? worldEffect
            : this.pickRandomEffect(list.stream().filter(worldEffect2 -> worldEffect2 != worldEffect).toList(), list2, randomSource);
    }

    private int getNextLevel() {
        if (this.serverLevel.isEmpty()) {
            return 0;
        }

        ServerLevelData serverLevelData = this.serverLevel.get().theGame().getWorldData().overworldData();
        return serverLevelData.getLevelCount() + 1;
    }

    private void addMineEffectDrawer() {
        int i = Mth.ceil(BuiltInRegistries.WORLD_EFFECT.size() / 9.0F);
        SimpleContainer simpleContainer = new SimpleContainer(i * 9);
        if (this.serverLevel.isPresent()) {
            for (WorldEffect worldEffect : BuiltInRegistries.WORLD_EFFECT) {
                ItemStack itemStack = WorldEffects.createEffectItem(worldEffect, false);
                if (worldEffect.canUse(this.serverLevel.get()) && this.serverLevel.get().isEffectUnlocked(worldEffect)) {
                    simpleContainer.addItem(itemStack);
                }
            }
        }

        for (int j = 0; j < i; j++) {
            for (int k = 0; k < 9; k++) {
                this.drawerSlots
                    .add((MineCraftingDrawerSlot)this.addSlot(new MineCraftingDrawerSlot(simpleContainer, j * 9 + k, 8 + k * 18, 124 + j * 18, this)));
            }
        }
    }

    private void addLockedEffectHintBox() {
        SimpleContainer simpleContainer = new SimpleContainer(60);
        if (this.serverLevel.isPresent()) {
            boolean bl = this.serverLevel.get().theGame().server().isSingleplayer();
            List<WorldEffect> list = new ArrayList<>(BuiltInRegistries.WORLD_EFFECT.stream().toList());
            Collections.shuffle(list);

            for (WorldEffect worldEffect : list) {
                if (!worldEffect.multiplayerOnly() || !bl) {
                    ItemStack itemStack = WorldEffects.createEffectItem(worldEffect, false);
                    if (simpleContainer.canAddItem(itemStack)
                        && !this.serverLevel.get().isEffectUnlocked(worldEffect)
                        && worldEffect.canUnlock(this.serverLevel.get())) {
                        itemStack.set(DataComponents.WORLD_EFFECT_HINT, Unit.INSTANCE);
                        simpleContainer.addItem(itemStack);
                    }
                }
            }
        }

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 6; j++) {
                this.hintSlots.add((MineCraftingHintSlot)this.addSlot(new MineCraftingHintSlot(simpleContainer, i * 6 + j, 205 + j * 18, 20 + i * 18, this)));
            }
        }
    }

    public GhettoSpline getSpline() {
        return this.ghettoSpline;
    }

    @Override
    public void updateData(List<Integer> list) {
        this.setAdditionalData(list);
        this.updateCraftingSlots();
        this.populateRandomEffects();
    }

    protected void onOpenMine(ServerPlayer serverPlayer, ItemStack itemStack) {
        WorldModifiers worldModifiers = itemStack.getOrDefault(DataComponents.WORLD_MODIFIERS, WorldModifiers.EMPTY);
        if (!worldModifiers.effects().isEmpty() || this.isBossMine()) {
            List<WorldEffect> list = worldModifiers.effects();
            Optional<SpecialMine> optional = Optional.ofNullable(itemStack.get(DataComponents.SPECIAL_MINE));
            if (optional.isPresent()) {
                list = optional.get().instantiate(serverPlayer.serverLevel());
            }

            DimensionGenerator.GeneratedDimension generatedDimension = DimensionGenerator.generateDimension(serverPlayer.theGame(), list, optional);
            ResourceKey<LevelStem> resourceKey = generatedDimension.id();
            itemStack.set(DataComponents.DIMENSION_ID, resourceKey);
            itemStack.set(DataComponents.MINE_ACTIVE, Unit.INSTANCE);
            this.dimensionCreatedCallback.accept(resourceKey);
            serverPlayer.closeContainer();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, Blocks.MINE_CRAFTER);
    }

    @Override
    public void slotsChanged(Container container) {
        if (!this.isMineActive() && !this.isMineCompleted() && !this.isBossMine() && !this.serverLevel.isEmpty()) {
            if (this.getCraftingSlots().stream().noneMatch(mineCraftingSlot -> mineCraftingSlot.hasItem() && !mineCraftingSlot.randomSlot)
                && this.getDrawerSlots()
                    .stream()
                    .anyMatch(mineCraftingDrawerSlot -> mineCraftingDrawerSlot.hasItem() && mineCraftingDrawerSlot.couldBeAddedToMine())) {
                this.resultSlot.set(ItemStack.EMPTY);
            } else {
                List<WorldEffect> list = this.getCraftingEffects().distinct().toList();
                if (list.isEmpty()) {
                    this.resultSlot.set(ItemStack.EMPTY);
                } else {
                    ItemStack itemStack = new ItemStack(Items.MINE);
                    itemStack.set(DataComponents.WORLD_MODIFIERS, new WorldModifiers(list, false));
                    itemStack.set(DataComponents.ITEM_NAME, this.getLevelName());
                    this.resultSlot.set(itemStack);
                    this.broadcastChanges();
                }
            }
        }
    }

    private Component getLevelName() {
        int i = this.getNextLevel();
        return i == 0 ? Component.translatable("world.mine.next") : Component.translatableEscape("world.mine", i);
    }

    protected Stream<WorldEffect> getCraftingEffects() {
        Map<WorldEffectSet, WorldEffect> map = new HashMap<>();
        List<WorldEffect> list = this.craftingSlots
            .stream()
            .map(Slot::getItem)
            .map(itemStack -> itemStack.getOrDefault(DataComponents.WORLD_MODIFIERS, WorldModifiers.EMPTY).effects())
            .flatMap(Collection::stream)
            .toList();

        for (WorldEffect worldEffect : list) {
            for (WorldEffectSet worldEffectSet : worldEffect.inSets()) {
                if (worldEffectSet.exclusive()) {
                    map.put(worldEffectSet, worldEffect);
                }
            }
        }

        return list.stream().filter(worldEffectx -> !isSuperseded(worldEffectx, map));
    }

    private static boolean isSuperseded(WorldEffect worldEffect, Map<WorldEffectSet, WorldEffect> map) {
        for (WorldEffectSet worldEffectSet : worldEffect.inSets()) {
            if (worldEffectSet.exclusive() && map.get(worldEffectSet) != worldEffect) {
                return true;
            }
        }

        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(i);
        if (slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (i == this.resultSlot.index) {
                return ItemStack.EMPTY;
            }

            if (i > 0 && i <= this.craftingSlots.getLast().index) {
                slot.set(ItemStack.EMPTY);
                return ItemStack.EMPTY;
            }

            if (i >= this.drawerSlots.getFirst().index && i <= this.drawerSlots.getLast().index) {
                this.moveItemStackTo(itemStack2.copy(), this.nrOfRandomSlots, this.nrOfSlots + 1, false);
                return ItemStack.EMPTY;
            }
        }

        return itemStack;
    }

    @Override
    protected void doClick(int i, int j, ClickType clickType, Player player) {
        if ((clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) && (j == 0 || j == 1) && i == -999) {
            this.setCarried(ItemStack.EMPTY);
        }

        super.doClick(i, j, clickType, player);
    }

    public MineCraftingResultSlot getResultSlot() {
        return this.resultSlot;
    }

    public List<MineCraftingSlot> getCraftingSlots() {
        return this.craftingSlots;
    }

    public List<MineCraftingDrawerSlot> getDrawerSlots() {
        return this.drawerSlots;
    }

    public boolean isMineActive() {
        return this.resultSlot.hasItem() && this.resultSlot.getItem().get(DataComponents.MINE_ACTIVE) != null;
    }

    public boolean isMineCompleted() {
        return this.resultSlot.hasItem() && this.resultSlot.getItem().get(DataComponents.MINE_COMPLETED) != null;
    }

    public boolean wasMineSuccess() {
        return this.resultSlot.hasItem() && this.resultSlot.getItem().getOrDefault(DataComponents.MINE_COMPLETED, false);
    }

    public boolean allEffectsAreUnlocked() {
        return this.hintSlots.stream().noneMatch(Slot::hasItem);
    }

    @Override
    public void removed(Player player) {
        if (player instanceof ServerPlayer) {
            ItemStack itemStack = this.getCarried();
            if (!itemStack.isEmpty()) {
                this.setCarried(ItemStack.EMPTY);
            }
        }
    }
}

