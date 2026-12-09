/* Todas as telas usam a API Spring (veja o bloco "Back-end").
   Com o backend desligado, o login cai no modo de demonstração, com dados de exemplo:
   demo@ponto.com / ponto1234 e funcionario@ponto.com / ponto1234 */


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
    SAIDA_INTERVALO: 'Saída para o intervalo',
    RETORNO_INTERVALO: 'Retorno do intervalo',
    SAIDA: 'Saída'
};
const fmt = d => d ? new Date(d).toLocaleString('pt-BR', {dateStyle: 'short', timeStyle: 'short'}) : '';
const reduzido = typeof matchMedia === 'function' && matchMedia('(prefers-reduced-motion: reduce)').matches;
let colabs = [], batidas = [], irregs = [], jornadas = [];
let sessao = null;
try {
    sessao = JSON.parse(sessionStorage.getItem('sessao'));
} catch {
}

const modoDemo = () => sessao?.token === 'demo';

async function api(path, opts = {}) {
    if (modoDemo()) return demoApi(path, opts);
    return apiReal(path, opts.body ? JSON.parse(opts.body) : undefined);
}

/* ====== Back-end (Spring) ====== */
const API_URL = 'http://localhost:8080/api';

function mensagemPorStatus(s) {
    if (s === 401) return 'Sua sessão expirou. Saia e entre de novo.';
    if (s === 403) return 'Você não tem permissão para isso.';
    if (s === 503) return 'A assistente está indisponível no momento. Tente novamente em instantes.';
    return `Algo deu errado (erro ${s}).`;
}

/** Sem corpo faz GET; com corpo faz POST. */
async function apiReal(caminho, corpo) {
    const headers = {'Content-Type': 'application/json'};
    if (sessao?.token && sessao.token !== 'demo') headers.Authorization = 'Bearer ' + sessao.token;
    let r;
    try {
        r = await fetch(API_URL + caminho, corpo === undefined ? {headers} : {method: 'POST', headers, body: JSON.stringify(corpo)});
    } catch {
        const e = new Error('Não consegui falar com o servidor. Confira se o backend está rodando na porta 8080.');
        e.semServidor = true;
        throw e;
    }
    const dados = await r.json().catch(() => null);
    if (!r.ok) {
        const e = new Error(dados?.mensagem || mensagemPorStatus(r.status));
        e.status = r.status;
        throw e;
    }
    return dados;
}

async function login(corpo) {
    const usuario = String(corpo.email).trim();
    try {
        const t = await apiReal('/auth/login', {username: usuario, senha: corpo.senha});
        const perfil = t.perfil === 'FUNCIONARIO' ? 'funcionario' : 'empresa';
        if (perfil !== corpo.perfil) throw new Error(`Esse usuário não tem acesso de ${corpo.perfil === 'empresa' ? 'empresa' : 'funcionário'}. Troque o tipo de acesso acima.`);
        return {token: t.token, nome: usuario, perfil, colaboradorId: t.colaboradorId};
    } catch (e) {
        if (e.status === 401) throw new Error('Usuário ou senha incorretos.');
        if (!e.semServidor) throw e;
        aviso('Servidor desligado: entrando no modo de demonstração. A Javínia vai dar só respostas prontas.', true);
        return api('/auth/login', {method: 'POST', body: JSON.stringify(corpo)});
    }
}

function aviso(t, erro) {
    const d = document.createElement('div');
    d.textContent = t;
    if (erro) d.className = 'e';
    $('#aviso').append(d);
    setTimeout(() => d.remove(), 6000);
}

