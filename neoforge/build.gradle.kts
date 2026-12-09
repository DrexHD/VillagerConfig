plugins {
	`multiloader-loader`
	id("net.neoforged.moddev") version "2.0.150"
}

neoForge {
	version = versionedProp("neoforge")

	accessTransformers.from(project.file("src/main/resources/META-INF/accesstransformer.cfg"))

	runs {
		register("client") {
			client()
			ideName = "NeoForge Client (${project.path})"
			gameDirectory = project.file("run")
		}
		register("server") {
			server()
			ideName = "NeoForge Server (${project.path})"
			gameDirectory = project.file("run")
		}
	}

	mods {
		register("villagerconfig") {
			sourceSet(sourceSets.main.get())
		}
	}
}

dependencies {
	implementation(jarJar("blue.endless:jankson:${versionedProp("jankson")}")!!)
	implementation("me.shedaniel.cloth:cloth-config-neoforge:${versionedProp("cloth_config")}")
}

sourceSets.main {
	resources.srcDir("src/generated/resources")
}

tasks {
	processResources {
		exclude("villagerconfig.accesswidener")
	}
}

publishMods {
	file.set(tasks.jar.get().archiveFile)
}
