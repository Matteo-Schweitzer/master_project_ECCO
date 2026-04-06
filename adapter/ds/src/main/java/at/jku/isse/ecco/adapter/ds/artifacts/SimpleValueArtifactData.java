package at.jku.isse.ecco.adapter.ds.artifacts;

import at.jku.isse.designspace.variant.dto.*;
import lombok.Getter;

import java.util.Objects;

@Getter
public class SimpleValueArtifactData<T> implements ValueArtifactData {

    private final T value;

    public SimpleValueArtifactData(SimpleValueDto<T> simpleValueDto) {
        this.value = simpleValueDto.getValue();
    }

    public SimpleValueArtifactData(T value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "<SimpleValueArtifactData<"+ (this.value != null ? this.value.getClass() : "null") + ">{" +
                "value = " + this.value +
                "}>";
    }

    @Override
    public int hashCode() {
        if (this.value instanceof Number) {
            return Double.valueOf(((Number) this.value).doubleValue()).hashCode();
        }
        return Objects.hash(this.value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;

        SimpleValueArtifactData other = (SimpleValueArtifactData) obj;

        if (this.value instanceof Number && other.value instanceof Number) {
            return Double.compare(((Number) this.value).doubleValue(), ((Number) other.value).doubleValue()) == 0;
        }

        return (Objects.equals(this.value, other.value));
    }
}