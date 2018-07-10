package net.minecraft.entity.damage;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class NetherBedDamageSource extends DamageSource {
    protected NetherBedDamageSource() {
        super("netherBed");
        this.setScaledWithDifficulty();
        this.setExplosive();
    }

    @Override
    public Text getDeathMessage(LivingEntity livingEntity) {
        Text text = TextUtils.wrapInSquareBrackets(new TranslatableText("death.attack.netherBed.link"))
            .withStyle(
                style -> style.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://bugs.mojang.com/browse/MCPE-28723"))
                    .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText("MCPE-28723")))
            );
        return new TranslatableText("death.attack.netherBed.message", livingEntity.getDisplayName(), text);
    }
}

