package at.jku.isse.ecco.adapter.ds.dto;
import java.util.List;

public class ListPropertyDto implements PropertyDto {
    private final List<ValueDto<?>> valueDtoList;
    private final String name;
    private final Cardinality cardinality = Cardinality.LIST;
    private boolean mandatory;

    public ListPropertyDto(String name, List<ValueDto<?>> valueDtoList) {
        this.name = name;
        this.valueDtoList = valueDtoList;
    }
    public List<ValueDto<?>> getValueDtoList() { return valueDtoList; }
    @Override public String getName() { return name; }
    @Override public Cardinality getCardinality() { return cardinality; }
    @Override public boolean isMandatory() { return mandatory; }
    @Override public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
}