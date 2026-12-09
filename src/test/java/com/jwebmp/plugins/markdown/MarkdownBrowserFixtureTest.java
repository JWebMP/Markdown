package com.jwebmp.plugins.markdown;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportProvider;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.structures.NgField;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDevDependency;
import com.jwebmp.core.databind.IConfiguration;
import com.jwebmp.plugins.markdown.config.MarkdownPageConfigurator;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 * <p>
 * {@link Markdown} is an Angular component: it renders a {@code <markdown>} tag and a generated TypeScript field, and the
 * rendering is done by {@code ngx-markdown} inside an Angular application. The page therefore bootstraps a real Angular
 * application in the browser (Angular's JIT compiler, loaded from the packages the plugin declares, instead of the AOT build
 * the Angular Maven plugin would run). What comes from the plugin, unmodified: the {@code <markdown ...>} markup of every
 * scenario, the TypeScript fields it generates, the global scripts and stylesheets of {@link MarkdownPageConfigurator}, the
 * Prism and ngx-markdown imports and providers of its {@code @NgBootImport*} annotations. Only the application shell around
 * them (the root component holding the markup, the import map that lets the browser resolve package names) is written here.
 */
class MarkdownBrowserFixtureTest {

    private static final String ANGULAR = "^22.0.0";
    private static final Class<?> CONFIG = MarkdownPageConfigurator.class;

    /** The plugin's declared packages plus what any Angular application needs to run them (the Angular packages, rxjs, tslib). */
    private static Map<String, String> dependencies() {
        Map<String, String> needed = new TreeMap<>();
        for (TsDependency d : CONFIG.getAnnotationsByType(TsDependency.class)) {
            // mermaid is large and no scenario draws a diagram
            if (!d.value().equals("mermaid")) {
                needed.put(d.value(), d.version());
            }
        }
        // the Angular packages every generated application depends on (INgModule's @TsDependency list), plus the JIT compiler
        needed.put("@angular/core", ANGULAR);
        needed.put("@angular/common", ANGULAR);
        needed.put("@angular/platform-browser", ANGULAR);
        needed.put("@angular/compiler", ANGULAR);
        for (TsDevDependency d : com.jwebmp.core.base.angular.client.services.interfaces.INgModule.class.getAnnotationsByType(TsDevDependency.class)) {
            if (d.value().equals("rxjs") || d.value().equals("tslib")) {
                needed.put(d.value(), d.version());
            }
        }
        return needed;
    }

