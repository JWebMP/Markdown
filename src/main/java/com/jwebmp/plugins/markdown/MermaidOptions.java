package com.jwebmp.plugins.markdown;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import lombok.Getter;
/**
 * Configuration options for the Mermaid diagramming plugin within ngx-markdown.
 * <p>
 * Maps to {@code MermaidAPI.MermaidConfig} used in the mermaid configuration.
 * Can be provided globally via {@code provideMarkdown({ mermaidOptions: ... })}
 * or per-component via {@code [mermaidOptions]}.
 * </p>
 *
 * <h2>Usage</h2>
 * <pre>
 * MermaidOptions opts = new MermaidOptions();
 * opts.setDarkMode(true);
 * opts.setLook("handDrawn");
 * opts.setTheme("dark");
 *
 * Markdown md = new Markdown("```mermaid\ngraph TD; A-->B;\n```");
 * md.setMermaid(true);
 * md.setMermaidOptions(opts);
 * </pre>
 *
 * @param <J> self-referencing generic type for fluent API
 * @see <a href="https://mermaid.js.org/config/schema-docs/config.html">Mermaid Configuration</a>
 */
@Getter
public class MermaidOptions<J extends MermaidOptions<J>> extends JavaScriptPart<J> {
    /**
     * Whether to use dark mode for diagrams.
     */
    private Boolean darkMode;

    /**
     * The Mermaid theme to use (e.g., "default", "dark", "forest", "neutral").
     */
    private String theme;

    /**
     * The visual look of diagrams (e.g., "classic", "handDrawn").
     */
    private String look;

    /**
     * The font family for Mermaid text.
     */
    private String fontFamily;

    /**
     * Whether to start Mermaid on page load.
     */
    private Boolean startOnLoad;

    /**
     * Whether to enable secure mode.
     */
    private Boolean securityLevel;

    /**
     * The log level for Mermaid (1-5, where 1 is debug and 5 is fatal).
     */
    private Integer logLevel;

    /**
     * Creates default Mermaid options.
     */
    public MermaidOptions() {
        // Default constructor
    }

    /**
     * Converts these options to an Angular template expression string.
     *
     * @return the Angular object literal expression
     */
    public String toAngularExpression() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;

        if (darkMode != null) {
            sb.append("darkMode: ").append(darkMode);
            first = false;
        }
        if (theme != null) {
            if (!first) sb.append(", ");
            sb.append("theme: '").append(theme).append("'");
            first = false;
        }
        if (look != null) {
            if (!first) sb.append(", ");
            sb.append("look: '").append(look).append("'");
            first = false;
        }
        if (fontFamily != null) {
            if (!first) sb.append(", ");
            sb.append("fontFamily: '").append(fontFamily.replace("\\", "\\\\").replace("'", "\\'")).append("'");
            first = false;
        }
        if (startOnLoad != null) {
            if (!first) sb.append(", ");
            sb.append("startOnLoad: ").append(startOnLoad);
            first = false;
        }
        if (logLevel != null) {
            if (!first) sb.append(", ");
            sb.append("logLevel: ").append(logLevel);
        }

        sb.append("}");
        return sb.toString();
    }

    /**
     * Sets the darkMode property: whether to use dark mode for diagrams.
     *
     * @param darkMode the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setDarkMode(Boolean darkMode) {
        this.darkMode = darkMode;
        return (J) this;
    }

    /**
     * Sets the theme property: the Mermaid theme to use (e.g., "default", "dark", "forest", "neutral").
     *
     * @param theme the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setTheme(String theme) {
        this.theme = theme;
        return (J) this;
    }

    /**
     * Sets the look property: the visual look of diagrams (e.g., "classic", "handDrawn").
     *
     * @param look the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setLook(String look) {
        this.look = look;
        return (J) this;
    }

    /**
     * Sets the fontFamily property: the font family for Mermaid text.
     *
     * @param fontFamily the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
        return (J) this;
    }

    /**
     * Sets the startOnLoad property: whether to start Mermaid on page load.
     *
     * @param startOnLoad the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setStartOnLoad(Boolean startOnLoad) {
        this.startOnLoad = startOnLoad;
        return (J) this;
    }

    /**
     * Sets the securityLevel property: whether to enable secure mode.
     *
     * @param securityLevel the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setSecurityLevel(Boolean securityLevel) {
        this.securityLevel = securityLevel;
        return (J) this;
    }

    /**
     * Sets the logLevel property: the log level for Mermaid (1-5, where 1 is debug and 5 is fatal).
     *
     * @param logLevel the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setLogLevel(Integer logLevel) {
        this.logLevel = logLevel;
        return (J) this;
    }
}
