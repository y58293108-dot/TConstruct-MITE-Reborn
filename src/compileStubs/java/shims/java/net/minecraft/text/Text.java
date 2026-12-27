package shims.java.net.minecraft.text;
public interface Text {
    static MutableText literal(String s) { return null; }
    static MutableText translatable(String s, Object... args) { return null; }
    String getString();
}
