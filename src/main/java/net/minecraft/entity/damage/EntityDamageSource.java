package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.CommonI18n;

public class EntityDamageSource extends DamageSource {
    protected Entity source;
    private boolean thorns = false;

    public EntityDamageSource(String var1, Entity var2) {
        super(var1);
        this.source = var2;
    }

    public EntityDamageSource setThorns() {
        this.thorns = true;
        return this;
    }

    public boolean isThorns() {
        return this.thorns;
    }

    @Override
    public Entity getAttacker() {
        return this.source;
    }

    @Override
    public Text getDeathMessage(LivingEntity var1) {
        ItemStack var2 = this.source instanceof LivingEntity ? ((LivingEntity)this.source).getStackInHand() : null;
        String var3 = "death.attack." + this.name;
        String var4 = var3 + ".item";
        return var2 != null && var2.hasCustomName() && CommonI18n.hasTranslation(var4)
            ? new TranslatableText(var4, var1.getName(), this.source.getName(), var2.toHoverableText())
            : new TranslatableText(var3, var1.getName(), this.source.getName());
    }

    @Override
    public boolean isScaledWithDifficulty() {
        return this.source != null && this.source instanceof LivingEntity && !(this.source instanceof PlayerEntity);
    }
}

