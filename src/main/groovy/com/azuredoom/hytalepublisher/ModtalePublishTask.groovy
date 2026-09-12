package com.azuredoom.hytalepublisher

import org.gradle.api.GradleException
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Publishing uploads files to Modtale and should always execute when requested.")
abstract class ModtalePublishTask extends AbstractPublishTask {

	@Internal
	ModtaleConfig modtaleConfig

	@TaskAction
	void publish() {
		def cfg = modtaleConfig

		if (!cfg.projectId) throw new GradleException("[HytalePublisher] modtale.projectId must be set.")

		def key         = credentials().require(cfg.apiKeyProp, cfg.apiKeyEnv, "Modtale API key")
		def jar         = resolveJar()
		def log         = readChangelog()
		def curl        = curlExe()
		def gameVersion = resolveGameVersion(cfg.patchline)

		logger.info("[HytalePublisher] Modtale resolved game version: {}", gameVersion)

		def changelogFile = File.createTempFile("hytalepublisher-modtale-changelog-", ".md")
		changelogFile.text = log
		changelogFile.deleteOnExit()

		def args = [
			curl,
			"-sS",
			"-X",
			"POST",
			"https://api.modtale.net/api/v1/projects/${cfg.projectId}/versions",
			"-H",
			"X-MODTALE-KEY: ${key}",
			"-F",
			"file=@${jar.absolutePath}",
			"-F",
			"versionNumber=${projectVersion.get()}",
			"-F",
			"channel=${releaseType.get().toUpperCase()}",
			"-F",
			"gameVersions=${gameVersion}",
			"-F",
			"changelog=<${changelogFile.absolutePath}",
			"-w",
			"\n%{http_code}",
		] as List<String>

		if (cfg.replaceExisting) {
			args += ['-F', 'replaceExisting=true']
		}

		cfg.dependencies.each { dep ->
			def entry = dep.optional
					? "${dep.id}:${dep.version}:optional"
					: "${dep.id}:${dep.version}"
			logger.info("[HytalePublisher] Modtale dependency entry: {}", entry)
			args += ['-F', "modIds=${entry}"]
		}

		def response = execCapture(args)
		def lines    = response.trim().split('\n') as List
		def httpCode = lines.last().trim()
		def body     = lines.dropRight(1).join('\n').trim()

		if (!httpCode.startsWith('2')) {
			throw new GradleException(
			"[HytalePublisher] Modtale upload failed with HTTP ${httpCode}.\n\n${body}"
			)
		}

		logger.lifecycle("[HytalePublisher] Successfully published to Modtale: ${projectName.get()} ${projectVersion.get()}")
	}
}