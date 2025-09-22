package com.string;

import java.util.List;

public class RomainAlphabet {
    public int romanToInt(String s) {
            List<String> romanAlphabet = List.of("M", "D", "C", "L", "X", "I", "V");
            List<Integer> romanValue = List.of(1000, 500, 100, 50, 10, 5, 1);
            int romanPosition = 0;
            int result = 0;
            for (int i=0; i<s.length(); i++) {
                if (romanPosition+1 != romanAlphabet.size() && String.valueOf(s.charAt(i)) != romanAlphabet.get(romanPosition)) {
                    if (String.valueOf(s.charAt(i)) != romanAlphabet.get(romanPosition+1)) {
                        romanPosition++;
                        i--;
                        continue;
                    } else {
                        result += romanValue.get(romanPosition) - romanValue.get(romanPosition+1);
                    }
                } else {
                    result += romanValue.get(romanPosition);
                }
            }
            return result;
        }

    public static void main(String[] args) {
        int romanToInt = new RomainAlphabet().romanToInt("III");
        System.out.println(romanToInt);
    }
}
