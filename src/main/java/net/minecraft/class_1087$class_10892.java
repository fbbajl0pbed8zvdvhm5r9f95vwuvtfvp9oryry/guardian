package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.render.model.WeightedBakedModel;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.collection.Weighted;
import net.minecraft.util.dynamic.Codecs;

@Environment(EnvType.CLIENT)
public interface class_1087$class_10892 extends ResolvableModel {
    Codec<Weighted<ModelVariant>> field_57942 = RecordCodecBuilder.create(
        instance -> instance.group(
                ModelVariant.field_57947.forGetter(Weighted::value), Codecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter(Weighted::weight)
            )
            .apply(instance, Weighted::new)
    );
    Codec<WeightedBakedModel.class_10898> field_57943 = Codecs.nonEmptyList(field_57942.listOf())
        .flatComapMap(
            list -> new WeightedBakedModel.class_10898(
                Pool.of(Lists.transform((List<Weighted<ModelVariant>>)list, weighted -> weighted.method_68255(class_10893.class_10894::new)))
            ),
            record -> {
                List<Weighted<class_1087$class_10892>> list = record.entries().getEntries();
                List<Weighted<ModelVariant>> list2 = new ArrayList<>(list.size());

                for (Weighted<class_1087$class_10892> weighted : list) {
                    if (!(weighted.value() instanceof class_10893.class_10894 record2)) {
                        return DataResult.error(() -> "Only single variants are supported");
                    }

                    list2.add(new Weighted<>(record2.variant(), weighted.weight()));
                }

                return DataResult.success(list2);
            }
        );
    Codec<class_1087$class_10892> field_57944 = Codec.either(field_57943, class_10893.class_10894.field_57946)
        .flatComapMap(either -> either.map(record -> record, record -> record), resolvableModel -> {
            return switch (resolvableModel) {
                case class_10893.class_10894 record -> DataResult.success(Either.right(record));
                case WeightedBakedModel.class_10898 record2 -> DataResult.success(Either.left(record2));
                default -> DataResult.error(() -> "Only a single variant or a list of variants are supported");
            };
        });

    BakedModel method_68521(Baker baker);

    default BakedModel.GroupableModel method_68515() {
        return new BakedModel.class_10891(this);
    }
}

