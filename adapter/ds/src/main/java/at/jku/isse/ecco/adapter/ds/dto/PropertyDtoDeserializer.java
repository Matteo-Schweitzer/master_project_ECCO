package at.jku.isse.ecco.adapter.ds.dto;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PropertyDtoDeserializer implements JsonDeserializer<PropertyDto> {
    @Override
    public PropertyDto deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();
        String name = jsonObject.get("name").getAsString();
        String cardinality = jsonObject.get("cardinality").getAsString();
        boolean mandatory = jsonObject.get("mandatory").getAsBoolean();

        PropertyDto dto;
        switch (cardinality) {
            case "SINGLE" -> {
                ValueDto<?> vDto = context.deserialize(jsonObject.get("valueDto"), ValueDto.class);
                dto = new SinglePropertyDto(name, vDto);
            }
            case "LIST" -> {
                List<ValueDto<?>> list = jsonObject.getAsJsonArray("valueDtoList").asList().stream()
                        .map(e -> (ValueDto<?>) context.deserialize(e, ValueDto.class))
                        .collect(Collectors.toList());
                dto = new ListPropertyDto(name, list);
            }
            case "UNORDERED_SET" -> {
                Set<ValueDto<?>> set = jsonObject.getAsJsonArray("valueDtoSet").asList().stream()
                        .map(e -> (ValueDto<?>) context.deserialize(e, ValueDto.class))
                        .collect(Collectors.toSet());
                dto = new SetPropertyDto(name, set);
            }
            default -> throw new IllegalStateException("Unknown cardinality: " + cardinality);
        }

        dto.setMandatory(mandatory);
        return dto;
    }
}