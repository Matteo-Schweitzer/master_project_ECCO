package at.jku.isse.ecco.adapter.ds.dto;

import com.google.gson.*;

import java.lang.reflect.Type;

public class ValueDtoDeserializer implements JsonDeserializer<ValueDto<?>> {

    @Override
    public ValueDto<?> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        String valueType = jsonObject.get("valueType").getAsString();

        Class<?> clazz = switch (valueType) {
            case "SimpleValueDto" -> SimpleValueDto.class;
            case "ReferenceValueDto" -> ReferenceValueDto.class;
            default -> throw new IllegalStateException("Unexpected value: " + valueType);
        };

        return jsonDeserializationContext.deserialize(jsonObject, clazz);
    }
}
