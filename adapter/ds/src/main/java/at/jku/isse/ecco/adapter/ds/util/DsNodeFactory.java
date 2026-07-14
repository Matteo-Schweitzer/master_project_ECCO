package at.jku.isse.ecco.adapter.ds.util;

import at.jku.isse.designspace.commons.Cardinality;
import at.jku.isse.designspace.variant.dto.*;
import at.jku.isse.ecco.adapter.ds.artifacts.*;
import at.jku.isse.ecco.artifact.Artifact;
import at.jku.isse.ecco.dao.EntityFactory;
import at.jku.isse.ecco.tree.Node;

import java.util.*;

public class DsNodeFactory {

    private final EntityFactory entityFactory;
    private final Map<Long, String> idToNameMap = new HashMap<>();

    private final Map<Long, Artifact.Op<InstanceArtifactData>> instanceArtifactMap = new HashMap<>();
    private final List<Artifact.Op<? extends ValueArtifactData>> referenceArtifacts = new ArrayList<>();

    public DsNodeFactory(EntityFactory entityFactory){
        this.entityFactory = entityFactory;
    }

    public void setupIdToNameMap(FolderDto folderDto) {
        idToNameMap.clear();
        instanceArtifactMap.clear();
        referenceArtifacts.clear();

        if (folderDto.getInstanceTypeDtos() != null) {
            for (InstanceTypeDto typeDto : folderDto.getInstanceTypeDtos()) {
                if (typeDto.getInstanceDtos() != null) {
                    for (InstanceDto instDto : typeDto.getInstanceDtos()) {
                        idToNameMap.put(instDto.getId(), instDto.getName());
                    }
                }
            }
        }
    }

    public void resolveReferences() {
        for (Artifact.Op<? extends ValueArtifactData> refArtifact : referenceArtifacts) {
            Long targetId = null;

            if (refArtifact.getData() instanceof ReferenceValueArtifactData refData) {
                targetId = refData.getId();
            } else if (refArtifact.getData() instanceof MapValueArtifactData mapData &&
                    mapData.valueArtifactData() instanceof ReferenceValueArtifactData refData) {
                targetId = refData.getId();
            }

            if (targetId != null && instanceArtifactMap.containsKey(targetId)) {
                refArtifact.addUses(instanceArtifactMap.get(targetId));
            }
        }

        instanceArtifactMap.clear();
        referenceArtifacts.clear();
    }

    public Node.Op createInstanceTypeNode(InstanceTypeDto instanceTypeDto){
        InstanceTypeArtifactData instanceTypeArtifactData = new InstanceTypeArtifactData(instanceTypeDto);
        Artifact.Op<InstanceTypeArtifactData> instanceTypeArtifact = this.entityFactory.createArtifact(instanceTypeArtifactData);
        Node.Op instanceTypeNode = this.entityFactory.createNode(instanceTypeArtifact);

        Set<String> addedInstanceNames = new HashSet<>();
        for (InstanceDto instanceDto : instanceTypeDto.getInstanceDtos()) {
            if (!addedInstanceNames.add(instanceDto.getName())) continue;
            Node.Op instanceNode = this.createInstanceNode(instanceDto);
            instanceTypeNode.addChild(instanceNode);
        }
        return instanceTypeNode;
    }

    public Node.Op createInstanceNode(InstanceDto instanceDto){
        InstanceArtifactData instanceArtifactData = new InstanceArtifactData(instanceDto);
        Artifact.Op<InstanceArtifactData> instanceArtifact = this.entityFactory.createArtifact(instanceArtifactData);
        instanceArtifactMap.put(instanceDto.getId(), instanceArtifact);
        Node.Op instanceNode = this.entityFactory.createNode(instanceArtifact);

        Set<String> addedPropertyNames = new HashSet<>();
        for (PropertyDto propertyDto : instanceDto.getPropertyDtos()) {
            if (!addedPropertyNames.add(propertyDto.getName())) continue;
            Node.Op propertyNode = this.createPropertyNode(propertyDto);
            instanceNode.addChild(propertyNode);
        }
        return instanceNode;
    }

