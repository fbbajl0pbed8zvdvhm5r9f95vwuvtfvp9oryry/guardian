package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class SheepEntity extends AnimalEntity {
    private final CraftingInventory inventory = new CraftingInventory(new SheepEntity__85534830(this), 2, 1);
    private static final Map DYE_COLOR_TO_RGB = Maps.newEnumMap(DyeColor.class);
    private int eatGrassTimer;
    private EatGrassGoal eatGrassGoal = new EatGrassGoal(this);

    public static float[] getColorRgb(DyeColor var0) {
        return (float[])DYE_COLOR_TO_RGB.get(var0);
    }

    public SheepEntity(World var1) {
        super(var1);
        this.setSize(0.9F, 1.3F);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, Items.WHEAT, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, this.eatGrassGoal);
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.inventory.setItem(0, new ItemStack(Items.DYE, 1, 0));
        this.inventory.setItem(1, new ItemStack(Items.DYE, 1, 0));
    }

    @Override
    protected void mobAiTick() {
        this.eatGrassTimer = this.eatGrassGoal.getTimer();
        super.mobAiTick();
    }

    @Override
    public void mobTick() {
        if (this.world.isClient) {
            this.eatGrassTimer = Math.max(0, this.eatGrassTimer - 1);
        }

        super.mobTick();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Byte((byte)0));
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        if (!this.isSheared()) {
            this.dropItem(new ItemStack(Item.byBlock(Blocks.WOOL), 1, this.getColor().getId()), 0.0F);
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
    protected Item getDropItem() {
        return Item.byBlock(Blocks.WOOL);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 10) {
            this.eatGrassTimer = 40;
        } else {
            super.doEvent(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getNeckAngle(float var1) {
        if (this.eatGrassTimer <= 0) {
            return 0.0F;
        } else if (this.eatGrassTimer >= 4 && this.eatGrassTimer <= 36) {
            return 1.0F;
        } else {
            return this.eatGrassTimer < 4 ? (this.eatGrassTimer - var1) / 4.0F : -(this.eatGrassTimer - 40 - var1) / 4.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public float getHeadAngle(float var1) {
        if (this.eatGrassTimer > 4 && this.eatGrassTimer <= 36) {
            float var2 = (this.eatGrassTimer - 4 - var1) / 32.0F;
            return (float) (Math.PI / 5) + 0.21991149F * MathHelper.sin(var2 * 28.7F);
        } else {
            return this.eatGrassTimer > 0 ? (float) (Math.PI / 5) : this.pitch / (180.0F / (float)Math.PI);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.SHEARS && !this.isSheared() && !this.isBaby()) {
            if (!this.world.isClient) {
                this.setSheared(true);
                int var3 = 1 + this.random.nextInt(3);

                for (int var4 = 0; var4 < var3; var4++) {
                    ItemEntity var5 = this.dropItem(new ItemStack(Item.byBlock(Blocks.WOOL), 1, this.getColor().getId()), 1.0F);
                    var5.velocityY = var5.velocityY + this.random.nextFloat() * 0.05F;
                    var5.velocityX = var5.velocityX + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                    var5.velocityZ = var5.velocityZ + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                }
            }

            var2.takeDamageAndBreak(1, var1);
            this.playSound("mob.sheep.shear", 1.0F, 1.0F);
        }

        return super.interactMob(var1);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("Sheared", this.isSheared());
        var1.putByte("Color", (byte)this.getColor().getId());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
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
        return DyeColor.byId(this.syncedData.getByte(16) & 15);
    }

    public void setColor(DyeColor var1) {
        byte var2 = this.syncedData.getByte(16);
        this.syncedData.update(16, (byte)(var2 & 240 | var1.getId() & 15));
    }

    public boolean isSheared() {
        return (this.syncedData.getByte(16) & 16) != 0;
    }

    public void setSheared(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 16));
        } else {
            this.syncedData.update(16, (byte)(var2 & -17));
        }
    }

    public static DyeColor pickColor(Random var0) {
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

    public SheepEntity makeChild(PassiveEntity var1) {
        SheepEntity var2 = (SheepEntity)var1;
        SheepEntity var3 = new SheepEntity(this.world);
        var3.setColor(this.getColorForOffspring(this, var2));
        return var3;
    }

    @Override
    public void onEatingGrass() {
        this.setSheared(false);
        if (this.isBaby()) {
            this.growUp(60);
        }
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        this.setColor(pickColor(this.world.random));
        return var2;
    }

    private DyeColor getColorForOffspring(AnimalEntity var1, AnimalEntity var2) {
        int var3 = ((SheepEntity)var1).getColor().getMetadata();
        int var4 = ((SheepEntity)var2).getColor().getMetadata();
        this.inventory.getItem(0).setDamage(var3);
        this.inventory.getItem(1).setDamage(var4);
        ItemStack var5 = CraftingManager.getInstance().getResult(this.inventory, ((SheepEntity)var1).world);
        int var6;
        if (var5 != null && var5.getItem() == Items.DYE) {
            var6 = var5.getMetadata();
        } else {
            var6 = this.world.random.nextBoolean() ? var3 : var4;
        }

        return DyeColor.byMetadata(var6);
    }

    @Override
    public float getEyeHeight() {
        return 0.95F * this.height;
    }

    static {
        DYE_COLOR_TO_RGB.put(DyeColor.WHITE, new float[]{1.0F, 1.0F, 1.0F});
        DYE_COLOR_TO_RGB.put(DyeColor.ORANGE, new float[]{0.85F, 0.5F, 0.2F});
        DYE_COLOR_TO_RGB.put(DyeColor.MAGENTA, new float[]{0.7F, 0.3F, 0.85F});
        DYE_COLOR_TO_RGB.put(DyeColor.LIGHT_BLUE, new float[]{0.4F, 0.6F, 0.85F});
        DYE_COLOR_TO_RGB.put(DyeColor.YELLOW, new float[]{0.9F, 0.9F, 0.2F});
        DYE_COLOR_TO_RGB.put(DyeColor.LIME, new float[]{0.5F, 0.8F, 0.1F});
        DYE_COLOR_TO_RGB.put(DyeColor.PINK, new float[]{0.95F, 0.5F, 0.65F});
        DYE_COLOR_TO_RGB.put(DyeColor.GRAY, new float[]{0.3F, 0.3F, 0.3F});
        DYE_COLOR_TO_RGB.put(DyeColor.SILVER, new float[]{0.6F, 0.6F, 0.6F});
        DYE_COLOR_TO_RGB.put(DyeColor.CYAN, new float[]{0.3F, 0.5F, 0.6F});
        DYE_COLOR_TO_RGB.put(DyeColor.PURPLE, new float[]{0.5F, 0.25F, 0.7F});
        DYE_COLOR_TO_RGB.put(DyeColor.BLUE, new float[]{0.2F, 0.3F, 0.7F});
        DYE_COLOR_TO_RGB.put(DyeColor.BROWN, new float[]{0.4F, 0.3F, 0.2F});
        DYE_COLOR_TO_RGB.put(DyeColor.GREEN, new float[]{0.4F, 0.5F, 0.2F});
        DYE_COLOR_TO_RGB.put(DyeColor.RED, new float[]{0.6F, 0.2F, 0.2F});
        DYE_COLOR_TO_RGB.put(DyeColor.BLACK, new float[]{0.1F, 0.1F, 0.1F});
    }
}

