package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.resource.Identifier;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FallingBlockEntity extends Entity {
    private BlockState state;
    public int fallingTicks;
    public boolean dropping = true;
    private boolean brokeAnvil;
    private boolean hurtingEntities;
    private int maxFallHurt = 40;
    private float fallHurtAmount = 2.0F;
    public NbtCompound nbt;
    protected static final DataAttribute<BlockPos> START_POS = SyncedData.registerSerializer(FallingBlockEntity.class, DataSerializers.BLOCK_POS);

    public FallingBlockEntity(World world) {
        super(world);
    }

    public FallingBlockEntity(World world, double d, double e, double f, BlockState blockState) {
        super(world);
        this.state = blockState;
        this.blocksBuilding = true;
        this.setSize(0.98F, 0.98F);
        this.setPosition(d, e + (1.0F - this.height) / 2.0F, f);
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
        Block block = this.state.getBlock();
        if (this.state.getMaterial() == Material.AIR) {
            this.remove();
        } else {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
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
                boolean bl = this.state.getBlock() == Blocks.CONCRETE_POWDER;
                boolean bl2 = bl && this.world.getBlockState(blockPos2).getMaterial() == Material.WATER;
                double d = this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ;
                if (bl && d > 1.0) {
                    HitResult hitResult = this.world.rayTrace(new Vec3d(this.lastX, this.lastY, this.lastZ), new Vec3d(this.x, this.y, this.z), true);
                    if (hitResult != null && this.world.getBlockState(hitResult.getPos()).getMaterial() == Material.WATER) {
                        blockPos2 = hitResult.getPos();
                        bl2 = true;
                    }
                }

                if (!this.onGround && !bl2) {
                    if (this.fallingTicks > 100 && !this.world.isClient && (blockPos2.getY() < 1 || blockPos2.getY() > 256) || this.fallingTicks > 600) {
                        if (this.dropping && this.world.getGameRules().getBoolean("doEntityDrops")) {
                            this.dropItem(new ItemStack(block, 1, block.getDropItemMetadata(this.state)), 0.0F);
                        }

                        this.remove();
                    }
                } else {
                    BlockState blockState = this.world.getBlockState(blockPos2);
                    if (!bl2 && FallingBlock.canFallThrough(this.world.getBlockState(new BlockPos(this.x, this.y - 0.01F, this.z)))) {
                        this.onGround = false;
                        return;
                    }

                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (blockState.getBlock() != Blocks.MOVING_BLOCK) {
                        this.remove();
                        if (!this.brokeAnvil) {
                            if (this.world.canPlace(block, blockPos2, true, Direction.UP, null)
                                && (bl2 || !FallingBlock.canFallThrough(this.world.getBlockState(blockPos2.down())))
                                && this.world.setBlockState(blockPos2, this.state, 3)) {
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
                                this.dropItem(new ItemStack(block, 1, block.getDropItemMetadata(this.state)), 0.0F);
                            }
                        } else if (block instanceof FallingBlock) {
                            ((FallingBlock)block).pop(this.world, blockPos2);
                        }
                    }
                }
            }

            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        Block block = this.state.getBlock();
        if (this.hurtingEntities) {
            int i = MathHelper.ceil(f - 1.0F);
            if (i > 0) {
                List<Entity> list = Lists.newArrayList(this.world.getEntities(this, this.getShape()));
                boolean bl = block == Blocks.ANVIL;
                DamageSource damageSource = bl ? DamageSource.ANVIL : DamageSource.FALLING_BLOCK;

                for (Entity entity : list) {
                    entity.takeDamage(damageSource, Math.min(MathHelper.floor(i * this.fallHurtAmount), this.maxFallHurt));
                }

                if (bl && this.random.nextFloat() < 0.05F + i * 0.05) {
                    int j = this.state.get(AnvilBlock.DAMAGE);
                    if (++j > 2) {
                        this.brokeAnvil = true;
                    } else {
                        this.state = this.state.set(AnvilBlock.DAMAGE, j);
                    }
                }
            }
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        Block block = this.state != null ? this.state.getBlock() : Blocks.AIR;
        Identifier identifier = Block.REGISTRY.getKey(block);
        nbtCompound.putString("Block", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("Data", (byte)block.getMetadataFromState(this.state));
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
        int i = nbtCompound.getByte("Data") & 255;
        if (nbtCompound.contains("Block", 8)) {
            this.state = Block.byKey(nbtCompound.getString("Block")).getStateFromMetadata(i);
        } else if (nbtCompound.contains("TileID", 99)) {
            this.state = Block.byId(nbtCompound.getInt("TileID")).getStateFromMetadata(i);
        } else {
            this.state = Block.byId(nbtCompound.getByte("Tile") & 255).getStateFromMetadata(i);
        }

        this.fallingTicks = nbtCompound.getInt("Time");
        Block block = this.state.getBlock();
        if (nbtCompound.contains("HurtEntities", 99)) {
            this.hurtingEntities = nbtCompound.getBoolean("HurtEntities");
            this.fallHurtAmount = nbtCompound.getFloat("FallHurtAmount");
            this.maxFallHurt = nbtCompound.getInt("FallHurtMax");
        } else if (block == Blocks.ANVIL) {
            this.hurtingEntities = true;
        }

        if (nbtCompound.contains("DropItem", 99)) {
            this.dropping = nbtCompound.getBoolean("DropItem");
        }

        if (nbtCompound.contains("TileEntityData", 10)) {
            this.nbt = nbtCompound.getCompound("TileEntityData");
        }

        if (block == null || block.defaultState().getMaterial() == Material.AIR) {
            this.state = Blocks.SAND.defaultState();
        }
    }

    @Environment(EnvType.CLIENT)
    public World getWorld() {
        return this.world;
    }

    public void setHurtingEntities(boolean bl) {
        this.hurtingEntities = bl;
    }

    @Override
    public void populateCrashReport(CrashReportCategory crashReportCategory) {
        super.populateCrashReport(crashReportCategory);
        if (this.state != null) {
            Block block = this.state.getBlock();
            crashReportCategory.add("Immitating block ID", Block.getId(block));
            crashReportCategory.add("Immitating block data", block.getMetadataFromState(this.state));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderOnFire() {
        return false;
    }

    @Nullable
    public BlockState getBlock() {
        return this.state;
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }
}

