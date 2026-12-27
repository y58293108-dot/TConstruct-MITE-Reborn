package dev.emi.emi.api.stack.serializer;
import com.google.gson.JsonElement;
import dev.emi.emi.api.stack.EmiIngredient;
public interface EmiIngredientSerializer<T extends EmiIngredient> {
    String getType();
    EmiIngredient deserialize(JsonElement element);
    JsonElement serialize(T stack);
}
