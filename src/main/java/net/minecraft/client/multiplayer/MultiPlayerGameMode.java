package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Iterator;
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
import net.minecraft.network.protocol.Packet;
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
    private ItemStack destroyingItem;
    private float destroyProgress;
    private float destroyTicks;
    private int destroyDelay;
    private boolean isDestroying;
    private GameType localPlayerMode;
    @Nullable
    private GameType previousLocalPlayerMode;
    private final Object2ObjectLinkedOpenHashMap<Pair<BlockPos, ServerboundPlayerActionPacket.Action>, Vec3> unAckedActions;
    private static final int MAX_ACTIONS_SIZE = 50;
    private int carriedIndex;

    public MultiPlayerGameMode(Minecraft minecraft, ClientPacketListener clientPacketListener) {
        this.destroyingItem = ItemStack.EMPTY;
        this.localPlayerMode = GameType.DEFAULT_MODE;
        this.unAckedActions = new Object2ObjectLinkedOpenHashMap();
        this.minecraft = minecraft;
        this.connection = clientPacketListener;
    }

    public void adjustPlayer(Player player) {
        this.localPlayerMode.updatePlayerAbilities(player.getAbilities());
    }

    public void setLocalMode(GameType gameType, @Nullable GameType gameType2) {
        this.localPlayerMode = gameType;
        this.previousLocalPlayerMode = gameType2;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public void setLocalMode(GameType gameType) {
        if (gameType != this.localPlayerMode) {
            this.previousLocalPlayerMode = this.localPlayerMode;
        }

        this.localPlayerMode = gameType;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public boolean canHurtPlayer() {
        return this.localPlayerMode.isSurvival();
    }

    public boolean destroyBlock(BlockPos blockPos) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, blockPos, this.localPlayerMode)) {
            return false;
        } else {
            Level level = this.minecraft.level;
            BlockState blockState = level.getBlockState(blockPos);
            if (!this.minecraft.player.getMainHandItem().getItem().canAttackBlock(blockState, level, blockPos, this.minecraft.player)) {
                return false;
            } else {
                Block block = blockState.getBlock();
                if (block instanceof GameMasterBlock && !this.minecraft.player.canUseGameMasterBlocks()) {
                    return false;
                } else if (blockState.isAir()) {
                    return false;
                } else {
                    block.playerWillDestroy(level, blockPos, blockState, this.minecraft.player);
                    FluidState fluidState = level.getFluidState(blockPos);
                    boolean bl = level.setBlock(blockPos, fluidState.createLegacyBlock(), 11);
                    if (bl) {
                        block.destroy(level, blockPos, blockState);
                    }

                    return bl;
                }
            }
        }
    }

    public boolean startDestroyBlock(BlockPos blockPos, Direction direction) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, blockPos, this.localPlayerMode)) {
            return false;
        } else if (!this.minecraft.level.getWorldBorder().isWithinBounds(blockPos)) {
            return false;
        } else {
            BlockState blockState2;
            if (this.localPlayerMode.isCreative()) {
                blockState2 = this.minecraft.level.getBlockState(blockPos);
                this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState2, 1.0F);
                this.sendBlockAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction);
                this.destroyBlock(blockPos);
                this.destroyDelay = 5;
            } else if (!this.isDestroying || !this.sameDestroyTarget(blockPos)) {
                if (this.isDestroying) {
                    this.sendBlockAction(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, direction);
                }

                blockState2 = this.minecraft.level.getBlockState(blockPos);
                this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState2, 0.0F);
                this.sendBlockAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction);
                boolean bl = !blockState2.isAir();
                if (bl && this.destroyProgress == 0.0F) {
                    blockState2.attack(this.minecraft.level, blockPos, this.minecraft.player);
                }

                if (bl && blockState2.getDestroyProgress(this.minecraft.player, this.minecraft.player.level, blockPos) >= 1.0F) {
                    this.destroyBlock(blockPos);
                } else {
                    this.isDestroying = true;
                    this.destroyBlockPos = blockPos;
                    this.destroyingItem = this.minecraft.player.getMainHandItem();
                    this.destroyProgress = 0.0F;
                    this.destroyTicks = 0.0F;
                    this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, (int)(this.destroyProgress * 10.0F) - 1);
                }
            }

            return true;
        }
    }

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

    public boolean continueDestroyBlock(BlockPos blockPos, Direction direction) {
        this.ensureHasSentCarriedItem();
        if (this.destroyDelay > 0) {
            --this.destroyDelay;
            return true;
        } else {
            BlockState blockState2;
            if (this.localPlayerMode.isCreative() && this.minecraft.level.getWorldBorder().isWithinBounds(blockPos)) {
                this.destroyDelay = 5;
                blockState2 = this.minecraft.level.getBlockState(blockPos);
                this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState2, 1.0F);
                this.sendBlockAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction);
                this.destroyBlock(blockPos);
                return true;
            } else if (this.sameDestroyTarget(blockPos)) {
                blockState2 = this.minecraft.level.getBlockState(blockPos);
                if (blockState2.isAir()) {
                    this.isDestroying = false;
                    return false;
                } else {
                    this.destroyProgress += blockState2.getDestroyProgress(this.minecraft.player, this.minecraft.player.level, blockPos);
                    if (this.destroyTicks % 4.0F == 0.0F) {
                        SoundType soundType = blockState2.getSoundType();
                        this.minecraft.getSoundManager().play(new SimpleSoundInstance(soundType.getHitSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 8.0F, soundType.getPitch() * 0.5F, blockPos));
                    }

                    ++this.destroyTicks;
                    this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState2, Mth.clamp(this.destroyProgress, 0.0F, 1.0F));
                    if (this.destroyProgress >= 1.0F) {
                        this.isDestroying = false;
                        this.sendBlockAction(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, blockPos, direction);
                        this.destroyBlock(blockPos);
                        this.destroyProgress = 0.0F;
                        this.destroyTicks = 0.0F;
                        this.destroyDelay = 5;
                    }

                    this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, (int)(this.destroyProgress * 10.0F) - 1);
                    return true;
                }
            } else {
                return this.startDestroyBlock(blockPos, direction);
            }
        }
    }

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

    private boolean sameDestroyTarget(BlockPos blockPos) {
        ItemStack itemStack = this.minecraft.player.getMainHandItem();
        boolean bl = this.destroyingItem.isEmpty() && itemStack.isEmpty();
        if (!this.destroyingItem.isEmpty() && !itemStack.isEmpty()) {
            bl = itemStack.is(this.destroyingItem.getItem()) && ItemStack.tagMatches(itemStack, this.destroyingItem) && (itemStack.isDamageableItem() || itemStack.getDamageValue() == this.destroyingItem.getDamageValue());
        }

        return blockPos.equals(this.destroyBlockPos) && bl;
    }

    private void ensureHasSentCarriedItem() {
        int i = this.minecraft.player.getInventory().selected;
        if (i != this.carriedIndex) {
            this.carriedIndex = i;
            this.connection.send((Packet)(new ServerboundSetCarriedItemPacket(this.carriedIndex)));
        }

    }

    public InteractionResult useItemOn(LocalPlayer localPlayer, ClientLevel clientLevel, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        this.ensureHasSentCarriedItem();
        BlockPos blockPos = blockHitResult.getBlockPos();
        if (!this.minecraft.level.getWorldBorder().isWithinBounds(blockPos)) {
            return InteractionResult.FAIL;
        } else {
            ItemStack itemStack = localPlayer.getItemInHand(interactionHand);
            if (this.localPlayerMode == GameType.SPECTATOR) {
                this.connection.send((Packet)(new ServerboundUseItemOnPacket(interactionHand, blockHitResult)));
                return InteractionResult.SUCCESS;
            } else {
                boolean bl = !localPlayer.getMainHandItem().isEmpty() || !localPlayer.getOffhandItem().isEmpty();
                boolean bl2 = localPlayer.isSecondaryUseActive() && bl;
                InteractionResult interactionResult3;
                if (!bl2) {
                    interactionResult3 = clientLevel.getBlockState(blockPos).use(clientLevel, localPlayer, interactionHand, blockHitResult);
                    if (interactionResult3.consumesAction()) {
                        this.connection.send((Packet)(new ServerboundUseItemOnPacket(interactionHand, blockHitResult)));
                        return interactionResult3;
                    }
                }

                this.connection.send((Packet)(new ServerboundUseItemOnPacket(interactionHand, blockHitResult)));
                if (!itemStack.isEmpty() && !localPlayer.getCooldowns().isOnCooldown(itemStack.getItem())) {
                    UseOnContext useOnContext = new UseOnContext(localPlayer, interactionHand, blockHitResult);
                    if (this.localPlayerMode.isCreative()) {
                        int i = itemStack.getCount();
                        interactionResult3 = itemStack.useOn(useOnContext);
                        itemStack.setCount(i);
                    } else {
                        interactionResult3 = itemStack.useOn(useOnContext);
                    }

                    return interactionResult3;
                } else {
                    return InteractionResult.PASS;
                }
            }
        }
    }

    public InteractionResult useItem(Player player, Level level, InteractionHand interactionHand) {
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        } else {
            this.ensureHasSentCarriedItem();
            this.connection.send((Packet)(new ServerboundMovePlayerPacket.PosRot(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot(), player.isOnGround())));
            this.connection.send((Packet)(new ServerboundUseItemPacket(interactionHand)));
            ItemStack itemStack = player.getItemInHand(interactionHand);
            if (player.getCooldowns().isOnCooldown(itemStack.getItem())) {
                return InteractionResult.PASS;
            } else {
                InteractionResultHolder<ItemStack> interactionResultHolder = itemStack.use(level, player, interactionHand);
                ItemStack itemStack2 = (ItemStack)interactionResultHolder.getObject();
                if (itemStack2 != itemStack) {
                    player.setItemInHand(interactionHand, itemStack2);
                }

                return interactionResultHolder.getResult();
            }
        }
    }

    public LocalPlayer createPlayer(ClientLevel clientLevel, StatsCounter statsCounter, ClientRecipeBook clientRecipeBook) {
        return this.createPlayer(clientLevel, statsCounter, clientRecipeBook, false, false);
    }

    public LocalPlayer createPlayer(ClientLevel clientLevel, StatsCounter statsCounter, ClientRecipeBook clientRecipeBook, boolean bl, boolean bl2) {
        return new LocalPlayer(this.minecraft, clientLevel, this.connection, statsCounter, clientRecipeBook, bl, bl2);
    }

    public void attack(Player player, Entity entity) {
        this.ensureHasSentCarriedItem();
        this.connection.send((Packet)ServerboundInteractPacket.createAttackPacket(entity, player.isShiftKeyDown()));
        if (this.localPlayerMode != GameType.SPECTATOR) {
            player.attack(entity);
            player.resetAttackStrengthTicker();
        }

    }

    public InteractionResult interact(Player player, Entity entity, InteractionHand interactionHand) {
        this.ensureHasSentCarriedItem();
        this.connection.send((Packet)ServerboundInteractPacket.createInteractionPacket(entity, player.isShiftKeyDown(), interactionHand));
        return this.localPlayerMode == GameType.SPECTATOR ? InteractionResult.PASS : player.interactOn(entity, interactionHand);
    }

    public InteractionResult interactAt(Player player, Entity entity, EntityHitResult entityHitResult, InteractionHand interactionHand) {
        this.ensureHasSentCarriedItem();
        Vec3 vec3 = entityHitResult.getLocation().subtract(entity.getX(), entity.getY(), entity.getZ());
        this.connection.send((Packet)ServerboundInteractPacket.createInteractionPacket(entity, player.isShiftKeyDown(), interactionHand, vec3));
        return this.localPlayerMode == GameType.SPECTATOR ? InteractionResult.PASS : entity.interactAt(player, vec3, interactionHand);
    }

    public void handleInventoryMouseClick(int i, int j, int k, ClickType clickType, Player player) {
        AbstractContainerMenu abstractContainerMenu = player.containerMenu;
        NonNullList<Slot> nonNullList = abstractContainerMenu.slots;
        int l = nonNullList.size();
        List<ItemStack> list = Lists.newArrayListWithCapacity(l);
        Iterator var10 = nonNullList.iterator();

        while(var10.hasNext()) {
            Slot slot = (Slot)var10.next();
            list.add(slot.getItem().copy());
        }

        abstractContainerMenu.clicked(j, k, clickType, player);
        Int2ObjectMap<ItemStack> int2ObjectMap = new Int2ObjectOpenHashMap();

        for(int m = 0; m < l; ++m) {
            ItemStack itemStack = (ItemStack)list.get(m);
            ItemStack itemStack2 = ((Slot)nonNullList.get(m)).getItem();
            if (!ItemStack.matches(itemStack, itemStack2)) {
                int2ObjectMap.put(m, itemStack2.copy());
            }
        }

        this.connection.send((Packet)(new ServerboundContainerClickPacket(i, abstractContainerMenu.getStateId(), j, k, clickType, abstractContainerMenu.getCarried().copy(), int2ObjectMap)));
    }

    public void handlePlaceRecipe(int i, Recipe<?> recipe, boolean bl) {
        this.connection.send((Packet)(new ServerboundPlaceRecipePacket(i, recipe, bl)));
    }

    public void handleInventoryButtonClick(int i, int j) {
        this.connection.send((Packet)(new ServerboundContainerButtonClickPacket(i, j)));
    }

    public void handleCreativeModeItemAdd(ItemStack itemStack, int i) {
        if (this.localPlayerMode.isCreative()) {
            this.connection.send((Packet)(new ServerboundSetCreativeModeSlotPacket(i, itemStack)));
        }

    }

    public void handleCreativeModeItemDrop(ItemStack itemStack) {
        if (this.localPlayerMode.isCreative() && !itemStack.isEmpty()) {
            this.connection.send((Packet)(new ServerboundSetCreativeModeSlotPacket(-1, itemStack)));
        }

    }

    public void releaseUsingItem(Player player) {
        this.ensureHasSentCarriedItem();
        this.connection.send((Packet)(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN)));
        player.releaseUsingItem();
    }

    public boolean hasExperience() {
        return this.localPlayerMode.isSurvival();
    }

    public boolean hasMissTime() {
        return !this.localPlayerMode.isCreative();
    }

    public boolean hasInfiniteItems() {
        return this.localPlayerMode.isCreative();
    }

    public boolean hasFarPickRange() {
        return this.localPlayerMode.isCreative();
    }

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

    public boolean isDestroying() {
        return this.isDestroying;
    }

    public void handlePickItem(int i) {
        this.connection.send((Packet)(new ServerboundPickItemPacket(i)));
    }

    private void sendBlockAction(ServerboundPlayerActionPacket.Action action, BlockPos blockPos, Direction direction) {
        LocalPlayer localPlayer = this.minecraft.player;
        this.unAckedActions.put(Pair.of(blockPos, action), localPlayer.position());
        this.connection.send((Packet)(new ServerboundPlayerActionPacket(action, blockPos, direction)));
    }

    public void handleBlockBreakAck(ClientLevel clientLevel, BlockPos blockPos, BlockState blockState, ServerboundPlayerActionPacket.Action action, boolean bl) {
        Vec3 vec3 = (Vec3)this.unAckedActions.remove(Pair.of(blockPos, action));
        BlockState blockState2 = clientLevel.getBlockState(blockPos);
        if ((vec3 == null || !bl || action != ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK && blockState2 != blockState) && blockState2 != blockState) {
            clientLevel.setKnownState(blockPos, blockState);
            Player player = this.minecraft.player;
            if (vec3 != null && clientLevel == player.level && player.isColliding(blockPos, blockState)) {
                player.absMoveTo(vec3.x, vec3.y, vec3.z);
            }
        }

        while(this.unAckedActions.size() >= 50) {
            Pair<BlockPos, ServerboundPlayerActionPacket.Action> pair = (Pair)this.unAckedActions.firstKey();
            this.unAckedActions.removeFirst();
            LOGGER.error((String)"Too many unacked block actions, dropping {}", (Object)pair);
        }

    }
}

