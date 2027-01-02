package com.OL925.ThinkTech.client;

import static com.OL925.ThinkTech.client.StageMesh.box;
import static com.OL925.ThinkTech.client.StageMesh.vertex;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.OL925.ThinkTech.common.MTE.ExposureCycle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Chamber coordinates are centered under the projection objective, with positive Z toward the rear. */
@SideOnly(Side.CLIENT)
public final class ProjectionStepperRenderer {
    private static final int STEEL = 0x829BAA, EDGE = 0xD5E6E7, DARK = 0x253644;
    private static final int BEAM = 0xD6A9FF, LASER = 0xF47D59;
    private static final int TEAL = 0x198794, READY = 0x5EEDC9;
    private static final Tessellator mesh = Tessellator.instance;

    private ProjectionStepperRenderer() {}

    public static void render(ForgeDirection front, ExposureCycle cycle, double x, double y, double z, double ticks) {
        if (front.offsetY != 0 || front == ForgeDirection.UNKNOWN) return;
        float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try {
            GL11.glTranslated(x + 0.5, y, z + 0.5);
            GL11.glRotated(Math.toDegrees(Math.atan2(front.offsetX, front.offsetZ)), 0, 1, 0);
            GL11.glTranslated(3, 0, -3);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 224, 224);
            mesh.startDrawingQuads();
            enclosure(cycle != null);
            optics(cycle != null && cycle.exposing((int) ticks));
            cassettes(cycle, ticks);
            stage(cycle, ticks);
            mesh.draw();
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    private static void enclosure(boolean running) {
        // Main cabinet. The cassette bay projects one block beyond this face.
        window(2.5, 0, 2);
        window(1.5, 3, 4);
        box(-3.5, 5.06, -3.54, 3.5, 5.14, -3.5, TEAL);
        box(3.5, 5.06, -3.5, 3.54, 5.14, 3.5, TEAL);
        box(-3.34, 3.36, -3.57, -3.02, 4.93, -3.5, DARK);
        box(-3.29, 4.57, -3.65, -3.07, 4.85, -3.57, 0x883F42);
        box(-3.29, 4.23, -3.65, -3.07, 4.51, -3.57, running ? 0x885B35 : 0xFFB452);
        box(-3.29, 3.89, -3.65, -3.07, 4.17, -3.57, running ? READY : 0x237460);
        for (int sign : SIGNS) {
            double x = sign * 2.26;
            box(x - .04, 3.12, -3.6, x + .04, 3.76, -3.5, DARK);
        }
        // The rear service cover sits inside the reserved opening, clear of adjacent blocks.
        box(-.5, 3, 3.25, .5, 4, 3.32, DARK);
        box(-.44, 3.06, 3.32, .44, 3.94, 3.36, STEEL);
        box(-.26, 3.16, 3.36, .26, 3.26, 3.46, DARK);
    }

    private static void window(double halfWidth, double bottom, double top) {
        for (int sign : SIGNS) {
            double x = sign * (halfWidth + .05);
            box(x - .05, bottom - .08, -3.55, x + .05, top + .08, -3.5, DARK);
        }
        box(-halfWidth, bottom - .08, -3.55, halfWidth, bottom, -3.5, DARK);
        box(-halfWidth, top, -3.55, halfWidth, top + .08, -3.5, DARK);
    }

    private static void optics(boolean exposing) {
        // The barrel passes through the one-block aperture directly beneath the objective.
        disc(0, 2, 0, .39, 1, STEEL);
        disc(0, 2.08, 0, .46, .14, DARK);
        disc(0, 2.8, 0, .46, .2, DARK);
        for (int sign : SIGNS) {
            double x = 1.18 * sign;
            box(x - .11, 3, -.12, x + .11, 5, .12, STEEL);
            double left = sign < 0 ? -2.5 : .5;
            box(left, 3.84, -.32, left + 2, 4, .32, DARK);
            box(left, 4, -.35, left + 2, 4.08, .35, EDGE);
        }
        box(-.75, 3.51, -.64, .75, 3.71, -.5, DARK);
        box(-.61, 3.57, -.65, .61, 3.65, -.64, exposing ? BEAM : STEEL);
    }

    private static void cassettes(ExposureCycle cycle, double tick) {
        // The two ribbed carriers sit directly above their respective buses.
        box(3.5, 1.9, -4.5, 6.5, 2, -4.48, TEAL);
        box(3.5, 1.9, -4.48, 6.5, 2, -3.5, DARK);
        for (int i = 0; i < 2; i++) {
            double x = 4 + 2 * i;
            boolean handling = cycle != null && (i == 0
                ? tick >= cycle.loadStart && tick < cycle.loadStart + ExposureCycle.HANDLING
                : tick >= cycle.end && tick < cycle.duration);
            box(x - .49, 0, -4.48, x + .49, .15, -3.5, DARK);
            box(x - .43, .15, -4.42, x + .43, .26, -3.58, EDGE);
            box(x - .46, .26, -3.62, x + .46, 1.56, -3.5, DARK);
            for (int sign : SIGNS) {
                double post = x + sign * .41;
                box(post - .045, .26, -4.38, post + .045, 1.56, -3.62, STEEL);
            }
            for (int slot = 0; slot < 5; slot++) {
                double y = .36 + .22 * slot;
                for (int sign : SIGNS) {
                    double rail = x + sign * .34;
                    box(rail - .035, y - .035, -4.2, rail + .035, y, -3.8, DARK);
                }
                disc(x, y, -4, .36, .055, i == 0 ? 0x8AB6CD : 0x958BD1);
            }
            box(x - .46, 1.56, -4.39, x + .46, 1.67, -3.62, DARK);
            box(x - .24, 1.6, -4.4, x + .24, 1.65, -4.39, handling ? READY : TEAL);
        }
    }

    private static double axis(int field, ExposureCycle c, boolean horizontal) {
        int row = field / c.columns;
        int col = field % c.columns;
        if ((row & 1) != 0) col = c.columns - col - 1;
        return 1.6 * (.5 - (horizontal ? (col + .5) / c.columns : (row + .5) / c.rows));
    }

    private static double smooth(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    private static void stage(ExposureCycle c, double tick) {
        double x = 0, z = 0;
        boolean loaded = c != null && tick >= c.loadStart && tick < c.duration;
        if (loaded) {
            double elapsed = Math.max(0, tick - c.start);
            int period = c.flashTicks + c.stepTicks;
            int field = Math.min(c.fields - 1, (int) (elapsed / period));
            int next = Math.min(c.fields - 1, field + 1);
            double move = smooth((elapsed - field * period - c.flashTicks) / c.stepTicks);
            double travel = smooth((tick - c.loadStart - ExposureCycle.HANDLING) / (c.start - c.loadStart - ExposureCycle.HANDLING))
                * smooth((c.duration - tick) / ExposureCycle.HANDLING);
            x = travel * ((1 - move) * axis(field, c, true) + move * axis(next, c, true));
            z = travel * ((1 - move) * axis(field, c, false) + move * axis(next, c, false));
        }
        // Cross slides, chuck and 2.5-block plane mirrors aligned with the two fixed interferometers.
        box(x - .13, .04, -2.5, x + .13, .14, 2.5, STEEL);
        box(-2.5, .15, z - .13, 2.5, .25, z + .13, EDGE);
        box(x - .48, .25, z - .48, x + .48, .32, z + .48, DARK);
        box(x - 1.5, .32, z - 1.5, x + 1.5, .56, z + 1.5, STEEL);
        box(x + 1.5, .43, z - 1.25, x + 1.52, .55, z + 1.25, EDGE);
        box(x - 1.25, .43, z + 1.5, x + 1.25, .55, z + 1.52, EDGE);
        disc(x, .56, z, 1.35, .1, DARK);
        disc(0, 1.8, 0, .45, .2, DARK);
        disc(0, 1.74, 0, .35, .06, 0x7094C0);
        if (!loaded) return;
        disc(x, .66, z, 1.23, .04, 0x6681AE);
        for (int i = -4; i <= 4; i++) {
            double offset = .2 * i;
            box(x + offset, .70, z - .8, x + offset + .009, .703, z + .8, 0x354763);
            box(x - .8, .70, z + offset, x + .8, .703, z + offset + .009, 0x354763);
        }
        box(x + 1.52, .49, -.008, 2.5, .51, .008, LASER);
        box(-.008, .49, z + 1.52, .008, .51, 2.5, LASER);
        if (c.exposing((int) tick)) {
            double w = .8 / c.columns, d = .8 / c.rows;
            box(-w, .704, -d, w, .71, d, BEAM);
            for (int side : SIGNS) {
                box(side * w - .005, .71, -d, side * w + .005, 1.74, -d + .01, BEAM);
                box(side * w - .005, .71, d, side * w + .005, 1.74, d + .01, BEAM);
            }
        }
    }

    private static final int[] SIGNS = { -1, 1 };
    private static final int SEGMENTS = 48;
    private static final double[] COS = new double[SEGMENTS + 1], SIN = new double[SEGMENTS + 1];
    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            COS[i] = Math.cos(2 * Math.PI * i / SEGMENTS);
            SIN[i] = Math.sin(2 * Math.PI * i / SEGMENTS);
        }
    }

    private static void disc(double x, double y, double z, double radius, double height, int color) {
        int stride = radius < .5 ? 3 : 1;
        for (int i = 0; i < SEGMENTS; i += stride) {
            double a = x + radius * COS[i], b = z + radius * SIN[i];
            double u = x + radius * COS[i + stride], v = z + radius * SIN[i + stride];
            mesh.setColorOpaque_I(color);
            vertex(x, y + height, z); vertex(a, y + height, b); vertex(u, y + height, v); vertex(x, y + height, z);
            vertex(x, y, z); vertex(a, y, b); vertex(u, y, v); vertex(x, y, z);
            mesh.setColorOpaque_I((color >> 1) & 0x7F7F7F);
            vertex(a, y, b); vertex(u, y, v); vertex(u, y + height, v); vertex(a, y + height, b);
        }
    }
}
