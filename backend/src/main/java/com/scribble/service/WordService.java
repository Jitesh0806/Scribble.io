package com.scribble.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Abstract Factory
//  WordPoolFactory is the abstract factory that creates families
//  of related words (easy, medium, hard) for different themes.
// ═══════════════════════════════════════════════════════════
interface WordPoolFactory {
    String[] getEasyWords();
    String[] getMediumWords();
    String[] getHardWords();
}

class StandardWordPoolFactory implements WordPoolFactory {
    public String[] getEasyWords()   { return new String[]{"cat", "sun", "tree", "car", "house"}; }
    public String[] getMediumWords() { return new String[]{"guitar", "pirate", "bridge", "robot"}; }
    public String[] getHardWords()   { return new String[]{"philosophy", "electricity", "microscope"}; }
}

class AnimalWordPoolFactory implements WordPoolFactory {
    public String[] getEasyWords()   { return new String[]{"dog", "cow", "pig", "bird"}; }
    public String[] getMediumWords() { return new String[]{"giraffe", "elephant", "penguin", "monkey"}; }
    public String[] getHardWords()   { return new String[]{"platypus", "chameleon", "axolotl", "rhinocerous"}; }
}

public class WordService {
    private final List<String> activeWords = new ArrayList<>();
    private final Random random = new Random();

    public WordService(String theme, String difficulty, Map<String, String> customWords) {
        WordPoolFactory factory;
        if ("animals".equalsIgnoreCase(theme)) {
            factory = new AnimalWordPoolFactory();
        } else {
            factory = new StandardWordPoolFactory();
        }

        String[] pool;
        switch (difficulty.toLowerCase()) {
            case "easy" -> pool = factory.getEasyWords();
            case "hard" -> pool = factory.getHardWords();
            default     -> pool = factory.getMediumWords();
        }
        
        Collections.addAll(activeWords, pool);

        if (customWords != null && !customWords.isEmpty()) {
            activeWords.addAll(customWords.values());
        }
    }

    public String[] getRandomChoices(int count) {
        if (activeWords.isEmpty()) {
            return new String[]{"nothing"};
        }
        String[] choices = new String[count];
        for (int i = 0; i < count; i++) {
            choices[i] = activeWords.get(random.nextInt(activeWords.size()));
        }
        return choices;
    }
}
