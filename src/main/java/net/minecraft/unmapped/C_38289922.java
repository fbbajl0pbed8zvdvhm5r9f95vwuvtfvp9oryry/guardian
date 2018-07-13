package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;

public class C_38289922 extends DataFix {
    public C_38289922(Schema schema, boolean bl) {
        super(schema, bl);
    }

    private static ScoreboardCriterion.RenderType m_96449426(String string) {
        return string.equals("health") ? ScoreboardCriterion.RenderType.HEARTS : ScoreboardCriterion.RenderType.INTEGER;
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<Pair<String, Dynamic<?>>> type = DSL.named(TypeReferences.OBJECTIVE.typeName(), DSL.remainderType());
        if (!Objects.equals(type, this.getInputSchema().getType(TypeReferences.OBJECTIVE))) {
            throw new IllegalStateException("Objective type is not what was expected.");
        } else {
            return this.fixTypeEverywhere("ObjectiveRenderTypeFix", type, dynamicOps -> pair -> pair.mapSecond(dynamic -> {
                Optional<String> optional = dynamic.get("RenderType").flatMap(Dynamic::getStringValue);
                if (!optional.isPresent()) {
                    String string = dynamic.getString("CriteriaName");
                    ScoreboardCriterion.RenderType renderType = m_96449426(string);
                    return dynamic.set("RenderType", dynamic.createString(renderType.getKey()));
                } else {
                    return dynamic;
                }
            }));
        }
    }
}

