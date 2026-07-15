package at.jku.isse.ecco.adapter.ds.dto;
import java.util.List;
import java.util.Set;

public class FolderDto {
    private String name;
    private final Set<InstanceTypeDto> instanceTypeDtos;
    private final List<FolderDto> subFolders;

    public FolderDto(String name, Set<InstanceTypeDto> instanceTypeDtos, List<FolderDto> subFolders) {
        this.name = name;
        this.instanceTypeDtos = instanceTypeDtos;
        this.subFolders = subFolders;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<InstanceTypeDto> getInstanceTypeDtos() { return instanceTypeDtos; }
    public List<FolderDto> getSubFolders() { return subFolders; }
}