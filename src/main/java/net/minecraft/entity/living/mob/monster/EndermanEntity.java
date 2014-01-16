package net.minecraft.entity.living.mob.monster;

import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EndermanEntity extends MonsterEntity {
    private static final UUID ATTACK_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier ATTACK_SPEED_BOOST = new AttributeModifier(ATTACK_SPEED_BOOST_UUID, "Attacking speed boost", 6.2F, 0)
        .setSerialized(false);
    private static boolean[] HOLDABLE_BLOCKS = new boolean[256];
    private int targetFarAwayTicks;
    private int ticksSinceCreepySound;
    private Entity lastTarget;
    private boolean attackedByPlayer;

    public EndermanEntity(World var1) {
        super(var1);
        this.setSize(0.6F, 2.9F);
        this.stepHeight = 1.0F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(40.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(7.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Short((short)0));
        this.syncedData.register(17, new Byte((byte)0));
        this.syncedData.register(18, new Byte((byte)0));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putShort("carried", (short)Block.getId(this.getCarriedBlock()));
        var1.putShort("carriedData", (short)this.getCarriedBlockMetadata());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        Block var2 = Blocks.AIR;
        if (var1.contains("carried", 8)) {
            var2 = Block.byKey(var1.getString("carried"));
        } else {
            var2 = Block.byId(var1.getShort("carried"));
        }

        this.setCarriedBlock(var2);
        this.setCarriedBlockMetadata(var1.getShort("carriedData"));
    }

    @Override
    protected Entity findTarget() {
        PlayerEntity var1 = this.world.getNearestPlayerToAttack(this, 64.0);
        if (var1 != null) {
            if (this.isLookedAtBy(var1)) {
                this.attackedByPlayer = true;
                if (this.ticksSinceCreepySound == 0) {
                    this.world.playSound(var1.x, var1.y, var1.z, "mob.endermen.stare", 1.0F, 1.0F);
                }

                if (this.ticksSinceCreepySound++ == 5) {
                    this.ticksSinceCreepySound = 0;
                    this.setAngry(true);
                    return var1;
                }
            } else {
                this.ticksSinceCreepySound = 0;
            }
        }

        return null;
    }

    private boolean isLookedAtBy(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.armor[3];
        if (var2 != null && var2.getItem() == Item.byBlock(Blocks.PUMPKIN)) {
            return false;
        }

        Vec3d var3 = var1.getLookVector(1.0F).normalize();
        Vec3d var4 = new Vec3d(this.x - var1.x, this.shape.minY + this.height / 2.0F - (var1.y + var1.getEyeHeight()), this.z - var1.z);
        double var5 = var4.length();
        var4 = var4.normalize();
        double var7 = var3.dot(var4);
        return var7 > 1.0 - 0.025 / var5 ? var1.canSee(this) : false;
    }

    @Override
    public void mobTick() {
        if (this.isInWaterOrRain()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        if (this.lastTarget != this.walkTarget) {
            EntityAttributeInstance var1 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            var1.removeModifier(ATTACK_SPEED_BOOST);
            if (this.walkTarget != null) {
                var1.addModifier(ATTACK_SPEED_BOOST);
            }
        }

        this.lastTarget = this.walkTarget;
        if (!this.world.isClient && this.world.getGameRules().getBoolean("mobGriefing")) {
            if (this.getCarriedBlock().getMaterial() == Material.AIR) {
                if (this.random.nextInt(20) == 0) {
                    int var7 = MathHelper.floor(this.x - 2.0 + this.random.nextDouble() * 4.0);
                    int var2 = MathHelper.floor(this.y + this.random.nextDouble() * 3.0);
                    int var3 = MathHelper.floor(this.z - 2.0 + this.random.nextDouble() * 4.0);
                    BlockPos var4 = new BlockPos(var7, var2, var3);
                    Block var5 = this.world.getBlock(var4);
                    if (HOLDABLE_BLOCKS[Block.getId(var5)]) {
                        this.setCarriedBlock(var5);
                        this.setCarriedBlockMetadata(this.world.getBlockMetadata(var4));
                        this.world.setBlock(var4, Blocks.AIR);
                    }
                }
            } else if (this.random.nextInt(2000) == 0) {
                int var8 = MathHelper.floor(this.x - 1.0 + this.random.nextDouble() * 2.0);
                int var11 = MathHelper.floor(this.y + this.random.nextDouble() * 2.0);
                int var12 = MathHelper.floor(this.z - 1.0 + this.random.nextDouble() * 2.0);
                BlockPos var13 = new BlockPos(var8, var11, var12);
                Block var14 = this.world.getBlock(var13);
                Block var6 = this.world.getBlock(var13.down());
                if (var14.getMaterial() == Material.AIR && var6.getMaterial() != Material.AIR && var6.isCube()) {
                    this.world.setBlockWithMetadata(var13, this.getCarriedBlock(), this.getCarriedBlockMetadata(), 3);
                    this.setCarriedBlock(Blocks.AIR);
                }
            }
        }

        for (int var9 = 0; var9 < 2; var9++) {
            this.world
                .addParticle(
                    "portal",
                    this.x + (this.random.nextDouble() - 0.5) * this.width,
                    this.y + this.random.nextDouble() * this.height - 0.25,
                    this.z + (this.random.nextDouble() - 0.5) * this.width,
                    (this.random.nextDouble() - 0.5) * 2.0,
                    -this.random.nextDouble(),
                    (this.random.nextDouble() - 0.5) * 2.0
                );
        }

        if (this.world.isSunny() && !this.world.isClient) {
            float var10 = this.getBrightness(1.0F);
            if (var10 > 0.5F && this.world.hasSkyAccess(new BlockPos(this)) && this.random.nextFloat() * 30.0F < (var10 - 0.4F) * 2.0F) {
                this.walkTarget = null;
                this.setAngry(false);
                this.attackedByPlayer = false;
                this.teleport();
            }
        }

        if (this.isInWaterOrRain() || this.isOnFire()) {
            this.walkTarget = null;
            this.setAngry(false);
            this.attackedByPlayer = false;
            this.teleport();
        }

        if (this.isAngry() && !this.attackedByPlayer && this.random.nextInt(100) == 0) {
            this.setAngry(false);
        }

        this.jumping = false;
        if (this.walkTarget != null) {
            this.lookAt(this.walkTarget, 100.0F, 100.0F);
        }

        if (!this.world.isClient && this.isAlive()) {
            if (this.walkTarget != null) {
                if (this.walkTarget instanceof PlayerEntity && this.isLookedAtBy((PlayerEntity)this.walkTarget)) {
                    if (this.walkTarget.squaredDistanceTo(this) < 16.0) {
                        this.teleport();
                    }

                    this.targetFarAwayTicks = 0;
                } else if (this.walkTarget.squaredDistanceTo(this) > 256.0 && this.targetFarAwayTicks++ >= 30 && this.teleportTo(this.walkTarget)) {
                    this.targetFarAwayTicks = 0;
                }
            } else {
                this.setAngry(false);
                this.targetFarAwayTicks = 0;
            }
        }

        super.mobTick();
    }

    protected boolean teleport() {
        double var1 = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double var3 = this.y + (this.random.nextInt(64) - 32);
        double var5 = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(var1, var3, var5);
    }

    protected boolean teleportTo(Entity var1) {
        Vec3d var2 = new Vec3d(this.x - var1.x, this.shape.minY + this.height / 2.0F - var1.y + var1.getEyeHeight(), this.z - var1.z);
        var2 = var2.normalize();
        double var3 = 16.0;
        double var5 = this.x + (this.random.nextDouble() - 0.5) * 8.0 - var2.x * var3;
        double var7 = this.y + (this.random.nextInt(16) - 8) - var2.y * var3;
        double var9 = this.z + (this.random.nextDouble() - 0.5) * 8.0 - var2.z * var3;
        return this.teleportTo(var5, var7, var9);
    }

    protected boolean teleportTo(double var1, double var3, double var5) {
        double var7 = this.x;
        double var9 = this.y;
        double var11 = this.z;
        this.x = var1;
        this.y = var3;
        this.z = var5;
        boolean var13 = false;
        int var14 = MathHelper.floor(this.x);
        int var15 = MathHelper.floor(this.y);
        int var16 = MathHelper.floor(this.z);
        BlockPos var17 = new BlockPos(var14, var15, var16);
        if (this.world.isChunkLoaded(var17)) {
            boolean var18 = false;

            while (!var18 && var15 > 0) {
                BlockPos var19 = var17.down();
                Block var20 = this.world.getBlock(var19);
                if (var20.getMaterial().blocksMovement()) {
                    var18 = true;
                } else {
                    this.y--;
                    var17 = var19;
                }
            }

            if (var18) {
                this.setPosition(this.x, this.y, this.z);
                if (this.world.getCollisions(this, this.shape).isEmpty() && !this.world.containsLiquid(this.shape)) {
                    var13 = true;
                }
            }
        }

        if (!var13) {
            this.setPosition(var7, var9, var11);
            return false;
        }

        short var31 = 128;

        for (int var32 = 0; var32 < var31; var32++) {
            double var33 = var32 / (var31 - 1.0);
            float var22 = (this.random.nextFloat() - 0.5F) * 0.2F;
            float var23 = (this.random.nextFloat() - 0.5F) * 0.2F;
            float var24 = (this.random.nextFloat() - 0.5F) * 0.2F;
            double var25 = var7 + (this.x - var7) * var33 + (this.random.nextDouble() - 0.5) * this.width * 2.0;
            double var27 = var9 + (this.y - var9) * var33 + this.random.nextDouble() * this.height;
            double var29 = var11 + (this.z - var11) * var33 + (this.random.nextDouble() - 0.5) * this.width * 2.0;
            this.world.addParticle("portal", var25, var27, var29, var22, var23, var24);
        }

        this.world.playSound(var7, var9, var11, "mob.endermen.portal", 1.0F, 1.0F);
        this.playSound("mob.endermen.portal", 1.0F, 1.0F);
        return true;
    }

    @Override
    protected String getAmbientSound() {
        return this.isAngry() ? "mob.endermen.scream" : "mob.endermen.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.endermen.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.endermen.death";
    }

    @Override
    protected Item getDropItem() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        Item var3 = this.getDropItem();
        if (var3 != null) {
            int var4 = this.random.nextInt(2 + var2);

            for (int var5 = 0; var5 < var4; var5++) {
                this.dropItem(var3, 1);
            }
        }
    }

    public void setCarriedBlock(Block var1) {
        this.syncedData.update(16, (short)(Block.getId(var1) & 65535));
    }

    public Block getCarriedBlock() {
        return Block.byId(this.syncedData.getShort(16));
    }

    public void setCarriedBlockMetadata(int var1) {
        this.syncedData.update(17, (byte)(var1 & 0xFF));
    }

    public int getCarriedBlockMetadata() {
        return this.syncedData.getByte(17);
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        this.setAngry(true);
        if (var1 instanceof EntityDamageSource && var1.getAttacker() instanceof PlayerEntity) {
            this.attackedByPlayer = true;
        }

        if (var1 instanceof ProjectileDamageSource) {
            this.attackedByPlayer = false;

            for (int var3 = 0; var3 < 64; var3++) {
                if (this.teleport()) {
                    return true;
                }
            }

            return false;
        } else {
            return super.takeDamage(var1, var2);
        }
    }

    public boolean isAngry() {
        return this.syncedData.getByte(18) > 0;
    }

    public void setAngry(boolean var1) {
        this.syncedData.update(18, (byte)(var1 ? 1 : 0));
    }

    static {
        HOLDABLE_BLOCKS[Block.getId(Blocks.GRASS)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.DIRT)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.SAND)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.GRAVEL)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.YELLOW_FLOWER)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.RED_FLOWER)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.BROWN_MUSHROOM)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.RED_MUSHROOM)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.TNT)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.CACTUS)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.CLAY)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.PUMPKIN)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.MELON_BLOCK)] = true;
        HOLDABLE_BLOCKS[Block.getId(Blocks.MYCELIUM)] = true;
    }
}

