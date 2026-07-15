package at.jku.isse.ecco.adapter.ds.dto;
import java.util.List;

public class InstanceTypeDto {
    private final Long id;
    private final String name;
    private final List<InstanceDto> instanceDtos;

    public InstanceTypeDto(Long id, String name, List<InstanceDto> instanceDtos) {
        this.id = id;
        this.name = name;
        this.instanceDtos = instanceDtos;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public List<InstanceDto> getInstanceDtos() { return instanceDtos; }
}