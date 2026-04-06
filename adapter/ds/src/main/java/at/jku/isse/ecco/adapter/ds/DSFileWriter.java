package at.jku.isse.ecco.adapter.ds;

import at.jku.isse.designspace.variant.dto.*;
import at.jku.isse.ecco.adapter.ArtifactWriter;
import at.jku.isse.ecco.adapter.dispatch.PluginArtifactData;
import at.jku.isse.ecco.adapter.ds.util.DsDtoFactory;
import at.jku.isse.ecco.adapter.ds.artifacts.SimpleValueArtifactData;
import at.jku.isse.ecco.service.listener.WriteListener;
import at.jku.isse.ecco.tree.Node;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class DSFileWriter implements ArtifactWriter<Set<Node>, Path> {

	@Override
	public String getPluginId() {
		return DSPlugin.class.getName();
	}

	@Override
	public Path[] write(Set<Node> input) {
		return this.write(Paths.get("."), input);
	}

	@Override
	public Path[] write(Path base, Set<Node> input) {
		List<Path> output = new ArrayList<>();

		for (Node pluginNode : input) {
			String fileName = "checkout.desp";

			if (pluginNode.getArtifact() != null && pluginNode.getArtifact().getData() instanceof PluginArtifactData pluginArtifactData) {
				fileName = pluginArtifactData.getPath().toString();
			} else {
				System.err.println("Warning: Top node missing PluginArtifactData due to ECCO merge. Defaulting to: " + fileName);
			}

			Path outputPath = base.resolve(fileName);

			if (fileName.endsWith("resolutions.json")) {
				Map<String, String> resolutions = new HashMap<>();

				for (Node keyNode : pluginNode.getChildren()) {
					if (keyNode.getArtifact() != null && keyNode.getArtifact().getData() instanceof SimpleValueArtifactData) {
						String key = ((SimpleValueArtifactData) keyNode.getArtifact().getData()).getValue().toString();

						if (!keyNode.getChildren().isEmpty()) {
							Node valueNode = keyNode.getChildren().get(0);
							if (valueNode.getArtifact() != null && valueNode.getArtifact().getData() instanceof SimpleValueArtifactData) {
								String value = ((SimpleValueArtifactData) valueNode.getArtifact().getData()).getValue().toString();
								resolutions.put(key, value);
							}
						}
					}
				}

				try {
					Files.write(outputPath, new Gson().toJson(resolutions).getBytes());
					output.add(outputPath);
				} catch (IOException e) {
					e.printStackTrace();
				}
				continue;
			}
			output.add(outputPath);
			this.writeFolderDto(base, outputPath, pluginNode.getChildren());
		}

		Path conflictsPath = base.resolve("conflicts.json");
		if (conflictsPath.toFile().exists() && conflictsPath.toFile().length() > 0) {
			output.add(conflictsPath);
		}

		return output.toArray(new Path[0]);
	}

	private void writeFolderDto(Path base, Path outputPath, List<? extends Node> instanceTypeNodes) {
		try {
			DsDtoFactory.currentConflicts.clear();
			Set<InstanceTypeDto> instanceTypeDtos = new HashSet<>();

			for (Node instanceTypeNode : instanceTypeNodes) {
				try {
					instanceTypeDtos.add(DsDtoFactory.createInstanceTypeDto(instanceTypeNode));
				} catch (Throwable e) {
					System.err.println("Warning: Failed to parse ECCO node: " + e.getMessage());
				}
			}

			FolderDto folderDto = new FolderDto("root", instanceTypeDtos, new ArrayList<>());
			Gson gson = new GsonBuilder().create();

			try (FileWriter fileWriter = new FileWriter(outputPath.toFile())) {
				fileWriter.write(gson.toJson(folderDto));
			}

			Path conflictsPath = base.resolve("conflicts.json");
			if (DsDtoFactory.currentConflicts != null && !DsDtoFactory.currentConflicts.isEmpty()) {
				try (FileWriter fileWriter = new FileWriter(conflictsPath.toFile())) {
					fileWriter.write(gson.toJson(DsDtoFactory.currentConflicts));
				}
			} else {
				if (conflictsPath.toFile().exists()) {
					conflictsPath.toFile().delete();
				}
			}

		} catch (Throwable t) {
			System.err.println("CRITICAL ERROR IN DSFileWriter: " + t.getMessage());
			t.printStackTrace();

			try (FileWriter fileWriter = new FileWriter(outputPath.toFile())) {
				fileWriter.write("{\"name\":\"ERROR_" + t.getClass().getSimpleName() + "\",\"instanceTypeDtos\":[],\"subFolders\":[]}");
			} catch (IOException e) {
			}
		}
	}

	private Collection<WriteListener> listeners = new ArrayList<>();

	@Override
	public void addListener(WriteListener listener) {
		this.listeners.add(listener);
	}

	@Override
	public void removeListener(WriteListener listener) {
		this.listeners.remove(listener);
	}
}