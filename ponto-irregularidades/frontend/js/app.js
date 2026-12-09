/* Front-end sem integração: tudo funciona com dados de exemplo (veja o bloco "Dados de exemplo"mais abaixo).
   Usuários de teste: demo@ponto.com / ponto1234 e funcionario@ponto.com / ponto1234 */


const $ = s => document.querySelector(s), $$ = s => [...document.querySelectorAll(s)];
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
}[c]));
const tipoNome = {
    ENTRADA: 'Entrada',
    SAIDA_ALMOCO: 'Saída para o intervalo',
    RETORNO_ALMOCO: 'Retorno do intervalo',
    SAIDA: 'Saída'
};
const fmt = d => d ? new Date(d).toLocaleString('pt-BR', {dateStyle: 'short', timeStyle: 'short'}) : '';
const reduzido = typeof matchMedia === 'function' && matchMedia('(prefers-reduced-motion: reduce)').matches;
let colabs = [], batidas = [], irregs = [];
let sessao = null;
try {
    sessao = JSON.parse(sessionStorage.getItem('sessao'));
} catch {
}

async function api(path, opts = {}) {
    return demoApi(path, opts);
}

function aviso(t, erro) {
    const d = document.createElement('div');
    d.textContent = t;
    if (erro) d.className = 'e';
    $('#aviso').append(d);
    setTimeout(() => d.remove(), 6000);
}

function ir(n) {
    ['carga', 'login', 'registro'].forEach(x => $('#' + x).classList.toggle('on', x === n));
    $('#app').classList.toggle('on', n === 'app');
}

function mostrar(v) {
    $$('.view').forEach(e => e.classList.toggle('on', e.id === v));
    $$('.nav .t').forEach(b => b.setAttribute('aria-current', b.dataset.v === v ? 'page' : 'false'));
    scrollTo({top: 0});
}

/* ====== Dados de exemplo (sem back-end) ====== */
const USUARIOS = [
    {nome: 'Marina Souza', email: 'demo@ponto.com', senha: 'ponto1234', matricula: '20240001', perfil: 'empresa'},
    {
        nome: 'Lívia Prado',
        email: 'funcionario@ponto.com',
        senha: 'ponto1234',
        matricula: '1005',
        perfil: 'funcionario',
        colaboradorId: 5
    }
];
let demo = null;

function hojeStr() {
    return new Date().toLocaleDateString('sv-SE');
}

