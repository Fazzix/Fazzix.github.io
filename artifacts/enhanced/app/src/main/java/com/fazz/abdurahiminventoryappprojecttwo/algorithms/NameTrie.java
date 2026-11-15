package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Prefix tree over lowercased name tokens. Prefix search costs O(m + k), where m is the prefix
 * length and k is the number of matching item IDs, instead of scanning every name.
 */
public final class NameTrie {

    private static final class Node {
        final Map<Character, Node> children = new HashMap<>();
        final Set<Integer> itemIds = new HashSet<>();
    }

    private final Node root = new Node();

    /** Indexes one lowercased word for the given item. Cost is O(m) in the word length. */
    public void insert(String word, int itemId) {
        if (word == null || word.isEmpty()) {
            return;
        }
        Node node = root;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Node child = node.children.get(c);
            if (child == null) {
                child = new Node();
                node.children.put(c, child);
            }
            node = child;
        }
        node.itemIds.add(itemId);
    }

    /** Removes an item ID from the end node of a word. Empty branches are left in place. */
    public void remove(String word, int itemId) {
        if (word == null || word.isEmpty()) {
            return;
        }
        Node node = walk(word);
        if (node != null) {
            node.itemIds.remove(itemId);
        }
    }

    /**
     * Returns every item ID whose indexed word starts with the given prefix. An empty prefix
     * means "match all indexed IDs".
     */
    public Set<Integer> searchPrefix(String prefix) {
        String needle = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return collectAll(root, new HashSet<>());
        }
        Node node = walk(needle);
        if (node == null) {
            return Collections.emptySet();
        }
        return collectAll(node, new HashSet<>());
    }

    private Node walk(String text) {
        Node node = root;
        for (int i = 0; i < text.length(); i++) {
            node = node.children.get(text.charAt(i));
            if (node == null) {
                return null;
            }
        }
        return node;
    }

    private static Set<Integer> collectAll(Node node, Set<Integer> out) {
        out.addAll(node.itemIds);
        for (Node child : node.children.values()) {
            collectAll(child, out);
        }
        return out;
    }
}
