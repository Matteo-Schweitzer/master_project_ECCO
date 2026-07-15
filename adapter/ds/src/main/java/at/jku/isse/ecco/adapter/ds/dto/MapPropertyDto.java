package at.jku.isse.ecco.adapter.ds.dto;
import java.util.Map;

public class MapPropertyDto implements PropertyDto {
    private final Map<String, ValueDto<?>> valueDtoMap;
    private final String name;
    private final Cardinality cardinality = Cardinality.MAP;
    private boolean mandatory;

    public MapPropertyDto(String name, Map<String, ValueDto<?>> valueDtoMap) {
        this.name = name;
        this.valueDtoMap = valueDtoMap;
    }
    public Map<String, ValueDto<?>> getValueDtoMap() { return valueDtoMap; }
    @Override public String getName() { return name; }
    @Override public Cardinality getCardinality() { return cardinality; }
    @Override public boolean isMandatory() { return mandatory; }
    @Override public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
}