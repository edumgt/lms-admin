import { esc } from './dom.js';

export const onlineAccountText = (onlineId) => onlineId ? `온라인 ID: ${onlineId}` : '온라인 ID 없음';
export const studentIdentityText = (name, onlineId) => `${name || '-'} · ${onlineAccountText(onlineId)}`;

export function onlineAccountBadge(onlineId) {
  return `<small class="student-online-id ${onlineId ? 'is-linked' : 'is-unlinked'}">${esc(onlineAccountText(onlineId))}</small>`;
}

export function studentIdentityHtml(name, onlineId) {
  return `<span class="student-identity"><span class="student-identity__name">${esc(name || '-')}</span>${onlineAccountBadge(onlineId)}</span>`;
}
