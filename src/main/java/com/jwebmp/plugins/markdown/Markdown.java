package com.jwebmp.plugins.markdown;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.plugins.ComponentInformation;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JWebMP component for the ngx-markdown Angular library.
 * <p>
 * Renders a {@code <markdown>} Angular component that supports:
 * <ul>
 *   <li>Static markdown content via a generated TypeScript field</li>
 *   <li>Variable-bound markdown via {@code [data]} binding</li>
 *   <li>Remote markdown files via {@code [src]} binding</li>
 *   <li>PrismJS syntax highlighting with {@code lineNumbers}, {@code lineHighlight}, and {@code commandLine} plugins</li>
 *   <li>Mermaid diagram rendering</li>
 *   <li>KaTeX math expression rendering</li>
 *   <li>Emoji shortname conversion</li>
 *   <li>Clipboard copy-to-clipboard for code blocks</li>
 *   <li>Inline markdown parsing</li>
 * </ul>
 *
 * <h2>Usage Examples</h2>
 * <pre>
 * // Static markdown
 * Markdown md = new Markdown("# Hello World\nThis is **bold** text.");
 *
 * // Remote source
 * Markdown md = Markdown.fromSource("/assets/readme.md");
 *
 * // Variable binding with syntax highlighting
 * Markdown md = Markdown.fromData("myMarkdownVar");
 * md.setLineNumbers(true);
 *
 * // With Mermaid diagrams
 * Markdown md = new Markdown("```mermaid\ngraph TD;\n  A-->B;\n```");
 * md.setMermaid(true);
 *
 * // With KaTeX math
 * Markdown md = new Markdown("$$E = mc^2$$");
 * md.setKatex(true);
 *
 * // With emoji support
 * Markdown md = new Markdown("I :heart: ngx-markdown");
 * md.setEmoji(true);
 *
 * // With clipboard copy
 * Markdown md = Markdown.fromSource("/assets/code-samples.md");
 * md.setClipboard(true);
 * </pre>
 *
 * @see MarkdownOptions
 * @see MermaidOptions
 * @see KatexOptions
 * @see CommandLineOptions
 * @see com.jwebmp.plugins.markdown.config.MarkdownPageConfigurator
 */
@Getter
@ComponentInformation(
        name = "NGX Markdown",
        description =
                "Markdown rendering component with Prism syntax highlighting, Mermaid diagrams, KaTeX math, emoji, and clipboard support",
        url = "https://github.com/jfcere/ngx-markdown")
@NgImportReference(value = "MarkdownComponent", reference = "ngx-markdown")
@NgImportModule("MarkdownComponent")
public class Markdown<J extends Markdown<J>> extends DivSimple<J> implements INgComponent<J> {
    private static final AtomicInteger FIELD_COUNTER = new AtomicInteger(0);

    // ── Content sources ──

    /**
     * Static markdown content bound to a generated TypeScript field.
     */
    private String markdownContent;

    /**
     * Angular expression for variable binding via {@code [data]}.
     * This should be the name of a TypeScript variable/property.
     */
    private String data;

    /**
     * Remote source URL via {@code [src]}.
     */
    private String src;

    /**
     * Whether to parse as inline markdown, omitting top-level paragraph wrapping.
     */
    private Boolean inline;

    // ── Prism syntax highlighting ──

    /**
     * Whether to show line numbers in code blocks.
     */
    private Boolean lineNumbers;

    /**
     * Starting line offset for line number display.
     */
    private Integer start;

    /**
     * Whether to enable line highlighting.
     */
    private Boolean lineHighlight;

    /**
     * Lines to highlight. Format: {@code "6, 10-16"}.
     */
    private String line;

    /**
     * Line offset for line highlighting.
     */
    private Integer lineOffset;

    // ── Command line plugin ──

    /**
     * Whether to enable the command line plugin.
     */
    private Boolean commandLine;

    /**
     * User name for the command line prompt.
     */
    private String user;

    /**
     * Host name for the command line prompt.
     */
    private String host;

    /**
     * Custom prompt string (e.g., {@code "PS C:\Users\Chris>"}).
     */
    private String prompt;

    /**
     * Output lines specification (e.g., {@code "2, 4-8"}).
     */
    private String output;

    /**
     * Prefix to filter and mark as output (e.g., {@code "(out)"}).
     */
    private String filterOutput;

    // ── Emoji ──

    /**
     * Whether to enable emoji shortname conversion.
     */
    private Boolean emoji;

    // ── KaTeX ──

    /**
     * Whether to enable KaTeX math rendering.
     */
    private Boolean katex;

    /**
     * KaTeX rendering options.
     */
    private KatexOptions<?> katexOptions;

    // ── Mermaid ──

    /**
     * Whether to enable Mermaid diagram rendering.
     */
    private Boolean mermaid;

    /**
     * Mermaid configuration options.
     */
    private MermaidOptions<?> mermaidOptions;

    // ── Clipboard ──

