package at.jku.isse.ecco.adapter.ds.artifacts;

import at.jku.isse.designspace.variant.dto.ReferenceValueDto;
import lombok.Getter;

import java.util.Objects;

@Getter
public class ReferenceValueArtifactData implements ValueArtifactData {

    private final Long id;
    private final String instanceName;

    public ReferenceValueArtifactData(ReferenceValueDto referenceValueDto) {
        this.id = referenceValueDto.getValue();
        this.instanceName = referenceValueDto.getInstanceName();
    }

    @Override
    public String toString() {
        return "<ReferenceValueArtifactData{" +
                "id=" + this.id +
                ", name='" + this.instanceName + '\'' +
                "}>";
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.instanceName);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof ReferenceValueArtifactData other)) return false;

        return Objects.equals(this.instanceName, other.instanceName);
    }
}