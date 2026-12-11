const typeLabels = {
  ACCESS_BADGE: "BADGE D'ACCÈS",
  BROKEN_GLASS: "VERRE BRISÉ",
  PHYSICAL_TRACE: "TRACE PHYSIQUE",
};

const interferenceLabels = {
  UBIQUITY: "UBIQUITÉ",
  SOLITUDE_CONTRADICTED_BY_SUSPECT: "SOLITUDE CONTREDITE PAR UN SUSPECT",
  SOLITUDE_CONTRADICTED_BY_TRACE: "SOLITUDE CONTREDITE PAR UNE TRACE",
};

const relationLabels = {
  BEFORE: "avant",
  MEETS: "touche",
  OVERLAPS: "chevauche",
  STARTS: "commence avec",
  DURING: "pendant",
  FINISHES: "finit avec",
  EQUALS: "égal à",
  AFTER: "après",
  MET_BY: "touché par",
  OVERLAPPED_BY: "chevauché par",
  STARTED_BY: "commencé par",
  CONTAINS: "contient",
  FINISHED_BY: "fini avec",
};

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function renderInterferences(state) {
  const items = state.interferences ?? [];
  const body = state.interferencesError
    ? `<div class="empty-state" role="alert">${escapeHtml(state.interferencesError)}</div>`
    : items.length
      ? items.map((item) => `<article class="clue-card"><span class="tag">${escapeHtml(interferenceLabels[item.type] ?? item.type)}</span><p>${escapeHtml(item.first)}</p><p>${escapeHtml(item.second)}</p><footer><span>Relation temporelle : ${escapeHtml(relationLabels[item.relation] ?? item.relation)}</span></footer></article>`).join("")
      : `<div class="empty-state">Aucune contradiction détectée pour cette graine.</div>`;
  return `<section class="panel interference-panel"><div class="panel-heading"><div><h2>Interférences détectées</h2><p>Contradictions possibles entre les récits et les traces. Ce n'est pas une preuve de mensonge.</p></div><span class="section-overline">Algèbre d'Allen</span></div><div class="clue-list">${body}</div></section>`;
}

export function renderClues(root, state) {
  const query = state.clueQuery?.trim().toLocaleLowerCase("fr") ?? "";
  const traces = state.traces ?? [];
  const clues = traces.map((trace) => ({
    ...trace,
    title: trace.linkedFact,
    category: typeLabels[trace.type] ?? trace.type,
    place: trace.locationId || "Lieu non précisé",
    description: `Source : ${trace.source}`,
  }));
  const filteredClues = clues.filter((clue) =>
    `${clue.title} ${clue.category} ${clue.place} ${clue.description}`
      .toLocaleLowerCase("fr")
      .includes(query));
  const cards = state.tracesLoading
    ? `<div class="empty-state" role="status">Chargement des traces…</div>`
    : state.tracesError
      ? `<div class="empty-state" role="alert">${escapeHtml(state.tracesError)}<br /><button class="small-link" data-action="reload-traces">Réessayer</button></div>`
      : filteredClues.length
        ? filteredClues.map((clue) => {
            const collected = state.discoveredClues.includes(clue.id);
            const timestamp = new Date(clue.timestamp).toLocaleString("fr-FR");
            return `<article class="clue-card ${collected ? "collected" : ""}"><span class="tag">${escapeHtml(clue.category)}</span><h3>${escapeHtml(clue.title)}</h3><p>${escapeHtml(clue.description)}</p><footer><span>⌖ ${escapeHtml(clue.place)} · ${escapeHtml(timestamp)}</span>${collected ? "<span class=\"tag\">AU DOSSIER</span>" : `<button data-action="collect-clue" data-id="${escapeHtml(clue.id)}">+ Ajouter</button>`}</footer></article>`;
          }).join("")
        : `<div class="empty-state">${query ? "Aucune trace ne correspond à cette recherche." : "Aucune trace matérielle enregistrée pour cette graine."}</div>`;
  const discovered = clues.filter((clue) => state.discoveredClues.includes(clue.id));
  const inventory = discovered.map((clue) => `<div class="inventory-entry"><i>✳</i><span><strong>${escapeHtml(clue.title)}</strong><small>${escapeHtml(clue.place)}</small></span></div>`).join("");
  const count = discovered.length;
  const traceForm = `
    <form class="trace-form" data-action="create-trace">
      <div class="panel-heading"><div><h2>Consigner une trace</h2><p>Ajoutez un indice matériel à cette enquête.</p></div></div>
      <label class="field-label" for="trace-type">Type de trace</label>
      <select class="field-select" id="trace-type" name="type" required>
        <option value="ACCESS_BADGE">Badge d'accès</option>
        <option value="BROKEN_GLASS">Verre brisé</option>
        <option value="PHYSICAL_TRACE">Trace physique</option>
      </select>
      <label class="field-label" for="trace-timestamp">Date et heure</label>
      <input class="search-input" id="trace-timestamp" name="timestamp" type="datetime-local" required />
      <label class="field-label" for="trace-source">Source matérielle</label>
      <input class="search-input" id="trace-source" name="source" maxlength="500" required />
      <label class="field-label" for="trace-fact">Fait lié</label>
      <textarea class="search-input" id="trace-fact" name="linkedFact" maxlength="1000" required></textarea>
      <label class="field-label" for="trace-location">Lieu (facultatif)</label>
      <input class="search-input" id="trace-location" name="locationId" maxlength="120" />
      <button class="primary-button" type="submit">Enregistrer la trace <span>↗</span></button>
    </form>`;
  root.innerHTML = `
    <div class="view-header"><div><span class="section-overline">03 / ÉLÉMENTS MATÉRIELS</span><h2>Les détails racontent une autre histoire.</h2><p>Fouillez les lieux. Gardez une trace de ce qui ne colle pas.</p></div><span class="stat-badge">${count} / ${traces.length} INDICES</span></div>
    <div class="clue-layout">
      <section class="panel"><div class="panel-heading"><div><h2>À examiner</h2><p>Les traces matérielles de cette enquête.</p></div><span class="section-overline">Fouille</span></div><div class="clue-toolbar"><input class="search-input" type="search" placeholder="Rechercher une trace, un lieu…" aria-label="Rechercher une trace" value="${escapeHtml(query)}" data-action="search-clues" /></div><div class="clue-list">${cards}</div>${state.tracesLoading ? "" : traceForm}</section>
      <aside class="panel inventory-panel"><span class="section-overline">TABLEAU DE DÉDUCTION</span><div class="suspicion-score"><div><strong>${Math.min(96, 18 + count * 20)}%</strong><span> niveau de suspicion</span></div><span>EN CONSTRUCTION</span></div><div class="suspicion-meter"><span style="width:${Math.min(96, 18 + count * 20)}%"></span></div><p>Les indices collectés font évoluer la piste. Une preuve n'est jamais une certitude seule.</p><div class="inventory-divider"></div><div class="mini-label">VOTRE CARNET <strong>${count} PIÈCE${count > 1 ? "S" : ""}</strong></div>${inventory || "<p>Aucun indice consigné pour le moment.</p>"}</aside>
    </div>
    ${renderInterferences(state)}`;
  const input = root.querySelector('[data-action="search-clues"]');
  if (input) {
    input.addEventListener("input", (event) => {
      const cursor = event.target.selectionStart;
      state.onSearch?.(event.target.value);
      const next = root.querySelector('[data-action="search-clues"]');
      next?.focus();
      next?.setSelectionRange(cursor, cursor);
    });
  }
}