    /**
     * Whether to enable clipboard copy-to-clipboard for code blocks.
     */
    private Boolean clipboard;

    // ── Sanitization ──

    /**
     * Whether to disable Angular's DomSanitizer for this component.
     */
    private Boolean disableSanitizer;

    /**
     * Creates an empty markdown component.
     */
    public Markdown() {
        setTag("markdown");
    }

    /**
     * Creates a markdown component with static content bound to a generated TypeScript field.
     *
     * @param markdownContent the raw markdown text
     */
    public Markdown(@NotNull String markdownContent) {
        this();
        this.markdownContent = markdownContent;
    }

    /**
     * Sets the static markdown for the first render. A non-null value replaces any configured
     * data expression or source URL. A null value clears only the static markdown.
     *
     * @param markdownContent the raw markdown text or null to clear it
     * @return this component
     */
    @SuppressWarnings("unchecked")
    public J setMarkdownContent(String markdownContent) {
        this.markdownContent = markdownContent;
        if (markdownContent != null) {
            data = null;
            src = null;
        }
        return (J) this;
    }

    /**
     * Sets the Angular data expression for the first render. A non-null value replaces any configured
     * static markdown or source URL. A null value clears only the data expression.
     *
     * @param data the Angular expression for the data binding or null to clear it
     * @return this component
     */
    @SuppressWarnings("unchecked")
    public J setData(String data) {
        this.data = data;
        if (data != null) {
            markdownContent = null;
            src = null;
        }
        return (J) this;
    }

    /**
     * Sets the source URL for the first render. A non-null value replaces any configured
     * static markdown or data expression. A null value clears only the source URL.
     *
     * @param src the URL path to the markdown file or null to clear it
     * @return this component
     */
    @SuppressWarnings("unchecked")
    public J setSrc(String src) {
        this.src = src;
        if (src != null) {
            markdownContent = null;
            data = null;
        }
        return (J) this;
    }

    /**
     * Creates a markdown component that loads content from a remote URL.
     *
     * @param src the URL path to the markdown file
     * @return a configured Markdown component
     */
    public static Markdown<?> fromSource(@NotNull String src) {
        Markdown<?> md = new Markdown<>();
        md.setSrc(src);
        return md;
    }

    /**
     * Creates a markdown component that binds to a TypeScript variable.
     *
     * @param dataExpression the Angular expression for the data binding
     * @return a configured Markdown component
     */
    public static Markdown<?> fromData(@NotNull String dataExpression) {
        Markdown<?> md = new Markdown<>();
        md.setData(dataExpression);
        return md;
    }

    /**
     * Creates a markdown component with all common features enabled
     * (syntax highlighting, mermaid, katex, emoji, clipboard).
     *
     * @param markdownContent the raw markdown text
     * @return a fully-featured Markdown component
     */
    public static Markdown<?> full(@NotNull String markdownContent) {
        Markdown<?> md = new Markdown<>(markdownContent);
        md.setLineNumbers(true);
        md.setMermaid(true);
        md.setKatex(true);
        md.setEmoji(true);
        md.setClipboard(true);
        return md;
    }

    @Override
    protected void init() {
        if (!isInitialized()) {
            // Content sources
            if (data != null) {
                addAttribute("[data]", data);
            }
            if (src != null) {
                addAttribute("[src]", "'" + escapeForAngularAttribute(src) + "'");
            }
            if (inline != null && inline) {
                addAttribute("[inline]", "true");
            }

            // Prism line numbers
            if (lineNumbers != null && lineNumbers) {
                addAttribute("lineNumbers", "");
                if (start != null) {
                    addAttribute("[start]", String.valueOf(start));
                }
            }

            // Prism line highlight
            if (lineHighlight != null && lineHighlight) {
                addAttribute("lineHighlight", "");
                if (line != null) {
                    addAttribute("[line]", "'" + line + "'");
                }
                if (lineOffset != null) {
                    addAttribute("[lineOffset]", String.valueOf(lineOffset));
                }
            }

            // Command line
            if (commandLine != null && commandLine) {
                addAttribute("commandLine", "");
                if (user != null) {
                    addAttribute("[user]", "'" + escapeForAngularAttribute(user) + "'");
                }
                if (host != null) {
                    addAttribute("[host]", "'" + host + "'");
                }
                if (prompt != null) {
                    addAttribute("[prompt]", "'" + escapeForAngularAttribute(prompt) + "'");
                }
                if (output != null) {
                    addAttribute("[output]", "'" + output + "'");
                }
                if (filterOutput != null) {
                    addAttribute("[filterOutput]", "'" + escapeForAngularAttribute(filterOutput) + "'");
                }
            }

            // Emoji
            if (emoji != null && emoji) {
                addAttribute("emoji", "");
            }

            // KaTeX
            if (katex != null && katex) {
                addAttribute("katex", "");
                if (katexOptions != null) {
                    addAttribute("[katexOptions]", katexOptions.toAngularExpression());
                }
            }

            // Mermaid
            if (mermaid != null && mermaid) {
                addAttribute("mermaid", "");
                if (mermaidOptions != null) {
                    addAttribute("[mermaidOptions]", mermaidOptions.toAngularExpression());
                }
            }

            // Clipboard
            if (clipboard != null && clipboard) {
                addAttribute("clipboard", "");
            }

            // Sanitization
            if (disableSanitizer != null && disableSanitizer) {
                addAttribute("[disableSanitizer]", "true");
            }

            // Static content — bind via [data] to a generated TypeScript field.
            // Transclusion (inner text) is NOT used because Angular's template parser
            // chokes on unescaped { } and < > characters that appear in code samples.
            if (markdownContent != null && data == null && src == null) {
                String fieldName = "mdContent_" + FIELD_COUNTER.getAndIncrement();
                String escaped = escapeForTypeScriptString(markdownContent);
                addConfiguration(AnnotationUtils.getNgField(fieldName + " = `" + escaped + "`;", false, true));
                addAttribute("[data]", fieldName);
            }
        }
        super.init();
    }

