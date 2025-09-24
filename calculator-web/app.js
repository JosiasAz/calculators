(function(){
  const display = document.getElementById('display');
  const keys = document.querySelector('.keys');

  let a = null, op = null, bTyping = false;

  function setDisplay(v){
    const txt = String(v);
    display.value = txt.length > 16 ? Number(v).toExponential(6) : txt;
  }

  function inputDigit(d){
    if (display.value === '0' || (!bTyping && op)) {
      display.value = (d === '.' ? '0.' : d);
      bTyping = true;
      return;
    }
    if (d === '.' && display.value.includes('.')) return;
    display.value += d;
  }

  function doOp(nextOp){
    if (op && bTyping){
      equals();
    }
    a = parseFloat(display.value);
    op = nextOp;
    bTyping = false;
  }

  function percent(){
    const n = parseFloat(display.value);
    if (op && a !== null){
      setDisplay(a * (n/100));
    } else {
      setDisplay(n/100);
    }
  }

  function sign(){
    const n = parseFloat(display.value);
    setDisplay(-n);
  }

  function clearAll(){
    a = null; op = null; bTyping = false;
    setDisplay(0);
  }

  function backspace(){
    if (!bTyping) return;
    if (display.value.length <= 1 || (display.value.length===2 && display.value.startsWith('-'))) {
      setDisplay(0);
      bTyping = false;
    } else {
      display.value = display.value.slice(0,-1);
    }
  }

  function equals(){
    if (op === null || a === null) return;
    const b = parseFloat(display.value);
    let r = 0;
    switch(op){
      case '+': r = a + b; break;
      case '-': r = a - b; break;
      case '*': r = a * b; break;
      case '/': r = b === 0 ? NaN : a / b; break;
    }
    setDisplay(r);
    a = r; op = null; bTyping = false;
  }

  keys.addEventListener('click', e => {
    const t = e.target.closest('button');
    if (!t) return;
    if (t.dataset.num) return inputDigit(t.dataset.num);
    if (t.dataset.op) return doOp(t.dataset.op);
    const action = t.dataset.action;
    if (action === 'equals') return equals();
    if (action === 'clear') return clearAll();
    if (action === 'backspace') return backspace();
    if (action === 'percent') return percent();
    if (action === 'sign') return sign();
  });

  // Keyboard support
  window.addEventListener('keydown', (e) => {
    if (/\d/.test(e.key)) return inputDigit(e.key);
    if (e.key === '.') return inputDigit('.');
    if (['+','-','*','/'].includes(e.key)) return doOp(e.key);
    if (e.key === 'Enter' || e.key === '=') return equals();
    if (e.key === 'Backspace') return backspace();
    if (e.key === 'Escape') return clearAll();
    if (e.key === '%') return percent();
  });

  setDisplay(0);
})();