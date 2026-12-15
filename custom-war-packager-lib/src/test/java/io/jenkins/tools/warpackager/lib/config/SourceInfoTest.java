package io.jenkins.tools.warpackager.lib.config;

import org.junit.Test;
import org.jvnet.hudson.test.For;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

/**
 * Verifies source type detection in {@link SourceInfo}.
 */
@For(SourceInfo.class)
public class SourceInfoTest {

    @Test
    public void shouldDetectMavenRepoSource() {
        SourceInfo source = new SourceInfo();
        source.version = "1.9";
        assertEquals(SourceInfo.Type.MAVEN_REPO, source.getType());
        assertEquals("1.9", source.toString());
    }

    @Test
    public void shouldDetectGitSource() {
        SourceInfo source = new SourceInfo();
        source.git = "https://github.com/jenkinsci/durable-task-plugin.git";
        source.branch = "master";
        assertEquals(SourceInfo.Type.GIT, source.getType());
        assertEquals("git: https://github.com/jenkinsci/durable-task-plugin.git, checkout: master", source.toString());
    }

    @Test
    public void shouldDetectFilesystemSource() {
        SourceInfo source = new SourceInfo();
        source.dir = "scripts";
        assertEquals(SourceInfo.Type.FILESYSTEM, source.getType());
        assertEquals("filesystem: scripts", source.toString());
    }

    @Test
    public void shouldDetectUrlSource() {
        SourceInfo source = new SourceInfo();
        source.url = "https://example.com/plugins/commercial-plugin.hpi";
        assertEquals(SourceInfo.Type.URL, source.getType());
        assertEquals("url: https://example.com/plugins/commercial-plugin.hpi", source.toString());
        assertFalse("URL source is not a released Maven version", source.isReleasedVersion());
        assertNull("URL source has no checkout ID", source.getCheckoutId());
    }

    @Test
    public void shouldReportUnknownSourceIfNothingIsDefined() {
        assertEquals(SourceInfo.Type.UNKNOWN, new SourceInfo().getType());
    }
}
