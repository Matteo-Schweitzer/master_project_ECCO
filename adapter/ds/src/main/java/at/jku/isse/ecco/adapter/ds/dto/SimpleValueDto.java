package at.jku.isse.ecco.adapter.ds.dto;

public class SimpleValueDto<T> implements ValueDto<T> {
    private final T value;
    private final String valueType = "SimpleValueDto";

    public SimpleValueDto(T value) { this.value = value; }
    @Override public T getValue() { return value; }
}