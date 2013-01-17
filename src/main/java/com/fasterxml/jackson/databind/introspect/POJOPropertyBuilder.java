package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class POJOPropertyBuilder extends BeanPropertyDefinition implements Comparable {
    protected final boolean _forSerialization;
    protected final AnnotationIntrospector _annotationIntrospector;
    protected final String _name;
    protected final String _internalName;
    protected POJOPropertyBuilder$Linked _fields;
    protected POJOPropertyBuilder$Linked _ctorParameters;
    protected POJOPropertyBuilder$Linked _getters;
    protected POJOPropertyBuilder$Linked _setters;

    public POJOPropertyBuilder(String var1, AnnotationIntrospector var2, boolean var3) {
        this._internalName = var1;
        this._name = var1;
        this._annotationIntrospector = var2;
        this._forSerialization = var3;
    }

    public POJOPropertyBuilder(POJOPropertyBuilder var1, String var2) {
        this._internalName = var1._internalName;
        this._name = var2;
        this._annotationIntrospector = var1._annotationIntrospector;
        this._fields = var1._fields;
        this._ctorParameters = var1._ctorParameters;
        this._getters = var1._getters;
        this._setters = var1._setters;
        this._forSerialization = var1._forSerialization;
    }

    public POJOPropertyBuilder withName(String var1) {
        return new POJOPropertyBuilder(this, var1);
    }

    public int compareTo(POJOPropertyBuilder var1) {
        if (this._ctorParameters != null) {
            if (var1._ctorParameters == null) {
                return -1;
            }
        } else if (var1._ctorParameters != null) {
            return 1;
        }

        return this.getName().compareTo(var1.getName());
    }

    @Override
    public String getName() {
        return this._name;
    }

    @Override
    public String getInternalName() {
        return this._internalName;
    }

    @Override
    public boolean isExplicitlyIncluded() {
        return this._anyExplicitNames(this._fields)
            || this._anyExplicitNames(this._getters)
            || this._anyExplicitNames(this._setters)
            || this._anyExplicitNames(this._ctorParameters);
    }

    @Override
    public boolean hasGetter() {
        return this._getters != null;
    }

    @Override
    public boolean hasSetter() {
        return this._setters != null;
    }

    @Override
    public boolean hasField() {
        return this._fields != null;
    }

    @Override
    public boolean hasConstructorParameter() {
        return this._ctorParameters != null;
    }

    @Override
    public boolean couldSerialize() {
        return this._getters != null || this._fields != null;
    }

    @Override
    public AnnotatedMethod getGetter() {
        if (this._getters == null) {
            return null;
        }

        AnnotatedMethod var1 = (AnnotatedMethod)this._getters.value;
        POJOPropertyBuilder$Linked var2 = this._getters.next;

        AnnotatedMethod var3;
        while (true) {
            if (var2 == null) {
                return var1;
            }

            var3 = (AnnotatedMethod)var2.value;
            Class var4 = var1.getDeclaringClass();
            Class var5 = var3.getDeclaringClass();
            if (var4 == var5) {
                break;
            }

            if (var4.isAssignableFrom(var5)) {
                var1 = var3;
            } else if (!var5.isAssignableFrom(var4)) {
                break;
            }

            var2 = var2.next;
        }

        throw new IllegalArgumentException(
            "Conflicting getter definitions for property \"" + this.getName() + "\": " + var1.getFullName() + " vs " + var3.getFullName()
        );
    }

    @Override
    public AnnotatedMethod getSetter() {
        if (this._setters == null) {
            return null;
        }

        AnnotatedMethod var1 = (AnnotatedMethod)this._setters.value;
        POJOPropertyBuilder$Linked var2 = this._setters.next;

        AnnotatedMethod var3;
        while (true) {
            if (var2 == null) {
                return var1;
            }

            var3 = (AnnotatedMethod)var2.value;
            Class var4 = var1.getDeclaringClass();
            Class var5 = var3.getDeclaringClass();
            if (var4 == var5) {
                break;
            }

            if (var4.isAssignableFrom(var5)) {
                var1 = var3;
            } else if (!var5.isAssignableFrom(var4)) {
                break;
            }

            var2 = var2.next;
        }

        throw new IllegalArgumentException(
            "Conflicting setter definitions for property \"" + this.getName() + "\": " + var1.getFullName() + " vs " + var3.getFullName()
        );
    }

    @Override
    public AnnotatedField getField() {
        if (this._fields == null) {
            return null;
        }

        AnnotatedField var1 = (AnnotatedField)this._fields.value;
        POJOPropertyBuilder$Linked var2 = this._fields.next;

        AnnotatedField var3;
        while (true) {
            if (var2 == null) {
                return var1;
            }

            var3 = (AnnotatedField)var2.value;
            Class var4 = var1.getDeclaringClass();
            Class var5 = var3.getDeclaringClass();
            if (var4 == var5) {
                break;
            }

            if (var4.isAssignableFrom(var5)) {
                var1 = var3;
            } else if (!var5.isAssignableFrom(var4)) {
                break;
            }

            var2 = var2.next;
        }

        throw new IllegalArgumentException(
            "Multiple fields representing property \"" + this.getName() + "\": " + var1.getFullName() + " vs " + var3.getFullName()
        );
    }

    @Override
    public AnnotatedParameter getConstructorParameter() {
        if (this._ctorParameters == null) {
            return null;
        }

        POJOPropertyBuilder$Linked var1 = this._ctorParameters;

        while (!(((AnnotatedParameter)var1.value).getOwner() instanceof AnnotatedConstructor)) {
            var1 = var1.next;
            if (var1 == null) {
                return (AnnotatedParameter)this._ctorParameters.value;
            }
        }

        return (AnnotatedParameter)var1.value;
    }

    @Override
    public AnnotatedMember getAccessor() {
        AnnotatedMember var1 = this.getGetter();
        if (var1 == null) {
            var1 = this.getField();
        }

        return var1;
    }

    @Override
    public AnnotatedMember getMutator() {
        AnnotatedMember var1 = this.getConstructorParameter();
        if (var1 == null) {
            var1 = this.getSetter();
            if (var1 == null) {
                var1 = this.getField();
            }
        }

        return var1;
    }

    @Override
    public Class[] findViews() {
        return (Class[])this.fromMemberAnnotation(new POJOPropertyBuilder$1(this));
    }

    @Override
    public AnnotationIntrospector$ReferenceProperty findReferenceType() {
        return (AnnotationIntrospector$ReferenceProperty)this.fromMemberAnnotation(new POJOPropertyBuilder$2(this));
    }

    @Override
    public boolean isTypeId() {
        Boolean var1 = (Boolean)this.fromMemberAnnotation(new POJOPropertyBuilder$3(this));
        return var1 != null && var1;
    }

    @Override
    public boolean isRequired() {
        Boolean var1 = (Boolean)this.fromMemberAnnotation(new POJOPropertyBuilder$4(this));
        return var1 != null && var1;
    }

    @Override
    public ObjectIdInfo findObjectIdInfo() {
        return (ObjectIdInfo)this.fromMemberAnnotation(new POJOPropertyBuilder$5(this));
    }

    public void addField(AnnotatedField var1, String var2, boolean var3, boolean var4) {
        this._fields = new POJOPropertyBuilder$Linked(var1, this._fields, var2, var3, var4);
    }

    public void addCtor(AnnotatedParameter var1, String var2, boolean var3, boolean var4) {
        this._ctorParameters = new POJOPropertyBuilder$Linked(var1, this._ctorParameters, var2, var3, var4);
    }

    public void addGetter(AnnotatedMethod var1, String var2, boolean var3, boolean var4) {
        this._getters = new POJOPropertyBuilder$Linked(var1, this._getters, var2, var3, var4);
    }

    public void addSetter(AnnotatedMethod var1, String var2, boolean var3, boolean var4) {
        this._setters = new POJOPropertyBuilder$Linked(var1, this._setters, var2, var3, var4);
    }

    public void addAll(POJOPropertyBuilder var1) {
        this._fields = merge(this._fields, var1._fields);
        this._ctorParameters = merge(this._ctorParameters, var1._ctorParameters);
        this._getters = merge(this._getters, var1._getters);
        this._setters = merge(this._setters, var1._setters);
    }

    private static POJOPropertyBuilder$Linked merge(POJOPropertyBuilder$Linked var0, POJOPropertyBuilder$Linked var1) {
        if (var0 == null) {
            return var1;
        } else {
            return var1 == null ? var0 : POJOPropertyBuilder$Linked.access$000(var0, var1);
        }
    }

    public void removeIgnored() {
        this._fields = this._removeIgnored(this._fields);
        this._getters = this._removeIgnored(this._getters);
        this._setters = this._removeIgnored(this._setters);
        this._ctorParameters = this._removeIgnored(this._ctorParameters);
    }

    public void removeNonVisible() {
        this._getters = this._removeNonVisible(this._getters);
        this._ctorParameters = this._removeNonVisible(this._ctorParameters);
        if (this._getters == null) {
            this._fields = this._removeNonVisible(this._fields);
            this._setters = this._removeNonVisible(this._setters);
        }
    }

    public void trimByVisibility() {
        this._fields = this._trimByVisibility(this._fields);
        this._getters = this._trimByVisibility(this._getters);
        this._setters = this._trimByVisibility(this._setters);
        this._ctorParameters = this._trimByVisibility(this._ctorParameters);
    }

    public void mergeAnnotations(boolean var1) {
        if (var1) {
            if (this._getters != null) {
                AnnotationMap var2 = this._mergeAnnotations(0, this._getters, this._fields, this._ctorParameters, this._setters);
                this._getters = this._getters.withValue(((AnnotatedMethod)this._getters.value).withAnnotations(var2));
            } else if (this._fields != null) {
                AnnotationMap var3 = this._mergeAnnotations(0, this._fields, this._ctorParameters, this._setters);
                this._fields = this._fields.withValue(((AnnotatedField)this._fields.value).withAnnotations(var3));
            }
        } else if (this._ctorParameters != null) {
            AnnotationMap var4 = this._mergeAnnotations(0, this._ctorParameters, this._setters, this._fields, this._getters);
            this._ctorParameters = this._ctorParameters.withValue(((AnnotatedParameter)this._ctorParameters.value).withAnnotations(var4));
        } else if (this._setters != null) {
            AnnotationMap var5 = this._mergeAnnotations(0, this._setters, this._fields, this._getters);
            this._setters = this._setters.withValue(((AnnotatedMethod)this._setters.value).withAnnotations(var5));
        } else if (this._fields != null) {
            AnnotationMap var6 = this._mergeAnnotations(0, this._fields, this._getters);
            this._fields = this._fields.withValue(((AnnotatedField)this._fields.value).withAnnotations(var6));
        }
    }

    private AnnotationMap _mergeAnnotations(int var1, POJOPropertyBuilder$Linked... var2) {
        AnnotationMap var3 = ((AnnotatedMember)var2[var1].value).getAllAnnotations();
        var1++;

        while (var1 < var2.length) {
            if (var2[var1] != null) {
                return AnnotationMap.merge(var3, this._mergeAnnotations(var1, var2));
            }

            var1++;
        }

        return var3;
    }

    private POJOPropertyBuilder$Linked _removeIgnored(POJOPropertyBuilder$Linked var1) {
        return var1 == null ? var1 : var1.withoutIgnored();
    }

    private POJOPropertyBuilder$Linked _removeNonVisible(POJOPropertyBuilder$Linked var1) {
        return var1 == null ? var1 : var1.withoutNonVisible();
    }

    private POJOPropertyBuilder$Linked _trimByVisibility(POJOPropertyBuilder$Linked var1) {
        return var1 == null ? var1 : var1.trimByVisibility();
    }

    private boolean _anyExplicitNames(POJOPropertyBuilder$Linked var1) {
        while (var1 != null) {
            if (var1.explicitName != null && var1.explicitName.length() > 0) {
                return true;
            }

            var1 = var1.next;
        }

        return false;
    }

    public boolean anyVisible() {
        return this._anyVisible(this._fields) || this._anyVisible(this._getters) || this._anyVisible(this._setters) || this._anyVisible(this._ctorParameters);
    }

    private boolean _anyVisible(POJOPropertyBuilder$Linked var1) {
        while (var1 != null) {
            if (var1.isVisible) {
                return true;
            }

            var1 = var1.next;
        }

        return false;
    }

    public boolean anyIgnorals() {
        return this._anyIgnorals(this._fields)
            || this._anyIgnorals(this._getters)
            || this._anyIgnorals(this._setters)
            || this._anyIgnorals(this._ctorParameters);
    }

    private boolean _anyIgnorals(POJOPropertyBuilder$Linked var1) {
        while (var1 != null) {
            if (var1.isMarkedIgnored) {
                return true;
            }

            var1 = var1.next;
        }

        return false;
    }

    public String findNewName() {
        POJOPropertyBuilder$Linked var1 = null;
        var1 = this.findRenamed(this._fields, var1);
        var1 = this.findRenamed(this._getters, var1);
        var1 = this.findRenamed(this._setters, var1);
        var1 = this.findRenamed(this._ctorParameters, var1);
        return var1 == null ? null : var1.explicitName;
    }

    private POJOPropertyBuilder$Linked findRenamed(POJOPropertyBuilder$Linked var1, POJOPropertyBuilder$Linked var2) {
        while (var1 != null) {
            String var3 = var1.explicitName;
            if (var3 != null && !var3.equals(this._name)) {
                if (var2 == null) {
                    var2 = var1;
                } else if (!var3.equals(var2.explicitName)) {
                    throw new IllegalStateException(
                        "Conflicting property name definitions: '"
                            + var2.explicitName
                            + "' (for "
                            + var2.value
                            + ") vs '"
                            + var1.explicitName
                            + "' (for "
                            + var1.value
                            + ")"
                    );
                }
            }

            var1 = var1.next;
        }

        return var2;
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append("[Property '")
            .append(this._name)
            .append("'; ctors: ")
            .append(this._ctorParameters)
            .append(", field(s): ")
            .append(this._fields)
            .append(", getter(s): ")
            .append(this._getters)
            .append(", setter(s): ")
            .append(this._setters);
        var1.append("]");
        return var1.toString();
    }

    protected Object fromMemberAnnotation(POJOPropertyBuilder$WithMember var1) {
        Object var2 = null;
        if (this._annotationIntrospector != null) {
            if (this._forSerialization) {
                if (this._getters != null) {
                    var2 = var1.withMember((AnnotatedMember)this._getters.value);
                }
            } else {
                if (this._ctorParameters != null) {
                    var2 = var1.withMember((AnnotatedMember)this._ctorParameters.value);
                }

                if (var2 == null && this._setters != null) {
                    var2 = var1.withMember((AnnotatedMember)this._setters.value);
                }
            }

            if (var2 == null && this._fields != null) {
                var2 = var1.withMember((AnnotatedMember)this._fields.value);
            }
        }

        return var2;
    }
}

