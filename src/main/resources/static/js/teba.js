/* ═══════════════════════════════════════════════════════
   TEBA – JavaScript global
   ═══════════════════════════════════════════════════════ */

// ── MAYÚSCULAS automáticas ────────────────────────────────────────
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('input[type=text], input[type=tel], textarea').forEach(function (el) {
        el.addEventListener('input', function () {
            const pos = this.selectionStart;
            this.value = this.value.toUpperCase();
            try { this.setSelectionRange(pos, pos); } catch (e) {}
        });
    });
});

// ── VALIDACIÓN CURP (formato oficial México) ──────────────────────
const CURP_REGEX = /^[A-Z]{4}\d{6}[HM](AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)[B-DF-HJ-NP-TV-Z]{3}[A-Z\d]\d$/;

function validarCurp(inp, errId) {
    const val = inp.value.trim().toUpperCase();
    const err = document.getElementById(errId);
    if (!val) { inp.classList.remove('invalid'); if (err) err.classList.remove('visible'); return true; }
    const ok = CURP_REGEX.test(val);
    inp.classList.toggle('invalid', !ok);
    if (err) err.classList.toggle('visible', !ok);
    return ok;
}

// ── VALIDACIÓN EDAD ───────────────────────────────────────────────
function calcularEdad(fechaStr) {
    if (!fechaStr) return null;
    const nac = new Date(fechaStr);
    const hoy = new Date();
    let edad = hoy.getFullYear() - nac.getFullYear();
    const m = hoy.getMonth() - nac.getMonth();
    if (m < 0 || (m === 0 && hoy.getDate() < nac.getDate())) edad--;
    return edad;
}

function validarEdadMin(inp, errId, minAnios) {
    const err = document.getElementById(errId);
    if (!inp.value) { inp.classList.remove('invalid'); if (err) err.classList.remove('visible'); return true; }
    const ok = calcularEdad(inp.value) >= minAnios;
    inp.classList.toggle('invalid', !ok);
    if (err) err.classList.toggle('visible', !ok);
    return ok;
}

// ── IMPRIMIR PDF ──────────────────────────────────────────────────
function imprimirPdf(id) {
    const frame = document.getElementById('pdfFrame');
    if (!frame) {
        window.open('/inscripcion/' + id + '/pdf', '_blank');
        return;
    }
    frame.onload = function () {
        try {
            frame.contentWindow.focus();
            frame.contentWindow.print();
        } catch (e) {
            window.open('/inscripcion/' + id + '/pdf', '_blank');
        }
    };
    frame.src = '/inscripcion/' + id + '/pdf';
}

// ── CP AUTOMÁTICO ─────────────────────────────────────────────────
const CP_MAP = {
    'NUEVO IXCATLÁN': '95628', 'RAYA CARACOL': '95628',
    'VEGA DEL JOVAL': '95628', 'ARROYO LEÓN': '95628',
    'ANDRÉS GÓMEZ ALEMÁN': '95629', 'AGUA FRÍA': '95629'
};
function autoCP(inp) {
    const cp = CP_MAP[inp.value.toUpperCase()];
    const cpField = document.getElementById('cpField');
    if (cp && cpField) cpField.value = cp;
}
