package net.minecraft.entity.passive;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4535;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class SheepEntity extends AnimalEntity {
    private final CraftingInventory field_5369 = new CraftingInventory(new class_4535(this), 2, 1);
    private static final Map COLORS = Maps.newEnumMap(DyeColor.class);
    private int eatGrassTimer;
    private EatGrassGoal eatGrassGoal = new EatGrassGoal(this);

    public static float[] getDyedColor(DyeColor var0) {
        return (float[])COLORS.get(var0);
    }

    public SheepEntity(World var1) {
        super(var1);
        this.setBounds(0.9F, 1.3F);
        ((MobNavigation)this.getNavigation()).method_11027(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new EscapeDangerGoal(this, 1.25));
        this.goals.add(2, new BreedGoal(this, 1.0));
        this.goals.add(3, new TemptGoal(this, 1.1, Items.WHEAT, false));
        this.goals.add(4, new FollowParentGoal(this, 1.1));
        this.goals.add(5, this.eatGrassGoal);
        this.goals.add(6, new WanderAroundGoal(this, 1.0));
        this.goals.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.field_5369.setInvStack(0, new ItemStack(Items.DYE, 1, 0));
        this.field_5369.setInvStack(1, new ItemStack(Items.DYE, 1, 0));
    }

    @Override
    protected void creatureTick() {
        this.eatGrassTimer = this.eatGrassGoal.getTimer();
        super.creatureTick();
    }

    @Override
    public void tickMovement() {
        if (this.world.isClient) {
            this.eatGrassTimer = Math.max(0, this.eatGrassTimer - 1);
        }

        super.tickMovement();
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.23F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        if (!this.isSheared()) {
            this.dropItem(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, this.getColor().getId()), 0.0F);
        }

        int var3 = this.random.nextInt(2) + 1 + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            if (this.isOnFire()) {
                this.dropItem(Items.COOKED_MUTTON, 1);
            } else {
                this.dropItem(Items.MUTTON, 1);
            }
        }
    }

    @Override
    protected Item getDefaultDrop() {
        return Item.fromBlock(Blocks.WOOL);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 10) {
            this.eatGrassTimer = 40;
        } else {
            super.handleStatus(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float method_2864(float var1) {
        if (this.eatGrassTimer <= 0) {
            return 0.0F;
        } else if (this.eatGrassTimer >= 4 && this.eatGrassTimer <= 36) {
            return 1.0F;
        } else {
            return this.eatGrassTimer < 4 ? (this.eatGrassTimer - var1) / 4.0F : -(this.eatGrassTimer - 40 - var1) / 4.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public float method_2865(float var1) {
        if (this.eatGrassTimer > 4 && this.eatGrassTimer <= 36) {
            float var2 = (this.eatGrassTimer - 4 - var1) / 32.0F;
            return (float) (Math.PI / 5) + 0.21991149F * MathHelper.sin(var2 * 28.7F);
        } else {
            return this.eatGrassTimer > 0 ? (float) (Math.PI / 5) : this.pitch / (180.0F / (float)Math.PI);
        }
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.SHEARS && !this.isSheared() && !this.isBaby()) {
            if (!this.world.isClient) {
                this.setSheared(true);
                int var3 = 1 + this.random.nextInt(3);

                for (int var4 = 0; var4 < var3; var4++) {
                    ItemEntity var5 = this.dropItem(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, this.getColor().getId()), 1.0F);
                    var5.velocityY = var5.velocityY + this.random.nextFloat() * 0.05F;
                    var5.velocityX = var5.velocityX + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                    var5.velocityZ = var5.velocityZ + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                }
            }

            var2.damage(1, var1);
            this.playSound("mob.sheep.shear", 1.0F, 1.0F);
        }

        return super.method_2537(var1);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("Sheared", this.isSheared());
        var1.putByte("Color", (byte)this.getColor().getId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setSheared(var1.getBoolean("Sheared"));
        this.setColor(DyeColor.byId(var1.getByte("Color")));
    }

    @Override
    protected String getAmbientSound() {
        return "mob.sheep.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.sheep.say";
    }

    @Override
    protected String getDeathSound() {
        return "mob.sheep.say";
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.sheep.step", 0.15F, 1.0F);
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.dataTracker.getByte(16) & 15);
    }

    public void setColor(DyeColor var1) {
        byte var2 = this.dataTracker.getByte(16);
        this.dataTracker.setProperty(16, (byte)(var2 & 240 | var1.getId() & 15));
    }

    public boolean isSheared() {
        return (this.dataTracker.getByte(16) & 16) != 0;
    }

    public void setSheared(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 16));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -17));
        }
    }

    public static DyeColor generateDefaultColor(Random var0) {
        int var1 = var0.nextInt(100);
        if (var1 < 5) {
            return DyeColor.BLACK;
        } else if (var1 < 10) {
            return DyeColor.GRAY;
        } else if (var1 < 15) {
            return DyeColor.SILVER;
        } else if (var1 < 18) {
            return DyeColor.BROWN;
        } else {
            return var0.nextInt(500) == 0 ? DyeColor.PINK : DyeColor.WHITE;
        }
    }

    public SheepEntity breed(PassiveEntity var1) {
        SheepEntity var2 = (SheepEntity)var1;
        SheepEntity var3 = new SheepEntity(this.world);
        var3.setColor(this.getChildColor(this, var2));
        return var3;
    }

    @Override
    public void onEatingGrass() {
        this.setSheared(false);
        if (this.isBaby()) {
            this.method_6095(60);
        }
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        this.setColor(generateDefaultColor(this.world.random));
        return var2;
    }

    private DyeColor getChildColor(AnimalEntity var1, AnimalEntity var2) {
        int var3 = ((SheepEntity)var1).getColor().getSwappedId();
        int var4 = ((SheepEntity)var2).getColor().getSwappedId();
        this.field_5369.getInvStack(0).setDamage(var3);
        this.field_5369.getInvStack(1).setDamage(var4);
        ItemStack var5 = RecipeDispatcher.getInstance().matches(this.field_5369, ((SheepEntity)var1).world);
        int var6;
        if (var5 != null && var5.getItem() == Items.DYE) {
            var6 = var5.getData();
        } else {
            var6 = this.world.random.nextBoolean() ? var3 : var4;
        }

        return DyeColor.getById(var6);
    }

    @Override
    public float getEyeHeight() {
        return 0.95F * this.height;
    }

    static {
        COLORS.put(DyeColor.WHITE, new float[]{1.0F, 1.0F, 1.0F});
        COLORS.put(DyeColor.ORANGE, new float[]{0.85F, 0.5F, 0.2F});
        COLORS.put(DyeColor.MAGENTA, new float[]{0.7F, 0.3F, 0.85F});
        COLORS.put(DyeColor.LIGHT_BLUE, new float[]{0.4F, 0.6F, 0.85F});
        COLORS.put(DyeColor.YELLOW, new float[]{0.9F, 0.9F, 0.2F});
        COLORS.put(DyeColor.LIME, new float[]{0.5F, 0.8F, 0.1F});
        COLORS.put(DyeColor.PINK, new float[]{0.95F, 0.5F, 0.65F});
        COLORS.put(DyeColor.GRAY, new float[]{0.3F, 0.3F, 0.3F});
        COLORS.put(DyeColor.SILVER, new float[]{0.6F, 0.6F, 0.6F});
        COLORS.put(DyeColor.CYAN, new float[]{0.3F, 0.5F, 0.6F});
        COLORS.put(DyeColor.PURPLE, new float[]{0.5F, 0.25F, 0.7F});
        COLORS.put(DyeColor.BLUE, new float[]{0.2F, 0.3F, 0.7F});
        COLORS.put(DyeColor.BROWN, new float[]{0.4F, 0.3F, 0.2F});
        COLORS.put(DyeColor.GREEN, new float[]{0.4F, 0.5F, 0.2F});
        COLORS.put(DyeColor.RED, new float[]{0.6F, 0.2F, 0.2F});
        COLORS.put(DyeColor.BLACK, new float[]{0.1F, 0.1F, 0.1F});
    }
}

