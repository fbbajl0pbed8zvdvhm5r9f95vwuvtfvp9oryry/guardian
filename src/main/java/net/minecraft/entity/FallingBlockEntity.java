package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.ArrayList;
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
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.resource.Identifier;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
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

    public FallingBlockEntity(World var1) {
        super(var1);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, BlockState var8) {
        super(var1);
        this.state = var8;
        this.blocksBuilding = true;
        this.setSize(0.98F, 0.98F);
        this.setPosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void tick() {
        Block var1 = this.state.getBlock();
        if (var1.getMaterial() == Material.AIR) {
            this.remove();
        } else {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            if (this.fallingTicks++ == 0) {
                BlockPos var2 = new BlockPos(this);
                if (this.world.getBlockState(var2).getBlock() == var1) {
                    this.world.removeBlock(var2);
                } else if (!this.world.isClient) {
                    this.remove();
                    return;
                }
            }

            this.velocityY -= 0.04F;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
            if (!this.world.isClient) {
                BlockPos var8 = new BlockPos(this);
                if (this.onGround) {
                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (this.world.getBlockState(var8).getBlock() != Blocks.MOVING_BLOCK) {
                        this.remove();
                        if (!this.brokeAnvil
                            && this.world.canPlace(var1, var8, true, Direction.UP, null, null)
                            && !FallingBlock.canFallThrough(this.world, var8.down())
                            && this.world.setBlockState(var8, this.state, 3)) {
                            if (var1 instanceof FallingBlock) {
                                ((FallingBlock)var1).onTickFallingBlockEntity(this.world, var8);
                            }

                            if (this.nbt != null && var1 instanceof BlockEntityProvider) {
                                BlockEntity var3 = this.world.getBlockEntity(var8);
                                if (var3 != null) {
                                    NbtCompound var4 = new NbtCompound();
                                    var3.writeNbt(var4);

                                    for (String var6 : this.nbt.getKeys()) {
                                        NbtElement var7 = this.nbt.get(var6);
                                        if (!var6.equals("x") && !var6.equals("y") && !var6.equals("z")) {
                                            var4.put(var6, var7.copy());
                                        }
                                    }

                                    var3.readNbt(var4);
                                    var3.markDirty();
                                }
                            }
                        } else if (this.dropping && !this.brokeAnvil && this.world.getGameRules().getBoolean("doEntityDrops")) {
                            this.dropItem(new ItemStack(var1, 1, var1.getDropItemMetadata(this.state)), 0.0F);
                        }
                    }
                } else if (this.fallingTicks > 100 && !this.world.isClient && (var8.getY() < 1 || var8.getY() > 256) || this.fallingTicks > 600) {
                    if (this.dropping && this.world.getGameRules().getBoolean("doEntityDrops")) {
                        this.dropItem(new ItemStack(var1, 1, var1.getDropItemMetadata(this.state)), 0.0F);
                    }

                    this.remove();
                }
            }
        }
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
        Block var3 = this.state.getBlock();
        if (this.hurtingEntities) {
            int var4 = MathHelper.ceil(var1 - 1.0F);
            if (var4 > 0) {
                ArrayList var5 = Lists.newArrayList(this.world.getEntities(this, this.getShape()));
                boolean var6 = var3 == Blocks.ANVIL;
                DamageSource var7 = var6 ? DamageSource.ANVIL : DamageSource.FALLING_BLOCK;

                for (Entity var9 : var5) {
                    var9.takeDamage(var7, Math.min(MathHelper.floor(var4 * this.fallHurtAmount), this.maxFallHurt));
                }

                if (var6 && this.random.nextFloat() < 0.05F + var4 * 0.05) {
                    int var10 = (Integer)this.state.get(AnvilBlock.DAMAGE);
                    if (++var10 > 2) {
                        this.brokeAnvil = true;
                    } else {
                        this.state = this.state.set(AnvilBlock.DAMAGE, var10);
                    }
                }
            }
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        Block var2 = this.state != null ? this.state.getBlock() : Blocks.AIR;
        Identifier var3 = (Identifier)Block.REGISTRY.getKey(var2);
        var1.putString("Block", var3 == null ? "" : var3.toString());
        var1.putByte("Data", (byte)var2.getMetadataFromState(this.state));
        var1.putByte("Time", (byte)this.fallingTicks);
        var1.putBoolean("DropItem", this.dropping);
        var1.putBoolean("HurtEntities", this.hurtingEntities);
        var1.putFloat("FallHurtAmount", this.fallHurtAmount);
        var1.putInt("FallHurtMax", this.maxFallHurt);
        if (this.nbt != null) {
            var1.put("TileEntityData", this.nbt);
        }
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        int var2 = var1.getByte("Data") & 255;
        if (var1.contains("Block", 8)) {
            this.state = Block.byKey(var1.getString("Block")).getStateFromMetadata(var2);
        } else if (var1.contains("TileID", 99)) {
            this.state = Block.byId(var1.getInt("TileID")).getStateFromMetadata(var2);
        } else {
            this.state = Block.byId(var1.getByte("Tile") & 255).getStateFromMetadata(var2);
        }

        this.fallingTicks = var1.getByte("Time") & 255;
        Block var3 = this.state.getBlock();
        if (var1.contains("HurtEntities", 99)) {
            this.hurtingEntities = var1.getBoolean("HurtEntities");
            this.fallHurtAmount = var1.getFloat("FallHurtAmount");
            this.maxFallHurt = var1.getInt("FallHurtMax");
        } else if (var3 == Blocks.ANVIL) {
            this.hurtingEntities = true;
        }

        if (var1.contains("DropItem", 99)) {
            this.dropping = var1.getBoolean("DropItem");
        }

        if (var1.contains("TileEntityData", 10)) {
            this.nbt = var1.getCompound("TileEntityData");
        }

        if (var3 == null || var3.getMaterial() == Material.AIR) {
            this.state = Blocks.SAND.defaultState();
        }
    }

    @Environment(EnvType.CLIENT)
    public World getWorld() {
        return this.world;
    }

    public void setHurtingEntities(boolean var1) {
        this.hurtingEntities = var1;
    }

    @Override
    public void populateCrashReport(CrashReportCategory var1) {
        super.populateCrashReport(var1);
        if (this.state != null) {
            Block var2 = this.state.getBlock();
            var1.add("Immitating block ID", Block.getId(var2));
            var1.add("Immitating block data", var2.getMetadataFromState(this.state));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderOnFire() {
        return false;
    }

    public BlockState getBlock() {
        return this.state;
    }
}

