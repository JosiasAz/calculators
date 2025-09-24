import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.MathContext;

public class Calculator extends JFrame {
    private final JTextField display = new JTextField("0");
    private BigDecimal a = null;
    private String op = null;
    private boolean bTyping = false;

    public Calculator() {
        super("Calculadora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(340, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setFont(new Font("SansSerif", Font.PLAIN, 28));
        display.setBackground(new Color(20, 25, 35));
        display.setForeground(new Color(230, 235, 240));
        display.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(14,14,14,14),
                BorderFactory.createEmptyBorder()));
        add(display, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5,4,10,10));
        String[] keys = {
            "C","⌫","%","÷",
            "7","8","9","x",
            "4","5","6","-",
            "1","2","3","+",
            "±","0",".","="
        };
        for (String k : keys) {
            JButton b = new JButton(k);
            b.setFont(new Font("SansSerif", Font.PLAIN, 22));
            if ("÷×−+".contains(k)) b.setBackground(new Color(49,62,85));
            else if ("=".equals(k)) b.setBackground(new Color(239,68,68));
            else if ("C".equals(k) || "⌫".equals(k) || "%".equals(k) || "±".equals(k)) b.setBackground(new Color(15,18,32));
            else b.setBackground(new Color(31,41,55));
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
            b.addActionListener(e -> onKey(k));
            grid.add(b);
        }
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        wrapper.add(grid, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        addKeyBindings();

        setVisible(true);
    }

    private void addKeyBindings() {
        JComponent root = (JComponent) this.getContentPane();
        root.setFocusable(true);
        root.requestFocusInWindow();
        int cond = JComponent.WHEN_IN_FOCUSED_WINDOW;
        InputMap im = root.getInputMap(cond);
        ActionMap am = root.getActionMap();

        String[] digits = "0 1 2 3 4 5 6 7 8 9 .".split(" ");
        for (String d : digits) {
            im.put(KeyStroke.getKeyStroke(d), "digit_"+d);
            am.put("digit_"+d, new AbstractAction(){ public void actionPerformed(ActionEvent e){ inputDigit(d);} });
        }
        String[][] ops = {{"+","+"},{"-","-"},{"*","×"},{"/","÷"}};
        for (String[] o : ops) {
            im.put(KeyStroke.getKeyStroke(o[0]), "op_"+o[0]);
            am.put("op_"+o[0], new AbstractAction(){ public void actionPerformed(ActionEvent e){ doOp(o[0]); }});
        }
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "eq");
        im.put(KeyStroke.getKeyStroke('='), "eq");
        am.put("eq", new AbstractAction(){ public void actionPerformed(ActionEvent e){ doEquals(); }});

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clear");
        am.put("clear", new AbstractAction(){ public void actionPerformed(ActionEvent e){ clearAll(); }});

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "backspace");
        am.put("backspace", new AbstractAction(){ public void actionPerformed(ActionEvent e){ backspace(); }});
    }

    private void onKey(String k){
        switch(k){
            case "C": clearAll(); break;
            case "⌫": backspace(); break;
            case "%": percent(); break;
            case "÷": doOp("/"); break;
            case "x": doOp("*"); break;
            case "-": doOp("-"); break;
            case "+": doOp("+"); break;
            case "±": sign(); break;
            case "=": doEquals(); break;
            case ".": inputDigit("."); break;
            default:
                inputDigit(k);
        }
    }

    private void setDisplay(BigDecimal v){
        String s = v.stripTrailingZeros().toPlainString();
        if (s.length() > 18) s = v.round(new MathContext(12)).toEngineeringString();
        display.setText(s);
    }

    private BigDecimal getDisplay(){
        try {
            return new BigDecimal(display.getText());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private void inputDigit(String d){
        String cur = display.getText();
        if ("0".equals(cur) || (!bTyping && op != null)) {
            display.setText(".".equals(d) ? "0." : d);
            bTyping = true;
            return;
        }
        if (".".equals(d) && cur.contains(".")) return;
        display.setText(cur + d);
        bTyping = true;
    }

    private void doOp(String next){
        if (op != null && bTyping) doEquals();
        a = getDisplay();
        op = next;
        bTyping = false;
    }

    private void percent(){
        BigDecimal n = getDisplay();
        if (op != null && a != null) {
            setDisplay(a.multiply(n).divide(new BigDecimal("100")));
        } else {
            setDisplay(n.divide(new BigDecimal("100")));
        }
    }

    private void sign(){
        setDisplay(getDisplay().negate());
    }

    private void clearAll(){
        a = null; op = null; bTyping = false;
        display.setText("0");
    }

    private void backspace(){
        if (!bTyping) return;
        String s = display.getText();
        if (s.length() <= 1 || (s.length()==2 && s.startsWith("-"))) {
            display.setText("0");
            bTyping = false;
        } else {
            display.setText(s.substring(0, s.length()-1));
        }
    }

    private void doEquals(){
        if (op == null || a == null) return;
        BigDecimal b = getDisplay();
        BigDecimal r = BigDecimal.ZERO;
        try {
            switch (op) {
                case "+": r = a.add(b); break;
                case "-": r = a.subtract(b); break;
                case "*": r = a.multiply(b); break;
                case "/":
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        display.setText("Erro");
                        a = null; op = null; bTyping = false;
                        return;
                    }
                    r = a.divide(b, MathContext.DECIMAL64);
                    break;
            }
        } catch (Exception e){
            display.setText("Erro");
            a = null; op = null; bTyping = false;
            return;
        }
        setDisplay(r);
        a = r; op = null; bTyping = false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}
