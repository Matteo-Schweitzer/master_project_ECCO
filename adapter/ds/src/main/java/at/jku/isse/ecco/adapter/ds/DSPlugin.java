package at.jku.isse.ecco.adapter.ds;

import at.jku.isse.ecco.adapter.ArtifactPlugin;
import com.google.inject.Module;

public class DSPlugin extends ArtifactPlugin {

	private final at.jku.isse.ecco.adapter.ds.DSModule module = new at.jku.isse.ecco.adapter.ds.DSModule();

	@Override
	public String getPluginId() {
		return DSPlugin.class.getName();
	}

	@Override
	public Module getModule() {
		return this.module;
	}

	@Override
	public String getName() {
		return "DSArtifactPlugin";
	}

	@Override
	public String getDescription() {
		return "DesignSpace Artifact Plugin";
	}

}