package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JsonAutoDetect(
    getterVisibility = JsonAutoDetect$Visibility.PUBLIC_ONLY,
    isGetterVisibility = JsonAutoDetect$Visibility.PUBLIC_ONLY,
    setterVisibility = JsonAutoDetect$Visibility.ANY,
    creatorVisibility = JsonAutoDetect$Visibility.ANY,
    fieldVisibility = JsonAutoDetect$Visibility.PUBLIC_ONLY
)
@Environment(EnvType.CLIENT)
public class VisibilityChecker$Std implements VisibilityChecker<VisibilityChecker$Std> {
    protected static final VisibilityChecker$Std DEFAULT = new VisibilityChecker$Std(VisibilityChecker$Std.class.getAnnotation(JsonAutoDetect.class));
    protected final JsonAutoDetect$Visibility _getterMinLevel;
    protected final JsonAutoDetect$Visibility _isGetterMinLevel;
    protected final JsonAutoDetect$Visibility _setterMinLevel;
    protected final JsonAutoDetect$Visibility _creatorMinLevel;
    protected final JsonAutoDetect$Visibility _fieldMinLevel;

    public static VisibilityChecker$Std defaultInstance() {
        return DEFAULT;
    }

    public VisibilityChecker$Std(JsonAutoDetect var1) {
        this._getterMinLevel = var1.getterVisibility();
        this._isGetterMinLevel = var1.isGetterVisibility();
        this._setterMinLevel = var1.setterVisibility();
        this._creatorMinLevel = var1.creatorVisibility();
        this._fieldMinLevel = var1.fieldVisibility();
    }

    public VisibilityChecker$Std(
        JsonAutoDetect$Visibility var1,
        JsonAutoDetect$Visibility var2,
        JsonAutoDetect$Visibility var3,
        JsonAutoDetect$Visibility var4,
        JsonAutoDetect$Visibility var5
    ) {
        this._getterMinLevel = var1;
        this._isGetterMinLevel = var2;
        this._setterMinLevel = var3;
        this._creatorMinLevel = var4;
        this._fieldMinLevel = var5;
    }

    public VisibilityChecker$Std(JsonAutoDetect$Visibility var1) {
        if (var1 == JsonAutoDetect$Visibility.DEFAULT) {
            this._getterMinLevel = DEFAULT._getterMinLevel;
            this._isGetterMinLevel = DEFAULT._isGetterMinLevel;
            this._setterMinLevel = DEFAULT._setterMinLevel;
            this._creatorMinLevel = DEFAULT._creatorMinLevel;
            this._fieldMinLevel = DEFAULT._fieldMinLevel;
        } else {
            this._getterMinLevel = var1;
            this._isGetterMinLevel = var1;
            this._setterMinLevel = var1;
            this._creatorMinLevel = var1;
            this._fieldMinLevel = var1;
        }
    }

    public VisibilityChecker$Std with(JsonAutoDetect var1) {
        VisibilityChecker$Std var2 = this;
        if (var1 != null) {
            var2 = var2.withGetterVisibility(var1.getterVisibility());
            var2 = var2.withIsGetterVisibility(var1.isGetterVisibility());
            var2 = var2.withSetterVisibility(var1.setterVisibility());
            var2 = var2.withCreatorVisibility(var1.creatorVisibility());
            var2 = var2.withFieldVisibility(var1.fieldVisibility());
        }

        return var2;
    }

