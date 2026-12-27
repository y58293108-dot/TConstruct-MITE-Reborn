package org.lwjgl.opengl;
public final class GL11 {
    public static final int GL_LIGHTING = 2896;
    public static final int GL_DEPTH_TEST = 2929;
    public static final int GL_BLEND = 3042;
    public static final int GL_ALPHA_TEST = 3008;
    public static final int GL_CULL_FACE = 2884;
    public static final int GL_TEXTURE_2D = 3553;
    public static final int GL_SRC_ALPHA = 770;
    public static final int GL_ONE_MINUS_SRC_ALPHA = 771;
    public static final int GL_COLOR_BUFFER_BIT = 16384;
    public static final int GL_DEPTH_BUFFER_BIT = 256;
    public static final int GL_NEVER = 512;
    public static final int GL_LESS = 513;
    public static final int GL_EQUAL = 514;
    public static final int GL_LEQUAL = 515;
    public static final int GL_GREATER = 516;
    public static final int GL_NOTEQUAL = 517;
    public static final int GL_GEQUAL = 518;
    public static final int GL_ALWAYS = 519;

    public static void glPushMatrix() {}
    public static void glPopMatrix() {}
    public static void glTranslatef(float x, float y, float z) {}
    public static void glTranslated(double x, double y, double z) {}
    public static void glRotatef(float angle, float x, float y, float z) {}
    public static void glScalef(float x, float y, float z) {}
    public static void glColor3f(float r, float g, float b) {}
    public static void glColor4f(float r, float g, float b, float a) {}
    public static void glEnable(int cap) {}
    public static void glDisable(int cap) {}
    public static boolean glIsEnabled(int cap) { return false; }
    public static void glBlendFunc(int sfactor, int dfactor) {}
    public static void glAlphaFunc(int func, float ref) {}
    public static void glDepthMask(boolean flag) {}
    public static void glDepthFunc(int func) {}
}