function demoApi(path, opts) {
    const corpo = opts.body ? JSON.parse(opts.body) : null;
    if (path === '/auth/login') {
        const u = USUARIOS.find(x => x.email === String(corpo.email).trim().toLowerCase() && x.senha === String(corpo.senha).trim());
        if (!u) throw new Error('E-mail ou senha incorretos.');
        if (u.perfil !== corpo.perfil) throw new Error(`Esse e-mail não tem acesso de ${corpo.perfil === 'empresa' ? 'empresa' : 'funcionário'}. Troque o tipo de acesso acima.`);
        return {
            token: 'demo',
            nome: u.nome,
            email: u.email,
            matricula: u.matricula,
            perfil: u.perfil,
            colaboradorId: u.colaboradorId
        };
    }
    if (path === '/auth/registro') {
        const email = String(corpo.email).trim().toLowerCase(), mat = String(corpo.matricula).trim();
        if (USUARIOS.some(x => x.email === email)) throw new Error('E-mail já cadastrado.');
        if (USUARIOS.some(x => x.matricula === mat)) throw new Error('Matrícula já cadastrada.');
        USUARIOS.push({nome: String(corpo.nome).trim(), email, senha: corpo.senha, matricula: mat, perfil: 'empresa'});
        return {};
    }
    if (!demo) {
        const d = hojeStr();
        const c = [[1, 'Ana Ribeiro', '1001', 'Analista de RH'], [2, 'Bruno Lima', '1002', 'Desenvolvedor'], [3, 'Carla Mendes', '1003', 'Designer'], [4, 'Diego Alves', '1004', 'Suporte'], [5, 'Lívia Prado', '1005', 'Analista de RH']]
            .map(([id, nome, matricula, cargo]) => ({id, nome, matricula, cargo, jornadaDiariaHoras: 7}));
        const b = [
            [1, 1, 'ENTRADA', '09:00'], [2, 1, 'SAIDA_ALMOCO', '12:00'], [3, 1, 'RETORNO_ALMOCO', '13:00'], [4, 1, 'SAIDA', '17:00'],
            [5, 2, 'ENTRADA', '09:18'], [6, 2, 'SAIDA_ALMOCO', '11:40'], [7, 2, 'RETORNO_ALMOCO', '13:00'], [8, 2, 'SAIDA', '17:12'],
            [9, 3, 'ENTRADA', '08:45'], [10, 3, 'SAIDA_ALMOCO', '12:02'], [11, 3, 'RETORNO_ALMOCO', '13:10'], [12, 3, 'SAIDA', '17:00'],
            [13, 4, 'ENTRADA', '09:00'], [14, 4, 'SAIDA_ALMOCO', '12:00'], [15, 4, 'RETORNO_ALMOCO', '12:45'], [16, 4, 'SAIDA', '17:00']
        ].map(([id, colaboradorId, tipo, h]) => ({id, colaboradorId, tipo, dataHora: `${d}T${h}:00`}));
        const i = [
            [1, 5, 'Atraso', 'MEDIA', 'Entrada às 09:18; o horário começa às 09:00.'],
            [2, 9, 'Fora do horário', 'ALTA', 'Entrada registrada antes das 09:00.'],
            [3, 10, 'Fora do horário', 'BAIXA', 'Saída para intervalo após as 12:00.'],
            [4, 15, 'Retorno antecipado', 'ALTA', 'Retorno do intervalo antes das 13:00.'],
            [5, 8, 'Saída tardia', 'BAIXA', 'Saída registrada após as 17:00.']
        ].map(([id, batidaId, tipo, gravidade, descricao]) => {
            const x = b.find(y => y.id === batidaId);
            return {
                id,
                batidaId,
                colaboradorId: x.colaboradorId,
                colaboradorNome: c.find(y => y.id === x.colaboradorId).nome,
                tipo,
                gravidade,
                descricao,
                dataHora: x.dataHora
            };
        });
        demo = {c, b, i};
    }
    if (path === '/colaboradores') {
        if (corpo) demo.c.push({id: demo.c.length + 1, ...corpo});
        return demo.c;
    }
    if (path === '/batidas') {
        if (corpo) demo.b.push({id: demo.b.length + 1, ...corpo});
        return demo.b;
    }
    if (path === '/irregularidades') return demo.i;
    throw new Error('Rota não encontrada: ' + path);
}

/* Autenticação */
async function enviarAuth(form, caminho, corpo, depois) {
    const btn = form.querySelector('.btn'), erro = form.querySelector('.erro');
    erro.textContent = '';
    erro.className = 'erro';
    btn.disabled = true;
    try {
        depois(await api(caminho, {method: 'POST', body: JSON.stringify(corpo)}), erro);
    } catch (e) {
        erro.textContent = e.message;
    } finally {
        btn.disabled = false;
    }
}

let perfilLogin = 'empresa';
$$('.perfis button').forEach(b => b.onclick = () => {
    perfilLogin = b.dataset.perfil;
    $$('.perfis button').forEach(x => x.setAttribute('aria-pressed', x === b));
    $('#formLogin .erro').textContent = '';
});
$('#esqueci').onclick = () => aviso('Recuperação de senha: botão de demonstração, nada foi enviado.');
$('#google').onclick = () => aviso('Login com Google: botão de demonstração, ainda sem integração.');
$('#formLogin').onsubmit = e => {
    e.preventDefault();
    const f = {...Object.fromEntries(new FormData(e.target)), perfil: perfilLogin};
    enviarAuth(e.target, '/auth/login', f, r => {
        sessao = r;
        try {
            sessionStorage.setItem('sessao', JSON.stringify(r));
        } catch {
        }
        e.target.reset();
        ir('carga');
        setTimeout(entrar, reduzido ? 300 : 1400);
    });
};
$('#formReg').onsubmit = e => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    enviarAuth(e.target, '/auth/registro', f, () => {
        aviso('Conta criada. Agora é só entrar.');
        $('#formLogin [name=email]').value = f.email;
        e.target.reset();
        ir('login');
    });
};
$$('[data-ir]').forEach(b => b.onclick = () => ir(b.dataset.ir));

