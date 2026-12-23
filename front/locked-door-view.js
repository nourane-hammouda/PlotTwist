// F2 · « La porte verrouillée » : le joueur ferme des passages sur le plan, voit ce qui reste
// accessible depuis la pièce du crime, puis désigne les suspects qui pouvaient y entrer.
// Toute la logique (accessibilité, passages critiques, verdict) est calculée par l'API F2.

export const NOBODY = "__nobody__";

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

export function doorwayKey(fromId, toId) {
  return [fromId, toId].sort().join("::");
}

function formatMetres(distance) {
  const value = Number(distance);
  return Number.isFinite(value) ? `${value.toFixed(1).replace(".", ",")} m` : "? m";
}

function placeName(topology, id) {
  return topology.nodes.find((node) => node.id === id)?.name ?? id;
}

function doorwayLabel(topology, fromId, toId) {
  return `${placeName(topology, fromId)} ↔ ${placeName(topology, toId)}`;
}

function sameKeys(a, b) {
  return a.size === b.size && [...a].every((key) => b.has(key));
}

/**
 * @returns {{ html: string, overlay: { closedKeys: Set<string>, criticalKeys: Set<string>, unreachableIds: Set<string>, crimePlaceId: string|null } | null }}
 */
export function renderLockedDoorPanel(lockedDoorState, state, topology) {
  const heading = `<div class="ld-heading"><div><span class="section-overline">ÉNIGME DU PLAN</span><h3>La porte verrouillée</h3></div><span class="ld-tag">Accessibilité</span></div>`;

  if (lockedDoorState.status === "idle" || lockedDoorState.status === "loading") {
    return { html: `<section class="ld-panel" role="status">${heading}<p class="ld-muted">Chargement des énigmes…</p></section>`, overlay: null };
  }
  if (lockedDoorState.status === "error") {
    return {
      html: `<section class="ld-panel ld-panel-error" role="alert">${heading}<p class="ld-muted">Énigmes indisponibles : ${escapeHtml(lockedDoorState.error?.message ?? "erreur inconnue")}.</p><button type="button" class="ld-secondary" data-action="retry-locked-door">Réessayer</button></section>`,
      overlay: null,
    };
  }

  const puzzles = lockedDoorState.puzzles ?? [];
  if (puzzles.length === 0) {
    return { html: `<section class="ld-panel">${heading}<p class="ld-muted">Aucune énigme n’est disponible.</p></section>`, overlay: null };
  }
  const puzzle = puzzles.find((candidate) => candidate.id === state.lockedDoorPuzzleId) ?? puzzles[0];
  const closedKeys = new Set(state.lockedDoorClosed ?? []);
  const lockedKeys = new Set(puzzle.lockedDoorways.map((door) => doorwayKey(door.fromId, door.toId)));
  const doorsMatchStory = sameKeys(closedKeys, lockedKeys);
  const answer = new Set(state.lockedDoorAnswer ?? []);
  const verdict = lockedDoorState.verdict?.puzzleId === puzzle.id ? lockedDoorState.verdict : null;
  const accessibility = lockedDoorState.accessibility;

  const puzzleTabs = puzzles.map((candidate) => `<button type="button" class="ld-puzzle-tab ${candidate.id === puzzle.id ? "is-active" : ""}" data-action="select-locked-puzzle" data-id="${escapeHtml(candidate.id)}" aria-pressed="${candidate.id === puzzle.id}">${escapeHtml(candidate.title)}</button>`).join("");

  const doorButtons = topology.edges.map((edge) => {
    const key = doorwayKey(edge.fromId, edge.toId);
    const closed = closedKeys.has(key);
    const critical = accessibility?.data && !closed && accessibility.data.criticalKeys.has(key);
    return `<button type="button" class="ld-door ${closed ? "is-closed" : ""} ${critical ? "is-critical" : ""}" data-action="toggle-locked-door" data-id="${escapeHtml(key)}" aria-pressed="${closed}">
      <span class="ld-door-icon" aria-hidden="true">${closed ? "🔒" : "🚪"}</span>
      <span class="ld-door-copy"><strong>${escapeHtml(doorwayLabel(topology, edge.fromId, edge.toId))}</strong><small>${formatMetres(edge.distanceMetres)}${critical ? " · passage critique" : ""}</small></span>
    </button>`;
  }).join("");

  let accessibilityHtml = `<p class="ld-muted">Fermez une porte pour voir ce qui reste accessible depuis ${escapeHtml(puzzle.crimePlaceName)}.</p>`;
  if (accessibility?.status === "loading") {
    accessibilityHtml = `<p class="ld-muted" role="status">Calcul de l’accessibilité…</p>`;
  } else if (accessibility?.status === "error") {
    accessibilityHtml = `<p class="ld-error" role="alert">${escapeHtml(accessibility.error?.message ?? "Calcul impossible.")}</p>`;
  } else if (accessibility?.data) {
    const { reachablePlaceIds, unreachablePlaceIds, criticalDoorways } = accessibility.data.raw;
    const others = reachablePlaceIds.filter((id) => id !== puzzle.crimePlaceId).map((id) => placeName(topology, id));
    const criticalLabels = criticalDoorways.map((door) => doorwayLabel(topology, door.fromId, door.toId));
    accessibilityHtml = `<div class="ld-reach">
      <div><span class="ld-label">Depuis ${escapeHtml(puzzle.crimePlaceName)}, on atteint</span><strong>${others.length ? escapeHtml(others.join(", ")) : "aucune autre pièce"}</strong></div>
      <div><span class="ld-label">Pièces coupées</span><strong>${unreachablePlaceIds.length ? escapeHtml(unreachablePlaceIds.map((id) => placeName(topology, id)).join(", ")) : "aucune"}</strong></div>
      <div><span class="ld-label">Passages critiques restants</span><strong>${criticalLabels.length ? escapeHtml(criticalLabels.join(" · ")) : "aucun"}</strong></div>
    </div>`;
  }

  const storyCheck = closedKeys.size === 0
    ? ""
    : doorsMatchStory
      ? `<p class="ld-hint is-ok">✓ Les portes fermées correspondent au récit.</p>`
      : `<p class="ld-hint">Les portes fermées ne correspondent pas encore au récit.</p>`;

  const suspectOptions = puzzle.suspects.map((suspect) => {
    const checked = answer.has(suspect.id);
    const expected = verdict?.data?.expectedSuspectIds?.includes(suspect.id);
    const mark = verdict?.data ? (expected ? `<span class="ld-mark is-in">pouvait entrer</span>` : `<span class="ld-mark">bloqué·e</span>`) : "";
    return `<button type="button" class="ld-suspect ${checked ? "is-picked" : ""}" data-action="toggle-locked-suspect" data-id="${escapeHtml(suspect.id)}" aria-pressed="${checked}">
      <span class="ld-check" aria-hidden="true">${checked ? "✓" : ""}</span>
      <span class="ld-suspect-copy"><strong>${escapeHtml(suspect.name)}</strong><small>${escapeHtml(suspect.placeName)}</small></span>${mark}
    </button>`;
  }).join("");
  const nobodyPicked = answer.has(NOBODY);
  const nobodyOption = `<button type="button" class="ld-suspect ld-nobody ${nobodyPicked ? "is-picked" : ""}" data-action="toggle-locked-suspect" data-id="${NOBODY}" aria-pressed="${nobodyPicked}">
      <span class="ld-check" aria-hidden="true">${nobodyPicked ? "✓" : ""}</span>
      <span class="ld-suspect-copy"><strong>Personne</strong><small>Le coupable avait forcément la clé</small></span>
    </button>`;

  let verdictHtml = "";
  if (verdict?.status === "loading") {
    verdictHtml = `<p class="ld-muted" role="status">Vérification…</p>`;
  } else if (verdict?.status === "error") {
    verdictHtml = `<p class="ld-error" role="alert">${escapeHtml(verdict.error?.message ?? "Vérification impossible.")}</p>`;
  } else if (verdict?.data) {
    verdictHtml = `<div class="ld-verdict ${verdict.data.correct ? "is-correct" : "is-incorrect"}" role="status" aria-live="polite">
      <strong>${verdict.data.correct ? "Bien vu !" : "Pas tout à fait."}</strong>
      <p>${escapeHtml(verdict.data.explanation)}</p>
    </div>`;
  }

  const html = `<section class="ld-panel" aria-labelledby="ld-title">
    ${heading.replace("<h3>", '<h3 id="ld-title">')}
    <div class="ld-puzzle-tabs" role="group" aria-label="Choisir une énigme">${puzzleTabs}</div>
    <div class="ld-story"><span class="ld-label">${escapeHtml(puzzle.timeWindow)} · ${escapeHtml(puzzle.crimePlaceName)}</span><p>${escapeHtml(puzzle.story)}</p></div>
    <div class="ld-step"><span class="ld-step-title">1 · Fermez les portes verrouillées</span>
      <div class="ld-doors" role="group" aria-label="Passages du plan">${doorButtons}</div>
      ${storyCheck}
      ${accessibilityHtml}
    </div>
    <div class="ld-step"><span class="ld-step-title">2 · Qui pouvait atteindre ${escapeHtml(puzzle.crimePlaceName.toLowerCase())} sans clé ?</span>
      <div class="ld-suspects" role="group" aria-label="Suspects">${suspectOptions}${nobodyOption}</div>
      <div class="ld-actions">
        <button type="button" class="primary-button" data-action="submit-locked-answer" ${answer.size === 0 || verdict?.status === "loading" ? "disabled" : ""}>Vérifier ma réponse <span>→</span></button>
        <button type="button" class="ld-secondary" data-action="reset-locked-door">Recommencer</button>
      </div>
      ${verdictHtml}
    </div>
  </section>`;

  const unreachableIds = new Set(accessibility?.data?.raw.unreachablePlaceIds ?? []);
  return {
    html,
    overlay: {
      closedKeys,
      criticalKeys: accessibility?.data?.criticalKeys ?? new Set(),
      unreachableIds,
      crimePlaceId: puzzle.crimePlaceId,
    },
  };
}
