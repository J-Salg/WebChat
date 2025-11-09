'use strict';

const loginView = document.querySelector('#username-page');
const appView = document.querySelector('#chat-page');
const loginForm = document.querySelector('#usernameForm');
const formSend = document.querySelector('#messageForm');
const inputMessage = document.querySelector('#message');
const messagesPanel = document.querySelector('#chat-messages');
const rosterList = document.querySelector('#connectedUsers');
const logoutBtn = document.querySelector('#logout');
const meLabel = document.querySelector('#connected-user-fullname');

let stompClient = null;
let myNick = null;
let myName = null;
let peerId = null; 

function initSession(e) {
    e.preventDefault();
    myNick = document.querySelector('#nickname').value.trim();
    myName = myNick; 
    if (!myNick) return;

    loginView.classList.add('hidden');
    appView.classList.remove('hidden');

    const socket = new SockJS('/connect');
    stompClient = Stomp.over(socket);
    stompClient.debug = null; 
    stompClient.connect({}, onSessionReady, onSocketError);
}

function onSessionReady() {
    stompClient.subscribe(`/u/${myNick}/inbox`, handleInbound);
    stompClient.subscribe(`/feed/all`, handleInbound);

    stompClient.send(
        '/api/presence.join',
        {},
        JSON.stringify({ nickName: myNick, fullName: myName, status: 'ONLINE' })
    );

    meLabel.textContent = myName;
    refreshRoster();
}

async function refreshRoster() {
    const res = await fetch('/participants');
    let users = await res.json();
    users = users.filter(u => u.nickName !== myNick && (u.nickName || '').toLowerCase() !== 'test');
    rosterList.innerHTML = '';
    users.forEach(addUserRow);
}

function addUserRow(u) {
    const li = document.createElement('li');
    li.className = 'user-item';
    li.id = u.nickName;
    li.dataset.name = u.fullName;

    const name = document.createElement('span');
    name.textContent = u.fullName;

    const badge = document.createElement('span');
    badge.textContent = '0';
    badge.className = 'nbr-msg hidden';

    li.appendChild(name);
    li.appendChild(badge);
    li.addEventListener('click', onUserClick);
    rosterList.appendChild(li);
}

function onUserClick(e) {
    const li = e.currentTarget;
    [...document.querySelectorAll('.user-item')].forEach(x => x.classList.remove('active'));
    li.classList.add('active');
    peerId = li.id;
    // reset badge
    const badge = li.querySelector('.nbr-msg');
    if (badge) { badge.textContent = '0'; badge.classList.add('hidden'); }

    formSend.classList.remove('hidden');
    loadHistory();
}

function appendBubble(senderId, content) {
    const wrap = document.createElement('div');
    const sender = senderId === myNick;
    wrap.className = 'message ' + (sender ? 'sender' : 'receiver');
    const p = document.createElement('p');
    p.textContent = content;
    wrap.appendChild(p);
    messagesPanel.appendChild(wrap);
    messagesPanel.scrollTop = messagesPanel.scrollHeight;
}

async function loadHistory() {
    messagesPanel.innerHTML = '';
    if (!peerId) return;
    const res = await fetch(`/history/${myNick}/${peerId}`);
    const msgs = await res.json();
    msgs.forEach(m => appendBubble(m.senderId, m.content));
}

function onSocketError() {
    alert('Connection error. Please retry later.');
}

function publishMessage(e) {
    e.preventDefault();
    const text = inputMessage.value.trim();
    if (!text || !peerId) return;
    const msg = { senderId: myNick, recipientId: peerId, content: text, timestamp: new Date() };
    stompClient.send('/api/direct.send', {}, JSON.stringify(msg));
    appendBubble(myNick, text);
    inputMessage.value = '';
}

async function handleInbound(payload) {
    const body = JSON.parse(payload.body);
    if (body && body.nickName) {
        await refreshRoster();
        return;
    }
    if (body && body.senderId) {
        const from = body.senderId;
        if (peerId === from) {
            appendBubble(from, body.content);
        } else {
            const li = document.getElementById(from);
            if (li) {
                const badge = li.querySelector('.nbr-msg');
                if (badge) {
                    const v = parseInt(badge.textContent || '0', 10) + 1;
                    badge.textContent = String(v);
                    badge.classList.remove('hidden');
                }
            }
        }
    }
}

function signOut() {
    try {
        if (stompClient && myNick && myName) {
            stompClient.send('/api/presence.leave', {}, JSON.stringify({ nickName: myNick, fullName: myName, status: 'OFFLINE' }));
            stompClient.disconnect(() => {});
        }
    } finally {
        appView.classList.add('hidden');
        loginView.classList.remove('hidden');
    }
}

loginForm.addEventListener('submit', initSession, true);
formSend.addEventListener('submit', publishMessage, true);
logoutBtn.addEventListener('click', signOut, true);
window.onbeforeunload = () => signOut();

const bgSelect = document.getElementById('bgSelect');
const bgClasses = ['bg-tile','bg-xp-luna','bg-msn','bg-neon-grid','bg-win98'];
const themeRootClasses = ['theme-xp-luna','theme-msn','theme-win98'];
function applyTheme(cls){
    const b = document.body;
    bgClasses.forEach(c => b.classList.remove(c));
    themeRootClasses.forEach(c => b.classList.remove(c));
    b.classList.add(cls);
    if (cls === 'bg-xp-luna') b.classList.add('theme-xp-luna');
    if (cls === 'bg-msn') b.classList.add('theme-msn');
    if (cls === 'bg-win98') b.classList.add('theme-win98');
    try { localStorage.setItem('retro-chat-theme', cls); } catch (e) {}
}
if (bgSelect){
    try {
        const saved = localStorage.getItem('retro-chat-theme');
        if (saved && bgClasses.includes(saved)) {
            applyTheme(saved);
            bgSelect.value = saved;
        }
    } catch (e) {}
    bgSelect.addEventListener('change', e => applyTheme(e.target.value));
}
