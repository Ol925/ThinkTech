package com.OL925.ThinkTech.client;

import static com.OL925.ThinkTech.client.StageMesh.box;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Chamber coordinates are centered under the gun, with positive Z toward the rear. */
@SideOnly(Side.CLIENT)
public final class MaskWriterRenderer {
    private static final int STEEL = 0x829BAA, EDGE = 0xD5E6E7, DARK = 0x253644, COPPER = 0xCD8249;
    private static final int BEAM = 0x9DECF7, LASER = 0xF47D59;
    private static final int TEAL = 0x198794, READY = 0x5EEDC9;
    private static final Tessellator mesh = Tessellator.instance;

    private MaskWriterRenderer() {}

    public static void render(ForgeDirection front, int state, double x, double y, double z, double ticks) {
        if (front.offsetY != 0 || front == ForgeDirection.UNKNOWN) return;
        float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try {
            GL11.glTranslated(x + 0.5, y, z + 0.5);
            GL11.glRotated(Math.toDegrees(Math.atan2(front.offsetX, front.offsetZ)), 0, 1, 0);
            GL11.glTranslated(2, 0, -2);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 224, 224);
            mesh.startDrawingQuads();
            boolean writing = (state & 4) != 0;
            housing(writing);
            loadingStation(writing);
            column((state & 3) == 2);
            stage(writing, ticks * Math.PI / 80);
            mesh.draw();
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    private static void housing(boolean writing) {
        // A narrow reveal around the observation window and the recessed column access panel.
        for (int sign = -1; sign <= 1; sign += 2) {
            double edge = sign * 1.55;
            box(edge - .05, -.08, -2.54, edge + .05, 2.08, -2.5, DARK);
            double jamb = sign * .55;
            box(jamb - .05, 2.08, -2.54, jamb + .05, 4, -2.5, DARK);
            double liner = sign * .47;
            box(liner - .03, 2.08, -2.5, liner + .03, 4, -1.5, STEEL);
        }
        box(-1.5, -.08, -2.54, 1.5, 0, -2.5, DARK);
        box(-1.5, 2, -2.54, 1.5, 2.08, -2.5, DARK);
        box(-2.5, 4.06, -2.53, 2.5, 4.14, -2.5, TEAL);
        box(2.5, 4.06, -2.5, 2.53, 4.14, 2.5, TEAL);
        box(1.48, 3.66, -2.54, 2.22, 3.86, -2.5, DARK);
        box(1.56, 3.71, -2.55, 2.14, 3.81, -2.54, writing ? READY : COPPER);

        // Supply cabinet doors and the short pipe spanning the gap to the pump.
        box(-4.52, -.98, -1.52, -4.48, 2, -1.5, STEEL);
        for (int sign = -1; sign <= 1; sign += 2) {
            double x = -4.5 + sign * .16;
            box(x - .04, .1, -1.6, x + .04, .74, -1.5, DARK);
        }
        box(-3.5, .36, -.14, -2.5, .64, .14, STEEL);
        box(-3.5, .27, -.23, -3.36, .73, .23, DARK);
        box(-2.64, .27, -.23, -2.5, .73, .23, DARK);
    }

    private static void loadingStation(boolean writing) {
        // Each bus has its own dock in the open recess beneath the canopy.
        box(2.5, .92, -3.49, 5.5, 1, -2.5, DARK);
        box(2.5, .92, -3.5, 5.5, 1, -3.49, TEAL);
        for (int i = 0; i < 2; i++) {
            double x = 3 + 2 * i;
            box(x - .49, 0, -3.46, x + .49, .12, -2.5, DARK);
            box(x - .42, .12, -3.4, x + .42, .18, -2.5, STEEL);
            box(x - .34, .18, -3.32, x + .34, .25, -2.64, EDGE);
            box(x - .42, .25, -2.62, x + .42, .74, -2.5, DARK);
            box(x - .34, .38, -2.64, x + .34, .47, -2.62, STEEL);
            box(x - .26, .88, -3.36, x + .26, .92, -3.2, i == 0 ? BEAM : READY);
            if (writing && i == 0) box(x - .29, .25, -3.28, x + .29, .3, -2.7, TEAL);
        }
    }

    private static void stage(boolean writing, double phase) {
        double x = writing ? 0.5 * Math.sin(phase * 4) : 0;
        double z = writing ? 0.5 * Math.sin(phase) : 0;
        // Two separate cross slides below the 1.6-block carrier, with mirrors facing the two heads.
        box(x - .11, .04, -1.5, x + .11, .14, 1.5, STEEL);
        box(-1.5, .15, z - .11, 1.5, .25, z + .11, EDGE);
        box(x - .4, .25, z - .4, x + .4, .33, z + .4, DARK);
        box(x - .8, .33, z - .8, x + .8, .56, z + .8, STEEL);
        box(x + .8, .45, z - .7, x + .82, .55, z + .7, EDGE);
        box(x - .7, .45, z + .8, x + .7, .55, z + .82, EDGE);
        box(x - .68, .56, z - .68, x + .68, .59, z + .68, DARK);
        for (int i = -1; i <= 1; i += 2) {
            double clamp = x + i * .65;
            box(clamp - .07, .56, z - .25, clamp + .07, .65, z + .25, EDGE);
        }
        if (!writing) return;
        box(x - .58, .59, z - .58, x + .58, .62, z + .58, 0x408894);
        for (int i = -3; i <= 3; i++) {
            double line = i * .145;
            box(x + line, .62, z - .575, x + line + .008, .623, z + .575, STEEL);
            box(x - .575, .62, z + line, x + .575, .623, z + line + .008, STEEL);
        }
        box(x + .82, .49, -.008, 1.5, .51, .008, LASER);
        box(-.008, .49, z + .82, .008, .51, 1.5, LASER);
        box(-.012, .623, -.012, .012, 1.76, .012, BEAM);
        box(-.044, .624, -.044, .044, .634, .044, 0xD9FFFF);
    }

    private static void column(boolean precise) {
        box(-.12, 1.72, -.12, .12, 2.12, .12, STEEL);
        box(-.26, 1.84, -.26, .26, 1.99, .26, DARK);
        box(-.09, 2.1, -.09, .09, 4, .09, DARK);
        for (int i = 0; i < 3; i++) {
            double y = 2.4 + i * .6;
            box(-.31, y - .24, -.31, .31, y + .24, .31, STEEL);
            int windings = precise ? 4 : 2;
            for (int k = 0; k < windings; k++) {
                double bottom = y - .2 + k * .44 / windings;
                box(-.355, bottom, -.355, .355, bottom + .34 / windings, .355, precise ? EDGE : COPPER);
            }
            box(-.38, y + .24, -.38, .38, y + .3, .38, DARK);
        }
    }
}
