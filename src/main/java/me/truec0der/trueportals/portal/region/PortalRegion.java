package me.truec0der.trueportals.portal.region;

import org.bukkit.Location;

public record PortalRegion(String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public PortalRegion {
        if (world == null || world.isBlank()) throw new IllegalArgumentException("Missing region.world");
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            throw new IllegalArgumentException("Each region.min coordinate must be at most its region.max coordinate");
        }
    }

    public boolean contains(Location location) {
        return location.getWorld() != null && world.equals(location.getWorld().getName())
                && location.getBlockX() >= minX && location.getBlockX() <= maxX
                && location.getBlockY() >= minY && location.getBlockY() <= maxY
                && location.getBlockZ() >= minZ && location.getBlockZ() <= maxZ;
    }
}
