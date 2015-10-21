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
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SheepEntity extends AnimalEntity {
    private static final DataAttribute<Byte> COLOR = SyncedData.registerSerializer(SheepEntity.class, DataSerializers.BYTE);
    private final CraftingInventory inventory = new CraftingInventory(new InventoryMenu() {
        @Override
        public boolean isValid(PlayerEntity playerEntity) {
            return false;
        }
    }, 2, 1);
    private static final Map<DyeColor, float[]> DYE_COLOR_TO_RGB = Maps.newEnumMap(DyeColor.class);
    private int eatGrassTimer;
    private EatGrassGoal eatGrassGoal;

    public static float[] getColorRgb(DyeColor dyeColor) {
        return DYE_COLOR_TO_RGB.get(dyeColor);
    }

    public SheepEntity(World world) {
        super(world);
        this.setSize(0.9F, 1.3F);
        this.inventory.setItem(0, new ItemStack(Items.DYE));
        this.inventory.setItem(1, new ItemStack(Items.DYE));
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, Items.WHEAT, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, this.eatGrassGoal = new EatGrassGoal(this));
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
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
        this.syncedData.register(COLOR, (byte)0);
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        if (!this.isSheared()) {
            this.dropItem(new ItemStack(Item.byBlock(Blocks.WOOL), 1, this.getColor().getId()), 0.0F);
        }

        int j = this.random.nextInt(2) + 1 + this.random.nextInt(1 + i);

        for (int k = 0; k < j; k++) {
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

    @Override
    protected Identifier getDefaultLootTable() {
        switch (this.getColor()) {
            case WHITE:
            default:
                return BuiltInLootTables.WHITE_SHEEP;
            case ORANGE:
                return BuiltInLootTables.ORANGE_SHEEP;
            case MAGENTA:
                return BuiltInLootTables.MAGENTA_SHEEP;
            case LIGHT_BLUE:
                return BuiltInLootTables.LIGHT_BLUE_SHEEP;
            case YELLOW:
                return BuiltInLootTables.YELLOW_SHEEP;
            case LIME:
                return BuiltInLootTables.LIME_SHEEP;
            case PINK:
                return BuiltInLootTables.PINK_SHEEP;
            case GRAY:
                return BuiltInLootTables.GRAY_SHEEP;
            case SILVER:
                return BuiltInLootTables.LIGHT_GRAY_SHEEP;
            case CYAN:
                return BuiltInLootTables.CYAN_SHEEP;
            case PURPLE:
                return BuiltInLootTables.PURPLE_SHEEP;
            case BLUE:
                return BuiltInLootTables.BLUE_SHEEP;
            case BROWN:
                return BuiltInLootTables.BROWN_SHEEP;
            case GREEN:
                return BuiltInLootTables.GREEN_SHEEP;
            case RED:
                return BuiltInLootTables.RED_SHEEP;
            case BLACK:
                return BuiltInLootTables.BLACK_SHEEP;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 10) {
            this.eatGrassTimer = 40;
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getNeckAngle(float f) {
        if (this.eatGrassTimer <= 0) {
            return 0.0F;
        } else if (this.eatGrassTimer >= 4 && this.eatGrassTimer <= 36) {
            return 1.0F;
        } else {
            return this.eatGrassTimer < 4 ? (this.eatGrassTimer - f) / 4.0F : -(this.eatGrassTimer - 40 - f) / 4.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public float getHeadAngle(float f) {
        if (this.eatGrassTimer > 4 && this.eatGrassTimer <= 36) {
            float g = (this.eatGrassTimer - 4 - f) / 32.0F;
            return (float) (Math.PI / 5) + 0.21991149F * MathHelper.sin(g * 28.7F);
        } else {
            return this.eatGrassTimer > 0 ? (float) (Math.PI / 5) : this.pitch / (180.0F / (float)Math.PI);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand, ItemStack itemStack) {
        if (itemStack != null && itemStack.getItem() == Items.SHEARS && !this.isSheared() && !this.isBaby()) {
            if (!this.world.isClient) {
                this.setSheared(true);
                int i = 1 + this.random.nextInt(3);

                for (int j = 0; j < i; j++) {
                    ItemEntity itemEntity = this.dropItem(new ItemStack(Item.byBlock(Blocks.WOOL), 1, this.getColor().getId()), 1.0F);
                    itemEntity.velocityY = itemEntity.velocityY + this.random.nextFloat() * 0.05F;
                    itemEntity.velocityX = itemEntity.velocityX + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                    itemEntity.velocityZ = itemEntity.velocityZ + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                }
            }

            itemStack.takeDamageAndBreak(1, playerEntity);
            this.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1.0F, 1.0F);
        }

        return super.interactMob(playerEntity, interactionHand, itemStack);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Sheared", this.isSheared());
        nbtCompound.putByte("Color", (byte)this.getColor().getId());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setSheared(nbtCompound.getBoolean("Sheared"));
        this.setColor(DyeColor.byId(nbtCompound.getByte("Color")));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SHEEP_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_SHEEP_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SHEEP_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_SHEEP_STEP, 0.15F, 1.0F);
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.syncedData.get(COLOR) & 15);
    }

    public void setColor(DyeColor dyeColor) {
        byte b = this.syncedData.get(COLOR);
        this.syncedData.set(COLOR, (byte)(b & 240 | dyeColor.getId() & 15));
    }

    public boolean isSheared() {
        return (this.syncedData.get(COLOR) & 16) != 0;
    }

    public void setSheared(boolean bl) {
        byte b = this.syncedData.get(COLOR);
        if (bl) {
            this.syncedData.set(COLOR, (byte)(b | 16));
        } else {
            this.syncedData.set(COLOR, (byte)(b & -17));
        }
    }

    public static DyeColor pickColor(Random random) {
        int i = random.nextInt(100);
        if (i < 5) {
            return DyeColor.BLACK;
        } else if (i < 10) {
            return DyeColor.GRAY;
        } else if (i < 15) {
            return DyeColor.SILVER;
        } else if (i < 18) {
            return DyeColor.BROWN;
        } else {
            return random.nextInt(500) == 0 ? DyeColor.PINK : DyeColor.WHITE;
        }
    }

    public SheepEntity makeChild(PassiveEntity passiveEntity) {
        SheepEntity sheepEntity = (SheepEntity)passiveEntity;
        SheepEntity sheepEntity2 = new SheepEntity(this.world);
        sheepEntity2.setColor(this.getColorForOffspring(this, sheepEntity));
        return sheepEntity2;
    }

    @Override
    public void onEatingGrass() {
        this.setSheared(false);
        if (this.isBaby()) {
            this.growUp(60);
        }
    }

    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, EntityData entityData) {
        entityData = super.initialize(localDifficulty, entityData);
        this.setColor(pickColor(this.world.random));
        return entityData;
    }

    private DyeColor getColorForOffspring(AnimalEntity animalEntity, AnimalEntity animalEntity2) {
        int i = ((SheepEntity)animalEntity).getColor().getMetadata();
        int j = ((SheepEntity)animalEntity2).getColor().getMetadata();
        this.inventory.getItem(0).setDamage(i);
        this.inventory.getItem(1).setDamage(j);
        ItemStack itemStack = CraftingManager.getInstance().getResult(this.inventory, ((SheepEntity)animalEntity).world);
        int k;
        if (itemStack != null && itemStack.getItem() == Items.DYE) {
            k = itemStack.getMetadata();
        } else {
            k = this.world.random.nextBoolean() ? i : j;
        }

        return DyeColor.byMetadata(k);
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

