#!/usr/bin/env python3
"""
Calculadora CLI (Python) com avaliação segura via AST.
Suporta: + - * / // % **, parênteses, números decimais e funções básicas (sqrt, abs, round).
Uso:
  python main.py
Digite expressões como: 2+2, (5*3)-4/2, sqrt(9)+3**2
Comandos: :q para sair, :h para ajuda, :ex para exemplos
"""
import ast, math, operator, sys

# Operadores permitidos
OPS = {
    ast.Add: operator.add,
    ast.Sub: operator.sub,
    ast.Mult: operator.mul,
    ast.Div: operator.truediv,
    ast.FloorDiv: operator.floordiv,
    ast.Mod: operator.mod,
    ast.Pow: operator.pow,
    ast.USub: operator.neg,
    ast.UAdd: operator.pos,
}

# Funções permitidas
FUNCS = {
    'sqrt': math.sqrt,
    'abs': abs,
    'round': round,
}

def safe_eval(expr: str):
    """
    Avalia a expressão de forma segura, aceitando apenas nós AST permitidos.
    """
    try:
        node = ast.parse(expr, mode='eval')
    except SyntaxError as e:
        raise ValueError("Expressão inválida.") from e

    def _eval(n):
        if isinstance(n, ast.Expression):
            return _eval(n.body)
        if isinstance(n, ast.Constant) and isinstance(n.value, (int, float)):
            return n.value
        if isinstance(n, ast.Num):  # compat Python <3.8
            return n.n
        if isinstance(n, ast.UnaryOp) and type(n.op) in OPS:
            return OPS[type(n.op)](_eval(n.operand))
        if isinstance(n, ast.BinOp) and type(n.op) in OPS:
            left = _eval(n.left)
            right = _eval(n.right)
            op = OPS[type(n.op)]
            if op is operator.truediv and right == 0:
                raise ZeroDivisionError("Divisão por zero.")
            return op(left, right)
        if isinstance(n, ast.Call) and isinstance(n.func, ast.Name):
            name = n.func.id
            if name in FUNCS:
                args = [_eval(a) for a in n.args]
                return FUNCS[name](*args)
        if isinstance(n, ast.Name) and n.id in FUNCS:
            return FUNCS[n.id]
        if isinstance(n, ast.Tuple):
            return tuple(_eval(elt) for elt in n.elts)
        raise ValueError("Uso de operação ou função não permitida.")

    return _eval(node)

BANNER = """\
💻 Calculadora (Python CLI)
- Suporta: + - * / // % **, (), sqrt, abs, round
- Comandos: :h (ajuda), :ex (exemplos), :q (sair)
"""

HELP = """\
Digite expressões matemáticas. Exemplos:
  2+2
  (5*3)-4/2
  sqrt(9) + 3**2
  round(3.14159, 2)
Atalhos:
  :h  -> ajuda
  :ex -> exemplos
  :q  -> sair
"""

EXAMPLES = """\
Exemplos:
  12 + 30 / 5           => 18.0
  (2 + 3) * 4           => 20
  sqrt(81) + 7          => 16.0
  10 // 3               => 3
  10 % 3                => 1
  round(22/7, 3)        => 3.143
  -5 * (2 + 1)          => -15
"""

def main():
    print(BANNER)
    while True:
        try:
            expr = input(">>> ").strip()
        except (EOFError, KeyboardInterrupt):
            print("\nAté mais!")
            break
        if not expr:
            continue
        if expr in (":q", ":quit", "exit"):
            print("Até mais!")
            break
        if expr in (":h", ":help"):
            print(HELP)
            continue
        if expr in (":ex", ":examples"):
            print(EXAMPLES)
            continue
        try:
            result = safe_eval(expr)
            print(result)
        except Exception as e:
            print(f"Erro: {e}")

if __name__ == "__main__":
    main()
