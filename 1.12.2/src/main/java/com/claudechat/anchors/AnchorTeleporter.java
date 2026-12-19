package com.claudechat.anchors;

import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/** Moves straight to the target coordinates: never searches for or builds a portal. */
public class AnchorTeleporter extends Teleporter {
    private final double x, y, z;
    public AnchorTeleporter(WorldServer w, double x, double y, double z) { super(w); this.x = x; this.y = y; this.z = z; }
    @Override public void func_180266_a(Entity e, float yaw) { e.func_70012_b(x, y, z, e.field_70177_z, e.field_70125_A); }
    @Override public boolean func_180620_b(Entity e, float yaw) { func_180266_a(e, yaw); return true; }
    @Override public boolean func_85188_a(Entity e) { return true; }
    @Override public void func_85189_a(long time) {}
}
