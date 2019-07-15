package net.minecraft.client;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.JigsawBlock;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PickItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseItemC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.PlayerStats;
import net.minecraft.unmapped.C_51819416;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientPlayerInteractionManager {
    private static final Logger f_85803820 = LogManager.getLogger();
    private final Minecraft minecraft;
    private final ClientPlayNetworkHandler networkHandler;
    private BlockPos target = new BlockPos(-1, -1, -1);
    private ItemStack miningTool = ItemStack.EMPTY;
    private float miningProgress;
    private float miningSoundTimer;
    private int miningCooldown;
    private boolean isMiningBlock;
    private GameMode gameMode = GameMode.SURVIVAL;
    private final Object2ObjectLinkedOpenHashMap<Pair<BlockPos, PlayerHandActionC2SPacket.Action>, C_51819416> f_78955381 = new Object2ObjectLinkedOpenHashMap<>();
    private int selectedHotbarSlot;

    public ClientPlayerInteractionManager(Minecraft minecraft, ClientPlayNetworkHandler clientPlayNetworkHandler) {
        this.minecraft = minecraft;
        this.networkHandler = clientPlayNetworkHandler;
    }

    public static void instaMineBlock(
        Minecraft minecraft, ClientPlayerInteractionManager clientPlayerInteractionManager, BlockPos blockPos, Direction direction
    ) {
        if (!minecraft.world.extinguishFire(minecraft.player, blockPos, direction)) {
            clientPlayerInteractionManager.finishMiningBlock(blockPos);
        }
    }

    public void adjustPlayer(PlayerEntity playerEntity) {
        this.gameMode.apply(playerEntity.abilities);
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        this.gameMode.apply(this.minecraft.player.abilities);
    }

    public boolean hasStatusBars() {
        return this.gameMode.isSurvival();
    }

    public boolean finishMiningBlock(BlockPos blockPos) {
        if (this.minecraft.player.m_05915060(this.minecraft.world, blockPos, this.gameMode)) {
            return false;
        }

        World world = this.minecraft.world;
        BlockState blockState = world.getBlockState(blockPos);
        if (!this.minecraft.player.getItemInMainHand().getItem().canMineBlock(blockState, world, blockPos, this.minecraft.player)) {
            return false;
        }

        Block block = blockState.getBlock();
        if ((block instanceof CommandBlock || block instanceof StructureBlock || block instanceof JigsawBlock) && !this.minecraft.player.canUseMasterBlocks()) {
            return false;
        }

        if (blockState.isAir()) {
            return false;
        }

        block.beforeMinedByPlayer(world, blockPos, blockState, this.minecraft.player);
        FluidState fluidState = world.getFluidState(blockPos);
        boolean bl = world.setBlockState(blockPos, fluidState.getLegacyBlockState(), 11);
        if (bl) {
            block.onBroken(world, blockPos, blockState);
        }

        return bl;
    }

    public boolean startMiningBlock(BlockPos blockPos, Direction direction) {
        if (this.minecraft.player.m_05915060(this.minecraft.world, blockPos, this.gameMode)) {
            return false;
        }

        if (!this.minecraft.world.getWorldBorder().contains(blockPos)) {
            return false;
        }

        if (this.gameMode.isCreative()) {
            BlockState blockState = this.minecraft.world.getBlockState(blockPos);
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, blockState, 1.0F);
            this.m_84218003(PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, direction);
            instaMineBlock(this.minecraft, this, blockPos, direction);
            this.miningCooldown = 5;
        } else if (!this.isMiningBlock || !this.isMiningBlock(blockPos)) {
            if (this.isMiningBlock) {
                this.m_84218003(PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK, this.target, direction);
            }

            BlockState blockState2 = this.minecraft.world.getBlockState(blockPos);
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, blockState2, 0.0F);
            this.m_84218003(PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, direction);
            boolean bl = !blockState2.isAir();
            if (bl && this.miningProgress == 0.0F) {
                blockState2.startMining(this.minecraft.world, blockPos, this.minecraft.player);
            }

            if (bl && blockState2.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, blockPos) >= 1.0F) {
                this.finishMiningBlock(blockPos);
            } else {
                this.isMiningBlock = true;
                this.target = blockPos;
                this.miningTool = this.minecraft.player.getItemInMainHand();
                this.miningProgress = 0.0F;
                this.miningSoundTimer = 0.0F;
                this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.target, (int)(this.miningProgress * 10.0F) - 1);
            }
        }

        return true;
    }

    public void stopMiningBlock() {
        if (this.isMiningBlock) {
            BlockState blockState = this.minecraft.world.getBlockState(this.target);
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, this.target, blockState, -1.0F);
            this.m_84218003(PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK, this.target, Direction.DOWN);
            this.isMiningBlock = false;
            this.miningProgress = 0.0F;
            this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.target, -1);
            this.minecraft.player.resetLastAttackedTicks();
        }
    }

    public boolean tickBlockMining(BlockPos blockPos, Direction direction) {
        this.updateSelectedHotbarSlot();
        if (this.miningCooldown > 0) {
            this.miningCooldown--;
            return true;
        }

        if (this.gameMode.isCreative() && this.minecraft.world.getWorldBorder().contains(blockPos)) {
            this.miningCooldown = 5;
            BlockState blockState = this.minecraft.world.getBlockState(blockPos);
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, blockState, 1.0F);
            this.m_84218003(PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, direction);
            instaMineBlock(this.minecraft, this, blockPos, direction);
            return true;
        }

        if (this.isMiningBlock(blockPos)) {
            BlockState blockState2 = this.minecraft.world.getBlockState(blockPos);
            if (blockState2.isAir()) {
                this.isMiningBlock = false;
                return false;
            }

            this.miningProgress = this.miningProgress + blockState2.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, blockPos);
            if (this.miningSoundTimer % 4.0F == 0.0F) {
                BlockSounds blockSounds = blockState2.m_40112543();
                this.minecraft
                    .getSoundManager()
                    .play(
                        new SimpleSoundInstance(
                            blockSounds.getHitting(), SoundCategory.ANIMALS, (blockSounds.getVolume() + 1.0F) / 8.0F, blockSounds.getPitch() * 0.5F, blockPos
                        )
                    );
            }

            this.miningSoundTimer++;
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, blockState2, MathHelper.clamp(this.miningProgress, 0.0F, 1.0F));
            if (this.miningProgress >= 1.0F) {
                this.isMiningBlock = false;
                this.m_84218003(PlayerHandActionC2SPacket.Action.STOP_DESTROY_BLOCK, blockPos, direction);
                this.finishMiningBlock(blockPos);
                this.miningProgress = 0.0F;
                this.miningSoundTimer = 0.0F;
                this.miningCooldown = 5;
            }

            this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.target, (int)(this.miningProgress * 10.0F) - 1);
            return true;
        } else {
            return this.startMiningBlock(blockPos, direction);
        }
    }

    public float getReach() {
        return this.gameMode.isCreative() ? 5.0F : 4.5F;
    }

    public void tick() {
        this.updateSelectedHotbarSlot();
        if (this.networkHandler.getConnection().isConnected()) {
            this.networkHandler.getConnection().tick();
        } else {
            this.networkHandler.getConnection().handleDisconnection();
        }
    }

    private boolean isMiningBlock(BlockPos blockPos) {
        ItemStack itemStack = this.minecraft.player.getItemInMainHand();
        boolean bl = this.miningTool.isEmpty() && itemStack.isEmpty();
        if (!this.miningTool.isEmpty() && !itemStack.isEmpty()) {
            bl = itemStack.getItem() == this.miningTool.getItem()
                && ItemStack.matchesNbt(itemStack, this.miningTool)
                && (itemStack.isDamageable() || itemStack.getDamage() == this.miningTool.getDamage());
        }

        return blockPos.equals(this.target) && bl;
    }

    private void updateSelectedHotbarSlot() {
        int i = this.minecraft.player.inventory.selectedSlot;
        if (i != this.selectedHotbarSlot) {
            this.selectedHotbarSlot = i;
            this.networkHandler.sendPacket(new SelectSlotC2SPacket(this.selectedHotbarSlot));
        }
    }

    public InteractionResult useBlock(
        LocalClientPlayerEntity localClientPlayerEntity, ClientWorld clientWorld, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        this.updateSelectedHotbarSlot();
        BlockPos blockPos = blockHitResult.getPos();
        Vec3d vec3d = blockHitResult.getFacePos();
        if (!this.minecraft.world.getWorldBorder().contains(blockPos)) {
            return InteractionResult.FAIL;
        }

        ItemStack itemStack = localClientPlayerEntity.getItemInHand(interactionHand);
        if (this.gameMode == GameMode.SPECTATOR) {
            this.networkHandler.sendPacket(new PlayerUseBlockC2SPacket(interactionHand, blockHitResult));
            return InteractionResult.SUCCESS;
        }

        boolean bl = !localClientPlayerEntity.getItemInMainHand().isEmpty() || !localClientPlayerEntity.getItemInOffHand().isEmpty();
        boolean bl2 = localClientPlayerEntity.isSneaking() && bl;
        if (!bl2 && clientWorld.getBlockState(blockPos).use(clientWorld, localClientPlayerEntity, interactionHand, blockHitResult)) {
            this.networkHandler.sendPacket(new PlayerUseBlockC2SPacket(interactionHand, blockHitResult));
            return InteractionResult.SUCCESS;
        }

        this.networkHandler.sendPacket(new PlayerUseBlockC2SPacket(interactionHand, blockHitResult));
        if (!itemStack.isEmpty() && !localClientPlayerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
            ItemUseContext itemUseContext = new ItemUseContext(localClientPlayerEntity, interactionHand, blockHitResult);
            InteractionResult interactionResult;
            if (this.gameMode.isCreative()) {
                int i = itemStack.getSize();
                interactionResult = itemStack.useOn(itemUseContext);
                itemStack.setSize(i);
            } else {
                interactionResult = itemStack.useOn(itemUseContext);
            }

            return interactionResult;
        } else {
            return InteractionResult.PASS;
        }
    }

    public InteractionResult useItem(PlayerEntity playerEntity, World world, InteractionHand interactionHand) {
        if (this.gameMode == GameMode.SPECTATOR) {
            return InteractionResult.PASS;
        }

        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerUseItemC2SPacket(interactionHand));
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (playerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
            return InteractionResult.PASS;
        }

        int i = itemStack.getSize();
        InteractionResultHolder<ItemStack> interactionResultHolder = itemStack.startUsing(world, playerEntity, interactionHand);
        ItemStack itemStack2 = interactionResultHolder.getObject();
        if (itemStack2 != itemStack || itemStack2.getSize() != i) {
            playerEntity.setItemInHand(interactionHand, itemStack2);
        }

        return interactionResultHolder.getResult();
    }

    public LocalClientPlayerEntity createPlayer(ClientWorld clientWorld, PlayerStats playerStats, ClientRecipeBook clientRecipeBook) {
        return new LocalClientPlayerEntity(this.minecraft, clientWorld, this.networkHandler, playerStats, clientRecipeBook);
    }

    public void attackEntity(PlayerEntity playerEntity, Entity entity) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(entity));
        if (this.gameMode != GameMode.SPECTATOR) {
            playerEntity.attack(entity);
            playerEntity.resetLastAttackedTicks();
        }
    }

    public InteractionResult interactEntity(PlayerEntity playerEntity, Entity entity, InteractionHand interactionHand) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(entity, interactionHand));
        return this.gameMode == GameMode.SPECTATOR ? InteractionResult.PASS : playerEntity.interact(entity, interactionHand);
    }

    public InteractionResult interactEntityAt(PlayerEntity playerEntity, Entity entity, EntityHitResult entityHitResult, InteractionHand interactionHand) {
        this.updateSelectedHotbarSlot();
        Vec3d vec3d = entityHitResult.getFacePos().subtract(entity.x, entity.y, entity.z);
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(entity, interactionHand, vec3d));
        return this.gameMode == GameMode.SPECTATOR ? InteractionResult.PASS : entity.interactAt(playerEntity, vec3d, interactionHand);
    }

    public ItemStack clickSlot(int i, int j, int k, ActionType actionType, PlayerEntity playerEntity) {
        short s = playerEntity.menu.nextInteractionId(playerEntity.inventory);
        ItemStack itemStack = playerEntity.menu.onClickSlot(j, k, actionType, playerEntity);
        this.networkHandler.sendPacket(new InventoryMenuClickSlotC2SPacket(i, j, k, actionType, itemStack, s));
        return itemStack;
    }

    public void placeRecipe(int i, Recipe<?> recipe, boolean bl) {
        this.networkHandler.sendPacket(new PlaceRecipeC2SPacket(i, recipe, bl));
    }

    public void clickMenuButton(int i, int j) {
        this.networkHandler.sendPacket(new MenuClickButtonC2SPacket(i, j));
    }

    public void addItemToCreativeMenu(ItemStack itemStack, int i) {
        if (this.gameMode.isCreative()) {
            this.networkHandler.sendPacket(new CreativeMenuSlotC2SPacket(i, itemStack));
        }
    }

    public void dropItemFromCreativeMenu(ItemStack itemStack) {
        if (this.gameMode.isCreative() && !itemStack.isEmpty()) {
            this.networkHandler.sendPacket(new CreativeMenuSlotC2SPacket(-1, itemStack));
        }
    }

    public void stopUsingHand(PlayerEntity playerEntity) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
        playerEntity.stopUsingItem();
    }

    public boolean hasXpBar() {
        return this.gameMode.isSurvival();
    }

    public boolean hasAttackCooldown() {
        return !this.gameMode.isCreative();
    }

    public boolean hasCreativeInventory() {
        return this.gameMode.isCreative();
    }

    public boolean hasExtendedReach() {
        return this.gameMode.isCreative();
    }

    public boolean hasRidingInventory() {
        return this.minecraft.player.isRiding() && this.minecraft.player.getMount() instanceof HorseBaseEntity;
    }

    public boolean isSpectator() {
        return this.gameMode == GameMode.SPECTATOR;
    }

    public GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isMiningBlock() {
        return this.isMiningBlock;
    }

    public void pickItem(int i) {
        this.networkHandler.sendPacket(new PickItemC2SPacket(i));
    }

    private void m_84218003(PlayerHandActionC2SPacket.Action action, BlockPos blockPos, Direction direction) {
        LocalClientPlayerEntity localClientPlayerEntity = this.minecraft.player;
        this.f_78955381
            .put(Pair.of(blockPos, action), new C_51819416(localClientPlayerEntity.m_91583273(), localClientPlayerEntity.pitch, localClientPlayerEntity.yaw));
        this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(action, blockPos, direction));
    }

    public void m_43434596(ClientWorld clientWorld, BlockPos blockPos, BlockState blockState, PlayerHandActionC2SPacket.Action action, boolean bl) {
        C_51819416 c_51819416 = this.f_78955381.remove(Pair.of(blockPos, action));
        if (c_51819416 == null || !bl || action != PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK && clientWorld.getBlockState(blockPos) != blockState) {
            clientWorld.setBlockStateFromPacket(blockPos, blockState);
            if (c_51819416 != null) {
                Vec3d vec3d = c_51819416.m_90456232();
                this.minecraft.player.updatePositionAndAngles(vec3d.x, vec3d.y, vec3d.z, c_51819416.m_94525333(), c_51819416.m_41083670());
            }
        }

        while (this.f_78955381.size() >= 50) {
            Pair<BlockPos, PlayerHandActionC2SPacket.Action> pair = this.f_78955381.firstKey();
            this.f_78955381.removeFirst();
            f_85803820.error("Too many unacked block actions, dropping " + pair);
        }
    }
}