function sair() {
    clearInterval(relogio);
    document.body.classList.remove('perfil-funcionario');
    sessao = null;
    try {
        sessionStorage.removeItem('sessao');
    } catch {
    }
    colabs = batidas = irregs = [];
    ir('login');
}

$('#sair').onclick = sair;

function entrar() {
    const nome = sessao.nome || 'você', func = sessao.perfil === 'funcionario';
    document.body.classList.toggle('perfil-funcionario', func);
    $('#quemNome').textContent = nome + (func ? ' (funcionário)' : ' (empresa)');
    $('#av').textContent = nome[0].toUpperCase();
    $('#heroNome').textContent = nome.split(' ')[0];
    $('#heroSub').textContent = func
        ? `Você está logado como ${nome} · matrícula ${sessao.matricula}. Use a Javínia para consultar seu ponto.`
        : `Você está logado como ${nome}${sessao.matricula ? ' · matrícula ' + sessao.matricula : ''}.`;
    clearInterval(relogio);
    fecharChat(false);
    if (func) {
        $('#pNome').textContent = nome.split(' ')[0];
        mostrar('ponto');
        tic();
        relogio = setInterval(tic, 1000);
    } else {
        mostrar('painel');
        setTimeout(abrirChat, reduzido ? 250 : 800);
    }
    ir('app');
    carregar().then(() => {
        if (func) atualizarStatusJornada();
    });
}

/* Tela do funcionário */
const ORDEM = ['ENTRADA', 'SAIDA_ALMOCO', 'RETORNO_ALMOCO', 'SAIDA'];
const rotuloBater = {
    ENTRADA: 'Registrar entrada',
    SAIDA_ALMOCO: 'Registrar saída para o intervalo',
    RETORNO_ALMOCO: 'Registrar retorno do intervalo',
    SAIDA: 'Registrar saída'
};
const JORNADA = {entrada: '09:00', intervaloInicio: '12:00', intervaloFim: '13:00', saida: '17:00'};
let relogio = null;

function tic() {
    const d = new Date();
    $('#pHora').textContent = d.toLocaleTimeString('pt-BR');
    $('#pData').textContent = d.toLocaleDateString('pt-BR', {weekday: 'long', day: 'numeric', month: 'long'});
    atualizarStatusJornada();
}

function minhasHoje() {
    const hoje = hojeStr();
    return batidas.filter(b => b.colaboradorId == sessao.colaboradorId && String(b.dataHora).slice(0, 10) === hoje).sort((x, y) => String(x.dataHora).localeCompare(String(y.dataHora)));
}

function proximoEsperado() {
    return ORDEM[minhasHoje().length] || null;
}

function horaMinutos(hhmm) {
    return +hhmm.slice(0, 2) * 60 + +hhmm.slice(3, 5);
}

function agoraMinutos(data = new Date()) {
    return data.getHours() * 60 + data.getMinutes();
}

function emJanela(min, inicio, fim) {
    return min >= horaMinutos(inicio) && min <= horaMinutos(fim);
}

function validarHorarioTipo(tipo, data = new Date()) {
    const m = agoraMinutos(data);
    if (tipo === 'ENTRADA' || tipo === 'SAIDA_ALMOCO') {
        if (!emJanela(m, JORNADA.entrada, JORNADA.intervaloInicio)) throw new Error('Esse tipo de ponto só pode ser registrado entre 09:00 e 12:00.');
    }
    if (tipo === 'RETORNO_ALMOCO' || tipo === 'SAIDA') {
        if (!emJanela(m, JORNADA.intervaloFim, JORNADA.saida)) throw new Error('Esse tipo de ponto só pode ser registrado entre 13:00 e 17:00.');
    }
}

