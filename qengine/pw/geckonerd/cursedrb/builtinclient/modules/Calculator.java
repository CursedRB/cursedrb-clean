package pw.geckonerd.cursedrb.builtinclient.modules;

import pw.geckonerd.cursedrb.builtinclient.util.Chat;

public class Calculator {
    public static void init() {
        Chat.registerCommand("calc", s -> {
            try {
                double result = eval(s);
                String formatted = (result == Math.floor(result) && !Double.isInfinite(result) && Math.abs(result) < 1e15)
                    ? String.valueOf((long) result)
                    : String.valueOf(result);
                Chat.printChat(s + " = " + formatted);
            } catch (Exception e) {
                Chat.printChat("Error: " + e.getMessage());
            }
            return true;
        });
    }

    public static double eval(String expr) {
        return new Parser(expr).parse();
    }

    private static class Parser {
        private final String input;
        private int pos;

        Parser(String input) {
            this.input = input.toLowerCase().replaceAll("\\s+", "");
        }

        double parse() {
            double result = parseExpr();
            if (pos < input.length())
                throw new RuntimeException("unexpected character '" + input.charAt(pos) + "'");
            return result;
        }

        private double parseExpr() {
            double v = parseTerm();
            while (pos < input.length()) {
                char c = input.charAt(pos);
                if      (c == '+') { pos++; v += parseTerm(); }
                else if (c == '-') { pos++; v -= parseTerm(); }
                else break;
            }
            return v;
        }

        private double parseTerm() {
            double v = parsePower();
            while (pos < input.length()) {
                char c = input.charAt(pos);
                if (c == '*') {
                    pos++;
                    v *= parsePower();
                } else if (c == '/') {
                    pos++;
                    double d = parsePower();
                    if (d == 0) throw new RuntimeException("division by zero");
                    v /= d;
                } else break;
            }
            return v;
        }

        private double parsePower() {
            double base = parseUnary();
            if (pos < input.length() && input.charAt(pos) == '^') {
                pos++;
                return Math.pow(base, parsePower());
            }
            return base;
        }

        private double parseUnary() {
            if (pos < input.length() && input.charAt(pos) == '-') {
                pos++;
                return -parseUnary();
            }
            return parsePrimary();
        }

        private double parsePrimary() {
            if (pos >= input.length())
                throw new RuntimeException("unexpected end of expression");

            char c = input.charAt(pos);

            if (c == '(') {
                pos++;
                double v = parseExpr();
                if (pos >= input.length() || input.charAt(pos) != ')')
                    throw new RuntimeException("missing closing ')'");
                pos++;
                return v;
            }

            if (Character.isDigit(c) || c == '.') {
                return parseNumber();
            }

            if (Character.isLetter(c)) {
                return parseIdentifier();
            }

            throw new RuntimeException("unexpected character '" + c + "'");
        }

        private double parseNumber() {
            int start = pos;
            while (pos < input.length() && (Character.isDigit(input.charAt(pos)) || input.charAt(pos) == '.'))
                pos++;
            try {
                return Double.parseDouble(input.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new RuntimeException("invalid number: " + input.substring(start, pos));
            }
        }

        private double parseIdentifier() {
            int start = pos;
            while (pos < input.length() && Character.isLetter(input.charAt(pos)))
                pos++;
            String name = input.substring(start, pos);

            if (pos < input.length() && input.charAt(pos) == '(') {
                pos++;
                double arg = parseExpr();
                if (pos >= input.length() || input.charAt(pos) != ')')
                    throw new RuntimeException("missing ')' after " + name + "(...)");
                pos++;
                return applyFunction(name, arg);
            }

            return resolveConstant(name);
        }

        private double applyFunction(String name, double a) {
            switch (name) {
                case "sin":   return Math.sin(a);
                case "cos":   return Math.cos(a);
                case "tan":   return Math.tan(a);
                case "asin":  return Math.asin(a);
                case "acos":  return Math.acos(a);
                case "atan":  return Math.atan(a);
                case "sqrt":  return Math.sqrt(a);
                case "cbrt":  return Math.cbrt(a);
                case "abs":   return Math.abs(a);
                case "log":   return Math.log10(a);
                case "ln":    return Math.log(a);
                case "ceil":  return Math.ceil(a);
                case "floor": return Math.floor(a);
                case "round": return Math.round(a);
                default: throw new RuntimeException("unknown function '" + name + "'");
            }
        }

        private double resolveConstant(String name) {
            switch (name) {
                case "pi":  return Math.PI;
                case "e":   return Math.E;
                case "tau": return 2 * Math.PI;
                default: throw new RuntimeException("unknown constant '" + name + "'");
            }
        }
    }
}