    private static String q(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    /** A scenario: the real component, rendered. */
    private record Scenario(Markdown<?> component) {
    }

    private static Markdown<?> md(String id, String content) {
        Markdown<?> markdown = new Markdown<>(content);
        markdown.setID(id);
        return markdown;
    }

    /** The application shell around the components' own markup and fields. */
    private static String host(List<Markdown<?>> components, String extraFields) {
        StringBuilder template = new StringBuilder();
        StringBuilder fields = new StringBuilder(extraFields);
        for (Markdown<?> component : components) {
            template.append(component.toTinyString()).append('\n');
            for (IConfiguration configuration : component.getConfigurations()) {
                if (configuration instanceof NgField field) {
                    fields.append("this.").append(field.value()).append('\n');
                }
            }
        }
        assertTrue(fields.toString().contains("this.mdContent_"), "the plugin must have generated its content field: " + fields);

        // global scripts and stylesheets as the asset manager emits them
        List<NgScript> scripts = new ArrayList<>(Arrays.asList(CONFIG.getAnnotationsByType(NgScript.class)));
        scripts.sort(Comparator.comparingInt(NgScript::sortOrder));
        List<NgStyleSheet> styles = new ArrayList<>(Arrays.asList(CONFIG.getAnnotationsByType(NgStyleSheet.class)));
        styles.sort(Comparator.comparingInt(NgStyleSheet::sortOrder));

        // the boot imports: Prism (core, grammars, plugins) are scripts that define the Prism global, in annotation order;
        // everything imported from ngx-markdown is an ES import
        List<String> prismScripts = new ArrayList<>();
        List<String> ngxImports = new ArrayList<>();
        for (NgBootImportReference reference : CONFIG.getAnnotationsByType(NgBootImportReference.class)) {
            if (reference.reference().equals("prismjs") || reference.reference().startsWith("prismjs/")) {
                prismScripts.add("node_modules/" + (reference.reference().equals("prismjs") ? "prismjs/prism" : reference.reference()) + ".js");
            } else if (reference.reference().equals("ngx-markdown")) {
                ngxImports.add(reference.value());
            }
        }
        List<String> providers = Arrays.stream(CONFIG.getAnnotationsByType(NgBootImportProvider.class)).map(NgBootImportProvider::value).toList();
        assertFalse(providers.isEmpty(), "the configurator must supply the ngx-markdown provider");

        StringBuilder head = new StringBuilder("<meta charset=\"utf-8\">\n");
        head.append("<script type=\"importmap\">{\"imports\":{")
                .append("\"@angular/core\":\"/node_modules/@angular/core/fesm2022/core.mjs\",")
                .append("\"@angular/core/rxjs-interop\":\"/node_modules/@angular/core/fesm2022/rxjs-interop.mjs\",")
                .append("\"@angular/core/primitives/di\":\"/node_modules/@angular/core/fesm2022/primitives-di.mjs\",")
                .append("\"@angular/core/primitives/signals\":\"/node_modules/@angular/core/fesm2022/primitives-signals.mjs\",")
                .append("\"@angular/common\":\"/node_modules/@angular/common/fesm2022/common.mjs\",")
                .append("\"@angular/common/http\":\"/node_modules/@angular/common/fesm2022/http.mjs\",")
                .append("\"@angular/platform-browser\":\"/node_modules/@angular/platform-browser/fesm2022/platform-browser.mjs\",")
                .append("\"@angular/compiler\":\"/node_modules/@angular/compiler/fesm2022/compiler.mjs\",")
                .append("\"ngx-markdown\":\"/node_modules/ngx-markdown/fesm2022/ngx-markdown.mjs\",")
                .append("\"marked-katex-extension\":\"/node_modules/marked-katex-extension/lib/index.esm.js\",")
                .append("\"katex\":\"/node_modules/katex/dist/katex.mjs\",")
                .append("\"marked\":\"/node_modules/marked/lib/marked.esm.js\",")
                .append("\"rxjs\":\"/node_modules/rxjs/dist/esm/index.js\",")
                .append("\"rxjs/operators\":\"/node_modules/rxjs/dist/esm/operators/index.js\",")
                .append("\"tslib\":\"/node_modules/tslib/tslib.es6.mjs\"")
                .append("}}</script>\n");
        for (NgStyleSheet style : styles) {
            head.append("<link rel=\"stylesheet\" href=\"/").append(style.value()).append("\">\n");
        }
        head.append("<link rel=\"stylesheet\" href=\"/node_modules/prismjs/themes/prism.css\">\n");
        for (NgScript script : scripts) {
            head.append("<script src=\"/").append(script.value()).append("\"></script>\n");
        }
        for (String script : prismScripts) {
            head.append("<script src=\"/").append(script).append("\"></script>\n");
        }

        String module = """
                import '@angular/compiler';
                import { Component, ChangeDetectorRef, inject } from '@angular/core';
                import { bootstrapApplication } from '@angular/platform-browser';
                import { MarkdownComponent, %s } from 'ngx-markdown';
                const TEMPLATE = %s;
                class App {
                  constructor() {
                    this.cdr = inject(ChangeDetectorRef);
                %s
                  }
                }
                Component({ selector: 'app-root', template: TEMPLATE, imports: [MarkdownComponent] })(App);
                try {
                  const appRef = await bootstrapApplication(App, { providers: [ %s ] });
                  const instance = appRef.components[0].instance;
                  // the application is zoneless: a plain field change must mark the view for check, as the generated application's event handlers do
                  window.__app = { instance, update: (change) => { change(instance); instance.cdr.markForCheck(); appRef.tick(); } };
                  window.__bootstrapped = true;
                } catch (e) { window.__bootstrapError = String(e && e.message || e); throw e; }
                """.formatted(String.join(", ", ngxImports), q(template.toString()), fields, String.join(", ", providers));
        // the module is inlined in the page here (a generated application ships it as a bundled .js file), so a literal
        // closing script tag inside a content field must not end the inline script
        module = module.replace("</script", "<\\/script");

        return "<!DOCTYPE html>\n<html>\n<head>\n" + head + "</head>\n<body>\n<app-root></app-root>\n<script type=\"module\">\n" + module + "</script>\n</body>\n</html>\n";
    }

    @Test
    @DisplayName("Rendering, escaping, language fallback and empty/large input")
    void contentFixture() {
        String basic = """
                # Heading One

                Some *emphasis*, **strong** and `inline code`.

                - first
                - second

                [a link](https://example.org/x)

                ```java
                class A { int x = 1; }
                ```
                """;
        String hostile = """
                <script>window.__mdXss = 1</script>

                <img src="data:image/gif;base64,AAAA" onerror="window.__mdXss = 2" id="evilimg">

                [js link](javascript:window.__mdXss=3)

                <a href="javascript:window.__mdXss=4" id="evil">evil</a>

                <div onclick="window.__mdXss=6" id="clicker">click</div>

                <iframe src="javascript:window.__mdXss=5" id="evilframe"></iframe>

                Plain <b>bold</b> text and a < b && c > d.
                """;
        String unsafe = """
                <img src="data:image/gif;base64,AAAA" onerror="window.__mdUnsafe = 1" id="unsafeimg">

                <div onclick="window.__mdUnsafe = 2" id="unsafeclick">click</div>
                """;
        String fences = """
                ```notalanguage
                keep <b>this</b> as text
                ```

                ```javascript
                const a = 1;
                ```

                ```
                no language at all
                ```

                | a | b |
                |---|---|
                | 1 | 2 |
                """;
        StringBuilder large = new StringBuilder();
        for (int i = 0; i < 1500; i++) {
            large.append("Paragraph ").append(i).append(" with **bold**\n\n");
        }
        large.append("```java\n").append("int v = 0;\n".repeat(1500)).append("```\n");

        Markdown<?> unsafeComponent = md("unsafe", unsafe);
        unsafeComponent.setDisableSanitizer(true);
        Markdown<?> inline = md("inline", "plain **bold** inline");
        inline.setInline(true);
        Markdown<?> lines = md("lines", "```javascript\nconst a = 1;\nconst b = 2;\nconst c = 3;\n```\n");
        lines.setLineNumbers(true).setStart(5);
        Markdown<?> emoji = md("emoji", "smile :smile: done");
        emoji.setEmoji(true);
        Markdown<?> noEmoji = md("noemoji", "smile :smile: done");
        Markdown<?> katex = md("katex", "Inline $E=mc^2$ and\n\n$$\\int_0^1 x\\,dx$$\n");
        katex.setKatex(true);
        Markdown<?> noKatex = md("nokatex", "Inline $E=mc^2$ only");
        Markdown<?> clipboard = md("clipboard", "```javascript\nconst copied = 1;\n```\n");
        clipboard.setClipboard(true);

        // text that is special in the generated TypeScript template literal and in Markdown itself
        Markdown<?> literal = md("literal", "template ${window.__tsInjected = 1} and a lone backtick ` and \\n kept, path C:\\temp\\new\n\n"
                + "<!-- a comment -->\n\nend");
        List<Markdown<?>> components = new ArrayList<>(List.of(
                md("basic", basic), md("hostile", hostile), unsafeComponent, md("fences", fences),
                md("empty", ""), md("blank", "   \n\n  "), md("large", large.toString()),
                inline, lines, emoji, noEmoji, katex, noKatex, clipboard, literal));
        // content from a component field the application owns, updated after load
        components.add(Markdown.fromData("liveDoc").setID("live"));
        // content fetched from a url
        components.add(Markdown.fromSource("/doc.md").setID("remote"));
        components.add(Markdown.fromSource("/missing.md").setID("remotemissing"));
        BrowserFixture.write("markdown-content", host(components, "this.liveDoc = '# Live one';\n"), dependencies());
    }
}
