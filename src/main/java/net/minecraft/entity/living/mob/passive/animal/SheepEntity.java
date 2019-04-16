package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SheepEntity extends AnimalEntity {
    private static final DataAttribute<Byte> COLOR = SyncedData.registerSerializer(SheepEntity.class, DataSerializers.BYTE);
    private static final Map<DyeColor, ItemLike> DROPS = Utils.make(Maps.newEnumMap(DyeColor.class), enumMap -> {
        enumMap.put(DyeColor.WHITE, Blocks.WHITE_WOOL);
        enumMap.put(DyeColor.ORANGE, Blocks.ORANGE_WOOL);
        enumMap.put(DyeColor.MAGENTA, Blocks.MAGENTA_WOOL);
        enumMap.put(DyeColor.LIGHT_BLUE, Blocks.LIGHT_BLUE_WOOL);
        enumMap.put(DyeColor.YELLOW, Blocks.YELLOW_WOOL);
        enumMap.put(DyeColor.LIME, Blocks.LIME_WOOL);
        enumMap.put(DyeColor.PINK, Blocks.PINK_WOOL);
        enumMap.put(DyeColor.GRAY, Blocks.GRAY_WOOL);
        enumMap.put(DyeColor.SILVER, Blocks.LIGHT_GRAY_WOOL);
        enumMap.put(DyeColor.CYAN, Blocks.CYAN_WOOL);
        enumMap.put(DyeColor.PURPLE, Blocks.PURPLE_WOOL);
        enumMap.put(DyeColor.BLUE, Blocks.BLUE_WOOL);
        enumMap.put(DyeColor.BROWN, Blocks.BROWN_WOOL);
        enumMap.put(DyeColor.GREEN, Blocks.GREEN_WOOL);
        enumMap.put(DyeColor.RED, Blocks.RED_WOOL);
        enumMap.put(DyeColor.BLACK, Blocks.BLACK_WOOL);
    });
    private static final Map<DyeColor, float[]> DYE_COLOR_TO_RGB = Maps.newEnumMap(
        Arrays.stream(DyeColor.values()).collect(Collectors.toMap(dyeColor -> (DyeColor)dyeColor, SheepEntity::getDyedColor))
    );
    private int eatGrassTimer;
    private EatGrassGoal eatGrassGoal;

    private static float[] getDyedColor(DyeColor dyeColor) {
        if (dyeColor == DyeColor.WHITE) {
            return new float[]{0.9019608F, 0.9019608F, 0.9019608F};
        }

        float[] fs = dyeColor.getTextureDiffuseColors();
        float f = 0.75F;
        return new float[]{fs[0] * 0.75F, fs[1] * 0.75F, fs[2] * 0.75F};
    }

    @Environment(EnvType.CLIENT)
    public static float[] getColorRgb(DyeColor dyeColor) {
        return DYE_COLOR_TO_RGB.get(dyeColor);
    }

    public SheepEntity(EntityType<? extends SheepEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        this.eatGrassGoal = new EatGrassGoal(this);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, Ingredient.of(Items.WHEAT), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, this.eatGrassGoal);
        this.goalSelector.addGoal(6, new WaterAvoidingWanderAroundGoal(this, 1.0));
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
    public Identifier getDefaultLootTable() {
        if (this.isSheared()) {
            return this.getType().m_97928943();
        }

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

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.SHEARS && !this.isSheared() && !this.isBaby()) {
            this.m_74443117();
            if (!this.world.isClient) {
                itemStack.takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(interactionHand));
            }
        }

        return super.interactMob(playerEntity, interactionHand);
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
            return this.eatGrassTimer > 0 ? (float) (Math.PI / 5) : this.pitch * (float) (Math.PI / 180.0);
        }
    }

    public void m_74443117() {
        if (!this.world.isClient) {
            this.setSheared(true);
            int i = 1 + this.random.nextInt(3);

            for (int j = 0; j < i; j++) {
                ItemEntity itemEntity = this.dropItem(DROPS.get(this.getColor()), 1);
                if (itemEntity != null) {
                    itemEntity.m_28162558(
                        itemEntity.m_94091929()
                            .add(
                                (this.random.nextFloat() - this.random.nextFloat()) * 0.1F,
                                this.random.nextFloat() * 0.05F,
                                (this.random.nextFloat() - this.random.nextFloat()) * 0.1F
                            )
                    );
                }
            }
        }

        this.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1.0F, 1.0F);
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
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SHEEP_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SHEEP_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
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
        SheepEntity sheepEntity2 = EntityType.SHEEP.create(this.world);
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

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        this.setColor(pickColor(worldAccess.getRandom()));
        return entityData;
    }

    private DyeColor getColorForOffspring(AnimalEntity animalEntity, AnimalEntity animalEntity2) {
        DyeColor dyeColor = ((SheepEntity)animalEntity).getColor();
        DyeColor dyeColor2 = ((SheepEntity)animalEntity2).getColor();
        CraftingInventory craftingInventory = m_63423408(dyeColor, dyeColor2);
        return this.world
            .getCraftingManager()
            .findRecipe(RecipeType.CRAFTING, craftingInventory, this.world)
            .map(craftingRecipe -> craftingRecipe.getResult(craftingInventory))
            .map(ItemStack::getItem)
            .filter(DyeItem.class::isInstance)
            .map(DyeItem.class::cast)
            .map(DyeItem::getColor)
            .orElseGet(() -> this.world.random.nextBoolean() ? dyeColor : dyeColor2);
    }

    private static CraftingInventory m_63423408(DyeColor dyeColor, DyeColor dyeColor2) {
        CraftingInventory craftingInventory = new CraftingInventory(new InventoryMenu(null, -1) {
            @Override
            public boolean isValid(PlayerEntity playerEntity) {
                return false;
            }
        }, 2, 1);
        craftingInventory.setItem(0, new ItemStack(DyeItem.byColor(dyeColor)));
        craftingInventory.setItem(1, new ItemStack(DyeItem.byColor(dyeColor2)));
        return craftingInventory;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 0.95F * c_40419101.f_84971353;
    }
}

