package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ConcretePowderBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.state.property.Properties;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.ShulkerBoxPlaceContext;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FallingBlockEntity extends Entity {
    private BlockState state = Blocks.SAND.defaultState();
    public int fallingTicks;
    public boolean dropping = true;
    private boolean brokeAnvil;
    private boolean hurtingEntities;
    private int maxFallHurt = 40;
    private float fallHurtAmount = 2.0F;
    public NbtCompound nbt;
    protected static final DataAttribute<BlockPos> START_POS = SyncedData.registerSerializer(FallingBlockEntity.class, DataSerializers.BLOCK_POS);

    public FallingBlockEntity(EntityType<? extends FallingBlockEntity> entityType, World world) {
        super(entityType, world);
    }

    public FallingBlockEntity(World world, double d, double e, double f, BlockState blockState) {
        this(EntityType.FALLING_BLOCK, world);
        this.state = blockState;
        this.blocksBuilding = true;
        this.setPosition(d, e + (1.0F - this.m_94915055()) / 2.0F, f);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
        this.setStartPos(new BlockPos(this));
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    public void setStartPos(BlockPos blockPos) {
        this.syncedData.set(START_POS, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getStartPos() {
        return this.syncedData.get(START_POS);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(START_POS, BlockPos.ORIGIN);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void tick() {
        if (this.state.isAir()) {
            this.remove();
        } else {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            Block block = this.state.getBlock();
            if (this.fallingTicks++ == 0) {
                BlockPos blockPos = new BlockPos(this);
                if (this.world.getBlockState(blockPos).getBlock() == block) {
                    this.world.removeBlock(blockPos);
                } else if (!this.world.isClient) {
                    this.remove();
                    return;
                }
            }

            if (!this.isNoGravity()) {
                this.velocityY -= 0.04F;
            }

            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            if (!this.world.isClient) {
                BlockPos blockPos2 = new BlockPos(this);
                boolean bl = this.state.getBlock() instanceof ConcretePowderBlock;
                boolean bl2 = bl && this.world.getFluidState(blockPos2).is(FluidTags.WATER);
                double d = this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ;
                if (bl && d > 1.0) {
                    BlockHitResult blockHitResult = this.world
                        .m_67280428(
                            new C_17247191(
                                new Vec3d(this.lastX, this.lastY, this.lastZ),
                                new Vec3d(this.x, this.y, this.z),
                                C_17247191.C_72602206.COLLIDER,
                                C_17247191.C_33598565.SOURCE_ONLY,
                                this
                            )
                        );
                    if (blockHitResult.getType() != HitResult.Type.MISS && this.world.getFluidState(blockHitResult.getPos()).is(FluidTags.WATER)) {
                        blockPos2 = blockHitResult.getPos();
                        bl2 = true;
                    }
                }

                if (this.onGround || bl2) {
                    BlockState blockState = this.world.getBlockState(blockPos2);
                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (blockState.getBlock() != Blocks.MOVING_BLOCK) {
                        this.remove();
                        if (!this.brokeAnvil) {
                            if (bl2
                                || blockState.canBeReplaced(new ShulkerBoxPlaceContext(this.world, blockPos2, Direction.DOWN, ItemStack.EMPTY, Direction.UP))
                                    && this.state.canSurvive(this.world, blockPos2)) {
                                if (this.state.m_32529332(Properties.WATERLOGGED) && this.world.getFluidState(blockPos2).getFluid() == Fluids.WATER) {
                                    this.state = this.state.set(Properties.WATERLOGGED, true);
                                }

                                if (this.world.setBlockState(blockPos2, this.state, 3)) {
                                    if (block instanceof FallingBlock) {
                                        ((FallingBlock)block).land(this.world, blockPos2, this.state, blockState);
                                    }

                                    if (this.nbt != null && block instanceof BlockEntityProvider) {
                                        BlockEntity blockEntity = this.world.getBlockEntity(blockPos2);
                                        if (blockEntity != null) {
                                            NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());

                                            for (String string : this.nbt.getKeys()) {
                                                NbtElement nbtElement = this.nbt.get(string);
                                                if (!"x".equals(string) && !"y".equals(string) && !"z".equals(string)) {
                                                    nbtCompound.put(string, nbtElement.copy());
                                                }
                                            }

                                            blockEntity.readNbt(nbtCompound);
                                            blockEntity.markDirty();
                                        }
                                    }
                                } else if (this.dropping && this.world.getGameRules().getBoolean("doEntityDrops")) {
                                    this.dropItem(block);
                                }
                            } else if (this.dropping && this.world.getGameRules().getBoolean("doEntityDrops")) {
                                this.dropItem(block);
                            }
                        } else if (block instanceof FallingBlock) {
                            ((FallingBlock)block).pop(this.world, blockPos2);
                        }
                    }
                } else if (!this.world.isClient && (this.fallingTicks > 100 && (blockPos2.getY() < 1 || blockPos2.getY() > 256) || this.fallingTicks > 600)) {
                    if (this.dropping && this.world.getGameRules().getBoolean("doEntityDrops")) {
                        this.dropItem(block);
                    }

                    this.remove();
                }
            }

            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        if (this.hurtingEntities) {
            int i = MathHelper.ceil(f - 1.0F);
            if (i > 0) {
                List<Entity> list = Lists.newArrayList(this.world.getEntities(this, this.getShape()));
                boolean bl = this.state.is(BlockTags.ANVIL);
                DamageSource damageSource = bl ? DamageSource.ANVIL : DamageSource.FALLING_BLOCK;

                for (Entity entity : list) {
                    entity.takeDamage(damageSource, Math.min(MathHelper.floor(i * this.fallHurtAmount), this.maxFallHurt));
                }

                if (bl && this.random.nextFloat() < 0.05F + i * 0.05) {
                    BlockState blockState = AnvilBlock.damage(this.state);
                    if (blockState == null) {
                        this.brokeAnvil = true;
                    } else {
                        this.state = blockState;
                    }
                }
            }
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.put("BlockState", NbtUtils.writeBlockState(this.state));
        nbtCompound.putInt("Time", this.fallingTicks);
        nbtCompound.putBoolean("DropItem", this.dropping);
        nbtCompound.putBoolean("HurtEntities", this.hurtingEntities);
        nbtCompound.putFloat("FallHurtAmount", this.fallHurtAmount);
        nbtCompound.putInt("FallHurtMax", this.maxFallHurt);
        if (this.nbt != null) {
            nbtCompound.put("TileEntityData", this.nbt);
        }
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        this.state = NbtUtils.readBlockState(nbtCompound.getCompound("BlockState"));
        this.fallingTicks = nbtCompound.getInt("Time");
        if (nbtCompound.contains("HurtEntities", 99)) {
            this.hurtingEntities = nbtCompound.getBoolean("HurtEntities");
            this.fallHurtAmount = nbtCompound.getFloat("FallHurtAmount");
            this.maxFallHurt = nbtCompound.getInt("FallHurtMax");
        } else if (this.state.is(BlockTags.ANVIL)) {
            this.hurtingEntities = true;
        }

        if (nbtCompound.contains("DropItem", 99)) {
            this.dropping = nbtCompound.getBoolean("DropItem");
        }

        if (nbtCompound.contains("TileEntityData", 10)) {
            this.nbt = nbtCompound.getCompound("TileEntityData");
        }

        if (this.state.isAir()) {
            this.state = Blocks.SAND.defaultState();
        }
    }

    public void setHurtingEntities(boolean bl) {
        this.hurtingEntities = bl;
    }

    @Environment(EnvType.CLIENT)
    public World getWorld() {
        return this.world;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderOnFire() {
        return false;
    }

    @Override
    public void populateCrashReport(CrashReportCategory crashReportCategory) {
        super.populateCrashReport(crashReportCategory);
        crashReportCategory.add("Immitating BlockState", this.state.toString());
    }

    public BlockState getBlock() {
        return this.state;
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this, Block.serialize(this.getBlock()));
    }
}

