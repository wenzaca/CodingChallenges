package com.maps;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class VowelCounter {

    Map<String, Integer> vowelCount = new HashMap<>();
    Set<String> vowels = Set.of("a", "e", "i", "o", "u");
    StringBuilder substring = new StringBuilder();

    public int countVowelSubstrings(String word) {
        int counter = 0;
        for (int i =0; i< word.length(); i++) {
            String currentChar = String.valueOf(word.charAt(i));
            if (vowels.contains(currentChar)) {
                substring.append(currentChar);
                vowelCount.compute(currentChar, (key, value) -> vowelCount.getOrDefault(key, 0) + 1);
            } else {
                if (vowelCount.size() == 5) {
                    counter+=substring.toString().length();
                }
                substring = new StringBuilder();
                vowelCount = new HashMap<>();
            }
        }

        return counter;
    }

    public static void main(String[] args) {
        new VowelCounter().countVowelSubstrings("cuaieuouac");
    }
    }
