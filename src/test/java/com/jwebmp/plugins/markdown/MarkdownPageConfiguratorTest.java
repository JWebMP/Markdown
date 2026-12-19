package com.jwebmp.plugins.markdown;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportProvider;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDevDependency;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.markdown.config.MarkdownPageConfigurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the npm dependencies, assets and bootstrap providers contributed by the Markdown plugin.
 * <p>
 * The peer ranges asserted here are those declared by {@code ngx-markdown@22.1.1}: marked ^17 || ^18,
 * katex &gt;=0.16 &lt;0.19, mermaid &gt;=10.6 &lt;12, emoji-toolkit &gt;=8 &lt;12, prismjs ^1.30.0, clipboard ^2.0.11.
 * A version outside these ranges makes {@code npm install} fail with ERESOLVE, so they are guarded explicitly.
 */
class MarkdownPageConfiguratorTest {
    private static final Pattern FIRST_NUMBER = Pattern.compile("([0-9]+)(?:[.]([0-9]+))?");

    private static Map<String, String> dependencies() {
        return Arrays.stream(MarkdownPageConfigurator.class.getAnnotationsByType(TsDependency.class))
                .collect(Collectors.toMap(TsDependency::value, TsDependency::version));
    }

    @AfterEach
    void restoreEnabledFlag() {
        MarkdownPageConfigurator.enabled = true;
    }

    @Test
    void contributesTheNpmLibrariesNgxMarkdownNeeds() {
        Map<String, String> deps = dependencies();
        assertEquals(
                java.util.Set.of("ngx-markdown", "marked", "prismjs", "mermaid", "katex", "marked-katex-extension", "emoji-toolkit",
                        "clipboard"),
                deps.keySet());
        assertEquals("^22.1.1", deps.get("ngx-markdown"));
    }

    @Test
    void contributesTypeDeclarationsAsDevDependencies() {
        Map<String, String> dev = Arrays.stream(MarkdownPageConfigurator.class.getAnnotationsByType(TsDevDependency.class))
                .collect(Collectors.toMap(TsDevDependency::value, TsDevDependency::version));
        assertEquals(java.util.Set.of("@types/prismjs", "@types/katex"), dev.keySet());
    }

    @Test
    void declaredVersionsStayInsideTheNgxMarkdownPeerRanges() {
        Map<String, String> deps = dependencies();

        int markedMajor = major(deps.get("marked"));
        assertTrue(markedMajor == 17 || markedMajor == 18, "marked " + deps.get("marked"));

        assertEquals("11.14.0", deps.get("mermaid"), "mermaid must stay pinned below 12 (peer < 12.0.0)");
        assertTrue(major(deps.get("mermaid")) < 12);

        assertTrue(deps.get("katex").contains("<0.19.0"), "katex must keep the upper bound " + deps.get("katex"));
        assertEquals("^5.0.0", deps.get("marked-katex-extension"), "ngx-markdown 22 peer range, needed by <markdown katex>");
        assertTrue(major(deps.get("emoji-toolkit")) < 12, deps.get("emoji-toolkit"));
        assertTrue(deps.get("prismjs").contains("1.30"), deps.get("prismjs"));
        assertTrue(deps.get("clipboard").contains("2.0.11"), deps.get("clipboard"));
    }

    @Test
    void mermaidPinOverridesTransitiveVersions() {
        TsDependency mermaid = Arrays.stream(MarkdownPageConfigurator.class.getAnnotationsByType(TsDependency.class))
                .filter(d -> d.value().equals("mermaid"))
                .findFirst()
                .orElseThrow();
        assertTrue(mermaid.overrides());
    }

    @Test
    void contributesAssetsFromNodeModulesOnly() {
        var styles = Arrays.stream(MarkdownPageConfigurator.class.getAnnotationsByType(NgStyleSheet.class))
                .map(NgStyleSheet::value).collect(Collectors.toList());
        var scripts = Arrays.stream(MarkdownPageConfigurator.class.getAnnotationsByType(NgScript.class))
                .map(NgScript::value).collect(Collectors.toList());

        assertTrue(styles.contains("node_modules/katex/dist/katex.min.css"), styles.toString());
        assertTrue(styles.contains("node_modules/prismjs/plugins/line-numbers/prism-line-numbers.css"));
        assertTrue(scripts.contains("node_modules/katex/dist/katex.min.js"), scripts.toString());
        assertTrue(scripts.contains("node_modules/emoji-toolkit/lib/js/joypixels.min.js"));
        assertTrue(scripts.contains("node_modules/mermaid/dist/mermaid.min.js"));
        assertTrue(scripts.contains("node_modules/clipboard/dist/clipboard.min.js"));
        for (String asset : styles) {
            assertTrue(asset.startsWith("node_modules/"), asset);
            assertFalse(asset.contains("://"), "CDN reference: " + asset);
        }
        for (String asset : scripts) {
            assertTrue(asset.startsWith("node_modules/"), asset);
            assertFalse(asset.contains("://"), "CDN reference: " + asset);
        }
    }

    @Test
    void bootstrapsProvideMarkdownWithMermaidAndClipboardOptions() {
        String provider = MarkdownPageConfigurator.class.getAnnotation(NgBootImportProvider.class).value();
        assertTrue(provider.startsWith("provideMarkdown("), provider);
        assertTrue(provider.contains("MERMAID_OPTIONS"), provider);
        assertTrue(provider.contains("CLIPBOARD_OPTIONS"), provider);
        assertTrue(provider.contains("startOnLoad: false"), provider);
    }

    @Test
    void enabledFlagControlsTheConfiguratorAndConfigureIsANoOp() {
        MarkdownPageConfigurator configurator = new MarkdownPageConfigurator();
        assertTrue(configurator.enabled());
        MarkdownPageConfigurator.enabled = false;
        assertFalse(configurator.enabled());

        Page<?> page = new Page<>();
        String before = page.toString(true);
        assertSame(page, configurator.configure(page));
        assertEquals(before, page.toString(true));
    }

    @Test
    void isRegisteredAsAnIPageConfiguratorService() throws Exception {
        try (var in = MarkdownPageConfigurator.class.getResourceAsStream(
                "/META-INF/services/com.jwebmp.core.services.IPageConfigurator")) {
            assertNotNull(in, "service registration file is missing");
            String registration = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(registration.contains(MarkdownPageConfigurator.class.getName()), registration);
        }
        var descriptor = MarkdownPageConfigurator.class.getModule().getDescriptor();
        if (descriptor != null) {
            assertTrue(descriptor.provides().stream()
                    .anyMatch(p -> p.service().equals(IPageConfigurator.class.getName())
                            && p.providers().contains(MarkdownPageConfigurator.class.getName())));
        }
    }

    private static int major(String range) {
        Matcher m = FIRST_NUMBER.matcher(range);
        assertTrue(m.find(), range);
        return Integer.parseInt(m.group(1));
    }
}
