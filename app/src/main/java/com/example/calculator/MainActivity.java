package com.example.calculator;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {
    private static final String[][] KEYS = {
            {"C", "(", ")", "⌫"},
            {"7", "8", "9", "÷"},
            {"4", "5", "6", "×"},
            {"1", "2", "3", "-"},
            {"0", ".", "%", "+"},
            {"="}
    };

    private TextView display;
    private String input = "";
    private boolean showingResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(18, 18, 18));
        root.setPadding(16, 16, 16, 16);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(44);
        display.setTextColor(Color.WHITE);
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setPadding(24, 24, 24, 24);
        root.addView(display, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 2f));

        for (String[] keys : KEYS) {
            LinearLayout row = new LinearLayout(this);
            for (String key : keys) {
                Button button = new Button(this);
                button.setText(key);
                button.setTextSize(26);
                button.setTextColor("C⌫()÷×-+%=".contains(key)
                        ? Color.rgb(255, 167, 38) : Color.WHITE);
                button.setOnClickListener(v -> onKey(key));
                row.addView(button, new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
            }
            root.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        }
        setContentView(root);
    }

    private void onKey(String key) {
        switch (key) {
            case "C":
                input = "";
                break;
            case "⌫":
                if (!input.isEmpty()) {
                    input = input.substring(0, input.length() - 1);
                }
                break;
            case "=":
                calculate();
                return;
            default:
                if (showingResult && "0123456789.(".contains(key)) {
                    input = "";
                }
                input += key;
        }
        showingResult = false;
        display.setText(input.isEmpty() ? "0" : input);
    }

    private void calculate() {
        if (input.isEmpty()) return;
        try {
            double value = new Parser(input).parse();
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new ArithmeticException();
            }
            input = value == 0 ? "0" : new BigDecimal(value)
                    .round(new MathContext(12))
                    .stripTrailingZeros()
                    .toPlainString();
            display.setText(input);
            showingResult = true;
        } catch (RuntimeException e) {
            display.setText("Error");
            input = "";
            showingResult = false;
        }
    }

    private static class Parser {
        private final String s;
        private int pos = 0;

        Parser(String s) { this.s = s; }

        double parse() {
            double value = expression();
            if (pos != s.length()) throw new IllegalArgumentException();
            return value;
        }

        private boolean eat(char c) {
            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        private double expression() {
            double value = term();
            while (true) {
                if (eat('+')) value += term();
                else if (eat('-')) value -= term();
                else return value;
            }
        }

        private double term() {
            double value = factor();
            while (true) {
                if (eat('×')) value *= factor();
                else if (eat('÷')) value /= factor();
                else return value;
            }
        }

        private double factor() {
            if (eat('-')) return -factor();
            if (eat('+')) return factor();

            double value;
            if (eat('(')) {
                value = expression();
                if (!eat(')')) throw new IllegalArgumentException();
            } else {
                int start = pos;
                while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                    pos++;
                }
                value = Double.parseDouble(s.substring(start, pos));
            }
            while (eat('%')) value /= 100;
            return value;
        }
    }
}
