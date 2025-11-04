package net.minecraft.server.permissions;

public interface PermissionSet {
    PermissionSet NO_PERMISSIONS = permission -> false;
    PermissionSet ALL_PERMISSIONS = permission -> true;

    boolean hasPermission(Permission permission);

    default PermissionSet union(final PermissionSet other) {
        return permission -> this.hasPermission(permission) || other.hasPermission(permission);
    }
}

