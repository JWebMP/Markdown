package com.jwebmp.plugins.markdown;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import lombok.Getter;
/**
 * Configuration options for the NGX Markdown component.
 * <p>
 * Maps to the {@code MarkdownModuleConfig} used with {@code provideMarkdown()} or
 * {@code MarkdownModule.forRoot()} in the Angular application.
 * </p>
 *
 * @param <J> self-referencing generic type for fluent API
 */
@Getter
public class MarkdownOptions<J extends MarkdownOptions<J>> extends JavaScriptPart<J> {
    /**
     * Whether to enable emoji shortname conversion.
     */
    private Boolean emoji;

    /**
     * Whether to parse markdown inline (omitting top-level paragraph wrapping).
     */
    private Boolean inline;

    /**
     * Whether to enable KaTeX math rendering.
     */
    private Boolean katex;

    /**
     * Whether to enable Mermaid diagram rendering.
     */
    private Boolean mermaid;

    /**
     * Whether to decode HTML entities.
     */
    private Boolean decodeHtml;

    /**
     * Whether to disable the Angular DomSanitizer.
     */
    private Boolean disableSanitizer;

    /**
     * Creates default markdown options.
     */
    public MarkdownOptions() {
        // Default constructor
    }

    /**
     * Sets the emoji property: whether to enable emoji shortname conversion.
     *
     * @param emoji the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setEmoji(Boolean emoji) {
        this.emoji = emoji;
        return (J) this;
    }

    /**
     * Sets the inline property: whether to parse markdown inline (omitting top-level paragraph wrapping).
     *
     * @param inline the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setInline(Boolean inline) {
        this.inline = inline;
        return (J) this;
    }

    /**
     * Sets the katex property: whether to enable KaTeX math rendering.
     *
     * @param katex the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setKatex(Boolean katex) {
        this.katex = katex;
        return (J) this;
    }

    /**
     * Sets the mermaid property: whether to enable Mermaid diagram rendering.
     *
     * @param mermaid the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setMermaid(Boolean mermaid) {
        this.mermaid = mermaid;
        return (J) this;
    }

    /**
     * Sets the decodeHtml property: whether to decode HTML entities.
     *
     * @param decodeHtml the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setDecodeHtml(Boolean decodeHtml) {
        this.decodeHtml = decodeHtml;
        return (J) this;
    }

    /**
     * Sets the disableSanitizer property: whether to disable the Angular DomSanitizer.
     *
     * @param disableSanitizer the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setDisableSanitizer(Boolean disableSanitizer) {
        this.disableSanitizer = disableSanitizer;
        return (J) this;
    }
}
