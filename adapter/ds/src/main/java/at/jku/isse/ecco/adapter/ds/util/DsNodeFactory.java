package at.jku.isse.ecco.adapter.ds.util;

import at.jku.isse.designspace.core.foundation.Cardinality;
import at.jku.isse.designspace.variant.dto.*;
import at.jku.isse.ecco.adapter.ds.artifacts.*;
import at.jku.isse.ecco.artifact.Artifact;
import at.jku.isse.ecco.dao.EntityFactory;
import at.jku.isse.ecco.tree.Node;

import java.util.HashMap;
import java.util.Map;

public class DsNodeFactory {

    private final EntityFactory entityFactory;
    private final Map<Long, String> idToNameMap = new HashMap<>();

    public DsNodeFactory(EntityFactory entityFactory){
        this.entityFactory = entityFactory;
    }

    public void setupIdToNameMap(FolderDto folderDto) {
        idToNameMap.clear();
        if (folderDto.getInstanceTypeDtos() != null) {
            for (InstanceTypeDto typeDto : folderDto.getInstanceTypeDtos()) {
                if (typeDto.getInstanceDtos() != null) {
                    for (InstanceDto instDto : typeDto.getInstanceDtos()) {
                        idToNameMap.put(instDto.getId(), instDto.getName());
                        System.out.println("[ADAPTER DEBUG] Factory cached ID mapping: " + instDto.getId() + " -> " + instDto.getName());
                    }
                }
            }
        }
    }

    public Node.Op createInstanceTypeNode(InstanceTypeDto instanceTypeDto){
        InstanceTypeArtifactData instanceTypeArtifactData = new InstanceTypeArtifactData(instanceTypeDto);
        Artifact.Op<InstanceTypeArtifactData> instanceTypeArtifact = this.entityFactory.createArtifact(instanceTypeArtifactData);
        Node.Op instanceTypeNode = this.entityFactory.createNode(instanceTypeArtifact);

        for (InstanceDto instanceDto : instanceTypeDto.getInstanceDtos()) {
            Node.Op instanceNode = this.createInstanceNode(instanceDto);
            instanceTypeNode.addChild(instanceNode);
        }
        return instanceTypeNode;
    }

    public Node.Op createInstanceNode(InstanceDto instanceDto){
        InstanceArtifactData instanceArtifactData = new InstanceArtifactData(instanceDto);
        Artifact.Op<InstanceArtifactData> instanceArtifact = this.entityFactory.createArtifact(instanceArtifactData);
        Node.Op instanceNode = this.entityFactory.createNode(instanceArtifact);

        for (PropertyDto propertyDto : instanceDto.getPropertyDtos()) {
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
            System.out.println("[ADAPTER DEBUG] Creating ORDERED node for property: " + propertyDto.getName());
            propertyNode = this.entityFactory.createOrderedNode(propertyArtifact);
        } else {
            propertyNode = this.entityFactory.createNode(propertyArtifact);
        }

        if (propertyDto instanceof SinglePropertyDto singlePropertyDto){
            ValueDto valueDto = singlePropertyDto.getValueDto();
            if (valueDto != null) {
                Node.Op valueNode = this.createValueNode(valueDto);
                propertyNode.addChild(valueNode);
            }
        } else if (propertyDto instanceof ListPropertyDto listPropertyDto){
            for (ValueDto<?> valueDto : listPropertyDto.getValueDtoList()) {
                Node.Op valueNode = this.createValueNode(valueDto);
                propertyNode.addChild(valueNode);
            }
        } else if(propertyDto instanceof SetPropertyDto setPropertyDto) {
            for (ValueDto<?> valueDto : setPropertyDto.getValueDtoSet()) {
                Node.Op valueNode = this.createValueNode(valueDto);
                propertyNode.addChild(valueNode);
            }
        } else if (propertyDto instanceof MapPropertyDto mapPropertyDto){
            for (Map.Entry<String, ValueDto> entry : mapPropertyDto.getValueDtoMap().entrySet()) {
                Node.Op mapValueNode = this.createMapValueNode(entry);
                propertyNode.addChild(mapValueNode);
            }
        } else {
            throw new RuntimeException("Unknown property type: " + propertyDto.getClass().getSimpleName());
        }

        return propertyNode;
    }

    public Node.Op createMapValueNode(Map.Entry<String, ValueDto> entry){
        ValueArtifactData valueArtifactData = this.createValueArtifactData(entry.getValue());
        MapValueArtifactData mapValueArtifactData = new MapValueArtifactData(entry.getKey(), valueArtifactData);
        Artifact.Op<MapValueArtifactData> mapValueArtifact = this.entityFactory.createArtifact(mapValueArtifactData);
        return this.entityFactory.createNode(mapValueArtifact);
    }

    public Node.Op createValueNode(ValueDto<?> valueDto){
        ValueArtifactData valueArtifactData = this.createValueArtifactData(valueDto);
        Artifact.Op<ValueArtifactData> valueArtifact = this.entityFactory.createArtifact(valueArtifactData);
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
            Object val = simpleValueDto.getValue();
            if (val instanceof Number) {
                long possibleId = ((Number) val).longValue();
                if (idToNameMap.containsKey(possibleId)) {
                    return new ReferenceValueArtifactData(new ReferenceValueDto(possibleId, idToNameMap.get(possibleId)));
                }
            }
            return new SimpleValueArtifactData(simpleValueDto);

        } else {
            throw new RuntimeException("Unknown value type: " + valueDto.getClass().getSimpleName());
        }
    }
}