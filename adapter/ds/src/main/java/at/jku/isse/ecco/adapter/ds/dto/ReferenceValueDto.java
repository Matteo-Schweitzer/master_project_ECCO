package at.jku.isse.ecco.adapter.ds.dto;

public class ReferenceValueDto implements ValueDto<Long> {
    private final Long value;
    private final String instanceName;
    private final String valueType = "ReferenceValueDto";

    public ReferenceValueDto(Long value, String instanceName) {
        this.value = value;
        this.instanceName = instanceName;
    }
    @Override public Long getValue() { return value; }
    public String getInstanceName() { return instanceName; }
}