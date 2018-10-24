package net.minecraft.unmapped;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.FireworksItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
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
            (itemStack, world, livingEntity) -> livingEntity != null && m_02860178(itemStack) && this.m_61998779(itemStack, Items.FIREWORKS) ? 1.0F : 0.0F
        );
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = !this.m_08370553(playerEntity).isEmpty();
        ItemStack itemStack2 = this.m_15595176(playerEntity);
        if (m_02860178(itemStack)) {
            this.m_16715835(world, playerEntity, itemStack);
            m_88175886(itemStack, false);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        }

        if (!playerEntity.abilities.creativeMode && itemStack2.isEmpty() && !bl) {
            return itemStack2.isEmpty() && !bl
                ? new InteractionResultHolder<>(InteractionResult.FAIL, itemStack)
                : new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (!m_02860178(itemStack)) {
            this.f_75300116 = false;
            this.f_30052241 = false;
            playerEntity.setHandInUse(interactionHand);
        }

        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Override
    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
        if (livingEntity instanceof PlayerEntity) {
            int j = this.getUseDuration(itemStack) - i;
            float f = m_87361407(j, itemStack);
            if (f >= 1.0F && !m_02860178(itemStack)) {
                this.m_75061360((PlayerEntity)livingEntity, itemStack);
                m_88175886(itemStack, true);
                world.playSound(
                    null,
                    livingEntity.x,
                    livingEntity.y,
                    livingEntity.z,
                    SoundEvents.ITEM_CROSSBOW_LOADING_END,
                    SoundCategory.PLAYERS,
                    1.0F,
                    1.0F / (random.nextFloat() * 0.5F + 1.0F) + 0.2F
                );
            }
        }
    }

    private void m_75061360(PlayerEntity playerEntity, ItemStack itemStack) {
        ItemStack itemStack2 = this.m_08370553(playerEntity);
        boolean bl = playerEntity.abilities.creativeMode;
        int i = EnchantmentHelper.getLevel(Enchantments.MULTISHOT, itemStack);
        int j = i == 0 ? 1 : 3;
        if (itemStack2.isEmpty()) {
            ItemStack itemStack3 = this.m_15595176(playerEntity);
            ItemStack itemStack4 = itemStack3.copy();

            for (int k = 0; k < j; k++) {
                if (k > 0) {
                    itemStack3 = itemStack4.copy();
                }

                if (itemStack3.isEmpty() && bl) {
                    itemStack3 = new ItemStack(Items.ARROW);
                    itemStack4 = itemStack3.copy();
                }

                this.m_17020753(playerEntity, itemStack, itemStack3, k > 0);
            }
        } else {
            this.m_17020753(playerEntity, itemStack, itemStack2, false);
        }
    }

    private void m_17020753(PlayerEntity playerEntity, ItemStack itemStack, ItemStack itemStack2, boolean bl) {
        boolean bl2 = playerEntity.abilities.creativeMode;
        boolean bl3 = bl2 && itemStack2.getItem() == Items.ARROW;
        ItemStack itemStack3;
        if (!bl3 && !bl2 && !bl) {
            itemStack3 = itemStack2.split(1);
            if (itemStack2.isEmpty()) {
                playerEntity.inventory.removeItem(itemStack2);
            }
        } else {
            itemStack3 = itemStack2.copy();
        }

        this.m_49348226(itemStack, itemStack3);
    }

    public static boolean m_02860178(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null ? nbtCompound.getBoolean("Charged") : false;
    }

    public static NbtCompound m_88175886(ItemStack itemStack, boolean bl) {
        NbtCompound nbtCompound = itemStack.getOrCreateNbt();
        nbtCompound.putBoolean("Charged", bl);
        return nbtCompound;
    }

    private void m_49348226(ItemStack itemStack, ItemStack itemStack2) {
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

    private List<ItemStack> m_42804193(ItemStack itemStack) {
        List<ItemStack> list = new ArrayList<>();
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

    private void m_99675422(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null) {
            NbtList nbtList = nbtCompound.getList("ChargedProjectiles", 9);
            nbtList.clear();
            nbtCompound.put("ChargedProjectiles", nbtList);
        }
    }

    private boolean m_61998779(ItemStack itemStack, Item item) {
        return this.m_42804193(itemStack).stream().anyMatch(itemStackx -> itemStackx.getItem() == item);
    }

    private void m_86590664(World world, PlayerEntity playerEntity, ItemStack itemStack, ItemStack itemStack2, float f, float g, boolean bl) {
        if (!this.m_68645213(world, playerEntity, itemStack, itemStack2, f) && !itemStack2.isEmpty()) {
            boolean bl2 = playerEntity.abilities.creativeMode;
            boolean bl3 = bl2 && itemStack2.getItem() == Items.ARROW;
            if (!world.isClient) {
                ArrowItem arrowItem = (ArrowItem)(itemStack2.getItem() instanceof ArrowItem ? itemStack2.getItem() : Items.ARROW);
                AbstractArrowEntity abstractArrowEntity = arrowItem.asEntity(world, itemStack2, playerEntity);
                abstractArrowEntity.shoot(playerEntity, playerEntity.pitch, f, 0.0F, 3.15F, 1.0F);
                abstractArrowEntity.setCritical(true);
                abstractArrowEntity.m_62441230(SoundEvents.ITEM_CROSSBOW_HIT);
                abstractArrowEntity.m_35683353(true);
                int i = EnchantmentHelper.getLevel(Enchantments.PIERCING, itemStack);
                if (i > 0) {
                    abstractArrowEntity.m_45289666((byte)i);
                }

                itemStack.takeDamageAndBreak(1, playerEntity);
                if (bl3
                    || bl
                    || playerEntity.abilities.creativeMode && (itemStack2.getItem() == Items.SPECTRAL_ARROW || itemStack2.getItem() == Items.TIPPED_ARROW)) {
                    abstractArrowEntity.pickup = AbstractArrowEntity.Pickup.CREATIVE_ONLY;
                }

                world.addEntity(abstractArrowEntity);
            }

            world.playSound(null, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.PLAYERS, 1.0F, g);
        }
    }

    private boolean m_68645213(World world, PlayerEntity playerEntity, ItemStack itemStack, ItemStack itemStack2, float f) {
        if (itemStack2.getItem() != Items.FIREWORKS) {
            return false;
        }

        if (!itemStack2.isEmpty()) {
            if (!world.isClient) {
                FireworksEntity fireworksEntity = new FireworksEntity(
                    world, itemStack2, playerEntity.x, playerEntity.y + playerEntity.getEyeHeight() - 0.15F, playerEntity.z, true
                );
                fireworksEntity.m_69656500(playerEntity, f, 1.0F);
                itemStack.takeDamageAndBreak(3, playerEntity);
                world.addEntity(fireworksEntity);
                world.playSound(null, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }

            this.m_46189851(world, playerEntity, itemStack);
            return true;
        } else {
            return false;
        }
    }

    private void m_16715835(World world, PlayerEntity playerEntity, ItemStack itemStack) {
        List<ItemStack> list = this.m_42804193(itemStack);
        float f = 10.0F;
        float[] fs = this.m_49069871(playerEntity.getRandom());

        for (int i = 0; i < list.size(); i++) {
            ItemStack itemStack2 = list.get(i);
            if (!itemStack2.isEmpty()) {
                if (i == 0) {
                    this.m_86590664(world, playerEntity, itemStack, itemStack2, playerEntity.yaw, fs[i], false);
                } else if (i == 1) {
                    this.m_86590664(world, playerEntity, itemStack, itemStack2, playerEntity.yaw - 10.0F, fs[i], true);
                } else if (i == 2) {
                    this.m_86590664(world, playerEntity, itemStack, itemStack2, playerEntity.yaw + 10.0F, fs[i], true);
                }
            }
        }

        this.m_46189851(world, playerEntity, itemStack);
    }

    private float[] m_49069871(Random random) {
        boolean bl = random.nextBoolean();
        return new float[]{1.0F, this.m_82540139(bl), this.m_82540139(!bl)};
    }

    private float m_82540139(boolean bl) {
        float f = bl ? 0.63F : 0.43F;
        return 1.0F / (random.nextFloat() * 0.5F + 1.8F) + f;
    }

    private void m_46189851(World world, PlayerEntity playerEntity, ItemStack itemStack) {
        if (!world.isClient) {
            CriterionTriggers.f_30871016.m_63097251((ServerPlayerEntity)playerEntity, itemStack);
        }

        playerEntity.incrementStat(Stats.USED.get(this));
        this.m_99675422(itemStack);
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

    private ItemStack m_08370553(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.getItemInOffHand();
        if (!itemStack.isEmpty() && itemStack.getItem() instanceof FireworksItem) {
            return itemStack;
        }

        ItemStack itemStack2 = playerEntity.getItemInMainHand();
        return !itemStack2.isEmpty() && itemStack2.getItem() instanceof FireworksItem ? itemStack2 : ItemStack.EMPTY;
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

    public static float m_87361407(int i, ItemStack itemStack) {
        float f = (float)i / m_22569727(itemStack);
        if (f > 1.0F) {
            f = 1.0F;
        }

        return f;
    }
}