function validarSequencia(tipo) {
    const prox = proximoEsperado();
    if (!prox) throw new Error('Sua jornada de hoje já foi concluída.');
    if (tipo !== prox) throw new Error(`A próxima batida esperada é: ${tipoNome[prox]}.`);
}

function atualizarSelectPonto() {
    const prox = proximoEsperado(), sel = $('#tipoPontoFuncionario');
    if (prox) sel.value = prox;
}

function atualizarStatusJornada() {
    if (!sessao || sessao.perfil !== 'funcionario') return;
    const agora = new Date(), m = agoraMinutos(agora), status = $('#statusJornada');
    const faltamIntervalo = horaMinutos(JORNADA.intervaloInicio) - m;
    const faltamSaida = horaMinutos(JORNADA.saida) - m;
    if (m < horaMinutos(JORNADA.entrada)) status.textContent = 'A jornada ainda não começou. Você pode registrar a entrada a partir das 09:00.';
    else if (m <= horaMinutos(JORNADA.intervaloInicio)) status.textContent = faltamIntervalo > 0 ? `Faltam ${formataMinutos(faltamIntervalo)} para o intervalo.` : 'Já chegou o horário do intervalo.';
    else if (m < horaMinutos(JORNADA.intervaloFim)) status.textContent = `Você está no período de intervalo. O retorno é a partir das ${JORNADA.intervaloFim}.`;
    else if (m <= horaMinutos(JORNADA.saida)) status.textContent = faltamSaida > 0 ? `Faltam ${formataMinutos(faltamSaida)} para o fim do expediente.` : 'Já chegou o horário de saída.';
    else status.textContent = 'O expediente de hoje já terminou. Novas batidas agora devem gerar erro.';
}

function renderPonto() {
    const m = minhasHoje(), prox = proximoEsperado();
    $('#bater').disabled = !prox;
    $('#bater').textContent = prox ? rotuloBater[prox] : 'Jornada concluída por hoje';
    $('#pDica').textContent = `Horários permitidos: 09:00 às 12:00 e 13:00 às 17:00. Escolha o tipo de ponto antes de registrar.`;
    $('#tabMinhas').innerHTML = tabela(['Tipo', 'Horário'], m.map(b => `<tr><td>${esc(tipoNome[b.tipo] || b.tipo)}</td><td>${new Date(b.dataHora).toLocaleTimeString('pt-BR', {
        hour: '2-digit',
        minute: '2-digit'
    })}</td></tr>`), 'Você ainda não bateu o ponto hoje.');
    atualizarSelectPonto();
}

async function registrarPontoFuncionario() {
    const tipo = $('#tipoPontoFuncionario').value, d = new Date(), btn = $('#bater');
    btn.disabled = true;
    try {
        validarSequencia(tipo);
        validarHorarioTipo(tipo, d);
        await api('/batidas', {
            method: 'POST',
            body: JSON.stringify({
                colaboradorId: sessao.colaboradorId,
                tipo,
                dataHora: `${d.toLocaleDateString('sv-SE')}T${d.toLocaleTimeString('sv-SE')}`
            })
        });
        aviso(`${tipoNome[tipo]} registrada às ${d.toLocaleTimeString('pt-BR', {
            hour: '2-digit',
            minute: '2-digit'
        })}.`);
        await carregar();
    } catch (e) {
        aviso(e.message, true);
        renderPonto();
    }
}

$('#bater').onclick = registrarPontoFuncionario;

