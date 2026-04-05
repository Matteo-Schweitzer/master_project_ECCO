package at.jku.isse.ecco.adapter.ds.util;

import at.jku.isse.designspace.core.foundation.Cardinality;
import at.jku.isse.designspace.variant.dto.*;
import at.jku.isse.ecco.adapter.ds.artifacts.*;
import at.jku.isse.ecco.artifact.ArtifactData;
import at.jku.isse.ecco.tree.Node;

import java.util.*;

public class DsDtoFactory {

    public static List<Map<String, Object>> currentConflicts = new ArrayList<>();
    public static Set<String> presentedConflicts = new HashSet<>();

    public static FolderDto createFolderDto(Node folderNode){
        currentConflicts.clear();
        assert(folderNode.getArtifact().getData() instanceof FolderArtifactData);
        FolderArtifactData folderArtifactData = (FolderArtifactData) folderNode.getArtifact().getData();

        Set<InstanceTypeDto> instanceTypeDtos = new HashSet<>();
        for (Node instanceTypeNode : folderNode.getChildren()){
            instanceTypeDtos.add(createInstanceTypeDto(instanceTypeNode));
        }
        return new FolderDto(folderArtifactData.getName(), instanceTypeDtos, new ArrayList<>());
    }

    public static InstanceTypeDto createInstanceTypeDto(Node instanceTypeNode){
        assert(instanceTypeNode.getArtifact().getData() instanceof InstanceTypeArtifactData);
        InstanceTypeArtifactData instanceTypeArtifactData = (InstanceTypeArtifactData) instanceTypeNode.getArtifact().getData();

        Map<String, InstanceDto> uniqueInstances = new LinkedHashMap<>();
        for (Node instanceNode : instanceTypeNode.getChildren()){
            InstanceDto dto = createInstanceDto(instanceNode);
            if (!uniqueInstances.containsKey(dto.getName())) {
                uniqueInstances.put(dto.getName(), dto);
            }
        }
        return new InstanceTypeDto(instanceTypeArtifactData.getId(), instanceTypeArtifactData.getName(), new ArrayList<>(uniqueInstances.values()));
    }

    public static InstanceDto createInstanceDto(Node instanceNode){
        assert(instanceNode.getArtifact().getData() instanceof InstanceArtifactData);
        InstanceArtifactData instanceArtifactData = (InstanceArtifactData) instanceNode.getArtifact().getData();

        Set<PropertyDto> propertyDtos = new HashSet<>();
        for (Node propertyNode : instanceNode.getChildren()){
            try {
                propertyDtos.add(createPropertyDto(propertyNode, instanceArtifactData.getName()));
            } catch (Exception e) {
                System.err.println("Warning: Skipped property due to ECCO conflict or empty node: " + e.getMessage());
            }
        }
        return new InstanceDto(instanceArtifactData.getName(), instanceArtifactData.getId(), propertyDtos);
    }

    public static PropertyDto createPropertyDto(Node propertyNode, String instanceName){
        assert(propertyNode.getArtifact().getData() instanceof PropertyArtifactData);
        PropertyArtifactData propertyArtifactData = (PropertyArtifactData) propertyNode.getArtifact().getData();

        Cardinality cardinality = propertyArtifactData.getCardinality();
        return switch (cardinality) {
            case SINGLE -> createSinglePropertyDto(propertyNode, propertyArtifactData, instanceName);
            case ORDERED_SET -> null;
            case LIST -> createListPropertyDto(propertyNode, propertyArtifactData, instanceName);
            case SET -> createSetPropertyDto(propertyNode, propertyArtifactData);
            case MAP -> createMapPropertyDto(propertyNode, propertyArtifactData);
        };
    }

    public static SinglePropertyDto createSinglePropertyDto(Node singlePropertyNode, PropertyArtifactData propertyArtifactData, String instanceName){
        List<? extends Node> children = singlePropertyNode.getChildren();
        ValueDto valueDto = null;

        if (children.size() > 0){
            valueDto = createValueDto(children.get(0).getArtifact() != null ? children.get(0).getArtifact().getData() : null);

            if (children.size() > 1) {
                Map<String, Object> conflict = new HashMap<>();
                conflict.put("instanceName", instanceName);
                conflict.put("propertyName", propertyArtifactData.getName());
                conflict.put("type", "single");

                Map<String, Object> variantValues = new LinkedHashMap<>();
                for (int i = 0; i < children.size(); i++) {
                    Node childNode = children.get(i);
                    ValueDto childDto = createValueDto(childNode.getArtifact() != null ? childNode.getArtifact().getData() : null);

                    String variantName = "Variant " + (i + 1);
                    if (childNode instanceof Node.Op) {
                        Node.Op opNode = (Node.Op) childNode;

                        if (opNode.getFeatureTrace() != null) {
                            String trace = opNode.getFeatureTrace().toString();
                            if (trace != null && !trace.trim().isEmpty()) {
                                variantName = trace;
                            }
                        }
                    }

                    variantValues.put(variantName, extractRawValue(childDto));
                }

                conflict.put("variants", variantValues);
                currentConflicts.add(conflict);
            }
        }
        return new SinglePropertyDto(propertyArtifactData.getName(), valueDto);
    }

