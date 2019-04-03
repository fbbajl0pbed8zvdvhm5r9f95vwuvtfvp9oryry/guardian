package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class TridentItem extends Item {
    public TridentItem(Item.Properties properties) {
        super(properties);
        this.addProperty(
            new Identifier("throwing"),
            (itemStack, world, livingEntity) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getItemInUse() == itemStack ? 1.0F : 0.0F
        );
    }

    @Override
    public boolean canMineBlock(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        return !playerEntity.isCreative();
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 72000;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return false;
    }

    @Override
    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            int j = this.getUseDuration(itemStack) - i;
            if (j >= 10) {
                int k = EnchantmentHelper.getRiptideLevel(itemStack);
                if (k <= 0 || playerEntity.isTouchingWaterOrRain()) {
                    if (!world.isClient) {
                        itemStack.takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(livingEntity.getHandInUse()));
                        if (k == 0) {
                            TridentEntity tridentEntity = new TridentEntity(world, playerEntity, itemStack);
                            tridentEntity.m_65349631(playerEntity, playerEntity.pitch, playerEntity.yaw, 0.0F, 2.5F + k * 0.5F, 1.0F);
                            if (playerEntity.abilities.creativeMode) {
                                tridentEntity.pickup = AbstractArrowEntity.Pickup.CREATIVE_ONLY;
                            }

                            world.addEntity(tridentEntity);
                            world.playSound(null, tridentEntity, SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1.0F, 1.0F);
                            if (!playerEntity.abilities.creativeMode) {
                                playerEntity.inventory.removeItem(itemStack);
                            }
                        }
                    }

                    playerEntity.incrementStat(Stats.USED.get(this));
                    if (k > 0) {
                        float f = playerEntity.yaw;
                        float g = playerEntity.pitch;
                        float h = -MathHelper.sin(f * (float) (Math.PI / 180.0)) * MathHelper.cos(g * (float) (Math.PI / 180.0));
                        float l = -MathHelper.sin(g * (float) (Math.PI / 180.0));
                        float m = MathHelper.cos(f * (float) (Math.PI / 180.0)) * MathHelper.cos(g * (float) (Math.PI / 180.0));
                        float n = MathHelper.sqrt(h * h + l * l + m * m);
                        float o = 3.0F * ((1.0F + k) / 4.0F);
                        h *= o / n;
                        l *= o / n;
                        m *= o / n;
                        playerEntity.addVelocity(h, l, m);
                        playerEntity.m_19218047(20);
                        if (playerEntity.onGround) {
                            float p = 1.1999999F;
                            playerEntity.move(MoverType.SELF, new Vec3d(0.0, 1.1999999F, 0.0));
                        }

                        SoundEvent soundEvent;
                        if (k >= 3) {
                            soundEvent = SoundEvents.ITEM_TRIDENT_RIPTIDE_3;
                        } else if (k == 2) {
                            soundEvent = SoundEvents.ITEM_TRIDENT_RIPTIDE_2;
                        } else {
                            soundEvent = SoundEvents.ITEM_TRIDENT_RIPTIDE_1;
                        }

                        world.playSound(null, playerEntity, soundEvent, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    }
                }
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getDamage() >= itemStack.getMaxDamage()) {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }

        if (EnchantmentHelper.getRiptideLevel(itemStack) > 0 && !playerEntity.isTouchingWaterOrRain()) {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }

        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(1, livingEntity2, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (blockState.getMiningSpeed(world, blockPos) != 0.0) {
            itemStack.takeDamageAndBreak(2, livingEntity, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        }

        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(
                EntityAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Tool modifier", 8.0, AttributeModifier.C_61314145.ADDITION)
            );
            multimap.put(
                EntityAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Tool modifier", -2.9F, AttributeModifier.C_61314145.ADDITION)
            );
        }

        return multimap;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