/* Dados e telas */
const nomeDe = id => colabs.find(c => c.id == id)?.nome ?? '—';
const HORARIOS = {
    'Analista de RH': {e: '09:00', s: '17:00', a: '12:00 às 13:00', cor: 'var(--pink)'},
    'Desenvolvedor': {e: '09:00', s: '17:00', a: '12:00 às 13:00', cor: 'var(--blue)'},
    'Designer': {e: '09:00', s: '17:00', a: '12:00 às 13:00', cor: 'var(--purple)'},
    'Suporte': {e: '09:00', s: '17:00', a: '12:00 às 13:00', cor: 'var(--cyan)'}
};
const horarioDe = c => c && HORARIOS[c.cargo];
const mins = h => +h.slice(0, 2) * 60 + +h.slice(3, 5);
const tabela = (cab, ls, vazio) => ls.length ? `<table><thead><tr>${cab.map(h => `<th>${h}</th>`).join('')}</tr></thead><tbody>${ls.join('')}</tbody></table>` : `<p class="vazio">${vazio}</p>`;

function conta(el, n) {
    if (reduzido || !n) {
        el.textContent = n;
        return;
    }
    const t0 = performance.now();
    (function p(t) {
        const k = Math.min((t - t0) / 700, 1);
        el.textContent = Math.round(n * (1 - Math.pow(1 - k, 3)));
        if (k < 1) requestAnimationFrame(p);
    })(t0);
}

function atualizarFiltros() {
    const cargos = [...new Set([...Object.keys(HORARIOS), ...colabs.map(c => c.cargo)].filter(Boolean))].sort((a, b) => a.localeCompare(b, 'pt-BR'));
    for (const id of ['#filtroColab', '#filtroBatidas']) {
        const el = $(id), anterior = el.value;
        el.innerHTML = '<option value="">Todas as profissões</option>' + cargos.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('');
        el.value = cargos.includes(anterior) ? anterior : '';
    }
}

$('#filtroColab').onchange = $('#filtroBatidas').onchange = render;

function render() {
    const hoje = hojeStr();
    conta($('#nColab'), colabs.length);
    conta($('#nIrreg'), irregs.length);
    conta($('#nHoje'), batidas.filter(b => String(b.dataHora).slice(0, 10) === hoje).length);
    $('#tabIrreg').innerHTML = tabela(['Colaborador', 'Tipo', 'Gravidade', 'Quando', 'Descrição'], irregs.map(i => {
            const g = String(i.gravidade).toUpperCase();
            return `<tr><td>${esc(i.colaboradorNome || nomeDe(i.colaboradorId))}</td><td>${esc(i.tipo)}</td><td><span class="tag g-${esc(g)}">${esc(g)}</span></td><td>${fmt(i.dataHora)}</td><td>${esc(i.descricao)}</td></tr>`;
        }),
        'Nenhuma irregularidade encontrada. Registre batidas para o modelo analisar.');
    $('#horarios').innerHTML = Object.entries(HORARIOS).map(([cargo, h]) => `<div class="vidro hr"><i class="dot" style="background:${h.cor}"></i><span>${cargo}</span><b>${h.e} às ${h.s}</b><span>Intervalo: ${h.a}</span></div>`).join('');
    atualizarFiltros();
    const equipe = colabs.filter(c => !$('#filtroColab').value || c.cargo === $('#filtroColab').value);
    const equipeBatidas = colabs.filter(c => !$('#filtroBatidas').value || c.cargo === $('#filtroBatidas').value);
    const registros = batidas.filter(b => !$('#filtroBatidas').value || equipeBatidas.some(c => c.id == b.colaboradorId));
    $('#totalColab').textContent = `${equipe.length} de ${colabs.length} colaboradores`;
    $('#totalBatidas').textContent = `${registros.length} de ${batidas.length} registros`;
    $('#tabColab').innerHTML = tabela(['Nome', 'Matrícula', 'Cargo', 'Horário'], equipe.map(c => {
        const h = horarioDe(c);
        return `<tr><td>${esc(c.nome)}</td><td>${esc(c.matricula)}</td><td>${esc(c.cargo)}</td><td>${h ? h.e + ' às ' + h.s : '—'}</td></tr>`;
    }), 'Nenhum colaborador encontrado para este filtro.');
    $('#tabBatidas').innerHTML = tabela(['Colaborador', 'Profissão', 'Tipo', 'Data e hora'], [...registros].sort((a, b) => String(b.dataHora).localeCompare(String(a.dataHora)))
        .map(b => `<tr><td>${esc(nomeDe(b.colaboradorId))}</td><td>${esc(colabs.find(c => c.id == b.colaboradorId)?.cargo || "—")}</td><td>${esc(tipoNome[b.tipo] || b.tipo)}</td><td>${fmt(b.dataHora)}</td></tr>`), 'Nenhuma batida encontrada para este filtro.');
    const op = equipeBatidas.map(c => `<option value="${esc(c.id)}">${esc(c.nome)}</option>`).join('');
    for (const s of ['#selBatida', '#cartaoColab']) {
        const v = $(s).value;
        $(s).innerHTML = op;
        if ([...$(s).options].some(o => o.value === v)) $(s).value = v;
    }
    cartao();
    if (sessao?.perfil === 'funcionario') renderPonto();
}

