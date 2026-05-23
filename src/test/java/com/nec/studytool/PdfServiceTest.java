package com.nec.studytool;

import com.nec.studytool.model.Article;
import com.nec.studytool.service.PdfService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfServiceTest {

    private PdfService service;

    @BeforeEach void setUp() { service = new PdfService(); }

    @Test
    void parsesArticleHeader() {
        List<Article> a = service.parseNecText("ARTICLE 100 — Definitions\n\n100.1 Scope\nContent.");
        assertEquals(1, a.size());
        assertEquals("100", a.get(0).getId());
        assertEquals("Definitions", a.get(0).getTitle());
    }

    @Test
    void parsesArticleHeaderWithHyphen() {
        List<Article> a = service.parseNecText("ARTICLE 100 - Definitions\n\n100.1 Scope\nContent.");
        assertEquals(1, a.size());
    }

    @Test
    void parsesSections() {
        String text = "ARTICLE 100 — Definitions\n\n100.1 Scope\nScope content.\n\n100.2 Definitions\nDef content.";
        List<Article> a = service.parseNecText(text);
        assertEquals(2, a.get(0).getSections().size());
        assertEquals("100.1", a.get(0).getSections().get(0).getSectionNumber());
        assertEquals("Scope", a.get(0).getSections().get(0).getSectionTitle());
    }

    @Test
    void accumulatesSectionContent() {
        String text = "ARTICLE 100 — Definitions\n\n100.1 Scope\nFirst line.\nSecond line.";
        String content = service.parseNecText(text).get(0).getSections().get(0).getContent();
        assertTrue(content.contains("First line"));
        assertTrue(content.contains("Second line"));
    }

    @Test
    void filtersPageNumbers() {
        List<Article> a = service.parseNecText("42\nARTICLE 100 — Definitions\n100.1 Scope\nContent.");
        assertEquals(1, a.size());
        assertEquals(1, a.get(0).getSections().size());
    }

    @Test
    void filtersNfpaLines() {
        List<Article> a = service.parseNecText("NFPA 70\nARTICLE 100 — Definitions\n100.1 Scope\nContent.");
        assertEquals(1, a.size());
    }

    @Test
    void handlesMultipleArticles() {
        String text = "ARTICLE 100 — Definitions\n100.1 Scope\nContent A.\n"
                    + "ARTICLE 200 — Premises Wiring\n200.1 Scope\nContent B.";
        List<Article> a = service.parseNecText(text);
        assertEquals(2, a.size());
        assertEquals("100", a.get(0).getId());
        assertEquals("200", a.get(1).getId());
    }

    @Test
    void ignoresContentBeforeFirstArticle() {
        String text = "Preamble.\nARTICLE 90 — Introduction\n90.1 Scope\nContent.";
        List<Article> a = service.parseNecText(text);
        assertEquals(1, a.size());
        assertEquals("90", a.get(0).getId());
    }

    @Test
    void doesNotCrossContaminateSections() {
        String text = "ARTICLE 100 — Definitions\n100.1 Scope\nContent.\n"
                    + "ARTICLE 200 — Wiring\n200.1 General\nContent.";
        List<Article> a = service.parseNecText(text);
        assertEquals(1, a.get(0).getSections().size());
        assertEquals(1, a.get(1).getSections().size());
    }
}
