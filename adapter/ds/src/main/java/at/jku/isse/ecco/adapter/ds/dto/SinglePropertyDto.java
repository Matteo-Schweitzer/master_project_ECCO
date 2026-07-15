package at.jku.isse.ecco.adapter.ds.dto;

public class SinglePropertyDto implements PropertyDto {
    private final ValueDto<?> valueDto;
    private final String name;
    private final Cardinality cardinality = Cardinality.SINGLE;
    private boolean mandatory;

    public SinglePropertyDto(String name, ValueDto<?> valueDto) {
        this.name = name;
        this.valueDto = valueDto;
    }
    public ValueDto<?> getValueDto() { return valueDto; }
    @Override public String getName() { return name; }
    @Override public Cardinality getCardinality() { return cardinality; }
    @Override public boolean isMandatory() { return mandatory; }
    @Override public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
}