function cartao() {
    const id = $('#cartaoColab').value, dia = $('#cartaoDia').value, box = $('#cartao');
    const dd = batidas.filter(b => b.colaboradorId == id && String(b.dataHora).slice(0, 10) === dia).sort((a, b) => String(a.dataHora).localeCompare(String(b.dataHora)));
    if (!dd.length) {
        box.innerHTML = '<p class="vazio">Sem batidas deste colaborador neste dia.</p>';
        return;
    }
    const marc = new Set(irregs.map(i => i.batidaId).filter(Boolean));
    const col = colabs.find(c => c.id == id), hp = horarioDe(col);
    const prev = hp ? `<div class="prev" style="left:${mins(hp.e) / 14.4}%;width:${(mins(hp.s) - mins(hp.e)) / 14.4}%"></div>` : '';
    box.innerHTML = `<div class="eixo">${prev}${dd.map((b, i) => {
        const t = new Date(b.dataHora), m = t.getHours() * 60 + t.getMinutes();
        return `<div class="mk ${marc.has(b.id) ? 'bad' : ''} ${i % 2 ? 'dn' : ''}" style="left:${m / 14.4}%"><i></i><span>${t.toLocaleTimeString('pt-BR', {
            hour: '2-digit',
            minute: '2-digit'
        })}<small>${esc(tipoNome[b.tipo] || b.tipo)}</small></span></div>`;
    }).join('')}</div>
    <div class="horas">${[0, 6, 12, 18, 24].map(h => `<span>${h}h</span>`).join('')}</div>${hp ? `<p class="legenda">A faixa colorida mostra o horário previsto do cargo ${esc(col.cargo)}: ${hp.e} às ${hp.s}.</p>` : ''}`;
}

async function carregar() {
    const r = await Promise.allSettled([api('/colaboradores'), api('/batidas'), api('/irregularidades')]);
    colabs = r[0].value || [];
    batidas = r[1].value || [];
    irregs = r[2].value || [];
    if (sessao && r.some(x => x.status === 'rejected')) aviso('Não consegui carregar todos os dados. Confira se a API Spring está rodando.', true);
    render();
}

async function salvar(form, caminho, corpo, ok) {
    const b = form.querySelector('.btn');
    b.disabled = true;
    try {
        await api(caminho, {method: 'POST', body: JSON.stringify(corpo)});
        aviso(ok);
        form.reset();
        await carregar();
    } catch (e) {
        aviso(e.message, true);
    } finally {
        b.disabled = false;
    }
}

$('#formColab').onsubmit = e => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    salvar(e.target, '/colaboradores', {...f, jornadaDiariaHoras: 7}, 'Colaborador cadastrado.');
};
$('#formBatida').onsubmit = e => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    salvar(e.target, '/batidas', {
        colaboradorId: Number(f.colaboradorId),
        tipo: f.tipo,
        dataHora: f.dataHora
    }, 'Batida registrada.');
};
$('#cartaoColab').onchange = $('#cartaoDia').onchange = cartao;

/* Assistente Javínia */
function bolha(t, c) {
    const d = document.createElement('div');
    d.className = 'msg ' + (c || '');
    d.textContent = t;
    $('#msgs').append(d);
    $('#msgs').scrollTop = 1e9;
    return d;
}

