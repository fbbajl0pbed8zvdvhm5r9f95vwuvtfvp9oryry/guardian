package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_98660750;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class Item implements ItemLike {
    public static final Map<Block, Item> BLOCK_ITEMS = Maps.newHashMap();
    private static final ItemProperty DAMAGED = (itemStack, world, livingEntity) -> itemStack.isDamaged() ? 1.0F : 0.0F;
    private static final ItemProperty DAMAGE = (itemStack, world, livingEntity) -> MathHelper.clamp(
        (float)itemStack.getDamage() / itemStack.getMaxDamage(), 0.0F, 1.0F
    );
    private static final ItemProperty LEFTHANDED = (itemStack, world, livingEntity) -> livingEntity != null && livingEntity.getMainArm() != Arm.RIGHT
        ? 1.0F
        : 0.0F;
    private static final ItemProperty COOLDOWN = (itemStack, world, livingEntity) -> livingEntity instanceof PlayerEntity
        ? ((PlayerEntity)livingEntity).getItemCooldownManager().getCooldownProgress(itemStack.getItem(), 0.0F)
        : 0.0F;
    private static final ItemProperty f_69626083 = (itemStack, world, livingEntity) -> itemStack.hasNbt() ? itemStack.getNbt().getInt("CustomModelData") : 0.0F;
    protected static final UUID ATTACK_DAMAGE_MODIFIER_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    protected static final UUID ATTACK_SPEED_MODIFIER_UUID = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
    protected static final Random random = new Random();
    private final Map<Identifier, ItemProperty> properties = Maps.newHashMap();
    protected final CreativeModeTab creativeModeTab;
    private final Rarity rarity;
    private final int maxStackSize;
    private final int maxDamage;
    private final Item recipeRemainder;
    @Nullable
    private String key;
    @Nullable
    private final C_98660750 f_36036719;

    public static int getId(Item item) {
        return item == null ? 0 : Registry.ITEM.getId(item);
    }

    public static Item byId(int i) {
        return Registry.ITEM.get(i);
    }

    @Deprecated
    public static Item byBlock(Block block) {
        return BLOCK_ITEMS.getOrDefault(block, Items.AIR);
    }

    public Item(Item.Properties properties) {
        this.addProperty(new Identifier("lefthanded"), LEFTHANDED);
        this.addProperty(new Identifier("cooldown"), COOLDOWN);
        this.addProperty(new Identifier("custom_model_data"), f_69626083);
        this.creativeModeTab = properties.creativeModeTab;
        this.rarity = properties.rarity;
        this.recipeRemainder = properties.recipeRemainder;
        this.maxDamage = properties.maxDamage;
        this.maxStackSize = properties.maxStackSize;
        this.f_36036719 = properties.f_40791712;
        if (this.maxDamage > 0) {
            this.addProperty(new Identifier("damaged"), DAMAGED);
            this.addProperty(new Identifier("damage"), DAMAGE);
        }
    }

    public void m_47139440(World world, LivingEntity livingEntity, ItemStack itemStack, int i) {
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ItemProperty getProperty(Identifier identifier) {
        return this.properties.get(identifier);
    }

    @Environment(EnvType.CLIENT)
    public boolean hasProperties() {
        return !this.properties.isEmpty();
    }

    public boolean validateNbt(NbtCompound nbtCompound) {
        return false;
    }

    public boolean canMineBlock(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public Item asItem() {
        return this;
    }

    public final void addProperty(Identifier identifier, ItemProperty itemProperty) {
        this.properties.put(identifier, itemProperty);
    }

    public InteractionResult useOn(ItemUseContext itemUseContext) {
        return InteractionResult.PASS;
    }

    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        return 1.0F;
    }

    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (this.m_12968870()) {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (playerEntity.canEat(this.m_17558683().m_05288318())) {
                playerEntity.setHandInUse(interactionHand);
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            } else {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, playerEntity.getItemInHand(interactionHand));
        }
    }

    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        return this.m_12968870() ? livingEntity.m_96286136(world, itemStack) : itemStack;
    }

    public final int getMaxStackSize() {
        return this.maxStackSize;
    }

    public final int getMaxDamage() {
        return this.maxDamage;
    }

    public boolean isDamageable() {
        return this.maxDamage > 0;
    }

    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        return false;
    }

    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        return false;
    }

    public boolean canMineBlock(BlockState blockState) {
        return false;
    }

    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        return false;
    }

    @Override
    public String toString() {
        return Registry.ITEM.getKey(this).getPath();
    }

    @Environment(EnvType.CLIENT)
    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
    }

    protected String makeTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("item", Registry.ITEM.getKey(this));
        }

        return this.key;
    }

    public String getTranslationKey() {
        return this.makeTranslationKey();
    }

    public String getTranslationKey(ItemStack itemStack) {
        return this.getTranslationKey();
    }

    public boolean shouldSyncNbt() {
        return true;
    }

    @Nullable
    public final Item getRecipeRemainder() {
        return this.recipeRemainder;
    }

    public boolean hasRecipeRemainder() {
        return this.recipeRemainder != null;
    }

    public void tick(ItemStack itemStack, World world, Entity entity, int i, boolean bl) {
    }

    public void onResult(ItemStack itemStack, World world, PlayerEntity playerEntity) {
    }

    public boolean isNetworkSynced() {
        return false;
    }

    public UseAction getUseAction(ItemStack itemStack) {
        return itemStack.getItem().m_12968870() ? UseAction.EAT : UseAction.NONE;
    }

    public int getUseDuration(ItemStack itemStack) {
        if (itemStack.getItem().m_12968870()) {
            return this.m_17558683().m_79737743() ? 16 : 32;
        } else {
            return 0;
        }
    }

    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
    }

    public Text getName(ItemStack itemStack) {
        return new TranslatableText(this.getTranslationKey(itemStack));
    }

    public Rarity getRarity(ItemStack itemStack) {
        if (!itemStack.hasEnchantments()) {
            return this.rarity;
        }

        switch (this.rarity) {
            case COMMON:
            case UNCOMMON:
                return Rarity.RARE;
            case RARE:
                return Rarity.EPIC;
            case EPIC:
            default:
                return this.rarity;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return itemStack.hasEnchantments();
    }

    public boolean isEnchantable(ItemStack itemStack) {
        return this.getMaxStackSize() == 1 && this.isDamageable();
    }

    protected static HitResult getUseTarget(World world, PlayerEntity playerEntity, C_17247191.C_33598565 c_33598565) {
        float f = playerEntity.pitch;
        float g = playerEntity.yaw;
        Vec3d vec3d = playerEntity.getEyePosition(1.0F);
        float h = MathHelper.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float i = MathHelper.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
        float k = MathHelper.sin(-f * (float) (Math.PI / 180.0));
        float l = i * j;
        float m = k;
        float n = h * j;
        double d = 5.0;
        Vec3d vec3d2 = vec3d.add(l * 5.0, m * 5.0, n * 5.0);
        return world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.OUTLINE, c_33598565, playerEntity));
    }

    public int getEnchantability() {
        return 0;
    }

    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            defaultedList.add(new ItemStack(this));
        }
    }

    protected boolean isInCreativeModeTab(CreativeModeTab creativeModeTab) {
        CreativeModeTab creativeModeTab2 = this.getCreativeModeTab();
        return creativeModeTab2 != null && (creativeModeTab == CreativeModeTab.SEARCH || creativeModeTab == creativeModeTab2);
    }

    @Nullable
    public final CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return false;
    }

    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        return HashMultimap.create();
    }

    public boolean m_24720640(ItemStack itemStack) {
        return itemStack.getItem() == Items.CROSSBOW;
    }

    public boolean is(Tag<Item> tag) {
        return tag.contains(this);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack defaultItem() {
        return new ItemStack(this);
    }

    public boolean m_12968870() {
        return this.f_36036719 != null;
    }

    @Nullable
    public C_98660750 m_17558683() {
        return this.f_36036719;
    }

    public static class Properties {
        private int maxStackSize = 64;
        private int maxDamage;
        private Item recipeRemainder;
        private CreativeModeTab creativeModeTab;
        private Rarity rarity = Rarity.COMMON;
        private C_98660750 f_40791712;

        public Item.Properties m_20914725(C_98660750 c_98660750) {
            this.f_40791712 = c_98660750;
            return this;
        }

        public Item.Properties maxStackSize(int i) {
            if (this.maxDamage > 0) {
                throw new RuntimeException("Unable to have damage AND stack.");
            }

            this.maxStackSize = i;
            return this;
        }

        public Item.Properties maxDamage(int i) {
            return this.maxDamage == 0 ? this.maxDamageUnstackable(i) : this;
        }

        public Item.Properties maxDamageUnstackable(int i) {
            this.maxDamage = i;
            this.maxStackSize = 1;
            return this;
        }

        public Item.Properties recipeRemainder(Item item) {
            this.recipeRemainder = item;
            return this;
        }

        public Item.Properties creativeModeTab(CreativeModeTab creativeModeTab) {
            this.creativeModeTab = creativeModeTab;
            return this;
        }

        public Item.Properties rarity(Rarity rarity) {
            this.rarity = rarity;
            return this;
        }
    }
}

