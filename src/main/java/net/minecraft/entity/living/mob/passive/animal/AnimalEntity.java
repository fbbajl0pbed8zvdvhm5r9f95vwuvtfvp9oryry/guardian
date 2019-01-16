package net.minecraft.entity.living.mob.passive.animal;

import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class AnimalEntity extends PassiveEntity implements SpawnableEntity {
    protected Block spawnableBlock = Blocks.GRASS_BLOCK;
    private int inLoveTimer;
    private UUID loveCausingPlayer;

    protected AnimalEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void mobAiTick() {
        if (this.getBreedingAge() != 0) {
            this.inLoveTimer = 0;
        }

        super.mobAiTick();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.getBreedingAge() != 0) {
            this.inLoveTimer = 0;
        }

        if (this.inLoveTimer > 0) {
            this.inLoveTimer--;
            if (this.inLoveTimer % 10 == 0) {
                double d = this.random.nextGaussian() * 0.02;
                double e = this.random.nextGaussian() * 0.02;
                double f = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleTypes.HEART,
                        this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                        this.y + 0.5 + this.random.nextFloat() * this.m_94915055(),
                        this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                        d,
                        e,
                        f
                    );
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        this.inLoveTimer = 0;
        return super.takeDamage(damageSource, f);
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return worldView.getBlockState(blockPos.down()).getBlock() == this.spawnableBlock ? 10.0F : worldView.getBrightness(blockPos) - 0.5F;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("InLove", this.inLoveTimer);
        if (this.loveCausingPlayer != null) {
            nbtCompound.putUuid("LoveCause", this.loveCausingPlayer);
        }
    }

    @Override
    public double getRideHeight() {
        return 0.14;
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.inLoveTimer = nbtCompound.getInt("InLove");
        this.loveCausingPlayer = nbtCompound.hasUuid("LoveCause") ? nbtCompound.getUuid("LoveCause") : null;
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.getShape().minY);
        int k = MathHelper.floor(this.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        return worldAccess.getBlockState(blockPos.down()).getBlock() == this.spawnableBlock
            && worldAccess.getLight(blockPos, 0) > 8
            && super.canSpawn(worldAccess, c_31453009);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    public boolean canDespawn(double d) {
        return false;
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        return 1 + this.world.random.nextInt(3);
    }

    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack.getItem() == Items.WHEAT;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (this.isBreedingItem(itemStack)) {
            if (this.getBreedingAge() == 0 && this.canEat()) {
                this.eat(playerEntity, itemStack);
                this.lovePlayer(playerEntity);
                return true;
            }

            if (this.isBaby()) {
                this.eat(playerEntity, itemStack);
                this.growUp((int)(-this.getBreedingAge() / 20 * 0.1F), true);
                return true;
            }
        }

        return super.interactMob(playerEntity, interactionHand);
    }

    protected void eat(PlayerEntity playerEntity, ItemStack itemStack) {
        if (!playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
        }
    }

    public boolean canEat() {
        return this.inLoveTimer <= 0;
    }

    public void lovePlayer(@Nullable PlayerEntity playerEntity) {
        this.inLoveTimer = 600;
        if (playerEntity != null) {
            this.loveCausingPlayer = playerEntity.getUuid();
        }

        this.world.doEntityEvent(this, (byte)18);
    }

    public void setLoveTicks(int i) {
        this.inLoveTimer = i;
    }

    @Nullable
    public ServerPlayerEntity getLoveCausingPlayer() {
        if (this.loveCausingPlayer == null) {
            return null;
        }

        PlayerEntity playerEntity = this.world.getPlayer(this.loveCausingPlayer);
        return playerEntity instanceof ServerPlayerEntity ? (ServerPlayerEntity)playerEntity : null;
    }

    public boolean isInLove() {
        return this.inLoveTimer > 0;
    }

    public void resetLoveTicks() {
        this.inLoveTimer = 0;
    }

    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (animalEntity == this) {
            return false;
        } else {
            return animalEntity.getClass() != this.getClass() ? false : this.isInLove() && animalEntity.isInLove();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 18) {
            for (int i = 0; i < 7; i++) {
                double d = this.random.nextGaussian() * 0.02;
                double e = this.random.nextGaussian() * 0.02;
                double f = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleTypes.HEART,
                        this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                        this.y + 0.5 + this.random.nextFloat() * this.m_94915055(),
                        this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                        d,
                        e,
                        f
                    );
            }
        } else {
            super.doEvent(b);
        }
    }
}

