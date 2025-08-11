import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CalculadoraGrafica {
    public static void main(String[] args) {
        // Cria a janela principal
        JFrame frame = new JFrame("Calculadora");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(350, 450);
        frame.setLayout(new BorderLayout());

        // Area de display
        JTextField display = new JTextField();
        display.setFont(new Font("Arial", Font.PLAIN, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        frame.add(display, BorderLayout.NORTH);

        // Painel de botoes
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 5, 5));

        // Textos dos botoes
        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+",
            "C", "<-", "", ""
        };

        // Cria e adiciona os botoes
        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.PLAIN, 18));
            
            // Adiciona acao aos botoes
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String command = e.getActionCommand();
                    
                    switch (command) {
                        case "=":
                            calcular(display);
                            break;
                        case "C":
                            display.setText("");
                            break;
                        case "<-":
                            String currentText = display.getText();
                            if (!currentText.isEmpty()) {
                                display.setText(currentText.substring(0, currentText.length() - 1));
                            }
                            break;
                        default:
                            display.setText(display.getText() + command);
                    }
                }
            });
            
            buttonPanel.add(button);
        }

        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private static void calcular(JTextField display) {
        try {
            String expression = display.getText();
            double result = eval(expression);
            display.setText(Double.toString(result));
        } catch (Exception e) {
            display.setText("Erro");
        }
    }

    // Metodo para avaliar expressoes matematicas simples
    private static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;
            
            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }
            
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }
            
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Caractere inesperado: " + (char)ch);
                return x;
            }
            
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm(); // adicao
                    else if (eat('-')) x -= parseTerm(); // subtracao
                    else return x;
                }
            }
            
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor(); // multiplicacao
                    else if (eat('/')) x /= parseFactor(); // divisao
                    else return x;
                }
            }
            
            double parseFactor() {
                if (eat('+')) return parseFactor(); // + unario
                if (eat('-')) return -parseFactor(); // - unario
                
                double x;
                int startPos = this.pos;
                if (eat('(')) { // parenteses
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numeros
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Caractere inesperado: " + (char)ch);
                }
                
                return x;
            }
        }.parse();
    }
}