package at.jku.isse.ecco.adapter.ds.util;

import at.jku.isse.designspace.core.foundation.Cardinality;
import at.jku.isse.designspace.variant.dto.*;
import at.jku.isse.ecco.adapter.ds.artifacts.*;
import at.jku.isse.ecco.artifact.ArtifactData;
import at.jku.isse.ecco.tree.Node;

import java.util.*;

public class DsDtoFactory {
    public static List<Map<String, Object>> currentConflicts = new ArrayList<>();
    public static List<Map<String, Object>> currentMissingFeatures = new ArrayList<>();

    // -----------------------------------------------------------------------
    // Instance-type level
    // -----------------------------------------------------------------------

    public static InstanceTypeDto createInstanceTypeDto(Node instanceTypeNode) {
        assert (instanceTypeNode.getArtifact().getData() instanceof InstanceTypeArtifactData);
        InstanceTypeArtifactData data = (InstanceTypeArtifactData) instanceTypeNode.getArtifact().getData();

        Map<String, InstanceDto> uniqueInstances = new LinkedHashMap<>();
        for (Node instanceNode : instanceTypeNode.getChildren()) {
            InstanceDto dto = createInstanceDto(instanceNode);
            if (!uniqueInstances.containsKey(dto.getName())) {
                uniqueInstances.put(dto.getName(), dto);
            }
        }
        return new InstanceTypeDto(data.getId(), data.getName(), new ArrayList<>(uniqueInstances.values()));
    }

    // -----------------------------------------------------------------------
    // Instance level
    // -----------------------------------------------------------------------

    public static InstanceDto createInstanceDto(Node instanceNode) {
        assert (instanceNode.getArtifact().getData() instanceof InstanceArtifactData);
        InstanceArtifactData data = (InstanceArtifactData) instanceNode.getArtifact().getData();

        Set<PropertyDto> propertyDtos = new HashSet<>();
        for (Node propertyNode : instanceNode.getChildren()) {
            try {
                PropertyDto dto = createPropertyDto(propertyNode, data.getName());
                if (dto != null) propertyDtos.add(dto);
            } catch (Exception e) {
                System.err.println("Warning: Skipped property due to ECCO conflict or empty node: " + e.getMessage());
            }
        }
        return new InstanceDto(data.getName(), data.getId(), propertyDtos);
    }

    // -----------------------------------------------------------------------
    // Property level – dispatches by cardinality
    // -----------------------------------------------------------------------

    public static PropertyDto createPropertyDto(Node propertyNode, String instanceName) {
        assert (propertyNode.getArtifact().getData() instanceof PropertyArtifactData);
        PropertyArtifactData data = (PropertyArtifactData) propertyNode.getArtifact().getData();

        return switch (data.getCardinality()) {
            case SINGLE      -> createSinglePropertyDto(propertyNode, data, instanceName);
            case ORDERED_SET -> null;
            case LIST        -> createListPropertyDto(propertyNode, data, instanceName);
            case SET         -> createSetPropertyDto(propertyNode, data);
            case MAP         -> createMapPropertyDto(propertyNode, data);
        };
    }

    // -----------------------------------------------------------------------
    // SINGLE property
    // -----------------------------------------------------------------------

    public static SinglePropertyDto createSinglePropertyDto(
            Node singlePropertyNode,
            PropertyArtifactData propertyArtifactData,
            String instanceName) {

        List<? extends Node> children = singlePropertyNode.getChildren();
        ValueDto valueDto = null;

        if (children.isEmpty()) {
            recordMissing(instanceName, propertyArtifactData.getName(), "single");

        } else if (children.size() == 1) {
            Node child = children.get(0);
            valueDto = createValueDto(child.getArtifact() != null ? child.getArtifact().getData() : null);

        } else {
            Map<String, Object> conflict = new HashMap<>();
            conflict.put("instanceName",  instanceName);
            conflict.put("propertyName",  propertyArtifactData.getName());
            conflict.put("type",          "single");

            Map<String, Object> variantValues = new LinkedHashMap<>();
            for (int i = 0; i < children.size(); i++) {
                Node childNode = children.get(i);
                ValueDto childDto = createValueDto(
                        childNode.getArtifact() != null ? childNode.getArtifact().getData() : null);
                String variantName = getVariantName("Variant " + (i + 1), childNode);
                variantValues.put(variantName, extractRawValue(childDto));
            }

            conflict.put("variants", variantValues);
            currentConflicts.add(conflict);

            valueDto = createValueDto(
                    children.get(0).getArtifact() != null ? children.get(0).getArtifact().getData() : null);
        }

        return new SinglePropertyDto(propertyArtifactData.getName(), valueDto);
    }

    // -----------------------------------------------------------------------
    // LIST property
    // -----------------------------------------------------------------------

