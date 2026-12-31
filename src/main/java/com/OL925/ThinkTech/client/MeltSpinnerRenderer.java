package com.OL925.ThinkTech.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.OL925.ThinkTech.Config.Config;
import com.OL925.ThinkTech.common.MTE.ThT_MeltSpinner;
import com.OL925.ThinkTech.common.block.CoaterComponent;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** One opaque mesh per frame, in structure coordinates (front left = 0, depth positive towards the rear). */
@SideOnly(Side.CLIENT)
public final class MeltSpinnerRenderer {
    private static final int SPIN_TICKS = 30;
    private static final int STEEL = 0x8296A1, EDGE = 0xD5E6E7, DARK = 0x25323E, BLACK = 0x101A25;
    private static final int[] SURFACE = { 0, 0xE08A50, 0xC6D9E3, 0x6CE1E3, 0xA897EF };
    private static final int SEGMENTS = 32;
    private static final double[] COS = new double[SEGMENTS + 1], SIN = new double[SEGMENTS + 1];
    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            COS[i] = Math.cos(2 * Math.PI * i / SEGMENTS);
            SIN[i] = Math.sin(2 * Math.PI * i / SEGMENTS);
        }
    }

    private final Tessellator mesh = Tessellator.instance;
    private int spin, lastJets, side;
    private double travel, velocity;

    public void tick(int state) {
        int jets = (state >> 3) & 15;
        if (jets == 0 && spin == 0) return;
        if (jets > 0) lastJets = jets;
        spin = Math.max(0, Math.min(SPIN_TICKS, spin + (jets > 0 ? 1 : -1)));
        travel += velocity;
        velocity = spin * 0.19 / SPIN_TICKS * CoaterComponent.coolingSpeed(state & 7)
            * ((state & 128) != 0 ? ThT_MeltSpinner.COOLING_SPEED_MULTIPLIER : 1);
    }

    public void render(ForgeDirection front, int state, double x, double y, double z, float partialTick) {
        int tier = state & 7;
        if (tier == 0 || tier >= SURFACE.length || front.offsetY != 0) return;
        int jets = (state >> 3) & 15;
        boolean enhanced = (state & 128) != 0;
        boolean detail = !Config.simpleMeltSpinner;
        double phase = travel + velocity * partialTick;
        float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try {
            GL11.glTranslated(x + 0.5, y, z + 0.5);
            GL11.glRotated(Math.toDegrees(Math.atan2(front.offsetX, front.offsetZ)), 0, 1, 0);
            GL11.glTranslated(-4.5, 0, 0.5);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 224, 224);
            mesh.startDrawingQuads();
            side = 0;
            chamber(jets, SURFACE[tier], phase, detail);
            for (side = -1; side <= 1; side += 2) drive(jets > 0, enhanced, phase, detail);
            mesh.draw();
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    private void chamber(int jets, int metal, double phase, boolean detail) {
        // Axles project from the structural roller banks at depth 3. The contact patch is at y=3.63.
        axle(3.5, 2.38, 1.25, 1.38, 2.74, metal, -phase / 1.25, detail);
        axle(5.2, 3.35, 0.28, 1.49, 2.61, STEEL, -phase / 0.28, false);
        axle(6.62, 2.22, 0.85, 1.36, 2.76, 0x9FB1C3, -phase / 0.85, detail);
        box(5.10, 2.2, 2.81, 5.3, 3.46, 2.95, DARK);
        box(3.04, 4.26, 1.55, 3.96, 4.92, 1.99, DARK);
        box(3.12, 4.35, 1.46, 3.88, 4.83, 1.56, STEEL);
        for (int i = 0; i < 3; i++) {
            double h = 4.4 + i * 0.15;
            box(3.18, h, 1.44, 3.82, h + 0.055, 1.47, jets > 0 ? 0xFF9A32 : BLACK);
        }
        box(3.15, 4.12, 1.50, 3.85, 4.28, 1.99, metal);
        box(3.06, 4.0, 1.58, 3.94, 4.14, 1.99, DARK);
        box(3.08, 3.91, 1.60, 3.92, 4.0, 2.60, jets > 0 ? 0xFF741A : STEEL);
        box(3.12, 3.90, 1.61, 3.88, 3.94, 2.56, BLACK);
        // Top inspection port in the firebox lid.
        box(3.18, 8, 1.15, 5.82, 8.04, 2.85, DARK);
        box(3.32, 8.04, 1.28, 5.68, 8.05, 2.72, jets > 0 ? 0xD64A13 : BLACK);
        if (jets > 0) {
            double shimmer = Math.sin(phase * 2.6) * 0.09;
            box(3.6 + shimmer, 8.05, 1.58, 5.4 - shimmer, 8.06, 2.42, 0xFFAC35);
            for (int i = 0; i < jets; i++) {
                double u = (i - (jets - 1) * 0.5) * 0.093;
                double px = 3.5 + u, pz = 2.08 + u;
                box(px - 0.033, 3.56, pz - 0.031, px + 0.033, 3.91, pz + 0.031, 0xFF6211);
                double glow = 3.62 + (phase * 0.33 + i * 0.15) % 0.20;
                box(px - 0.018, glow, pz - 0.034, px + 0.018, glow + 0.08, pz - 0.03, 0xFFF9B2);
            }
        }
        if (jets == 0 && spin == 0) return;
        double half = 0.12 + 0.045 * (jets == 0 ? lastJets : jets);
        double near = 2.08 - half, far = 2.08 + half;
        double tail = jets == 0 ? 1 - spin / (double) SPIN_TICKS : 0;
        // External common tangents of the three rollers, including the guide's short wrap.
        if (tail < 0.5) {
            strip(3.5 + tail * 3.4, 3.63, 5.2, 3.63, near, far, EDGE);
            strip(5.2, 3.63, 5.30, 3.612, near, far, STEEL);
        }
        double cut = Math.max(0, 2 * tail - 1);
        strip(5.30 + 1.63 * cut, 3.612 - 0.60 * cut, 6.93, 3.012, near, far, EDGE);
        if (jets > 0) {
            strip(3.5, 3.665, 3.95, 3.665, near, far, 0xFFB038);
            if (detail) {
                double highlight = 4 + phase % 1.12;
                strip(highlight, 3.661, highlight + 0.075, 3.661, near, far, 0xFFFFFF);
                for (int i = 1; i < jets; i++) {
                    double z = near + 2 * half * i / jets;
                    strip(3.97, 3.659, 5.2, 3.659, z, z + 0.012, STEEL);
                }
            }
        }
    }

    private void drive(boolean active, boolean enhanced, double phase, boolean detail) {
        int color = enhanced ? (side < 0 ? 0x4DEBFA : 0xFF8151) : 0x5086AC;
        box(0.03, 2.02, 0.82, 1.97, 3.98, 0.99, DARK);
        box(0.13, 2, 0.35, 0.39, 4, 0.65, STEEL);
        for (int i = 0; i < 2; i++) {
            double h = 2.08 + i * 1.71;
            box(0.08, h, 0.28, 0.44, h + 0.13, 0.72, DARK);
            box(1.56, h, 0.28, 1.92, h + 0.13, 0.72, DARK);
        }
        box(0.18, 2, 0.34, 0.34, 4, 0.35, color);
        box(1.61, 2, 0.35, 1.87, 4, 0.65, STEEL);
        box(1.66, 2, 0.34, 1.82, 4, 0.35, color);
        if (active && detail) {
            double p = (phase * 0.35) % 1.8;
            box(0.18, 2 + p, 0.33, 0.34, 2.18 + p, 0.34, EDGE);
            box(1.66, 3.82 - p, 0.33, 1.82, 4 - p, 0.34, EDGE);
        }
        box(0.64, 2.04, 0.58, 1.36, 3.9, 0.82, 0x475D67);
        box(0.81, 3.80, 0.55, 1.19, 3.90, 0.58, active ? 0xA1FF8A : BLACK);
        if (!detail) return;
        box(0.54, 2.57, 0.26, 0.61, 3.46, 0.43, BLACK);
        box(1.39, 2.57, 0.26, 1.46, 3.46, 0.43, BLACK);
        for (int i = 0; i < 5; i++) {
            double p = (phase + i * 0.16) % 0.8;
            box(0.54, 2.59 + p, 0.24, 0.61, 2.63 + p, 0.26, STEEL);
            box(1.39, 3.39 - p, 0.24, 1.46, 3.43 - p, 0.26, STEEL);
        }
        for (int i = 0; i < 2; i++) {
            double cy = 2.56 + i * 0.88;
            cylinder(1, cy, 0.415, 0.21, 0.58, BLACK);
            ring(1, cy, 0.13, 0.35, 0.20, STEEL);
            spokes(1, cy, 0.38, 0.19, phase * side / 0.415, 12, DARK);
            cylinder(1, cy, 0.11, 0.11, 0.20, color);
        }
    }

    private void axle(double x, double y, double r, double front, double back, int color, double angle, boolean detail) {
        cylinder(x, y, r * 0.26, back, 3, STEEL);
        cylinder(x, y, r, front, back, color);
        ring(x, y, 0, r * 0.93, front - 0.005, DARK);
        ring(x, y, r * 0.42, r * 0.82, front - 0.012, color);
        ring(x, y, r * 0.68, r * 0.72, front - 0.018, STEEL);
        spokes(x, y, r, front - 0.024, angle, detail ? 8 : 3, DARK);
        cylinder(x, y, r * 0.28, front - 0.12, front - 0.03, STEEL);
        ring(x, y, r * 0.12, r * 0.21, front - 0.125, BLACK);
        spokes(x, y, r * 0.24, front - 0.13, angle, 1, EDGE);
    }

    private void spokes(double x, double y, double r, double z, double angle, int count, int color) {
        for (int i = 0; i < count; i++) {
            double a = angle + i * Math.PI * 2 / count;
            double dx = Math.cos(a) * r, dy = Math.sin(a) * r;
            mesh.setColorOpaque_I(i == 0 ? 0xFFE293 : color);
            vertex(x + dx * 0.35 - dy * 0.06, y + dy * 0.35 + dx * 0.06, z);
            vertex(x + dx * 0.88 - dy * 0.09, y + dy * 0.88 + dx * 0.09, z);
            vertex(x + dx * 0.88 + dy * 0.09, y + dy * 0.88 - dx * 0.09, z);
            vertex(x + dx * 0.35 + dy * 0.06, y + dy * 0.35 - dx * 0.06, z);
        }
    }

    private void cylinder(double x, double y, double r, double front, double back, int color) {
        ring(x, y, 0, r, front, color);
        for (int i = 0; i < SEGMENTS; i++) {
            shade(color, 0.72 + 0.27 * SIN[i]);
            vertex(x + r * COS[i], y + r * SIN[i], front);
            vertex(x + r * COS[i + 1], y + r * SIN[i + 1], front);
            vertex(x + r * COS[i + 1], y + r * SIN[i + 1], back);
            vertex(x + r * COS[i], y + r * SIN[i], back);
        }
    }

    private void ring(double x, double y, double inner, double outer, double z, int color) {
        for (int i = 0; i < SEGMENTS; i++) {
            shade(color, 0.78 + 0.18 * SIN[i] - 0.04 * COS[i]);
            vertex(x + inner * COS[i], y + inner * SIN[i], z);
            vertex(x + outer * COS[i], y + outer * SIN[i], z);
            vertex(x + outer * COS[i + 1], y + outer * SIN[i + 1], z);
            vertex(x + inner * COS[i + 1], y + inner * SIN[i + 1], z);
        }
    }

    private void strip(double x, double y, double u, double v, double front, double back, int color) {
        mesh.setColorOpaque_I(color);
        vertex(x, y, front); vertex(u, v, front); vertex(u, v, back); vertex(x, y, back);
        vertex(x, y, front); vertex(u, v, front); vertex(u, v + 0.024, front); vertex(x, y + 0.024, front);
    }

    private void box(double x, double y, double z, double u, double v, double w, int color) {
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

    private void shade(int color, double scale) {
        mesh.setColorOpaque((int) ((color >> 16) * scale), (int) (((color >> 8) & 255) * scale),
            (int) ((color & 255) * scale));
    }

    private void vertex(double x, double y, double z) {
        if (side == 0) mesh.addVertex(x, y, -z);
        else if (side < 0) mesh.addVertex(-1 + z, y, -1 - x);
        else mesh.addVertex(10 - z, y, -3 + x);
    }
}