const PERGUNTAS_EMPRESA = ['Quais são as irregularidades de hoje?', 'Qual é o horário padrão da equipe?', 'Como funciona o intervalo?', 'Por que uma batida pode ser marcada como suspeita?'];
const PERGUNTAS_FUNCIONARIO = ['Quais batidas eu fiz hoje?', 'Fiz algo errado no meu ponto?', 'Quanto tempo falta para o intervalo?', 'Quanto tempo falta para eu sair?', 'Quais horários são permitidos?'];

function perguntasAtuais() {
    return sessao?.perfil === 'funcionario' ? PERGUNTAS_FUNCIONARIO : PERGUNTAS_EMPRESA;
}

function opcoes(itens) {
    const d = document.createElement('div');
    d.className = 'opc';
    itens.forEach(([txt, fn]) => {
        const b = document.createElement('button');
        b.type = 'button';
        b.textContent = txt;
        b.onclick = () => {
            d.remove();
            fn();
        };
        d.append(b);
    });
    $('#msgs').append(d);
    $('#msgs').scrollTop = 1e9;
}

function comeco(primeira) {
    const intro = sessao?.perfil === 'funcionario'
        ? (primeira ? 'Oi! Eu sou a Javínia, sua ajudante de ponto. Posso consultar suas batidas, explicar os horários permitidos e dizer quanto falta para o intervalo ou para a saída.' : 'Sem problemas! Sobre o seu ponto, o que você quer saber agora?')
        : (primeira ? 'Oi, sou a Javínia! Como posso ajudar a empresa hoje?' : 'Claro! Qual é a sua próxima pergunta?');
    bolha(intro);
    opcoes(perguntasAtuais().map(p => [p, () => perguntar(p)]));
}

function formataMinutos(total) {
    if (total <= 0) return '0 minutos';
    const h = Math.floor(total / 60), m = total % 60;
    if (h && m) return `${h}h ${m}min`;
    if (h) return `${h}h`;
    return `${m} minutos`;
}

function respostaEmpresa(m) {
    const irHoje = irregs.filter(i => String(i.dataHora).slice(0, 10) === hojeStr());
    if (m.includes('irregular')) return irHoje.length
        ? `Hoje encontrei ${irHoje.length} registros com indício de irregularidade. Os principais motivos são batidas fora do horário permitido, retorno antecipado do intervalo e atraso.`
        : 'Hoje não encontrei irregularidades.';
    if (m.includes('horário')) return 'O horário padrão configurado para a equipe é das 09:00 às 12:00 e das 13:00 às 17:00.';
    if (m.includes('interval')) return 'O intervalo ocorre entre 12:00 e 13:00. Batidas fora dessa janela podem ser sinalizadas como inconsistência.';
    if (m.includes('suspeit') || m.includes('marcad')) return 'Uma batida pode ser marcada como suspeita quando acontece fora do horário permitido, em ordem incorreta ou com padrão diferente do esperado.';
    return 'Posso explicar horários, intervalo e irregularidades do dia.';
}

