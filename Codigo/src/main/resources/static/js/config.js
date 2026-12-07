// URL base da API.
// - Servido pelo próprio Spring Boot (localhost:8080 ou Render): mesma origem, usa "/api".
// - Servido pela Vercel (front-end separado): chama o back-end publicado no Render.
// Ajuste BACKEND_RENDER caso o serviço no Render tenha outro nome.
const BACKEND_RENDER = 'https://moeda-api-h4ht.onrender.com';

window.MOEDA_API_URL = window.location.hostname.endsWith('vercel.app')
    ? `${BACKEND_RENDER}/api`
    : '/api';


// Converte texto vindo da API em HTML seguro antes de usá-lo em innerHTML
function escaparHtml(valor) {
    return String(valor ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}