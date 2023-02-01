package net.minecraft.world.item.armortrim;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public class ArmorTrim {
    public static final Codec<ArmorTrim> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(TrimMaterial.CODEC.fieldOf("material").forGetter(ArmorTrim::material), TrimPattern.CODEC.fieldOf("pattern").forGetter(ArmorTrim::pattern)).apply(instance, (BiFunction)(ArmorTrim::new));
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String TAG_TRIM_ID = "Trim";
    private static final Component UPGRADE_TITLE;
    private final Holder<TrimMaterial> material;
    private final Holder<TrimPattern> pattern;
    private final Function<ArmorMaterial, ResourceLocation> innerTexture;
    private final Function<ArmorMaterial, ResourceLocation> outerTexture;

    public ArmorTrim(Holder<TrimMaterial> holder, Holder<TrimPattern> holder2) {
        this.material = holder;
        this.pattern = holder2;
        this.innerTexture = Util.memoize((armorMaterial) -> {
            ResourceLocation resourceLocation = ((TrimPattern)holder2.value()).assetId();
            String string = this.getColorPaletteSuffix(armorMaterial);
            return resourceLocation.withPath((string2) -> {
                return "trims/models/armor/" + string2 + "_leggings_" + string;
            });
        });
        this.outerTexture = Util.memoize((armorMaterial) -> {
            ResourceLocation resourceLocation = ((TrimPattern)holder2.value()).assetId();
            String string = this.getColorPaletteSuffix(armorMaterial);
            return resourceLocation.withPath((string2) -> {
                return "trims/models/armor/" + string2 + "_" + string;
            });
        });
    }

    private String getColorPaletteSuffix(ArmorMaterial armorMaterial) {
        Map<ArmorMaterials, String> map = ((TrimMaterial)this.material.value()).overrideArmorMaterials();
        return armorMaterial instanceof ArmorMaterials && map.containsKey(armorMaterial) ? (String)map.get(armorMaterial) : ((TrimMaterial)this.material.value()).assetName();
    }

    public boolean hasPatternAndMaterial(Holder<TrimPattern> holder, Holder<TrimMaterial> holder2) {
        return holder == this.pattern && holder2 == this.material;
    }

    public Holder<TrimPattern> pattern() {
        return this.pattern;
    }

    public Holder<TrimMaterial> material() {
        return this.material;
    }

    public ResourceLocation innerTexture(ArmorMaterial armorMaterial) {
        return (ResourceLocation)this.innerTexture.apply(armorMaterial);
    }

    public ResourceLocation outerTexture(ArmorMaterial armorMaterial) {
        return (ResourceLocation)this.outerTexture.apply(armorMaterial);
    }

    public boolean equals(Object object) {
        if (!(object instanceof ArmorTrim armorTrim)) {
            return false;
        } else {
            return armorTrim.pattern == this.pattern && armorTrim.material == this.material;
        }
    }

    public static boolean setTrim(RegistryAccess registryAccess, ItemStack itemStack, ArmorTrim armorTrim) {
        if (itemStack.is(ItemTags.TRIMMABLE_ARMOR)) {
            itemStack.getOrCreateTag().put("Trim", (Tag)CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, (HolderLookup.Provider)registryAccess), armorTrim).result().orElseThrow());
            return true;
        } else {
            return false;
        }
    }

    public static Optional<ArmorTrim> getTrim(RegistryAccess registryAccess, ItemStack itemStack) {
        if (itemStack.is(ItemTags.TRIMMABLE_ARMOR) && itemStack.getTag() != null && itemStack.getTag().contains("Trim")) {
            CompoundTag compoundTag = itemStack.getTagElement("Trim");
            DataResult var10000 = CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, (HolderLookup.Provider)registryAccess), compoundTag);
            Logger var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            ArmorTrim armorTrim = (ArmorTrim)var10000.resultOrPartial(var10001::error).orElse((Object)null);
            return Optional.ofNullable(armorTrim);
        } else {
            return Optional.empty();
        }
    }

    public static void appendUpgradeHoverText(ItemStack itemStack, RegistryAccess registryAccess, List<Component> list) {
        Optional<ArmorTrim> optional = getTrim(registryAccess, itemStack);
        if (optional.isPresent()) {
            ArmorTrim armorTrim = (ArmorTrim)optional.get();
            list.add(UPGRADE_TITLE);
            list.add(CommonComponents.space().append(((TrimPattern)armorTrim.pattern().value()).copyWithStyle(armorTrim.material())));
            list.add(CommonComponents.space().append(((TrimMaterial)armorTrim.material().value()).description()));
        }

    }

    static {
        UPGRADE_TITLE = Component.translatable(Util.makeDescriptionId("item", new ResourceLocation("smithing_template.upgrade"))).withStyle(ChatFormatting.GRAY);
    }
}

