package com.jwebmp.plugins.markdown;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Every public {@code set...} method on the markdown components and option holders must return the generic
 * self type {@code J} so that calls can be chained on subclasses.
 */
class FluentSettersTest {
    @Test
    void allPublicSettersReturnTheGenericSelfType() {
        List<String> violations = new ArrayList<>();
        int checked = 0;
        for (Class<?> type : List.of(Markdown.class, MarkdownOptions.class, MermaidOptions.class,
                KatexOptions.class, CommandLineOptions.class)) {
            for (Method m : type.getDeclaredMethods()) {
                if (!Modifier.isPublic(m.getModifiers()) || Modifier.isStatic(m.getModifiers())
                        || !m.getName().startsWith("set") || m.isSynthetic()) {
                    continue;
                }
                checked++;
                if (!(m.getGenericReturnType() instanceof TypeVariable<?> tv) || !tv.getName().equals("J")) {
                    violations.add(type.getSimpleName() + "." + m.getName());
                }
            }
        }
        assertTrue(checked > 40, "expected to inspect the generated setters, saw " + checked);
        assertEquals(List.of(), violations);
    }

    @Test
    void settersChainOnTheSameInstance() {
        Markdown<?> md = new Markdown<>();
        assertSame(md, md.setLineNumbers(true).setEmoji(true).setStart(5));
        assertTrue(md.getLineNumbers());
        assertEquals(5, md.getStart());

        MermaidOptions<?> options = new MermaidOptions<>();
        assertSame(options, options.setTheme("dark"));
        assertEquals("dark", options.getTheme());
    }
}
