package at.jku.isse.ecco.adapter.ds.dto;
import java.util.Set;

public class InstanceDto {
    private final String name;
    private final Long id;
    private final Set<PropertyDto> propertyDtos;

    public InstanceDto(String name, Long id, Set<PropertyDto> propertyDtos) {
        this.name = name;
        this.id = id;
        this.propertyDtos = propertyDtos;
    }
    public String getName() { return name; }
    public Long getId() { return id; }
    public Set<PropertyDto> getPropertyDtos() { return propertyDtos; }
}