function respostaFuncionario(m) {
    const meus = minhasHoje();
    const meusIrregs = irregs.filter(i => i.colaboradorId == sessao.colaboradorId && String(i.dataHora).slice(0, 10) === hojeStr());
    const ag = new Date();
    const minAtual = agoraMinutos(ag);
    if (m.includes('batida') || m.includes('registro') || m.includes('ponto fiz')) {
        if (!meus.length) return 'Você ainda não registrou nenhuma batida hoje.';
        return 'Hoje você registrou: ' + meus.map(b => `${tipoNome[b.tipo]} às ${new Date(b.dataHora).toLocaleTimeString('pt-BR', {
            hour: '2-digit',
            minute: '2-digit'
        })}`).join(', ') + '.';
    }
    if (m.includes('errado') || m.includes('irregular')) {
        return meusIrregs.length
            ? 'Encontrei estas observações no seu ponto de hoje: ' + meusIrregs.map(i => i.descricao).join(' ')
            : 'Até agora, não encontrei irregularidades no seu ponto de hoje.';
    }
    if (m.includes('interval')) {
        if (minAtual < horaMinutos(JORNADA.entrada)) return `Seu expediente começa às ${JORNADA.entrada}. O intervalo será às ${JORNADA.intervaloInicio}.`;
        if (minAtual <= horaMinutos(JORNADA.intervaloInicio)) return `Faltam ${formataMinutos(horaMinutos(JORNADA.intervaloInicio) - minAtual)} para o intervalo.`;
        if (minAtual < horaMinutos(JORNADA.intervaloFim)) return `Você está no horário de intervalo. O retorno é às ${JORNADA.intervaloFim}.`;
        return 'O horário de intervalo já passou por hoje.';
    }
    if (m.includes('sair') || m.includes('encerrar') || m.includes('expediente')) {
        if (minAtual <= horaMinutos(JORNADA.saida)) return `Faltam ${formataMinutos(horaMinutos(JORNADA.saida) - minAtual)} para o fim do expediente.`;
        return 'O expediente de hoje já terminou.';
    }
    if (m.includes('horário') || m.includes('permitido')) return 'Você pode registrar pontos apenas entre 09:00 e 12:00, e entre 13:00 e 17:00. Fora desses horários, o sistema mostra erro.';
    if (m.includes('entrada') || m.includes('saída')) return `A ordem esperada do seu ponto é: ${ORDEM.map(t => tipoNome[t]).join(' → ')}.`;
    return 'Posso consultar suas batidas, dizer quanto falta para o intervalo ou saída e verificar se há algo errado no seu ponto.';
}

async function perguntar(t) {
    bolha(t, 'eu');
    const w = bolha('Pensando…', 'espera');
    const resposta = sessao?.perfil === 'funcionario' ? respostaFuncionario(t.toLowerCase()) : respostaEmpresa(t.toLowerCase());
    w.className = 'msg';
    w.textContent = resposta;
    bolha('Quer fazer outra pergunta ou sair?');
    opcoes([['Fazer outra pergunta', () => comeco(false)], ['Sair', () => fecharChat(false)]]);
}

function abrirChat() {
    $('#chat').classList.add('on');
    $('#bola').setAttribute('aria-expanded', 'true');
    $('#txtChat').placeholder = sessao?.perfil === 'funcionario' ? 'Pergunte sobre o seu ponto' : 'Ou escreva sua pergunta';
    if (!$('#msgs').children.length) comeco(true);
}

function fecharChat(silencioso) {
    $('#chat').classList.remove('on');
    $('#bola').setAttribute('aria-expanded', 'false');
    if (!silencioso) $('#msgs').innerHTML = '';
}

$('#bola').onclick = () => $('#chat').classList.contains('on') ? fecharChat(false) : abrirChat();
$('#fechar').onclick = () => fecharChat(false);
$('#formChat').onsubmit = e => {
    e.preventDefault();
    const t = $('#txtChat').value.trim();
    if (!t) return;
    $('#txtChat').value = '';
    $$('#msgs .opc').forEach(o => o.remove());
    perguntar(t);
};

/* Navegação e brilho que segue o mouse */
$$('.nav .t').forEach(b => b.onclick = () => mostrar(b.dataset.v));
$$('.go').forEach(c => {
    const f = () => c.dataset.v ? mostrar(c.dataset.v) : $('#' + c.dataset.alvo).scrollIntoView({
        behavior: reduzido ? 'auto' : 'smooth',
        block: 'center'
    });
    c.onclick = f;
    c.onkeydown = e => {
        if (e.key === 'Enter') f();
    };
});
document.addEventListener('pointermove', e => {
    const c = e.target.closest?.('.vidro');
    if (c) {
        const r = c.getBoundingClientRect();
        c.style.setProperty('--x', e.clientX - r.left + 'px');
        c.style.setProperty('--y', e.clientY - r.top + 'px');
    }
});

$('#cartaoDia').value = hojeStr();
setTimeout(() => sessao?.token ? entrar() : ir('login'), reduzido ? 400 : 1800);