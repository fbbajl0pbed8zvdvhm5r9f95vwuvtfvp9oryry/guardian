package net.minecraft.entity.vehicle;

import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class FurnaceMinecartEntity extends MinecartEntity {
    private static final DataAttribute<Boolean> LIT = SyncedData.registerSerializer(FurnaceMinecartEntity.class, DataSerializers.BOOLEAN);
    private int fuel;
    public double pushX;
    public double pushZ;
    private static final Ingredient ACCEPTABLE_FUEL = Ingredient.of(Items.COAL, Items.CHARCOAL);

    public FurnaceMinecartEntity(World world) {
        super(EntityType.FURNACE_MINECART, world);
    }

    public FurnaceMinecartEntity(World world, double d, double e, double f) {
        super(EntityType.FURNACE_MINECART, world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MinecartEntity.registerSchema(dataFixerUpper, "furnace_minecart");
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.FURNACE;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(LIT, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuel > 0) {
            this.fuel--;
        }

        if (this.fuel <= 0) {
            this.pushX = 0.0;
            this.pushZ = 0.0;
        }

        this.setLit(this.fuel > 0);
        if (this.isLit() && this.random.nextInt(4) == 0) {
            this.world.addParticle(ParticleTypes.LARGE_SMOKE, this.x, this.y + 0.8, this.z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected double getMaxSpeed() {
        return 0.2;
    }

    @Override
    public void dropItems(DamageSource damageSource) {
        super.dropItems(damageSource);
        if (!damageSource.isExplosive() && this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(Blocks.FURNACE);
        }
    }

    @Override
    protected void moveOnRail(BlockPos blockPos, BlockState blockState) {
        super.moveOnRail(blockPos, blockState);
        double d = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (d > 1.0E-4 && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.001) {
            d = MathHelper.sqrt(d);
            this.pushX /= d;
            this.pushZ /= d;
            if (this.pushX * this.velocityX + this.pushZ * this.velocityZ < 0.0) {
                this.pushX = 0.0;
                this.pushZ = 0.0;
            } else {
                double e = d / this.getMaxSpeed();
                this.pushX *= e;
                this.pushZ *= e;
            }
        }
    }

    @Override
    protected void applySlowdown() {
        double d = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (d > 1.0E-4) {
            d = MathHelper.sqrt(d);
            this.pushX /= d;
            this.pushZ /= d;
            double e = 1.0;
            this.velocityX *= 0.8F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.8F;
            this.velocityX = this.velocityX + this.pushX * 1.0;
            this.velocityZ = this.velocityZ + this.pushZ * 1.0;
        } else {
            this.velocityX *= 0.98F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.98F;
        }

        super.applySlowdown();
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (ACCEPTABLE_FUEL.test(itemStack) && this.fuel + 3600 <= 32000) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            this.fuel += 3600;
        }

        this.pushX = this.x - playerEntity.x;
        this.pushZ = this.z - playerEntity.z;
        return true;
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putDouble("PushX", this.pushX);
        nbtCompound.putDouble("PushZ", this.pushZ);
        nbtCompound.putShort("Fuel", (short)this.fuel);
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.pushX = nbtCompound.getDouble("PushX");
        this.pushZ = nbtCompound.getDouble("PushZ");
        this.fuel = nbtCompound.getShort("Fuel");
    }

    protected boolean isLit() {
        return this.syncedData.get(LIT);
    }

    protected void setLit(boolean bl) {
        this.syncedData.set(LIT, bl);
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.FURNACE.defaultState().set(FurnaceBlock.FACING, Direction.NORTH).set(FurnaceBlock.LIT, this.isLit());
    }
}

