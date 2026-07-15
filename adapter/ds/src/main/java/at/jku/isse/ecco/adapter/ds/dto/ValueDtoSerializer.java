package at.jku.isse.ecco.adapter.ds.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class ValueDtoSerializer implements JsonSerializer<ValueDto<?>> {

    @Override
    public JsonElement serialize(ValueDto src, Type typeOfSrc, JsonSerializationContext context) {
        return context.serialize(src, src.getClass());
    }
}