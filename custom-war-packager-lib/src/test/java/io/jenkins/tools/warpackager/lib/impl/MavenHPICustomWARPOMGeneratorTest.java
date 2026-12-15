package io.jenkins.tools.warpackager.lib.impl;

import io.jenkins.tools.warpackager.lib.config.Config;
import io.jenkins.tools.warpackager.lib.config.ConfigTest;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Model;
import org.junit.Test;
import org.jvnet.hudson.test.For;

import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@For(MavenHPICustomWARPOMGenerator.class)
public class MavenHPICustomWARPOMGeneratorTest {

    @Test
    public void shouldUseHpiTypeForPluginsFromUrl() throws Exception {
        URL resource = ConfigTest.class.getResource("urlSource.yml");
        assertNotNull("Test resource is missing", resource);
        Config cfg = Config.loadConfig(new File(resource.toURI()));

        Map<String, String> versionOverrides = new HashMap<>();
        versionOverrides.put("jenkins-war", "256.0-2020-01-01-SNAPSHOT");
        versionOverrides.put("commercial-plugin", "256.0-2020-01-01-SNAPSHOT");
        Model model = new MavenHPICustomWARPOMGenerator(cfg, "-prebuild").generatePOM(versionOverrides);

        Dependency fromUrl = findDependency(model, "commercial-plugin");
        assertEquals("hpi", fromUrl.getType());
        assertEquals("256.0-2020-01-01-SNAPSHOT", fromUrl.getVersion());

        Dependency released = findDependency(model, "matrix-project");
        assertEquals("jar", released.getType());
        assertEquals("1.9", released.getVersion());
    }

    private static Dependency findDependency(Model model, String artifactId) {
        for (Dependency dep : model.getDependencies()) {
            if (artifactId.equals(dep.getArtifactId())) {
                return dep;
            }
        }
        throw new AssertionError("Dependency is missing in the POM: " + artifactId);
    }
}
