package at.jku.isse.ecco.adapter.ds.artifacts;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Wrapper Class to add a key for MAP-Properties.
 */
public record MapValueArtifactData(String key, ValueArtifactData valueArtifactData) implements ValueArtifactData {

    @Override
    public @NotNull String toString() {
        return "<MapValueArtifactData{ " +
                "key = " + this.key +
                ", value = " + this.valueArtifactData.toString() +
                "}>";
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.key, this.valueArtifactData.hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        MapValueArtifactData other = (MapValueArtifactData) obj;
        return (Objects.equals(this.key, other.key) && Objects.equals(this.valueArtifactData, other.valueArtifactData));
    }
}
