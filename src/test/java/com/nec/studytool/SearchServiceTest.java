package com.nec.studytool;

import com.nec.studytool.model.Article;
import com.nec.studytool.model.SearchResult;
import com.nec.studytool.model.Section;
import com.nec.studytool.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchServiceTest {

    private SearchService service;

    @BeforeEach
    void setUp() {
        service = new SearchService();
        Section s1 = new Section("100.1", "100", "100.1", "Scope",
                "This covers grounding and definitions for electrical systems.");
        Section s2 = new Section("100.2", "100", "100.2", "Grounding Definitions",
                "Grounding electrode system and bonding requirements.");
        Section s3 = new Section("200.1", "200", "200.1", "Ungrounded Conductors",
                "Requirements for ungrounded conductor identification.");
        service.build(List.of(
                new Article("100", "Definitions", List.of(s1, s2)),
                new Article("200", "Premises Wiring", List.of(s3))));
    }

    @Test void returnsEmptyForNullQuery() { assertTrue(service.search(null).isEmpty()); }
    @Test void returnsEmptyForShortQuery() { assertTrue(service.search("a").isEmpty()); }

    @Test
    void findsResultsByContent() {
        assertFalse(service.search("grounding").isEmpty());
    }

    @Test
    void ranksTitleMatchesHigher() {
        assertEquals("100.2", service.search("grounding").get(0).getSection().getSectionNumber());
    }

    @Test
    void requiresAllTermsToMatch() {
        assertTrue(service.search("grounding xyznonexistent").isEmpty());
    }

    @Test
    void returnsSnippetAroundMatch() {
        SearchResult r = service.search("grounding").get(0);
        assertFalse(r.getSnippet().isEmpty());
        assertTrue(r.getSnippet().toLowerCase().contains("ground"));
    }

    @Test
    void limitsResultsToTwenty() {
        SearchService big = new SearchService();
        List<Section> many = new ArrayList<>();
        for (int i = 0; i < 50; i++)
            many.add(new Section("100." + i, "100", "100." + i, "Title " + i, "test content test"));
        big.build(List.of(new Article("100", "Test", many)));
        assertTrue(big.search("test").size() <= 20);
    }

    @Test
    void isCaseInsensitive() {
        assertEquals(service.search("grounding").size(), service.search("GROUNDING").size());
    }
}
