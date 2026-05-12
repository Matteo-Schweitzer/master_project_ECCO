package at.jku.isse.ecco.adapter.ds.artifacts;

import at.jku.isse.designspace.core.foundation.Cardinality;
import at.jku.isse.designspace.variant.dto.PropertyDto;
import at.jku.isse.ecco.artifact.ArtifactData;
import lombok.Getter;

import java.util.Objects;

@Getter
public class PropertyArtifactData implements ArtifactData {

    private final Cardinality cardinality;
    private final String name;
    private final boolean mandatory;

    public PropertyArtifactData(PropertyDto propertyDto){
        this.name = propertyDto.getName();
        this.cardinality = propertyDto.getCardinality();
        this.mandatory = propertyDto.isMandatory();
    }

    @Override
    public String toString() {
        return "<Property{ " +
                "name = " + this.name +
                ", cardinality = " + this.cardinality +
                ", mandatory = " + this.mandatory +
                "}>";
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof PropertyArtifactData other)) return false;

        return Objects.equals(this.name, other.name);
    }
}