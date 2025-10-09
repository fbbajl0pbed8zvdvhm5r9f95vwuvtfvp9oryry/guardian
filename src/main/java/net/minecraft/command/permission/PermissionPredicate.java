package net.minecraft.command.permission;

public interface PermissionPredicate {
    PermissionPredicate NONE = perm -> false;
    PermissionPredicate ALL = perm -> true;

    boolean hasPermission(Permission perm);

    default PermissionPredicate or(PermissionPredicate other) {
        return perm -> this.hasPermission(perm) || other.hasPermission(perm);
    }
}

