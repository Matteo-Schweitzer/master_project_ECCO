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
        if (this.instanceName != null && !this.instanceName.trim().isEmpty()) {
            return Objects.hash(this.instanceName);
        }
        return Objects.hash(this.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof ReferenceValueArtifactData)) return false;

        ReferenceValueArtifactData other = (ReferenceValueArtifactData) obj;

        if (this.instanceName != null && other.instanceName != null
                && !this.instanceName.trim().isEmpty() && !other.instanceName.trim().isEmpty()) {
            return Objects.equals(this.instanceName, other.instanceName);
        }

        return Objects.equals(this.id, other.id);
    }
}