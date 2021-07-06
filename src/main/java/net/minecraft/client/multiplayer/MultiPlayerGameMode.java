package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class MultiPlayerGameMode {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final ClientPacketListener connection;
    private BlockPos destroyBlockPos = new BlockPos(-1, -1, -1);
    private ItemStack destroyingItem = ItemStack.EMPTY;
    private float destroyProgress;
    private float destroyTicks;
    private int destroyDelay;
    private boolean isDestroying;
    private GameType localPlayerMode = GameType.DEFAULT_MODE;
    @Nullable
    private GameType previousLocalPlayerMode;
    private final Object2ObjectLinkedOpenHashMap<Pair<BlockPos, ServerboundPlayerActionPacket.Action>, Vec3> unAckedActions = new Object2ObjectLinkedOpenHashMap<>();
    private static final int MAX_ACTIONS_SIZE = 50;
    private int carriedIndex;

    public MultiPlayerGameMode(Minecraft minecraft, ClientPacketListener connection) {
        this.minecraft = minecraft;
        this.connection = connection;
    }

    /**
     * Sets player capabilities depending on current gametype. params: player
     */
    public void adjustPlayer(Player player) {
        this.localPlayerMode.updatePlayerAbilities(player.getAbilities());
    }

    public void setLocalMode(GameType localPlayerMode, @Nullable GameType previousLocalPlayerMode) {
        this.localPlayerMode = localPlayerMode;
        this.previousLocalPlayerMode = previousLocalPlayerMode;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    /**
     * Sets the game type for the player.
     */
    public void setLocalMode(GameType type) {
        if (type != this.localPlayerMode) {
            this.previousLocalPlayerMode = this.localPlayerMode;
        }

        this.localPlayerMode = type;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public boolean canHurtPlayer() {
        return this.localPlayerMode.isSurvival();
    }

    public boolean destroyBlock(BlockPos pos) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, pos, this.localPlayerMode)) {
            return false;
        }

        Level level = this.minecraft.level;
        BlockState blockState = level.getBlockState(pos);
        if (!this.minecraft.player.getMainHandItem().getItem().canAttackBlock(blockState, level, pos, this.minecraft.player)) {
            return false;
        }

        Block block = blockState.getBlock();
        if (block instanceof GameMasterBlock && !this.minecraft.player.canUseGameMasterBlocks()) {
            return false;
        }

        if (blockState.isAir()) {
            return false;
        }

        block.playerWillDestroy(level, pos, blockState, this.minecraft.player);
        FluidState fluidState = level.getFluidState(pos);
        boolean bl = level.setBlock(pos, fluidState.createLegacyBlock(), 11);
        if (bl) {
            block.destroy(level, pos, blockState);
        }

        return bl;
    }

    /**
     * Called when the player is hitting a block with an item.
     */
    public boolean startDestroyBlock(BlockPos loc, Direction face) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, loc, this.localPlayerMode)) {
            return false;
        }

        if (!this.minecraft.level.getWorldBorder().isWithinBounds(loc)) {
            return false;
        }

        if (this.localPlayerMode.isCreative()) {
            BlockState blockState = this.minecraft.level.getBlockState(loc);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, loc, blockState, 1.0F);
            this.sendBlockAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, loc, face);
            this.destroyBlock(loc);
            this.destroyDelay = 5;
        } else if (!this.isDestroying || !this.sameDestroyTarget(loc)) {
            if (this.isDestroying) {
                this.sendBlockAction(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, face);
            }

            BlockState blockState2 = this.minecraft.level.getBlockState(loc);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, loc, blockState2, 0.0F);
            this.sendBlockAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, loc, face);
            boolean bl = !blockState2.isAir();
            if (bl && this.destroyProgress == 0.0F) {
                blockState2.attack(this.minecraft.level, loc, this.minecraft.player);
            }

            if (bl && blockState2.getDestroyProgress(this.minecraft.player, this.minecraft.player.level, loc) >= 1.0F) {
                this.destroyBlock(loc);
            } else {
                this.isDestroying = true;
                this.destroyBlockPos = loc;
                this.destroyingItem = this.minecraft.player.getMainHandItem();
                this.destroyProgress = 0.0F;
                this.destroyTicks = 0.0F;
                this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, (int)(this.destroyProgress * 10.0F) - 1);
            }
        }

        return true;
    }

    /**
     * Resets current block damage
     */
    public void stopDestroyBlock() {
        if (this.isDestroying) {
            BlockState blockState = this.minecraft.level.getBlockState(this.destroyBlockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, this.destroyBlockPos, blockState, -1.0F);
            this.sendBlockAction(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, Direction.DOWN);
            this.isDestroying = false;
            this.destroyProgress = 0.0F;
            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, -1);
            this.minecraft.player.resetAttackStrengthTicker();
        }
    }

    public boolean continueDestroyBlock(BlockPos posBlock, Direction directionFacing) {
        this.ensureHasSentCarriedItem();
        if (this.destroyDelay > 0) {
            this.destroyDelay--;
            return true;
        }

        if (this.localPlayerMode.isCreative() && this.minecraft.level.getWorldBorder().isWithinBounds(posBlock)) {
            this.destroyDelay = 5;
            BlockState blockState = this.minecraft.level.getBlockState(posBlock);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, posBlock, blockState, 1.0F);
            this.sendBlockAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, posBlock, directionFacing);
            this.destroyBlock(posBlock);
            return true;
        }

        if (this.sameDestroyTarget(posBlock)) {
            BlockState blockState2 = this.minecraft.level.getBlockState(posBlock);
            if (blockState2.isAir()) {
                this.isDestroying = false;
                return false;
            }

            this.destroyProgress = this.destroyProgress + blockState2.getDestroyProgress(this.minecraft.player, this.minecraft.player.level, posBlock);
            if (this.destroyTicks % 4.0F == 0.0F) {
                SoundType soundType = blockState2.getSoundType();
                this.minecraft
                    .getSoundManager()
                    .play(
                        new SimpleSoundInstance(
                            soundType.getHitSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 8.0F, soundType.getPitch() * 0.5F, posBlock
                        )
                    );
            }

            this.destroyTicks++;
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, posBlock, blockState2, Mth.clamp(this.destroyProgress, 0.0F, 1.0F));
            if (this.destroyProgress >= 1.0F) {
                this.isDestroying = false;
                this.sendBlockAction(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, posBlock, directionFacing);
                this.destroyBlock(posBlock);
                this.destroyProgress = 0.0F;
                this.destroyTicks = 0.0F;
                this.destroyDelay = 5;
            }

            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, (int)(this.destroyProgress * 10.0F) - 1);
            return true;
        } else {
            return this.startDestroyBlock(posBlock, directionFacing);
        }
    }

    /**
     * player reach distance = 4F
     */
    public float getPickRange() {
        return this.localPlayerMode.isCreative() ? 5.0F : 4.5F;
    }

    public void tick() {
        this.ensureHasSentCarriedItem();
        if (this.connection.getConnection().isConnected()) {
            this.connection.getConnection().tick();
        } else {
            this.connection.getConnection().handleDisconnection();
        }
    }

    private boolean sameDestroyTarget(BlockPos pos) {
        ItemStack itemStack = this.minecraft.player.getMainHandItem();
        boolean bl = this.destroyingItem.isEmpty() && itemStack.isEmpty();
        if (!this.destroyingItem.isEmpty() && !itemStack.isEmpty()) {
            bl = itemStack.is(this.destroyingItem.getItem())
                && ItemStack.tagMatches(itemStack, this.destroyingItem)
                && (itemStack.isDamageableItem() || itemStack.getDamageValue() == this.destroyingItem.getDamageValue());
        }

        return pos.equals(this.destroyBlockPos) && bl;
    }

    /**
     * Syncs the current player item with the server
     */
    private void ensureHasSentCarriedItem() {
        int i = this.minecraft.player.getInventory().selected;
        if (i != this.carriedIndex) {
            this.carriedIndex = i;
            this.connection.send(new ServerboundSetCarriedItemPacket(this.carriedIndex));
        }
    }

    public InteractionResult useItemOn(LocalPlayer player, ClientLevel level, InteractionHand hand, BlockHitResult blockHitResult) {
        this.ensureHasSentCarriedItem();
        BlockPos blockPos = blockHitResult.getBlockPos();
        if (!this.minecraft.level.getWorldBorder().isWithinBounds(blockPos)) {
            return InteractionResult.FAIL;
        }

        ItemStack itemStack = player.getItemInHand(hand);
        if (this.localPlayerMode == GameType.SPECTATOR) {
            this.connection.send(new ServerboundUseItemOnPacket(hand, blockHitResult));
            return InteractionResult.SUCCESS;
        }

        boolean bl = !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
        boolean bl2 = player.isSecondaryUseActive() && bl;
        if (!bl2) {
            InteractionResult interactionResult = level.getBlockState(blockPos).use(level, player, hand, blockHitResult);
            if (interactionResult.consumesAction()) {
                this.connection.send(new ServerboundUseItemOnPacket(hand, blockHitResult));
                return interactionResult;
            }
        }

        this.connection.send(new ServerboundUseItemOnPacket(hand, blockHitResult));
        if (!itemStack.isEmpty() && !player.getCooldowns().isOnCooldown(itemStack.getItem())) {
            UseOnContext useOnContext = new UseOnContext(player, hand, blockHitResult);
            InteractionResult interactionResult2;
            if (this.localPlayerMode.isCreative()) {
                int i = itemStack.getCount();
                interactionResult2 = itemStack.useOn(useOnContext);
                itemStack.setCount(i);
            } else {
                interactionResult2 = itemStack.useOn(useOnContext);
            }

            return interactionResult2;
        } else {
            return InteractionResult.PASS;
        }
    }

    public InteractionResult useItem(Player player, Level level, InteractionHand hand) {
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        }

        this.ensureHasSentCarriedItem();
        this.connection
            .send(new ServerboundMovePlayerPacket.PosRot(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot(), player.isOnGround()));
        this.connection.send(new ServerboundUseItemPacket(hand));
        ItemStack itemStack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(itemStack.getItem())) {
            return InteractionResult.PASS;
        }

        InteractionResultHolder<ItemStack> interactionResultHolder = itemStack.use(level, player, hand);
        ItemStack itemStack2 = interactionResultHolder.getObject();
        if (itemStack2 != itemStack) {
            player.setItemInHand(hand, itemStack2);
        }

        return interactionResultHolder.getResult();
    }

    public LocalPlayer createPlayer(ClientLevel level, StatsCounter statsManager, ClientRecipeBook recipes) {
        return this.createPlayer(level, statsManager, recipes, false, false);
    }

    public LocalPlayer createPlayer(ClientLevel level, StatsCounter statsManager, ClientRecipeBook recipes, boolean wasShiftKeyDown, boolean wasSprinting) {
        return new LocalPlayer(this.minecraft, level, this.connection, statsManager, recipes, wasShiftKeyDown, wasSprinting);
    }

    /**
     * Attacks an entity
     */
    public void attack(Player player, Entity targetEntity) {
        this.ensureHasSentCarriedItem();
        this.connection.send(ServerboundInteractPacket.createAttackPacket(targetEntity, player.isShiftKeyDown()));
        if (this.localPlayerMode != GameType.SPECTATOR) {
            player.attack(targetEntity);
            player.resetAttackStrengthTicker();
        }
    }

    /**
     * Handles right clicking an entity, sends a packet to the server.
     */
    public InteractionResult interact(Player player, Entity target, InteractionHand hand) {
        this.ensureHasSentCarriedItem();
        this.connection.send(ServerboundInteractPacket.createInteractionPacket(target, player.isShiftKeyDown(), hand));
        return this.localPlayerMode == GameType.SPECTATOR ? InteractionResult.PASS : player.interactOn(target, hand);
    }

    /**
     * Handles right clicking an entity from the entities side, sends a packet to the server.
     */
    public InteractionResult interactAt(Player player, Entity target, EntityHitResult ray, InteractionHand hand) {
        this.ensureHasSentCarriedItem();
        Vec3 vec3 = ray.getLocation().subtract(target.getX(), target.getY(), target.getZ());
        this.connection.send(ServerboundInteractPacket.createInteractionPacket(target, player.isShiftKeyDown(), hand, vec3));
        return this.localPlayerMode == GameType.SPECTATOR ? InteractionResult.PASS : target.interactAt(player, vec3, hand);
    }

    public void handleInventoryMouseClick(int containerId, int slotId, int mouseButton, ClickType clickType, Player player) {
        AbstractContainerMenu abstractContainerMenu = player.containerMenu;
        NonNullList<Slot> nonNullList = abstractContainerMenu.slots;
        int i = nonNullList.size();
        List<ItemStack> list = Lists.newArrayListWithCapacity(i);

        for (Slot slot : nonNullList) {
            list.add(slot.getItem().copy());
        }

        abstractContainerMenu.clicked(slotId, mouseButton, clickType, player);
        Int2ObjectMap<ItemStack> int2ObjectMap = new Int2ObjectOpenHashMap<>();

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = list.get(j);
            ItemStack itemStack2 = nonNullList.get(j).getItem();
            if (!ItemStack.matches(itemStack, itemStack2)) {
                int2ObjectMap.put(j, itemStack2.copy());
            }
        }

        this.connection
            .send(
                new ServerboundContainerClickPacket(
                    containerId, abstractContainerMenu.getStateId(), slotId, mouseButton, clickType, abstractContainerMenu.getCarried().copy(), int2ObjectMap
                )
            );
    }

    public void handlePlaceRecipe(int containerId, Recipe<?> recipe, boolean placeAll) {
        this.connection.send(new ServerboundPlaceRecipePacket(containerId, recipe, placeAll));
    }

    /**
     * GuiEnchantment uses this during multiplayer to tell PlayerControllerMP to send a packet indicating the enchantment action the player has taken.
     */
    public void handleInventoryButtonClick(int containerId, int buttonId) {
        this.connection.send(new ServerboundContainerButtonClickPacket(containerId, buttonId));
    }

    /**
     * Used in PlayerControllerMP to update the server with an ItemStack in a slot.
     */
    public void handleCreativeModeItemAdd(ItemStack stack, int slotId) {
        if (this.localPlayerMode.isCreative()) {
            this.connection.send(new ServerboundSetCreativeModeSlotPacket(slotId, stack));
        }
    }

    /**
     * Sends a Packet107 to the server to drop the item on the ground
     */
    public void handleCreativeModeItemDrop(ItemStack stack) {
        if (this.localPlayerMode.isCreative() && !stack.isEmpty()) {
            this.connection.send(new ServerboundSetCreativeModeSlotPacket(-1, stack));
        }
    }

    public void releaseUsingItem(Player player) {
        this.ensureHasSentCarriedItem();
        this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN));
        player.releaseUsingItem();
    }

    public boolean hasExperience() {
        return this.localPlayerMode.isSurvival();
    }

    /**
     * Checks if the player is not creative, used for checking if it should break a block instantly
     */
    public boolean hasMissTime() {
        return !this.localPlayerMode.isCreative();
    }

    /**
     * returns true if player is in creative mode
     */
    public boolean hasInfiniteItems() {
        return this.localPlayerMode.isCreative();
    }

    /**
     * true for hitting entities far away.
     */
    public boolean hasFarPickRange() {
        return this.localPlayerMode.isCreative();
    }

    /**
     * Checks if the player is riding a horse, used to chose the GUI to open
     */
    public boolean isServerControlledInventory() {
        return this.minecraft.player.isPassenger() && this.minecraft.player.getVehicle() instanceof AbstractHorse;
    }

    public boolean isAlwaysFlying() {
        return this.localPlayerMode == GameType.SPECTATOR;
    }

    @Nullable
    public GameType getPreviousPlayerMode() {
        return this.previousLocalPlayerMode;
    }

    public GameType getPlayerMode() {
        return this.localPlayerMode;
    }

    /**
     * Return isHittingBlock
     */
    public boolean isDestroying() {
        return this.isDestroying;
    }

    public void handlePickItem(int index) {
        this.connection.send(new ServerboundPickItemPacket(index));
    }

    private void sendBlockAction(ServerboundPlayerActionPacket.Action action, BlockPos pos, Direction dir) {
        LocalPlayer localPlayer = this.minecraft.player;
        this.unAckedActions.put(Pair.of(pos, action), localPlayer.position());
        this.connection.send(new ServerboundPlayerActionPacket(action, pos, dir));
    }

    public void handleBlockBreakAck(ClientLevel level, BlockPos pos, BlockState block, ServerboundPlayerActionPacket.Action action, boolean successful) {
        Vec3 vec3 = this.unAckedActions.remove(Pair.of(pos, action));
        BlockState blockState = level.getBlockState(pos);
        if ((vec3 == null || !successful || action != ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK && blockState != block) && blockState != block) {
            level.setKnownState(pos, block);
            Player player = this.minecraft.player;
            if (vec3 != null && level == player.level && player.isColliding(pos, block)) {
                player.absMoveTo(vec3.x, vec3.y, vec3.z);
            }
        }

        while (this.unAckedActions.size() >= 50) {
            Pair<BlockPos, ServerboundPlayerActionPacket.Action> pair = this.unAckedActions.firstKey();
            this.unAckedActions.removeFirst();
            LOGGER.error("Too many unacked block actions, dropping {}", pair);
        }
    }
}