    public VisibilityChecker$Std with(JsonAutoDetect$Visibility var1) {
        return var1 == JsonAutoDetect$Visibility.DEFAULT ? DEFAULT : new VisibilityChecker$Std(var1);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public VisibilityChecker$Std withVisibility(PropertyAccessor var1, JsonAutoDetect$Visibility var2) {
        switch (var1) {
            case GETTER:
                return this.withGetterVisibility(var2);
            case SETTER:
                return this.withSetterVisibility(var2);
            case CREATOR:
                return this.withCreatorVisibility(var2);
            case FIELD:
                return this.withFieldVisibility(var2);
            case IS_GETTER:
                return this.withIsGetterVisibility(var2);
            case ALL:
                return this.with(var2);
            default:
                return this;
        }
    }

    public VisibilityChecker$Std withGetterVisibility(JsonAutoDetect$Visibility var1) {
        if (var1 == JsonAutoDetect$Visibility.DEFAULT) {
            var1 = DEFAULT._getterMinLevel;
        }

        return this._getterMinLevel == var1
            ? this
            : new VisibilityChecker$Std(var1, this._isGetterMinLevel, this._setterMinLevel, this._creatorMinLevel, this._fieldMinLevel);
    }

    public VisibilityChecker$Std withIsGetterVisibility(JsonAutoDetect$Visibility var1) {
        if (var1 == JsonAutoDetect$Visibility.DEFAULT) {
            var1 = DEFAULT._isGetterMinLevel;
        }

        return this._isGetterMinLevel == var1
            ? this
            : new VisibilityChecker$Std(this._getterMinLevel, var1, this._setterMinLevel, this._creatorMinLevel, this._fieldMinLevel);
    }

    public VisibilityChecker$Std withSetterVisibility(JsonAutoDetect$Visibility var1) {
        if (var1 == JsonAutoDetect$Visibility.DEFAULT) {
            var1 = DEFAULT._setterMinLevel;
        }

        return this._setterMinLevel == var1
            ? this
            : new VisibilityChecker$Std(this._getterMinLevel, this._isGetterMinLevel, var1, this._creatorMinLevel, this._fieldMinLevel);
    }

    public VisibilityChecker$Std withCreatorVisibility(JsonAutoDetect$Visibility var1) {
        if (var1 == JsonAutoDetect$Visibility.DEFAULT) {
            var1 = DEFAULT._creatorMinLevel;
        }

        return this._creatorMinLevel == var1
            ? this
            : new VisibilityChecker$Std(this._getterMinLevel, this._isGetterMinLevel, this._setterMinLevel, var1, this._fieldMinLevel);
    }

    public VisibilityChecker$Std withFieldVisibility(JsonAutoDetect$Visibility var1) {
        if (var1 == JsonAutoDetect$Visibility.DEFAULT) {
            var1 = DEFAULT._fieldMinLevel;
        }

        return this._fieldMinLevel == var1
            ? this
            : new VisibilityChecker$Std(this._getterMinLevel, this._isGetterMinLevel, this._setterMinLevel, this._creatorMinLevel, var1);
    }

    @Override
    public boolean isCreatorVisible(Member var1) {
        return this._creatorMinLevel.isVisible(var1);
    }

    @Override
    public boolean isCreatorVisible(AnnotatedMember var1) {
        return this.isCreatorVisible(var1.getMember());
    }

    @Override
    public boolean isFieldVisible(Field var1) {
        return this._fieldMinLevel.isVisible(var1);
    }

    @Override
    public boolean isFieldVisible(AnnotatedField var1) {
        return this.isFieldVisible(var1.getAnnotated());
    }

    @Override
    public boolean isGetterVisible(Method var1) {
        return this._getterMinLevel.isVisible(var1);
    }

    @Override
    public boolean isGetterVisible(AnnotatedMethod var1) {
        return this.isGetterVisible(var1.getAnnotated());
    }

    @Override
    public boolean isIsGetterVisible(Method var1) {
        return this._isGetterMinLevel.isVisible(var1);
    }

    @Override
    public boolean isIsGetterVisible(AnnotatedMethod var1) {
        return this.isIsGetterVisible(var1.getAnnotated());
    }

    @Override
    public boolean isSetterVisible(Method var1) {
        return this._setterMinLevel.isVisible(var1);
    }

    @Override
    public boolean isSetterVisible(AnnotatedMethod var1) {
        return this.isSetterVisible(var1.getAnnotated());
    }

    @Override
    public String toString() {
        return "[Visibility:"
            + " getter: "
            + this._getterMinLevel
            + ", isGetter: "
            + this._isGetterMinLevel
            + ", setter: "
            + this._setterMinLevel
            + ", creator: "
            + this._creatorMinLevel
            + ", field: "
            + this._fieldMinLevel
            + "]";
    }
}

