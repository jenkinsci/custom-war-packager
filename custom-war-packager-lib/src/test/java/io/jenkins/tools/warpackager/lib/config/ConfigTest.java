package io.jenkins.tools.warpackager.lib.config;

import org.junit.Test;
import org.jvnet.hudson.test.For;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Verifies the configuration management in the library
 * @author Oleg Nenashev
 */
@For(Config.class)
public class ConfigTest {

    @Test
    public void shouldBeAbleToLoadDefaultsFromSample() throws Exception {
        Config cfg = Config.loadDemoConfig();
        assertEquals("mywar", cfg.bundle.artifactId);
        assertEquals("jenkins-war", cfg.war.artifactId);
        assertNotNull("Build settings should be initialized with defaults", cfg.buildSettings);
    }

    @Test
    public void shouldLoadUrlSources() throws Exception {
        URL resource = ConfigTest.class.getResource("urlSource.yml");
        assertNotNull("Test resource is missing", resource);
        Config cfg = Config.loadConfig(new File(resource.toURI()));

        assertEquals(SourceInfo.Type.URL, cfg.war.source.getType());
        assertEquals("https://get.jenkins.io/war-stable/2.235.1/jenkins.war", cfg.war.source.url);
        assertTrue("WAR from URL should be processed by the builder", cfg.war.isNeedsBuild());

        DependencyInfo released = cfg.findPlugin("matrix-project");
        assertNotNull(released);
        assertEquals(SourceInfo.Type.MAVEN_REPO, released.source.getType());

        DependencyInfo fromUrl = cfg.findPlugin("commercial-plugin");
        assertNotNull(fromUrl);
        assertEquals(SourceInfo.Type.URL, fromUrl.source.getType());
        assertEquals("https://example.com/plugins/commercial-plugin.hpi", fromUrl.source.url);
        assertTrue("Plugin from URL should be processed by the builder", fromUrl.isNeedsBuild());
    }
}