    /**
     * Escapes a string for safe inclusion in a TypeScript template literal (backtick string).
     * Escapes backticks and {@code ${}} interpolation sequences.
     *
     * @param input the raw string
     * @return the escaped string safe for use inside TS backticks
     */
    private String escapeForTypeScriptString(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("`", "\\`").replace("${", "\\${");
    }

    /**
     * Escapes a string for safe use in an Angular attribute binding.
     *
     * @param input the raw string to escape
     * @return the escaped string
     */
    private String escapeForAngularAttribute(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("'", "\\'");
    }

    /**
     * Sets the inline property: whether to parse as inline markdown, omitting top-level paragraph wrapping.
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
     * Sets the lineNumbers property: whether to show line numbers in code blocks.
     *
     * @param lineNumbers the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setLineNumbers(Boolean lineNumbers) {
        this.lineNumbers = lineNumbers;
        return (J) this;
    }

    /**
     * Sets the start property: starting line offset for line number display.
     *
     * @param start the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setStart(Integer start) {
        this.start = start;
        return (J) this;
    }

    /**
     * Sets the lineHighlight property: whether to enable line highlighting.
     *
     * @param lineHighlight the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setLineHighlight(Boolean lineHighlight) {
        this.lineHighlight = lineHighlight;
        return (J) this;
    }

    /**
     * Sets the line property: lines to highlight. Format: {@code "6, 10-16"}.
     *
     * @param line the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setLine(String line) {
        this.line = line;
        return (J) this;
    }

    /**
     * Sets the lineOffset property: line offset for line highlighting.
     *
     * @param lineOffset the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setLineOffset(Integer lineOffset) {
        this.lineOffset = lineOffset;
        return (J) this;
    }

    /**
     * Sets the commandLine property: whether to enable the command line plugin.
     *
     * @param commandLine the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setCommandLine(Boolean commandLine) {
        this.commandLine = commandLine;
        return (J) this;
    }

    /**
     * Sets the user property: user name for the command line prompt.
     *
     * @param user the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setUser(String user) {
        this.user = user;
        return (J) this;
    }

    /**
     * Sets the host property: host name for the command line prompt.
     *
     * @param host the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setHost(String host) {
        this.host = host;
        return (J) this;
    }

    /**
     * Sets the prompt property: custom prompt string (e.g., {@code "PS C:\Users\Chris>"}).
     *
     * @param prompt the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setPrompt(String prompt) {
        this.prompt = prompt;
        return (J) this;
    }

    /**
     * Sets the output property: output lines specification (e.g., {@code "2, 4-8"}).
     *
     * @param output the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setOutput(String output) {
        this.output = output;
        return (J) this;
    }

    /**
     * Sets the filterOutput property: prefix to filter and mark as output (e.g., {@code "(out)"}).
     *
     * @param filterOutput the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setFilterOutput(String filterOutput) {
        this.filterOutput = filterOutput;
        return (J) this;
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
     * Sets the katexOptions property: kaTeX rendering options.
     *
     * @param katexOptions the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setKatexOptions(KatexOptions<?> katexOptions) {
        this.katexOptions = katexOptions;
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
     * Sets the mermaidOptions property: mermaid configuration options.
     *
     * @param mermaidOptions the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setMermaidOptions(MermaidOptions<?> mermaidOptions) {
        this.mermaidOptions = mermaidOptions;
        return (J) this;
    }

    /**
     * Sets the clipboard property: whether to enable clipboard copy-to-clipboard for code blocks.
     *
     * @param clipboard the new value
     * @return this component for fluent chaining
     */
    @SuppressWarnings("unchecked")
    public J setClipboard(Boolean clipboard) {
        this.clipboard = clipboard;
        return (J) this;
    }

    /**
     * Sets the disableSanitizer property: whether to disable Angular's DomSanitizer for this component.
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
