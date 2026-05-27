import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Calculator {
    JFrame frame;
    JTextField textField;
    JLabel historyLabel, modeLabel;
    String expression = "";
    double lastAns = 0, memory = 0;
    boolean isShift = false, isDegree = true;

    Calculator() {
        frame = new JFrame("Kranti 991-ES Ultra Pro 🚀");
        frame.setSize(450, 880);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(Color.BLACK);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setResizable(false);

        // --- LCD Display Panel ---
        JPanel displayPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        displayPanel.setBackground(new Color(190, 210, 190));
        displayPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60), 10),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        modeLabel = new JLabel();
        modeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        displayPanel.add(modeLabel);
        updateModeText();

        historyLabel = new JLabel(" ");
        historyLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        displayPanel.add(historyLabel);

        textField = new JTextField("0");
        // Windows 11 par 'Consolas' ya 'Segoe UI' best dikhta hai
        textField.setFont(new Font("Consolas", Font.BOLD, 35));
        textField.setHorizontalAlignment(JTextField.RIGHT);
        textField.setEditable(false);
        textField.setBorder(null);
        textField.setOpaque(false);
        displayPanel.add(textField);
        frame.add(displayPanel, BorderLayout.NORTH);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new GridLayout(9, 5, 8, 8));
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        String[] buttons = {
                "SHIFT", "DEG", "M+", "MR", "MC",
                "sin", "cos", "tan", "log", "ln",
                "(", ")", "x²", "x³", "^",
                "√", "!", "π", "e", "EXP",
                "7", "8", "9", "DEL", "AC",
                "4", "5", "6", "*", "/",
                "1", "2", "3", "+", "-",
                "0", ".", "Ans", "S-D", "=",
                "g", "c", "%", "MOD", "ON"
        };

        for (String t : buttons) {
            JButton b = new JButton(t);
            styleButton(b, t);
            b.addActionListener(e -> handleAction(t));
            buttonPanel.add(b);
        }
        frame.add(buttonPanel, BorderLayout.CENTER);

        setupKeyboard(); 
        frame.setVisible(true);
    }

    void setupKeyboard() {
        frame.setFocusable(true);
        frame.requestFocusInWindow();

        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isDigit(c) || "+-*/().^!%".indexOf(c) != -1) {
                    handleAction(String.valueOf(c));
                }
                char lower = Character.toLowerCase(c);
                if (lower == 's') handleAction("sin");
                else if (lower == 'c') handleAction("cos");
                else if (lower == 't') handleAction("tan");
                else if (lower == 'l') handleAction("log");
                else if (lower == 'n') handleAction("ln");
                else if (lower == 'p') handleAction("π");
                else if (lower == 'e') handleAction("e");
                else if (lower == 'g') handleAction("g");
            }

            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_ENTER) handleAction("=");
                else if (code == KeyEvent.VK_BACK_SPACE || code == KeyEvent.VK_DELETE) handleAction("DEL");
                else if (code == KeyEvent.VK_ESCAPE) handleAction("AC");
            }
        });
    }

    void updateModeText() {
        modeLabel.setText((isDegree ? "DEG" : "RAD") + (isShift ? " SHIFT" : "") + " [V.P.A.M]");
    }

    void handleAction(String t) {
        try {
            if (t.equals("ON")) {
                textField.setFont(new Font("Consolas", Font.BOLD, 22));
                textField.setText("Made by Kranti Yadav");
                Timer timer = new Timer(2000, e -> {
                    textField.setFont(new Font("Consolas", Font.BOLD, 35));
                    textField.setText("0");
                    expression = "";
                    historyLabel.setText("");
                });
                timer.setRepeats(false);
                timer.start();
            } else if (t.equals("SHIFT")) {
                isShift = !isShift;
                updateModeText();
            } else if (t.equals("AC")) {
                expression = ""; memory = 0; isShift = false;
                textField.setText("0"); historyLabel.setText("");
                updateModeText();
            } else if (t.equals("DEL")) {
                if (!expression.isEmpty()) {
                    expression = expression.substring(0, expression.length() - 1);
                    textField.setText(expression.isEmpty() ? "0" : expression);
                }
            } else if (t.equals("DEG")) {
                isDegree = !isDegree;
                updateModeText();
            } else if (t.equals("=")) {
                if (expression.isEmpty()) return;
                double res = evaluate(expression);
                lastAns = res;
                historyLabel.setText(expression + " =");
                expression = format(res);
                textField.setText(expression);
            } else if (t.equals("x²")) { expression += "^2"; textField.setText(expression);
            } else if (t.equals("x³")) { expression += "^3"; textField.setText(expression);
            } else if (t.equals("g")) { expression += "9.806"; textField.setText(expression);
            } else if (t.equals("c")) { expression += "299792458"; textField.setText(expression);
            } else if (t.equals("M+")) { memory += Double.parseDouble(textField.getText());
            } else if (t.equals("MR")) { expression += format(memory); textField.setText(expression);
            } else if (t.equals("MC")) { memory = 0;
            } else if (t.equals("S-D")) {
                try {
                    textField.setText(decimalToFraction(Double.parseDouble(textField.getText())));
                } catch (NumberFormatException ex) {
                    textField.setText("Math ERROR"); expression = "";
                }
            } else if (t.equals("MOD")) { expression += "MOD"; textField.setText(expression);
            } else if (t.equals("%")) {
                if (!expression.isEmpty()) {
                    double value = evaluate(expression) / 100.0;
                    expression = format(value);
                    textField.setText(expression);
                }
            } else if (t.equals("EXP")) { expression += "exp("; textField.setText(expression);
            } else if ("sin cos tan log ln √".contains(t)) {
                String func = t;
                if (isShift && (t.equals("sin") || t.equals("cos") || t.equals("tan"))) {
                    func = "a" + t;
                } else if (isShift && t.equals("ln")) {
                    func = "exp";
                }
                expression += func + "("; textField.setText(expression);
                if (isShift) {
                    isShift = false;
                    updateModeText();
                }
            } else {
                if (textField.getText().equals("0") && !t.equals(".")) expression = "";
                expression += t;
                textField.setText(expression);
            }
        } catch (Exception e) {
            textField.setText("Math ERROR");
            expression = "";
        }
        frame.requestFocusInWindow();
    }

    String decimalToFraction(double x) {
        if (x % 1 == 0) return String.valueOf((int)x);
        double h1=1, h2=0, k1=0, k2=1, b=x;
        for (int i=0; i<10; i++) {
            double a = Math.floor(b);
            double aux = h1; h1 = a*h1+h2; h2 = aux;
            aux = k1; k1 = a*k1+k2; k2 = aux;
            if (Math.abs(x - h1/k1) < 0.000001) break;
            b = 1/(b-a);
        }
        return (int)h1 + "⌟" + (int)k1;
    }

    double evaluate(String str) {
        final String s = str.replace("√", "sqrt")
                .replace("π", String.valueOf(Math.PI))
                .replace("Ans", String.valueOf(lastAns))
                .replace("MOD", "%")
                .replace("EXP", "exp")
                .replace(" ", "");
        return new Object() {
            int pos = -1, ch;
            void nextChar() { ch = (++pos < s.length()) ? s.charAt(pos) : -1; }
            boolean eat(int charToEat) { while (ch == ' ') nextChar(); if (ch == charToEat) { nextChar(); return true; } return false; }
            double parse() { nextChar(); return parseExpression(); }
            double parseExpression() {
                double x = parseTerm();
                for (;;) { if (eat('+')) x += parseTerm(); else if (eat('-')) x -= parseTerm(); else return x; }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else if (eat('%')) x %= parseFactor();
                    else if (ch == '(' || Character.isDigit(ch) || (ch >= 'a' && ch <= 'z')) {
                        x *= parseFactor();
                    } else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); if (eat('-')) return -parseFactor();
                double x; int startPos = this.pos;
                if (eat('(')) { x = parseExpression(); eat(')'); }
                else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(s.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = s.substring(startPos, this.pos);
                    if (func.equals("e")) {
                        x = Math.E;
                    } else {
                        x = parseFactor();
                        if (func.equals("sin")) x = isDegree ? Math.sin(Math.toRadians(x)) : Math.sin(x);
                        else if (func.equals("cos")) x = isDegree ? Math.cos(Math.toRadians(x)) : Math.cos(x);
                        else if (func.equals("tan")) {
                            if (isDegree && Math.abs(x % 180) == 90) throw new RuntimeException();
                            x = isDegree ? Math.tan(Math.toRadians(x)) : Math.tan(x);
                        } else if (func.equals("sqrt")) x = Math.sqrt(x);
                        else if (func.equals("log")) x = Math.log10(x);
                        else if (func.equals("ln")) x = Math.log(x);
                        else if (func.equals("exp")) x = Math.exp(x);
                        else if (func.equals("asin")) x = isDegree ? Math.toDegrees(Math.asin(x)) : Math.asin(x);
                        else if (func.equals("acos")) x = isDegree ? Math.toDegrees(Math.acos(x)) : Math.acos(x);
                        else if (func.equals("atan")) x = isDegree ? Math.toDegrees(Math.atan(x)) : Math.atan(x);
                        else throw new RuntimeException();
                    }
                } else throw new RuntimeException();
                if (eat('^')) x = Math.pow(x, parseFactor());
                if (eat('!')) { double f = 1; for (int i = 2; i <= (int)x; i++) f *= i; x = f; }
                return x;
            }
        }.parse();
    }

    String format(double val) { return new BigDecimal(val).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString(); }

    private void styleButton(JButton b, String t) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createRaisedBevelBorder());
        if (t.matches("[0-9.]")) b.setBackground(new Color(60, 60, 60));
        else if (t.equals("AC") || t.equals("DEL") || t.equals("ON")) b.setBackground(new Color(180, 60, 0));
        else if (t.equals("SHIFT")) b.setBackground(new Color(220, 130, 0));
        else b.setBackground(new Color(40, 40, 40));
    }

    public static void main(String[] args) { new Calculator(); }
}