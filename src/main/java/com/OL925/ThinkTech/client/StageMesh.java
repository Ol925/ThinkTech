package com.OL925.ThinkTech.client;

import net.minecraft.client.renderer.Tessellator;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Opaque quads in stage coordinates with positive Z toward the rear. */
@SideOnly(Side.CLIENT)
final class StageMesh {
    private static final Tessellator mesh = Tessellator.instance;

    private StageMesh() {}

    static void box(double x, double y, double z, double u, double v, double w, int color) {
        mesh.setColorOpaque_I(color);
        vertex(x, y, z); vertex(u, y, z); vertex(u, v, z); vertex(x, v, z);
        vertex(x, v, z); vertex(u, v, z); vertex(u, v, w); vertex(x, v, w);
        shade(color, 0.73);
        vertex(x, y, z); vertex(x, v, z); vertex(x, v, w); vertex(x, y, w);
        vertex(u, y, z); vertex(u, v, z); vertex(u, v, w); vertex(u, y, w);
        shade(color, 0.52);
        vertex(x, y, z); vertex(u, y, z); vertex(u, y, w); vertex(x, y, w);
        vertex(x, y, w); vertex(u, y, w); vertex(u, v, w); vertex(x, v, w);
    }

    private static void shade(int color, double scale) {
        mesh.setColorOpaque((int) ((color >> 16) * scale), (int) (((color >> 8) & 255) * scale),
            (int) ((color & 255) * scale));
    }

    static void vertex(double x, double y, double z) {
        mesh.addVertex(x, y, -z);
    }
}