    private static Object extractRawValue(ValueDto dto) {
        if (dto instanceof SimpleValueDto) return ((SimpleValueDto<?>) dto).getValue();
        if (dto instanceof ReferenceValueDto) {
            String name = ((ReferenceValueDto) dto).getInstanceName();
            return name != null ? name : ((ReferenceValueDto) dto).getValue();
        }
        return null;
    }

    public static ListPropertyDto createListPropertyDto(Node listPropertyNode, PropertyArtifactData propertyArtifactData, String instanceName){
        List<ValueDto> valueDtoList = new LinkedList<>();
        Set<String> involvedVariants = new HashSet<>();
        Map<String, List<Object>> variantToValuesMap = new LinkedHashMap<>();

        System.out.println("[ADAPTER DEBUG] Analyzing ECCO List Property: " + instanceName + "." + propertyArtifactData.getName());

        for (Node valueNode : listPropertyNode.getChildren()){
            ValueDto vDto = createValueDto(valueNode.getArtifact().getData());
            valueDtoList.add(vDto);

            String variantName = "Base/Trunk";
            if (valueNode instanceof Node.Op) {
                Node.Op opNode = (Node.Op) valueNode;
                if (opNode.getFeatureTrace() != null) {
                    String trace = opNode.getFeatureTrace().toString();
                    if (trace != null && !trace.trim().isEmpty()) {
                        variantName = trace;
                    }
                }
            }
            involvedVariants.add(variantName);

            Object raw = extractRawValue(vDto);
            variantToValuesMap.computeIfAbsent(variantName, k -> new ArrayList<>()).add(raw);
        }

        long nonBaseVariants = involvedVariants.stream()
                .filter(k -> !k.equals("Base/Trunk") && !k.equals("Trunk") && !k.isEmpty() && !k.equals("null"))
                .count();

        if (nonBaseVariants > 1) {
            List<String> itemNames = new ArrayList<>();
            for (ValueDto vDto : valueDtoList) {
                Object raw = extractRawValue(vDto);
                if (raw != null) itemNames.add(raw.toString());
            }
            Collections.sort(itemNames);
            String conflictSignature = instanceName + "." + propertyArtifactData.getName() + "-" + itemNames.toString();

            if (!presentedConflicts.contains(conflictSignature)) {
                System.out.println("[ADAPTER DEBUG] MULTI-WAY SEQUENCE DETECTED. Prompting User...");
                Map<String, Object> conflict = new HashMap<>();
                conflict.put("instanceName", instanceName);
                conflict.put("propertyName", propertyArtifactData.getName());
                conflict.put("type", "list");
                conflict.put("variants", variantToValuesMap);
                currentConflicts.add(conflict);

                presentedConflicts.add(conflictSignature);
            } else {
                System.out.println("[ADAPTER DEBUG] Sequence already taught to ECCO (" + conflictSignature + "). Bypassing dialog.");
            }
        }

        return new ListPropertyDto(propertyArtifactData.getName(), valueDtoList);
    }

    public static SetPropertyDto createSetPropertyDto(Node setPropertyNode, PropertyArtifactData propertyArtifactData){
        Set<ValueDto> valueDtoSet = new HashSet<>();
        for (Node valueNode : setPropertyNode.getChildren()){
            valueDtoSet.add(createValueDto(valueNode.getArtifact().getData()));
        }
        return new SetPropertyDto(propertyArtifactData.getName(), valueDtoSet);
    }

    public static MapPropertyDto createMapPropertyDto(Node propertyNode, PropertyArtifactData propertyArtifactData){
        Map<String, ValueDto> valueDtoMap = new HashMap<>();

        for (Node valueNode : propertyNode.getChildren()){
            MapValueArtifactData mapValueArtifactData = (MapValueArtifactData) valueNode.getArtifact().getData();
            ValueDto valueDto = createValueDto(mapValueArtifactData.getValueArtifactData());
            valueDtoMap.put(mapValueArtifactData.getKey(), valueDto);
        }
        return new MapPropertyDto(propertyArtifactData.getName(), valueDtoMap);
    }

    public static ValueDto createValueDto(ArtifactData artifactData){
        if (artifactData == null) return new SimpleValueDto<>("null");
        assert(artifactData instanceof ValueArtifactData);

        if (artifactData instanceof SimpleValueArtifactData){
            return createSimpleValueDto((SimpleValueArtifactData) artifactData);
        } else if (artifactData instanceof ReferenceValueArtifactData){
            return createReferenceValueDto((ReferenceValueArtifactData) artifactData);
        } else if (artifactData instanceof MapValueArtifactData){
            throw new RuntimeException("MapValueArtifactData in child-node of non-MapProperty-node");
        } else {
            throw new RuntimeException("Unknown subtype of ValueArtifactData");
        }
    }

    public static <T> SimpleValueDto<T> createSimpleValueDto(SimpleValueArtifactData<T> simpleValueArtifactData){
        return new SimpleValueDto<>(simpleValueArtifactData.getValue());
    }

    public static ReferenceValueDto createReferenceValueDto(ReferenceValueArtifactData referenceValueArtifactData){
        return new ReferenceValueDto(referenceValueArtifactData.getId(), referenceValueArtifactData.getInstanceName());
    }
}