    public static ListPropertyDto createListPropertyDto(
            Node listPropertyNode,
            PropertyArtifactData propertyArtifactData,
            String instanceName) {

        List<ValueDto> valueDtoList = new LinkedList<>();
        Set<String> involvedVariants = new HashSet<>();
        Map<String, List<Object>> variantToValuesMap = new LinkedHashMap<>();

        for (Node valueNode : listPropertyNode.getChildren()) {
            ValueDto vDto = createValueDto(valueNode.getArtifact().getData());
            Object raw = extractRawValue(vDto);

            boolean exists = false;
            for (ValueDto existing : valueDtoList) {
                if (Objects.equals(extractRawValue(existing), raw)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                valueDtoList.add(vDto);
            }

            String variantName = getVariantName("Base/Trunk", valueNode);
            involvedVariants.add(variantName);

            List<Object> variantList = variantToValuesMap.computeIfAbsent(variantName, k -> new ArrayList<>());
            if (raw != null && !variantList.contains(raw)) {
                variantList.add(raw);
            }
        }

        if (valueDtoList.isEmpty()) {
            recordMissing(instanceName, propertyArtifactData.getName(), "list");
        }
        long nonBaseVariants = involvedVariants.stream()
                .filter(k -> !k.equals("Base/Trunk") && !k.equals("Trunk")
                        && !k.isEmpty() && !k.equals("null"))
                .count();

        if (nonBaseVariants > 1) {
            Map<String, Object> conflict = new HashMap<>();
            conflict.put("instanceName",  instanceName);
            conflict.put("propertyName",  propertyArtifactData.getName());
            conflict.put("type",          "list");
            conflict.put("variants",      variantToValuesMap);
            currentConflicts.add(conflict);
        }

        return new ListPropertyDto(propertyArtifactData.getName(), valueDtoList);
    }

    // -----------------------------------------------------------------------
    // SET & MAP
    // -----------------------------------------------------------------------

    public static SetPropertyDto createSetPropertyDto(
            Node setPropertyNode, PropertyArtifactData propertyArtifactData) {

        Set<ValueDto> valueDtoSet = new HashSet<>();
        for (Node valueNode : setPropertyNode.getChildren()) {
            valueDtoSet.add(createValueDto(valueNode.getArtifact().getData()));
        }
        return new SetPropertyDto(propertyArtifactData.getName(), valueDtoSet);
    }

    public static MapPropertyDto createMapPropertyDto(
            Node propertyNode, PropertyArtifactData propertyArtifactData) {

        Map<String, ValueDto> valueDtoMap = new HashMap<>();
        for (Node valueNode : propertyNode.getChildren()) {
            MapValueArtifactData mapData = (MapValueArtifactData) valueNode.getArtifact().getData();
            valueDtoMap.put(mapData.key(), createValueDto(mapData.valueArtifactData()));
        }
        return new MapPropertyDto(propertyArtifactData.getName(), valueDtoMap);
    }

    // -----------------------------------------------------------------------
    // Value level
    // -----------------------------------------------------------------------

    public static ValueDto createValueDto(ArtifactData artifactData) {
        if (artifactData == null) return new SimpleValueDto<>("null");
        assert (artifactData instanceof ValueArtifactData);

        return switch (artifactData) {
            case SimpleValueArtifactData    s -> createSimpleValueDto(s);
            case ReferenceValueArtifactData r -> createReferenceValueDto(r);
            case MapValueArtifactData m ->
                    throw new RuntimeException("MapValueArtifactData in child-node of non-MapProperty-node");
            default -> throw new RuntimeException("Unknown subtype of ValueArtifactData");
        };
    }

    public static <T> SimpleValueDto<T> createSimpleValueDto(SimpleValueArtifactData<T> data) {
        return new SimpleValueDto<>(data.getValue());
    }

    public static ReferenceValueDto createReferenceValueDto(ReferenceValueArtifactData data) {
        return new ReferenceValueDto(data.getId(), data.getInstanceName());
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private static String getVariantName(String defaultName, Node childNode) {
        if (childNode instanceof Node.Op opNode && opNode.getFeatureTrace() != null) {
            String trace = opNode.getFeatureTrace().getRetroactiveConditionString();
            if (trace == null || trace.isBlank()) {
                trace = opNode.getFeatureTrace().getProactiveConditionString();
            }
            if (trace != null && !trace.isBlank()) {
                return trace;
            }
        }
        return defaultName;
    }

    private static Object extractRawValue(ValueDto dto) {
        if (dto instanceof SimpleValueDto)    return ((SimpleValueDto<?>) dto).getValue();
        if (dto instanceof ReferenceValueDto) {
            String name = ((ReferenceValueDto) dto).getInstanceName();
            return name != null ? name : ((ReferenceValueDto) dto).getValue();
        }
        return null;
    }
    private static void recordMissing(String instanceName, String propertyName, String type) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("instanceName", instanceName);
        entry.put("propertyName", propertyName);
        entry.put("type",         type);
        entry.put("hint",
                "Property '" + propertyName + "' of '" + instanceName
                        + "' has no value in the requested configuration. "
                        + "A required feature may be missing from the checkout.");
        currentMissingFeatures.add(entry);
        System.err.println("[DsDtoFactory] MISSING detected: " + instanceName + "." + propertyName
                + " (type=" + type + ")");
    }
}