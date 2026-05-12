package at.jku.isse.ecco.adapter.ds;

import at.jku.isse.designspace.variant.dto.*;
import at.jku.isse.ecco.adapter.ArtifactWriter;
import at.jku.isse.ecco.adapter.dispatch.PluginArtifactData;
import at.jku.isse.ecco.adapter.ds.util.DsDtoFactory;
import at.jku.isse.ecco.service.listener.WriteListener;
import at.jku.isse.ecco.tree.Node;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class DSFileWriter implements ArtifactWriter<Set<Node>, Path> {

	public static final String CONFLICTS_FILE_NAME = "conflicts.json";
	public static final String MISSING_FILE_NAME   = "missing.json";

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

			if (pluginNode.getArtifact() != null
					&& pluginNode.getArtifact().getData() instanceof PluginArtifactData pluginData) {
				fileName = pluginData.getPath().toString();
			} else {
				System.err.println("Warning: Top node missing PluginArtifactData. Defaulting to: " + fileName);
			}

			Path outputPath = base.resolve(fileName);
			output.add(outputPath);
			writeFolderDto(base, outputPath, pluginNode.getChildren());
		}

		addIfExists(base.resolve(CONFLICTS_FILE_NAME), output);
		addIfExists(base.resolve(MISSING_FILE_NAME),   output);

		return output.toArray(new Path[0]);
	}

	private static void addIfExists(Path path, List<Path> output) {
		if (path.toFile().exists() && path.toFile().length() > 0) {
			output.add(path);
		}
	}
	private void writeFolderDto(Path base, Path outputPath, List<? extends Node> instanceTypeNodes) {
		try {
			DsDtoFactory.currentConflicts.clear();
			DsDtoFactory.currentMissingFeatures.clear();

			Set<InstanceTypeDto> instanceTypeDtos = new HashSet<>();
			for (Node instanceTypeNode : instanceTypeNodes) {
				try {
					instanceTypeDtos.add(DsDtoFactory.createInstanceTypeDto(instanceTypeNode));
				} catch (Throwable e) {
					System.err.println("Warning: Failed to parse ECCO node into DTO: " + e.getMessage());
				}
			}

			FolderDto folderDto = new FolderDto("root", instanceTypeDtos, new ArrayList<>());
			Gson gson = new GsonBuilder().create();

			try (FileWriter fw = new FileWriter(outputPath.toFile())) {
				fw.write(gson.toJson(folderDto));
			}

			writeSidecarFile(base.resolve(CONFLICTS_FILE_NAME),
					DsDtoFactory.currentConflicts, gson);

			writeSidecarFile(base.resolve(MISSING_FILE_NAME),
					DsDtoFactory.currentMissingFeatures, gson);

		} catch (Throwable t) {
			System.err.println("CRITICAL ERROR IN DSFileWriter: " + t.getMessage());
			try (FileWriter fw = new FileWriter(outputPath.toFile())) {
				fw.write("{\"name\":\"ERROR_" + t.getClass().getSimpleName()
						+ "\",\"instanceTypeDtos\":[],\"subFolders\":[]}");
			} catch (IOException ignored) {
			}
		}
	}

	private static void writeSidecarFile(Path path, List<?> data, Gson gson) {
		if (data != null && !data.isEmpty()) {
			try (FileWriter fw = new FileWriter(path.toFile())) {
				fw.write(gson.toJson(data));
				System.out.println("[DSFileWriter] Wrote " + path.getFileName()
						+ " (" + data.size() + " entries)");
			} catch (IOException e) {
				System.err.println("[DSFileWriter] Failed to write " + path.getFileName()
						+ ": " + e.getMessage());
			}
		} else {
			if (path.toFile().exists()) {
				path.toFile().delete();
			}
		}
	}

	private final Collection<WriteListener> listeners = new ArrayList<>();

	@Override
	public void addListener(WriteListener listener)    { this.listeners.add(listener); }

	@Override
	public void removeListener(WriteListener listener) { this.listeners.remove(listener); }
}