    public Node.Op createPropertyNode(PropertyDto propertyDto){
        PropertyArtifactData propertyArtifactData = new PropertyArtifactData(propertyDto);
        Artifact.Op<PropertyArtifactData> propertyArtifact = this.entityFactory.createArtifact(propertyArtifactData);

        Node.Op propertyNode;
        if (propertyDto instanceof ListPropertyDto || propertyDto.getCardinality() == Cardinality.LIST) {
            propertyNode = this.entityFactory.createOrderedNode(propertyArtifact);
        } else {
            propertyNode = this.entityFactory.createNode(propertyArtifact);
        }

        switch (propertyDto) {
            case SinglePropertyDto singlePropertyDto -> {
                ValueDto<?> valueDto = singlePropertyDto.getValueDto();
                if (valueDto != null) {
                    Node.Op valueNode = this.createValueNode(valueDto);
                    propertyNode.addChild(valueNode);
                }
            }
            case ListPropertyDto listPropertyDto -> {
                for (ValueDto<?> valueDto : listPropertyDto.getValueDtoList()) {
                    Node.Op valueNode = this.createValueNode(valueDto);
                    propertyNode.addChild(valueNode);
                }
            }
            case SetPropertyDto setPropertyDto -> {
                Set<Object> addedArtifacts = new HashSet<>();
                for (ValueDto<?> valueDto : setPropertyDto.getValueDtoSet()) {
                    Node.Op valueNode = this.createValueNode(valueDto);
                    if (addedArtifacts.add(valueNode.getArtifact().getData())) {
                        propertyNode.addChild(valueNode);
                    }
                }
            }
            case MapPropertyDto mapPropertyDto -> {
                Set<Object> addedArtifacts = new HashSet<>();
                for (Map.Entry<String, ValueDto<?>> entry : mapPropertyDto.getValueDtoMap().entrySet()) {
                    Node.Op mapValueNode = this.createMapValueNode(entry);
                    if (addedArtifacts.add(mapValueNode.getArtifact().getData())) {
                        propertyNode.addChild(mapValueNode);
                    }
                }
            }
            default -> throw new RuntimeException("Unknown property type: " + propertyDto.getClass().getSimpleName());
        }

        return propertyNode;
    }

    public Node.Op createMapValueNode(Map.Entry<String, ValueDto<?>> entry){
        ValueArtifactData valueArtifactData = this.createValueArtifactData(entry.getValue());
        MapValueArtifactData mapValueArtifactData = new MapValueArtifactData(entry.getKey(), valueArtifactData);
        Artifact.Op<MapValueArtifactData> mapValueArtifact = this.entityFactory.createArtifact(mapValueArtifactData);

        if (valueArtifactData instanceof ReferenceValueArtifactData) {
            referenceArtifacts.add(mapValueArtifact);
        }

        return this.entityFactory.createNode(mapValueArtifact);
    }

    public Node.Op createValueNode(ValueDto<?> valueDto){
        ValueArtifactData valueArtifactData = this.createValueArtifactData(valueDto);
        Artifact.Op<ValueArtifactData> valueArtifact = this.entityFactory.createArtifact(valueArtifactData);

        if (valueArtifactData instanceof ReferenceValueArtifactData) {
            referenceArtifacts.add(valueArtifact);
        }

        return this.entityFactory.createNode(valueArtifact);
    }

    private ValueArtifactData createValueArtifactData(ValueDto<?> valueDto){
        if (valueDto instanceof ReferenceValueDto referenceValueDto){
            String name = referenceValueDto.getInstanceName();
            if ((name == null || name.isEmpty()) && idToNameMap.containsKey(referenceValueDto.getValue())) {
                name = idToNameMap.get(referenceValueDto.getValue());
                return new ReferenceValueArtifactData(new ReferenceValueDto(referenceValueDto.getValue(), name));
            }
            return new ReferenceValueArtifactData(referenceValueDto);

        } else if (valueDto instanceof SimpleValueDto<?> simpleValueDto){
            return new SimpleValueArtifactData<>(simpleValueDto);
        } else {
            throw new RuntimeException("Unknown value type: " + valueDto.getClass().getSimpleName());
        }
    }
}