function ir(n) {
    ['carga', 'login'].forEach(x => $('#' + x).classList.toggle('on', x === n));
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

function hojeStr(d = new Date()) {
    return d.toLocaleDateString('sv-SE');
}

function agoraIso() {
    const d = new Date();
    return `${hojeStr(d)}T${d.toLocaleTimeString('sv-SE')}`;
}

/* Gravidade fixa por tipo de ocorrência do backend */
const OCORRENCIA = {
    ATRASO: ['Atraso', 'MEDIA'],
    INTERVALO_INSUFICIENTE: ['Intervalo curto', 'ALTA'],
    INTERJORNADA_VIOLADA: ['Descanso curto entre jornadas', 'ALTA'],
    HORA_EXTRA_EXCEDIDA: ['Hora extra acima do limite', 'MEDIA'],
    PADRAO_SUSPEITO_ML: ['Padrão suspeito (ML)', 'BAIXA']
};

function paraIrregularidade(o) {
    const [nome, gravidade] = OCORRENCIA[o.tipo] || [o.tipo, 'MEDIA'];
    return {
        id: o.id, batidaId: o.registroId, colaboradorId: o.colaboradorId, colaboradorNome: o.colaboradorNome,
        tipo: nome, gravidade, descricao: o.descricao, dataHora: o.dataHoraBatida
    };
}

function demoApi(caminho, opts) {
    const corpo = opts.body ? JSON.parse(opts.body) : null;
    const path = caminho.split('?')[0];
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
    if (!demo) {
        const d = hojeStr();
        const c = [[1, 'Ana Ribeiro', '1001', 'Analista de RH'], [2, 'Bruno Lima', '1002', 'Desenvolvedor'], [3, 'Carla Mendes', '1003', 'Designer'], [4, 'Diego Alves', '1004', 'Suporte'], [5, 'Lívia Prado', '1005', 'Analista de RH']]
            .map(([id, nome, matricula, cargo]) => ({id, nome, matricula, cargo, jornadaId: 1}));
        const b = [
            [1, 1, 'ENTRADA', '09:00'], [2, 1, 'SAIDA_INTERVALO', '12:00'], [3, 1, 'RETORNO_INTERVALO', '13:00'], [4, 1, 'SAIDA', '17:00'],
            [5, 2, 'ENTRADA', '09:18'], [6, 2, 'SAIDA_INTERVALO', '11:40'], [7, 2, 'RETORNO_INTERVALO', '13:00'], [8, 2, 'SAIDA', '17:12'],
            [9, 3, 'ENTRADA', '08:45'], [10, 3, 'SAIDA_INTERVALO', '12:02'], [11, 3, 'RETORNO_INTERVALO', '13:10'], [12, 3, 'SAIDA', '17:00'],
            [13, 4, 'ENTRADA', '09:00'], [14, 4, 'SAIDA_INTERVALO', '12:00'], [15, 4, 'RETORNO_INTERVALO', '12:45'], [16, 4, 'SAIDA', '17:00']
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
    if (path === '/registros' || path === '/registros/periodo') {
        if (corpo) demo.b.push({id: demo.b.length + 1, ...corpo, dataHora: corpo.dataHora || agoraIso()});
        return demo.b;
    }
    if (path === '/ocorrencias') return demo.i;
    if (path === '/jornadas') return [{id: 1, descricao: 'Comercial', horaEntrada: '09:00:00', horaSaida: '17:00:00', intervaloMinimoMin: 60}];
    if (path === '/eu') {
        const c = demo.c.find(x => x.id == sessao.colaboradorId);
        return {...c, jornada: demoApi('/jornadas', {})[0]};
    }
    throw new Error('Rota não encontrada: ' + path);
}

/* Autenticação */
async function enviarAuth(form, caminho, corpo, depois) {
    const btn = form.querySelector('.btn'), erro = form.querySelector('.erro');
    erro.textContent = '';
    erro.className = 'erro';
    btn.disabled = true;
    try {
        const r = caminho === '/auth/login' ? await login(corpo) : await api(caminho, {method: 'POST', body: JSON.stringify(corpo)});
        depois(r, erro);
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
$$('[data-ir]').forEach(b => b.onclick = () => ir(b.dataset.ir));

function sair() {
    clearInterval(relogio);
    document.body.classList.remove('perfil-funcionario');
    sessao = null;
    try {
        sessionStorage.removeItem('sessao');
    } catch {
    }
    colabs = batidas = irregs = jornadas = [];
    ir('login');
}

$('#sair').onclick = sair;

function cabecalho() {
    const nome = sessao.nome || 'você', func = sessao.perfil === 'funcionario';
    $('#quemNome').textContent = nome + (func ? ' (funcionário)' : ' (empresa)');
    $('#av').textContent = nome[0].toUpperCase();
    $('#heroNome').textContent = nome.split(' ')[0];
    $('#pNome').textContent = nome.split(' ')[0];
    $('#heroSub').textContent = func
        ? `Você está logado como ${nome}${sessao.matricula ? ' · matrícula ' + sessao.matricula : ''}. Use a Javínia para consultar seu ponto.`
        : `Você está logado como ${nome}${sessao.matricula ? ' · matrícula ' + sessao.matricula : ''}.`;
}

function entrar() {
    const func = sessao.perfil === 'funcionario';
    document.body.classList.toggle('perfil-funcionario', func);
    cabecalho();
    clearInterval(relogio);
    fecharChat(false);
    if (func) {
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
const ORDEM = ['ENTRADA', 'SAIDA_INTERVALO', 'RETORNO_INTERVALO', 'SAIDA'];
const rotuloBater = {
    ENTRADA: 'Registrar entrada',
    SAIDA_INTERVALO: 'Registrar saída para o intervalo',
    RETORNO_INTERVALO: 'Registrar retorno do intervalo',
    SAIDA: 'Registrar saída'
};
let JORNADA = {entrada: '09:00', saida: '17:00', intervaloMin: 60}; // trocada pela jornada real em carregar()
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
    const faltamSaida = horaMinutos(JORNADA.saida) - m;
    if (m < horaMinutos(JORNADA.entrada)) status.textContent = `A jornada começa às ${JORNADA.entrada}.`;
    else if (m <= horaMinutos(JORNADA.saida)) status.textContent = faltamSaida > 0 ? `Faltam ${formataMinutos(faltamSaida)} para o fim do expediente.` : 'Já chegou o horário de saída.';
    else status.textContent = 'O expediente de hoje já terminou.';
}

function renderPonto() {
    const m = minhasHoje(), prox = proximoEsperado();
    $('#bater').disabled = !prox;
    $('#bater').textContent = prox ? rotuloBater[prox] : 'Jornada concluída por hoje';
    $('#pDica').textContent = `Seu horário: ${JORNADA.entrada} às ${JORNADA.saida}, com intervalo de pelo menos ${JORNADA.intervaloMin} minutos.`;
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
        // o horário é o do servidor; a funcionária não escolhe data nem hora
        await api('/registros', {method: 'POST', body: JSON.stringify({colaboradorId: sessao.colaboradorId, tipo})});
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
const CORES = ['var(--pink)', 'var(--blue)', 'var(--purple)', 'var(--cyan)'];
const hm = t => String(t || '').slice(0, 5);
const horarioJornada = (j, i = 0) => j && {e: hm(j.horaEntrada), s: hm(j.horaSaida), a: `mínimo de ${j.intervaloMinimoMin} min`, cor: CORES[i % CORES.length], nome: j.descricao};
const horarioDe = c => c && horarioJornada(jornadas.find(j => j.id == c.jornadaId));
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
    const cargos = [...new Set(colabs.map(c => c.cargo).filter(Boolean))].sort((a, b) => a.localeCompare(b, 'pt-BR'));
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
    $('#horarios').innerHTML = jornadas.map(horarioJornada).map(h => `<div class="vidro hr"><i class="dot" style="background:${h.cor}"></i><span>${esc(h.nome)}</span><b>${h.e} às ${h.s}</b><span>Intervalo: ${h.a}</span></div>`).join('');
    $('#selJornada').innerHTML = jornadas.map(j => `<option value="${esc(j.id)}">${esc(j.descricao)} (${hm(j.horaEntrada)} às ${hm(j.horaSaida)})</option>`).join('');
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
    <div class="horas">${[0, 6, 12, 18, 24].map(h => `<span>${h}h</span>`).join('')}</div>${hp ? `<p class="legenda">A faixa colorida mostra o horário previsto da jornada ${esc(hp.nome)}: ${hp.e} às ${hp.s}.</p>` : ''}`;
}

async function carregar() {
    let r;
    if (sessao?.perfil === 'funcionario') {
        const id = sessao.colaboradorId;
        r = await Promise.allSettled([api('/eu'), api(`/registros?colaboradorId=${id}`), api(`/ocorrencias?colaboradorId=${id}`)]);
        const eu = r[0].value;
        if (eu) {
            colabs = [{id: eu.colaboradorId ?? eu.id, nome: eu.nome, matricula: eu.matricula, cargo: eu.cargo, jornadaId: eu.jornada?.id}];
            jornadas = eu.jornada ? [eu.jornada] : [];
            if (eu.jornada) JORNADA = {entrada: hm(eu.jornada.horaEntrada), saida: hm(eu.jornada.horaSaida), intervaloMin: eu.jornada.intervaloMinimoMin};
            sessao.nome = eu.nome;
            sessao.matricula = eu.matricula;
            cabecalho();
        }
        batidas = r[1].value || [];
    } else {
        const de = new Date();
        de.setDate(de.getDate() - 30);
        r = await Promise.allSettled([api('/colaboradores'), api(`/registros/periodo?de=${hojeStr(de)}&ate=${hojeStr()}`), api('/ocorrencias'), api('/jornadas')]);
        colabs = r[0].value || [];
        batidas = r[1].value || [];
        jornadas = r[3].value || [];
    }
    irregs = (r[2].value || []).map(o => modoDemo() ? o : paraIrregularidade(o));
    if (sessao && r.some(x => x.reason?.status === 401)) {
        aviso('Sua sessão expirou. Entre de novo.', true);
        return sair();
    }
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
    salvar(e.target, '/colaboradores', {...f, cpf: f.cpf.replace(/\D/g, ''), jornadaId: Number(f.jornadaId)}, 'Colaborador cadastrado.');
};
$('#formBatida').onsubmit = e => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    salvar(e.target, '/registros', {
        colaboradorId: Number(f.colaboradorId),
        tipo: f.tipo,
        dataHora: f.dataHora,
        justificativa: f.justificativa
    }, 'Batida lançada como ajuste manual.');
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
    if (m.includes('interval')) return `Seu intervalo precisa ter pelo menos ${JORNADA.intervaloMin} minutos.`;
    if (m.includes('sair') || m.includes('encerrar') || m.includes('expediente')) {
        if (minAtual <= horaMinutos(JORNADA.saida)) return `Faltam ${formataMinutos(horaMinutos(JORNADA.saida) - minAtual)} para o fim do expediente.`;
        return 'O expediente de hoje já terminou.';
    }
    if (m.includes('horário') || m.includes('permitido')) return `Seu horário é das ${JORNADA.entrada} às ${JORNADA.saida}.`;
    if (m.includes('entrada') || m.includes('saída')) return `A ordem esperada do seu ponto é: ${ORDEM.map(t => tipoNome[t]).join(' → ')}.`;
    return 'Posso consultar suas batidas, dizer quanto falta para o intervalo ou saída e verificar se há algo errado no seu ponto.';
}

let conversaId = null; // o backend devolve na primeira resposta; reenviar mantém a memória da conversa

async function perguntar(t) {
    bolha(t, 'eu');
    const w = bolha('Pensando…', 'espera');
    const botao = $('#formChat .btn');
    botao.disabled = true;
    let resposta;
    if (sessao?.token === 'demo') {
        resposta = sessao.perfil === 'funcionario' ? respostaFuncionario(t.toLowerCase()) : respostaEmpresa(t.toLowerCase());
    } else {
        try {
            const r = await apiReal('/chat', {conversationId: conversaId, mensagem: t});
            conversaId = r.conversationId;
            resposta = r.resposta.replace(/\*\*/g, ''); // tira o negrito em Markdown
        } catch (e) {
            resposta = e.message;
        }
    }
    botao.disabled = false;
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
    if (!silencioso) {
        $('#msgs').innerHTML = '';
        conversaId = null;
    }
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