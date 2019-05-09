package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TooltipFlag;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class C_83676245 extends C_61943377 {
    private boolean f_75300116 = false;
    private boolean f_30052241 = false;

    public C_83676245(Item.Properties properties) {
        super(properties);
        this.addProperty(new Identifier("pull"), (itemStack, world, livingEntity) -> {
            if (livingEntity == null || itemStack.getItem() != this) {
                return 0.0F;
            } else {
                return m_02860178(itemStack) ? 0.0F : (float)(itemStack.getUseDuration() - livingEntity.getItemInUseDuration()) / m_22569727(itemStack);
            }
        });
        this.addProperty(
            new Identifier("pulling"),
            (itemStack, world, livingEntity) -> livingEntity != null
                    && livingEntity.isUsingItem()
                    && livingEntity.getItemInUse() == itemStack
                    && !m_02860178(itemStack)
                ? 1.0F
                : 0.0F
        );
        this.addProperty(new Identifier("charged"), (itemStack, world, livingEntity) -> livingEntity != null && m_02860178(itemStack) ? 1.0F : 0.0F);
        this.addProperty(
            new Identifier("firework"),
            (itemStack, world, livingEntity) -> livingEntity != null && m_02860178(itemStack) && m_61998779(itemStack, Items.FIREWORKS) ? 1.0F : 0.0F
        );
    }

    @Override
    public Predicate<ItemStack> m_31455315() {
        return f_76695998;
    }

    @Override
    public Predicate<ItemStack> m_08494918() {
        return f_08708715;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (m_02860178(itemStack)) {
            m_16715835(world, playerEntity, interactionHand, itemStack, m_45389952(itemStack), 1.0F);
            m_88175886(itemStack, false);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        }

        if (!playerEntity.m_73736534(itemStack).isEmpty()) {
            if (!m_02860178(itemStack)) {
                this.f_75300116 = false;
                this.f_30052241 = false;
                playerEntity.setHandInUse(interactionHand);
            }

            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    @Override
    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
        int j = this.getUseDuration(itemStack) - i;
        float f = m_87361407(j, itemStack);
        if (f >= 1.0F && !m_02860178(itemStack) && m_75061360(livingEntity, itemStack)) {
            m_88175886(itemStack, true);
            SoundCategory soundCategory = livingEntity instanceof PlayerEntity ? SoundCategory.PLAYERS : SoundCategory.MOBS;
            world.playSound(
                null,
                livingEntity.x,
                livingEntity.y,
                livingEntity.z,
                SoundEvents.ITEM_CROSSBOW_LOADING_END,
                soundCategory,
                1.0F,
                1.0F / (random.nextFloat() * 0.5F + 1.0F) + 0.2F
            );
        }
    }

    private static boolean m_75061360(LivingEntity livingEntity, ItemStack itemStack) {
        int i = EnchantmentHelper.getLevel(Enchantments.MULTISHOT, itemStack);
        int j = i == 0 ? 1 : 3;
        boolean bl = livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).abilities.creativeMode;
        ItemStack itemStack2 = livingEntity.m_73736534(itemStack);
        ItemStack itemStack3 = itemStack2.copy();

        for (int k = 0; k < j; k++) {
            if (k > 0) {
                itemStack2 = itemStack3.copy();
            }

            if (itemStack2.isEmpty() && bl) {
                itemStack2 = new ItemStack(Items.ARROW);
                itemStack3 = itemStack2.copy();
            }

            if (!m_17020753(livingEntity, itemStack, itemStack2, k > 0, bl)) {
                return false;
            }
        }

        return true;
    }

    private static boolean m_17020753(LivingEntity livingEntity, ItemStack itemStack, ItemStack itemStack2, boolean bl, boolean bl2) {
        if (itemStack2.isEmpty()) {
            return false;
        }

        boolean bl3 = bl2 && itemStack2.getItem() instanceof ArrowItem;
        ItemStack itemStack3;
        if (!bl3 && !bl2 && !bl) {
            itemStack3 = itemStack2.split(1);
            if (itemStack2.isEmpty() && livingEntity instanceof PlayerEntity) {
                ((PlayerEntity)livingEntity).inventory.removeItem(itemStack2);
            }
        } else {
            itemStack3 = itemStack2.copy();
        }

        m_49348226(itemStack, itemStack3);
        return true;
    }

    public static boolean m_02860178(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null && nbtCompound.getBoolean("Charged");
    }

    public static void m_88175886(ItemStack itemStack, boolean bl) {
        NbtCompound nbtCompound = itemStack.getOrCreateNbt();
        nbtCompound.putBoolean("Charged", bl);
    }

    private static void m_49348226(ItemStack itemStack, ItemStack itemStack2) {
        NbtCompound nbtCompound = itemStack.getOrCreateNbt();
        NbtList nbtList;
        if (nbtCompound.contains("ChargedProjectiles", 9)) {
            nbtList = nbtCompound.getList("ChargedProjectiles", 10);
        } else {
            nbtList = new NbtList();
        }

        NbtCompound nbtCompound2 = new NbtCompound();
        itemStack2.writeNbt(nbtCompound2);
        nbtList.add(nbtCompound2);
        nbtCompound.put("ChargedProjectiles", nbtList);
    }

    private static List<ItemStack> m_42804193(ItemStack itemStack) {
        List<ItemStack> list = Lists.newArrayList();
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("ChargedProjectiles", 9)) {
            NbtList nbtList = nbtCompound.getList("ChargedProjectiles", 10);
            if (nbtList != null) {
                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    list.add(ItemStack.fromNbt(nbtCompound2));
                }
            }
        }

        return list;
    }

    private static void m_99675422(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null) {
            NbtList nbtList = nbtCompound.getList("ChargedProjectiles", 9);
            nbtList.clear();
            nbtCompound.put("ChargedProjectiles", nbtList);
        }
    }

    private static boolean m_61998779(ItemStack itemStack, Item item) {
        return m_42804193(itemStack).stream().anyMatch(itemStackx -> itemStackx.getItem() == item);
    }

    private static void m_86590664(
        World world,
        LivingEntity livingEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        ItemStack itemStack2,
        float f,
        boolean bl,
        float g,
        float h,
        float i
    ) {
        if (!world.isClient) {
            boolean bl2 = itemStack2.getItem() == Items.FIREWORKS;
            Dispensable dispensable;
            if (bl2) {
                dispensable = new FireworksEntity(world, itemStack2, livingEntity.x, livingEntity.y + livingEntity.getEyeHeight() - 0.15F, livingEntity.z, true);
            } else {
                dispensable = m_45444682(world, livingEntity, itemStack, itemStack2);
                if (bl || i != 0.0F) {
                    ((AbstractArrowEntity)dispensable).pickup = AbstractArrowEntity.Pickup.CREATIVE_ONLY;
                }
            }

            if (livingEntity instanceof C_81770888) {
                C_81770888 c_81770888 = (C_81770888)livingEntity;
                c_81770888.m_67990380(c_81770888.m_88061487(), itemStack, dispensable, i);
            } else {
                Vec3d vec3d = livingEntity.m_83872954(1.0F);
                Quaternion quaternion = new Quaternion(new Vector3f(vec3d), i, true);
                Vec3d vec3d2 = livingEntity.getRotationVec(1.0F);
                Vector3f vector3f = new Vector3f(vec3d2);
                vector3f.m_36583626(quaternion);
                dispensable.dispense(vector3f.x(), vector3f.y(), vector3f.z(), g, h);
            }

            itemStack.takeDamageAndBreak(bl2 ? 3 : 1, livingEntity, livingEntityx -> livingEntityx.m_93838015(interactionHand));
            world.addEntity((Entity)dispensable);
            world.playSound(null, livingEntity.x, livingEntity.y, livingEntity.z, SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.PLAYERS, 1.0F, f);
        }
    }

    private static AbstractArrowEntity m_45444682(World world, LivingEntity livingEntity, ItemStack itemStack, ItemStack itemStack2) {
        ArrowItem arrowItem = (ArrowItem)(itemStack2.getItem() instanceof ArrowItem ? itemStack2.getItem() : Items.ARROW);
        AbstractArrowEntity abstractArrowEntity = arrowItem.asEntity(world, itemStack2, livingEntity);
        if (livingEntity instanceof PlayerEntity) {
            abstractArrowEntity.setCritical(true);
        }

        abstractArrowEntity.m_62441230(SoundEvents.ITEM_CROSSBOW_HIT);
        abstractArrowEntity.m_35683353(true);
        int i = EnchantmentHelper.getLevel(Enchantments.PIERCING, itemStack);
        if (i > 0) {
            abstractArrowEntity.m_45289666((byte)i);
        }

        return abstractArrowEntity;
    }

    public static void m_16715835(World world, LivingEntity livingEntity, InteractionHand interactionHand, ItemStack itemStack, float f, float g) {
        List<ItemStack> list = m_42804193(itemStack);
        float[] fs = m_49069871(livingEntity.getRandom());

        for (int i = 0; i < list.size(); i++) {
            ItemStack itemStack2 = list.get(i);
            boolean bl = livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).abilities.creativeMode;
            if (!itemStack2.isEmpty()) {
                if (i == 0) {
                    m_86590664(world, livingEntity, interactionHand, itemStack, itemStack2, fs[i], bl, f, g, 0.0F);
                } else if (i == 1) {
                    m_86590664(world, livingEntity, interactionHand, itemStack, itemStack2, fs[i], bl, f, g, -10.0F);
                } else if (i == 2) {
                    m_86590664(world, livingEntity, interactionHand, itemStack, itemStack2, fs[i], bl, f, g, 10.0F);
                }
            }
        }

        m_46189851(world, livingEntity, itemStack);
    }

    private static float[] m_49069871(Random random) {
        boolean bl = random.nextBoolean();
        return new float[]{1.0F, m_82540139(bl), m_82540139(!bl)};
    }

    private static float m_82540139(boolean bl) {
        float f = bl ? 0.63F : 0.43F;
        return 1.0F / (random.nextFloat() * 0.5F + 1.8F) + f;
    }

    private static void m_46189851(World world, LivingEntity livingEntity, ItemStack itemStack) {
        if (livingEntity instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
            if (!world.isClient) {
                CriterionTriggers.f_30871016.m_63097251(serverPlayerEntity, itemStack);
            }

            serverPlayerEntity.incrementStat(Stats.USED.get(itemStack.getItem()));
        }

        m_99675422(itemStack);
    }

    @Override
    public void m_47139440(World world, LivingEntity livingEntity, ItemStack itemStack, int i) {
        if (!world.isClient) {
            int j = EnchantmentHelper.getLevel(Enchantments.QUICK_CHARGE, itemStack);
            SoundEvent soundEvent = this.m_01811883(j);
            SoundEvent soundEvent2 = j == 0 ? SoundEvents.ITEM_CROSSBOW_LOADING_MIDDLE : null;
            float f = (float)(itemStack.getUseDuration() - i) / m_22569727(itemStack);
            if (f < 0.2F) {
                this.f_75300116 = false;
                this.f_30052241 = false;
            }

            if (f >= 0.2F && !this.f_75300116) {
                this.f_75300116 = true;
                world.playSound(null, livingEntity.x, livingEntity.y, livingEntity.z, soundEvent, SoundCategory.PLAYERS, 0.5F, 1.0F);
            }

            if (f >= 0.5F && soundEvent2 != null && !this.f_30052241) {
                this.f_30052241 = true;
                world.playSound(null, livingEntity.x, livingEntity.y, livingEntity.z, soundEvent2, SoundCategory.PLAYERS, 0.5F, 1.0F);
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return m_22569727(itemStack) + 3;
    }

    public static int m_22569727(ItemStack itemStack) {
        int i = EnchantmentHelper.getLevel(Enchantments.QUICK_CHARGE, itemStack);
        return i == 0 ? 25 : 25 - 5 * i;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.CROSSBOW;
    }

    private SoundEvent m_01811883(int i) {
        switch (i) {
            case 1:
                return SoundEvents.ITEM_CROSSBOW_QUICK_CHARGE_1;
            case 2:
                return SoundEvents.ITEM_CROSSBOW_QUICK_CHARGE_2;
            case 3:
                return SoundEvents.ITEM_CROSSBOW_QUICK_CHARGE_3;
            default:
                return SoundEvents.ITEM_CROSSBOW_LOADING_START;
        }
    }

    private static float m_87361407(int i, ItemStack itemStack) {
        float f = (float)i / m_22569727(itemStack);
        if (f > 1.0F) {
            f = 1.0F;
        }

        return f;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        List<ItemStack> list2 = m_42804193(itemStack);
        if (m_02860178(itemStack) && !list2.isEmpty()) {
            ItemStack itemStack2 = list2.get(0);
            list.add(new TranslatableText("item.minecraft.crossbow.projectile").append(" ").append(itemStack2.getDisplayName()));
            if (tooltipFlag.isAdvanced() && itemStack2.getItem() == Items.FIREWORKS) {
                List<Text> list3 = Lists.newArrayList();
                Items.FIREWORKS.addHoverText(itemStack2, world, list3, tooltipFlag);
                if (!list3.isEmpty()) {
                    for (int i = 0; i < list3.size(); i++) {
                        list3.set(i, new LiteralText("  ").append(list3.get(i)).setFormatting(Formatting.GRAY));
                    }

                    list.addAll(list3);
                }
            }
        }
    }

    private static float m_45389952(ItemStack itemStack) {
        return itemStack.getItem() == Items.CROSSBOW && m_61998779(itemStack, Items.FIREWORKS) ? 1.6F : 3.15F;
    }
}

