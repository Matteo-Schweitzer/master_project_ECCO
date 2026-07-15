package at.jku.isse.ecco.adapter.ds.dto;
import java.util.Set;

public class SetPropertyDto implements PropertyDto {
    private final Set<ValueDto<?>> valueDtoSet;
    private final String name;
    private final Cardinality cardinality = Cardinality.UNORDERED_SET;
    private boolean mandatory;

    public SetPropertyDto(String name, Set<ValueDto<?>> valueDtoSet) {
        this.name = name;
        this.valueDtoSet = valueDtoSet;
    }
    public Set<ValueDto<?>> getValueDtoSet() { return valueDtoSet; }
    @Override public String getName() { return name; }
    @Override public Cardinality getCardinality() { return cardinality; }
    @Override public boolean isMandatory() { return mandatory; }
    @Override public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
}