package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class NameTrieTest {

    @Test
    public void searchPrefix_returnsIdsForMatchingWords() {
        NameTrie trie = new NameTrie();
        trie.insert("printer", 1);
        trie.insert("paper", 1);
        trie.insert("barcode", 2);
        trie.insert("labels", 2);

        assertEquals(setOf(1), trie.searchPrefix("pri"));
        assertEquals(setOf(1), trie.searchPrefix("pa"));
        assertEquals(setOf(2), trie.searchPrefix("lab"));
        assertTrue(trie.searchPrefix("xyz").isEmpty());
    }

    @Test
    public void remove_dropsOnlyThatId() {
        NameTrie trie = new NameTrie();
        trie.insert("box", 1);
        trie.insert("box", 2);
        trie.remove("box", 1);
        assertEquals(setOf(2), trie.searchPrefix("bo"));
    }

    private static Set<Integer> setOf(Integer... values) {
        return new HashSet<>(Arrays.asList(values));
    }
}
