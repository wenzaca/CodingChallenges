package com.stack;

import java.util.Stack;

public class PolishNotation {
    public static int evaluateReversePolishNotation(String expression) {
        // TODO: Initialize a Stack to hold Integer values
        Stack<Integer> stack = new Stack<>();

        // TODO: Split the expression into tokens using whitespace as the delimiter
        String[] splitExpression = expression.split(" ");
        int result = 0;

        // TODO: Iterate over each token in the split expression
        for (String character : splitExpression) {
            if (character.equals("+") || character.equals("-")) {
                int secondNumber = stack.pop();
                int firstNumber = stack.pop();
                if (character.equals("+")) {
                    result = firstNumber + secondNumber;

                } else {
                    result = secondNumber - firstNumber;
                }
                stack.push(result);
            } else {
                stack.push(Integer.valueOf(character));
            }
        }
        return stack.pop(); // Placeholder return statement
    }

    public static void main(String[] args) {
        // The expression "1 2 + 4 -" is "(1 + 2) - 4"
        System.out.println(evaluateReversePolishNotation("1 2 + 4 -")); // Expected output: -1
    }
}
