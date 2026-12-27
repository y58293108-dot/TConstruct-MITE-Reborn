package org.lwjgl.input;
public final class Keyboard {
    public static final int KEY_ESCAPE = 1;
    public static final int KEY_BACK = 14;
    public static final int KEY_RETURN = 28;
    public static final int KEY_LSHIFT = 42;
    public static final int KEY_RSHIFT = 54;
    public static final int KEY_LCONTROL = 29;
    public static final int KEY_RCONTROL = 157;
    public static final int KEY_G = 34;
    public static final int KEY_B = 48;
    public static final int KEY_P = 25;
    public static final int KEY_Z = 44;
    public static final int KEY_C = 46;
    public static void enableRepeatEvents(boolean enable) {}
    public static boolean isKeyDown(int key) { return false; }
    public static String getKeyName(int key) { return "KEY_" + key; }
}
