package at.jku.isse.ecco.adapter.ds.dto;

public interface PropertyDto {
    String getName();
    Cardinality getCardinality();
    boolean isMandatory();
    void setMandatory(boolean mandatory);
}