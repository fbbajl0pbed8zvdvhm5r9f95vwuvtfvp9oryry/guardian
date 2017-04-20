package net.minecraft.client;

import io.netty.buffer.Unpooled;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseItemC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.PlayerStats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ClientPlayerInteractionManager {
    private final Minecraft minecraft;
    private final ClientPlayNetworkHandler networkHandler;
    private BlockPos target = new BlockPos(-1, -1, -1);
    private ItemStack miningTool = ItemStack.EMPTY;
    private float miningProgress;
    private float miningSoundTimer;
    private int miningCooldown;
    private boolean isMiningBlock;
    private GameMode gameMode = GameMode.SURVIVAL;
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

    public boolean hidesGui() {
        return this.gameMode == GameMode.SPECTATOR;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        this.gameMode.apply(this.minecraft.player.abilities);
    }

    public void initPlayer(PlayerEntity playerEntity) {
        playerEntity.yaw = -180.0F;
    }

    public boolean hasStatusBars() {
        return this.gameMode.isSurvival();
    }

    public boolean finishMiningBlock(BlockPos blockPos) {
        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == GameMode.SPECTATOR) {
                return false;
            }

            if (!this.minecraft.player.canModifyWorld()) {
                ItemStack itemStack = this.minecraft.player.getItemInMainHand();
                if (itemStack.isEmpty()) {
                    return false;
                }

                if (!itemStack.hasMineBlockOverride(this.minecraft.world.getBlockState(blockPos).getBlock())) {
                    return false;
                }
            }
        }

        if (this.gameMode.isCreative()
            && !this.minecraft.player.getItemInMainHand().isEmpty()
            && this.minecraft.player.getItemInMainHand().getItem() instanceof SwordItem) {
            return false;
        }

        World world = this.minecraft.world;
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if ((block instanceof CommandBlock || block instanceof StructureBlock) && !this.minecraft.player.canUseMasterBlocks()) {
            return false;
        }

        if (blockState.getMaterial() == Material.AIR) {
            return false;
        }

        world.doEvent(2001, blockPos, Block.serialize(blockState));
        block.beforeMinedByPlayer(world, blockPos, blockState, this.minecraft.player);
        boolean bl = world.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
        if (bl) {
            block.onBroken(world, blockPos, blockState);
        }

        this.target = new BlockPos(this.target.getX(), -1, this.target.getZ());
        if (!this.gameMode.isCreative()) {
            ItemStack itemStack2 = this.minecraft.player.getItemInMainHand();
            if (!itemStack2.isEmpty()) {
                itemStack2.mineBlock(world, blockState, blockPos, this.minecraft.player);
                if (itemStack2.isEmpty()) {
                    this.minecraft.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }
            }
        }

        return bl;
    }

    public boolean startMiningBlock(BlockPos blockPos, Direction direction) {
        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == GameMode.SPECTATOR) {
                return false;
            }

            if (!this.minecraft.player.canModifyWorld()) {
                ItemStack itemStack = this.minecraft.player.getItemInMainHand();
                if (itemStack.isEmpty()) {
                    return false;
                }

                if (!itemStack.hasMineBlockOverride(this.minecraft.world.getBlockState(blockPos).getBlock())) {
                    return false;
                }
            }
        }

        if (!this.minecraft.world.getWorldBorder().contains(blockPos)) {
            return false;
        }

        if (this.gameMode.isCreative()) {
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, this.minecraft.world.getBlockState(blockPos), 1.0F);
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, direction));
            instaMineBlock(this.minecraft, this, blockPos, direction);
            this.miningCooldown = 5;
        } else if (!this.isMiningBlock || !this.isMiningBlock(blockPos)) {
            if (this.isMiningBlock) {
                this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK, this.target, direction));
            }

            BlockState blockState = this.minecraft.world.getBlockState(blockPos);
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, blockState, 0.0F);
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, direction));
            boolean bl = blockState.getMaterial() != Material.AIR;
            if (bl && this.miningProgress == 0.0F) {
                blockState.getBlock().startMining(this.minecraft.world, blockPos, this.minecraft.player);
            }

            if (bl && blockState.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, blockPos) >= 1.0F) {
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
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, this.target, this.minecraft.world.getBlockState(this.target), -1.0F);
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK, this.target, Direction.DOWN));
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
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, this.minecraft.world.getBlockState(blockPos), 1.0F);
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, blockPos, direction));
            instaMineBlock(this.minecraft, this, blockPos, direction);
            return true;
        }

        if (this.isMiningBlock(blockPos)) {
            BlockState blockState = this.minecraft.world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (blockState.getMaterial() == Material.AIR) {
                this.isMiningBlock = false;
                return false;
            }

            this.miningProgress = this.miningProgress + blockState.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, blockPos);
            if (this.miningSoundTimer % 4.0F == 0.0F) {
                BlockSounds blockSounds = block.getSounds();
                this.minecraft
                    .getSoundManager()
                    .play(
                        new SimpleSoundInstance(
                            blockSounds.getHitting(), SoundCategory.ANIMALS, (blockSounds.getVolume() + 1.0F) / 8.0F, blockSounds.getPitch() * 0.5F, blockPos
                        )
                    );
            }

            this.miningSoundTimer++;
            this.minecraft.getTutorial().onMineBlock(this.minecraft.world, blockPos, blockState, MathHelper.clamp(this.miningProgress, 0.0F, 1.0F));
            if (this.miningProgress >= 1.0F) {
                this.isMiningBlock = false;
                this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.STOP_DESTROY_BLOCK, blockPos, direction));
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
                && (itemStack.isDamageable() || itemStack.getMetadata() == this.miningTool.getMetadata());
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
        LocalClientPlayerEntity localClientPlayerEntity,
        ClientWorld clientWorld,
        BlockPos blockPos,
        Direction direction,
        Vec3d vec3d,
        InteractionHand interactionHand
    ) {
        this.updateSelectedHotbarSlot();
        ItemStack itemStack = localClientPlayerEntity.getItemInHand(interactionHand);
        float f = (float)(vec3d.x - blockPos.getX());
        float g = (float)(vec3d.y - blockPos.getY());
        float h = (float)(vec3d.z - blockPos.getZ());
        boolean bl = false;
        if (!this.minecraft.world.getWorldBorder().contains(blockPos)) {
            return InteractionResult.FAIL;
        }

        if (this.gameMode != GameMode.SPECTATOR) {
            BlockState blockState = clientWorld.getBlockState(blockPos);
            if ((
                    !localClientPlayerEntity.isSneaking()
                        || localClientPlayerEntity.getItemInMainHand().isEmpty() && localClientPlayerEntity.getItemInOffHand().isEmpty()
                )
                && blockState.getBlock().use(clientWorld, blockPos, blockState, localClientPlayerEntity, interactionHand, direction, f, g, h)) {
                bl = true;
            }

            if (!bl && itemStack.getItem() instanceof BlockItem) {
                BlockItem blockItem = (BlockItem)itemStack.getItem();
                if (!blockItem.onPlace(clientWorld, blockPos, direction, localClientPlayerEntity, itemStack)) {
                    return InteractionResult.FAIL;
                }
            }
        }

        this.networkHandler.sendPacket(new PlayerUseBlockC2SPacket(blockPos, direction, interactionHand, f, g, h));
        if (bl || this.gameMode == GameMode.SPECTATOR) {
            return InteractionResult.SUCCESS;
        }

        if (itemStack.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (localClientPlayerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
            return InteractionResult.PASS;
        }

        if (itemStack.getItem() instanceof BlockItem && !localClientPlayerEntity.canUseMasterBlocks()) {
            Block block = ((BlockItem)itemStack.getItem()).getBlock();
            if (block instanceof CommandBlock || block instanceof StructureBlock) {
                return InteractionResult.FAIL;
            }
        }

        if (this.gameMode.isCreative()) {
            int i = itemStack.getMetadata();
            int j = itemStack.getSize();
            InteractionResult interactionResult = itemStack.useOn(localClientPlayerEntity, clientWorld, blockPos, interactionHand, direction, f, g, h);
            itemStack.setDamage(i);
            itemStack.setSize(j);
            return interactionResult;
        } else {
            return itemStack.useOn(localClientPlayerEntity, clientWorld, blockPos, interactionHand, direction, f, g, h);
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

    public LocalClientPlayerEntity createPlayer(World world, PlayerStats playerStats, RecipeBook recipeBook) {
        return new LocalClientPlayerEntity(this.minecraft, world, this.networkHandler, playerStats, recipeBook);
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

    public InteractionResult interactEntityAt(PlayerEntity playerEntity, Entity entity, HitResult hitResult, InteractionHand interactionHand) {
        this.updateSelectedHotbarSlot();
        Vec3d vec3d = new Vec3d(hitResult.facePos.x - entity.x, hitResult.facePos.y - entity.y, hitResult.facePos.z - entity.z);
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(entity, interactionHand, vec3d));
        return this.gameMode == GameMode.SPECTATOR ? InteractionResult.PASS : entity.interactAt(playerEntity, vec3d, interactionHand);
    }

    public ItemStack clickSlot(int i, int j, int k, ActionType actionType, PlayerEntity playerEntity) {
        short s = playerEntity.menu.nextInteractionId(playerEntity.inventory);
        ItemStack itemStack = playerEntity.menu.onClickSlot(j, k, actionType, playerEntity);
        this.networkHandler.sendPacket(new InventoryMenuClickSlotC2SPacket(i, j, k, actionType, itemStack, s));
        return itemStack;
    }

    public void placeRecipe(int i, List<PlaceRecipeC2SPacket.C_29068163> list, List<PlaceRecipeC2SPacket.C_29068163> list2, PlayerEntity playerEntity) {
        short s = playerEntity.menu.nextInteractionId(playerEntity.inventory);
        this.networkHandler.sendPacket(new PlaceRecipeC2SPacket(i, list, list2, s));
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
        this.networkHandler.sendPacket(new CustomPayloadC2SPacket("MC|PickItem", new PacketByteBuf(Unpooled.buffer()).writeVarInt(i)));
    }
}

