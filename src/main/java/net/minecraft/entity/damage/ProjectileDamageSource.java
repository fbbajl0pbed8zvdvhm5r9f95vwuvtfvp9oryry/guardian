package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class ProjectileDamageSource extends EntityDamageSource {
    private Entity shooter;

    public ProjectileDamageSource(String var1, Entity var2, Entity var3) {
        super(var1, var2);
        this.shooter = var3;
    }

    @Override
    public Entity getSource() {
        return this.source;
    }

    @Override
    public Entity getAttacker() {
        return this.shooter;
    }

    @Override
    public Text getDeathMessage(LivingEntity var1) {
        String var2 = this.shooter == null ? this.source.getDisplayName() : this.shooter.getDisplayName();
        ItemStack var3 = this.shooter instanceof LivingEntity ? ((LivingEntity)this.shooter).getDisplayItemInHand() : null;
        String var4 = "death.attack." + this.name;
        String var5 = var4 + ".item";
        return var3 != null && var3.hasCustomHoverName() && I18n.hasTranslation(var5)
            ? new TranslatableText(var5, var1.getDisplayName(), var2, var3.getHoverName())
            : new TranslatableText(var4, var1.getDisplayName(), var2);
    }
}

