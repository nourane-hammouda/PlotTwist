import { api } from "./api.js?v=f7-interface-recovery-1";
import { createDemoTrajectories, investigation } from "./data.js?v=f6-game-5";
import { renderSuspects } from "./suspects-view.js?v=f7-interface-recovery-1";
import { renderTimeline } from "./timeline-view.js?v=f2-locked-door-3";
import { doorwayKey, NOBODY } from "./locked-door-view.js?v=f2-locked-door-3";
import { renderClues } from "./clues-view.js";
import { bindF4BoardInteractions, renderVerdict } from "./verdict-view.js?v=f7-interface-recovery-1";

const root = document.querySelector("#view-root");
const toast = document.querySelector("#toast");
let f4BoardData = null;
let f4BoardRequestId = 0;
let toastTimer;
let traces = [];
let interferences = [];
let interferencesError = "";
let tracesLoading = false;
let tracesError = "";
let loadedTraceSeed = null;
let loadingTraceSeed = null;
let topologyState = { status: "idle", data: null, error: null };
let trajectoryState = { status: "idle", data: null, error: null };
let lockedDoorState = { status: "idle", puzzles: [], error: null, accessibility: null, verdict: null };
let accessibilityRequestId = 0;
let verdictDraft = null;
let verdictError = "";

function showToast(message) {
  toast.textContent = message;
  toast.classList.add("visible");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("visible"), 2600);
}

async function loadInterferences(seed) {
  try {
    const result = await api.listInterferences(seed);
    if (api.getState().seed !== seed) return;
    if (!Array.isArray(result)) throw new Error("La réponse des interférences est invalide.");
    interferences = result;
    interferencesError = "";
  } catch (error) {
    if (api.getState().seed !== seed) return;
    interferences = [];
    interferencesError = error.message;
  }
}

async function loadTraces() {
  const seed = api.getState().seed;
  if (loadedTraceSeed === seed || loadingTraceSeed === seed) return;

  if (loadedTraceSeed !== seed) {
    traces = [];
    interferences = [];
    interferencesError = "";
  }
  loadingTraceSeed = seed;
  tracesLoading = true;
  tracesError = "";
  render();
  try {
    const result = await api.listTraces(seed);
    if (api.getState().seed !== seed) return;
    if (!Array.isArray(result)) throw new Error("La réponse des traces est invalide.");

    traces = result;
    loadedTraceSeed = seed;
    await loadInterferences(seed);
    const traceIds = new Set(traces.map((trace) => trace.id));
    const discoveredClues = api.getState().discoveredClues.filter((id) => traceIds.has(id));
    if (discoveredClues.length !== api.getState().discoveredClues.length) {
      api.update({ discoveredClues });
    }
  } catch (error) {
    if (api.getState().seed === seed) tracesError = error.message;
  } finally {
    if (loadingTraceSeed === seed) {
      loadingTraceSeed = null;
      tracesLoading = false;
      render();
    }
  }
}

function currentLockedPuzzle() {
  const { puzzles } = lockedDoorState;
  return puzzles.find((puzzle) => puzzle.id === api.getState().lockedDoorPuzzleId) ?? puzzles[0] ?? null;
}

function loadLockedDoorPuzzles() {
  if (lockedDoorState.status === "loading" || lockedDoorState.status === "ready") return;
  lockedDoorState = { ...lockedDoorState, status: "loading", error: null };
  api.get("/places/puzzles")
    .then((puzzles) => {
      if (!Array.isArray(puzzles)) throw new Error("La réponse API ne contient pas d’énigmes.");
      lockedDoorState = { ...lockedDoorState, status: "ready", puzzles };
      refreshAccessibility();
    })
    .catch((error) => {
      lockedDoorState = { ...lockedDoorState, status: "error", error };
      render();
    });
}

function refreshAccessibility() {
  const puzzle = currentLockedPuzzle();
  const closed = api.getState().lockedDoorClosed ?? [];
  if (!puzzle || closed.length === 0) {
    lockedDoorState = { ...lockedDoorState, accessibility: null };
    render();
    return;
  }
  const requestId = ++accessibilityRequestId;
  lockedDoorState = { ...lockedDoorState, accessibility: { status: "loading", data: null, error: null } };
  render();
  api.post("/places/accessibility", {
    fromId: puzzle.crimePlaceId,
    closedDoorways: closed.map((key) => {
      const [fromId, toId] = key.split("::");
      return { fromId, toId };
    }),
  })
    .then((raw) => {
      if (requestId !== accessibilityRequestId) return;
      const criticalKeys = new Set(raw.criticalDoorways.map((door) => doorwayKey(door.fromId, door.toId)));
      lockedDoorState = { ...lockedDoorState, accessibility: { status: "ready", data: { raw, criticalKeys }, error: null } };
      render();
    })
    .catch((error) => {
      if (requestId !== accessibilityRequestId) return;
      lockedDoorState = { ...lockedDoorState, accessibility: { status: "error", data: null, error } };
      render();
    });
}

function submitLockedDoorAnswer() {
  const puzzle = currentLockedPuzzle();
  if (!puzzle) return;
  const answer = api.getState().lockedDoorAnswer ?? [];
  const suspectIds = answer.filter((id) => id !== NOBODY);
  lockedDoorState = { ...lockedDoorState, verdict: { puzzleId: puzzle.id, status: "loading", data: null, error: null } };
  render();
  api.post(`/places/puzzles/${encodeURIComponent(puzzle.id)}/answer`, { suspectIds })
    .then((data) => {
      lockedDoorState = { ...lockedDoorState, verdict: { puzzleId: puzzle.id, status: "ready", data, error: null } };
      render();
    })
    .catch((error) => {
      lockedDoorState = { ...lockedDoorState, verdict: { puzzleId: puzzle.id, status: "error", data: null, error } };
      render();
    });
}

function resetLockedDoor(patch = {}) {
  accessibilityRequestId += 1;
  lockedDoorState = { ...lockedDoorState, accessibility: null, verdict: null };
  api.update({ lockedDoorClosed: [], lockedDoorAnswer: [], ...patch });
}

function loadTopology() {
  if (topologyState.status === "loading" || topologyState.status === "ready") return;
  topologyState = { status: "loading", data: null, error: null };
  render();

  api.get("/places/topology")
    .then((topology) => {
      if (!Array.isArray(topology?.nodes) || !Array.isArray(topology?.edges)) {
        throw new Error("La réponse API ne contient pas de topologie valide.");
      }
      topologyState = { status: "ready", data: topology, error: null };
      const selectedRoomExists = topology.nodes.some(({ id }) => id === api.getState().selectedRoom);
      if (!selectedRoomExists && topology.nodes.length > 0) {
        api.update({ selectedRoom: topology.nodes[0].id });
      } else {
        render();
      }
    })
    .catch((error) => {
      topologyState = { status: "error", data: null, error };
      render();
    });
}

function loadTrajectories() {
  if (trajectoryState.status === "loading" || trajectoryState.status === "ready") return;
  trajectoryState = { status: "loading", data: null, error: null };
  render();

  api.getF6Trajectories()
    .then((trajectories) => {
      if (!Array.isArray(trajectories)) {
        throw new Error("La réponse API ne contient pas de trajets valides.");
      }
      trajectoryState = { status: "ready", data: trajectories, error: null, isDemo: false };
      render();
    })
    .catch((error) => {
      const demoTrajectories = createDemoTrajectories();
      trajectoryState = demoTrajectories.length > 0
        ? { status: "ready", data: demoTrajectories, error, isDemo: true }
        : { status: "error", data: null, error };
      render();
    });
}

function renderOverview(state) {
  const count = state.discoveredClues.length;
  const faces = investigation.suspects.map((suspect) => `<span class="face" title="${suspect.name}">${suspect.initial.slice(0, 1)}</span>`).join("");
  const f4Preview = f4BoardData
    ? `<p class="f4-overview-copy">Reliez deux déclarations et désignez celle qui ment pour vérifier votre déduction.</p>`
    : `<p class="f4-board-loading" role="status">Chargement des données…</p>`;
  root.innerHTML = `
    <div class="overview-grid">
      <div class="left-column"><section class="panel"><div class="panel-heading"><div><span class="section-overline">L'AFFAIRE EN BREF</span><h2>Une mort en pleine lumière.</h2></div><button class="small-link" data-tab="timeline">Voir la chronologie ↗</button></div>
        <div class="case-note"><span class="note-pin">✳</span><span class="section-overline">NOTE DU COMMISSAIRE</span><p>Victor Delatour, metteur en scène adulé et redouté, a été retrouvé sans vie sur la scène après la première. Cinq personnes étaient encore dans le théâtre. Toutes ont une bonne raison de mentir.</p></div>
        <div class="overview-lower"><div><div class="mini-label">PERSONNES DANS LE DOSSIER <strong>05 SUSPECTS</strong></div><div class="suspect-mini-list"><div class="face-stack">${faces}</div><span class="face-more">+ détails</span></div></div><div><div class="mini-label">INDICES RÉPERTORIÉS <strong>${count} / 8</strong></div><div class="clue-stat"><strong>${count}</strong><span>indice${count === 1 ? "" : "s"} découvert${count === 1 ? "" : "s"}</span></div><div class="clue-meter"><span style="width:${Math.max(12.5, count * 12.5)}%"></span></div></div></div>
      </section>
      <section class="panel f4-overview"><div class="panel-heading"><div><span class="section-overline">INCOHÉRENCES</span><h2>Des alibis se contredisent.</h2><p>${investigation.title}</p></div></div>
        ${f4Preview}
        <button class="primary-button f4-overview-button" type="button" data-tab="verdict">Ouvrir la validation <span>→</span></button>
      </section></div>
      <aside class="right-column"><section class="quote-card"><span class="quote-mark">“</span><blockquote>Le rideau tombe toujours. La question, c'est : qui est encore dans la salle ?</blockquote><cite>— Note anonyme, loge 3</cite></section><section class="next-step"><span class="section-overline">VOTRE PROCHAINE PISTE</span><h3>Fouillez les coulisses.</h3><p>Une trace a été signalée derrière la scène. Elle n'apparaît dans aucun rapport officiel.</p><button class="primary-button" data-tab="clues">Ouvrir le carnet <span>→</span></button></section></aside>
    </div>`;
}

function render() {
  const state = api.getState();
  document.querySelectorAll("[data-tab]").forEach((button) => {
    const active = button.dataset.tab === state.activeTab;
    button.classList.toggle("active", active);
    if (button.matches('[role="tab"]')) button.setAttribute("aria-selected", String(active));
  });
  document.querySelector("#clue-count").textContent = String(state.discoveredClues.length).padStart(2, "0");
  document.querySelector("#tab-clue-count").textContent = String(state.discoveredClues.length).padStart(2, "0");
  document.querySelector("#progress-value").textContent = `${state.discoveredClues.length} / 8`;
  document.querySelector("#progress-bar").style.width = `${Math.max(12.5, state.discoveredClues.length * 12.5)}%`;
  document.querySelector("#seed-display").textContent = state.seed;

  if (state.activeTab === "suspects") {
    renderSuspects(root, state);
  } else if (state.activeTab === "timeline") {
    renderTimeline(root, state, topologyState, trajectoryState, f4BoardData, lockedDoorState);
    if (topologyState.status === "idle") loadTopology();
    if (trajectoryState.status === "idle") loadTrajectories();
    if (lockedDoorState.status === "idle") loadLockedDoorPuzzles();
  } else if (state.activeTab === "clues") {
    renderClues(root, {
      ...state,
      traces,
      tracesLoading,
      tracesError,
      interferences,
      interferencesError,
      onSearch: (clueQuery) => api.update({ clueQuery }),
    });
  } else if (state.activeTab === "verdict") {
    renderVerdict(root, {
      ...state,
      accusationDraft: verdictDraft,
      accusationError: verdictError,
    }, f4BoardData);
  } else {
    renderOverview(state);
  }
}

function connectF4Declarations(firstDeclarationId, secondDeclarationId) {
  api.update({
    f4Accusation: {
      firstDeclarationId,
      secondDeclarationId,
      designatedLiarDeclarationId: null,
      designatedLiarName: null,
      correct: null,
      status: "linked",
    },
  });
}

function selectF4Declaration(declarationId) {
  const current = api.getState().f4Accusation;
  if (current?.firstDeclarationId && !current.secondDeclarationId) {
    if (current.firstDeclarationId === declarationId) {
      api.update({ f4Accusation: null });
      return;
    }
    connectF4Declarations(current.firstDeclarationId, declarationId);
    return;
  }

  api.update({
    f4Accusation: {
      firstDeclarationId: declarationId,
      secondDeclarationId: null,
      designatedLiarDeclarationId: null,
      designatedLiarName: null,
      correct: null,
      status: "selecting",
    },
  });
}

async function accuseF4Declaration(designatedLiarDeclarationId) {
  const current = api.getState().f4Accusation;
  if (!current?.firstDeclarationId || !current?.secondDeclarationId) return;
  const declaration = f4BoardData?.declarations.find((item) => item.id === designatedLiarDeclarationId);
  if (!declaration) {
    showToast("Cette déclaration n’est pas disponible dans les données.");
    return;
  }

  api.update({
    f4Accusation: {
      ...current,
      designatedLiarDeclarationId,
      designatedLiarName: declaration.suspectName,
      correct: null,
      status: "checking",
    },
  });

  try {
    const result = await api.submitF4Accusation({
      firstDeclarationId: current.firstDeclarationId,
      secondDeclarationId: current.secondDeclarationId,
      designatedLiarDeclarationId,
    });
    if (typeof result.correct !== "boolean") {
      throw new Error("La réponse ne contient pas le verdict booléen.");
    }

    api.update({
      f4Accusation: {
        ...api.getState().f4Accusation,
        correct: result.correct,
        status: result.correct ? "complete" : "wrong",
      },
    });
  } catch (error) {
    console.error("Impossible de vérifier l’accusation F4.", error);
    api.update({
      f4Accusation: {
        ...api.getState().f4Accusation,
        correct: null,
        status: "error",
        error: "La vérification a échoué. Réessayez.",
      },
    });
    showToast("La vérification de l’accusation a échoué.");
  }
}

document.addEventListener("click", (event) => {
  const target = event.target.closest("[data-tab], [data-action]");
  if (!target) return;
  if (target.dataset.tab) {
    api.update({ activeTab: target.dataset.tab });
    if (target.dataset.tab === "clues") void loadTraces();
    return;
  }
  const { action, id } = target.dataset;
  if (action === "clear-f4-link") {
    api.update({ f4Accusation: null });
    return;
  }
  if (action === "clear-accusation") {
    verdictDraft = null;
    verdictError = "";
    api.update({ accusation: null });
    return;
  }
  if (action === "reload-traces") {
    loadedTraceSeed = null;
    void loadTraces();
    return;
  }
  if (action === "retry-topology") {
    loadTopology();
    return;
  }
  if (action === "select-plan-mode") {
    api.update({ planMode: id });
    return;
  }
  if (action === "retry-locked-door") {
    lockedDoorState = { ...lockedDoorState, status: "idle" };
    loadLockedDoorPuzzles();
    return;
  }
  if (action === "select-locked-puzzle") {
    if (id !== currentLockedPuzzle()?.id) resetLockedDoor({ lockedDoorPuzzleId: id });
    return;
  }
  if (action === "toggle-locked-door") {
    const closed = new Set(api.getState().lockedDoorClosed ?? []);
    if (closed.has(id)) closed.delete(id); else closed.add(id);
    api.update({ lockedDoorClosed: [...closed] });
    refreshAccessibility();
    return;
  }
  if (action === "toggle-locked-suspect") {
    let answer = new Set(api.getState().lockedDoorAnswer ?? []);
    if (id === NOBODY) {
      answer = answer.has(NOBODY) ? new Set() : new Set([NOBODY]);
    } else {
      answer.delete(NOBODY);
      if (answer.has(id)) answer.delete(id); else answer.add(id);
    }
    lockedDoorState = { ...lockedDoorState, verdict: null };
    api.update({ lockedDoorAnswer: [...answer] });
    return;
  }
  if (action === "submit-locked-answer") {
    submitLockedDoorAnswer();
    return;
  }
  if (action === "reset-locked-door") {
    resetLockedDoor();
    return;
  }
  if (action === "retry-f6") {
    loadTrajectories();
    return;
  }
  if (action === "select-f6-journey") {
    api.update({ selectedF6Journey: id });
    return;
  }
  if (action === "answer-f6") {
    api.update({
      f6Answers: {
        ...api.getState().f6Answers,
        [id]: target.dataset.answer,
      },
    });
    return;
  }
  if (action === "select-f6-suspect") {
    api.update({ selectedF6Suspect: id, selectedF6Journey: null });
    return;
  }
  if (action === "scroll-to-plan") {
    const planHeading = root.querySelector("#f6-building-plan");
    if (planHeading) {
      const reducedMotion = window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;
      planHeading.scrollIntoView({ behavior: reducedMotion ? "auto" : "smooth", block: "start" });
    }
    return;
  }
  if (action === "select-floor") {
    api.update({ mapFloor: id === "all" ? "all" : Number(id) });
    return;
  }
  if (action === "enter-room") {
    api.update({ selectedRoom: id, activeRoomId: id });
    return;
  }
  if (action === "back-to-plan") {
    api.update({ activeRoomId: null });
    return;
  }
  if (action === "retry-f1") {
    renderSuspects(root, api.getState(), true);
    return;
  }
  if (action === "select-suspect") api.update({ selectedSuspect: id });
  if (action === "select-room") api.update({ selectedRoom: id });
  if (action === "collect-clue") {
    const clue = traces.find((item) => item.id === id);
    if (!api.getState().discoveredClues.includes(id)) {
      api.update({ discoveredClues: [...api.getState().discoveredClues, id] });
      showToast(`Indice ajouté au carnet : ${clue?.linkedFact ?? "trace matérielle"}`);
    }
  }
});

document.addEventListener("keydown", (event) => {
  if (event.key !== "Enter" && event.key !== " ") return;
  const node = event.target.closest?.(".plan-room[data-action='enter-room']");
  if (!node) return;
  event.preventDefault();
  node.dispatchEvent(new MouseEvent("click", { bubbles: true }));
});

document.addEventListener("change", (event) => {
  if (event.target.id === "interview-suspect") {
    api.update({ interviewSuspect: event.target.value });
    return;
  }

  const form = event.target.closest?.('form[data-action="accuse"]');
  if (!form) return;

  const focusedField = event.target;
  const focusSelector = focusedField.name === "proof"
    ? `[name="proof"][value="${focusedField.value}"]`
    : `#${focusedField.id}`;
  const formData = new FormData(form);
  verdictDraft = {
    suspectId: String(formData.get("suspectId") ?? ""),
    motive: String(formData.get("motive") ?? ""),
    clueIds: formData.getAll("proof").map(String),
  };
  verdictError = "";
  render();
  root.querySelector(focusSelector)?.focus();
});

document.addEventListener("submit", (event) => {
  if (event.target.matches('[data-action="create-trace"]')) {
    event.preventDefault();
    const form = new FormData(event.target);
    const timestamp = new Date(form.get("timestamp"));
    if (Number.isNaN(timestamp.getTime())) {
      showToast("Indiquez une date et une heure valides.");
      return;
    }

    const seed = api.getState().seed;
    const traceRequest = {
      type: form.get("type"),
      timestamp: timestamp.toISOString(),
      source: String(form.get("source")).trim(),
      linkedFact: String(form.get("linkedFact")).trim(),
      locationId: String(form.get("locationId")).trim() || null,
    };
    api.createTrace(seed, traceRequest).then((trace) => {
      if (api.getState().seed !== seed) return;
      traces = [...traces, trace].sort((left, right) => left.timestamp.localeCompare(right.timestamp));
      loadedTraceSeed = seed;
      tracesError = "";
      render();
      void loadInterferences(seed).then(render);
      showToast("Trace matérielle enregistrée.");
    }).catch((error) => {
      showToast(`Impossible d'enregistrer la trace : ${error.message}`);
    });
    return;
  }
  if (!event.target.matches('[data-action="accuse"]')) return;
  event.preventDefault();
  const form = new FormData(event.target);
  const suspectId = form.get("suspectId");
  const motive = form.get("motive");
  const clueIds = form.getAll("proof");
  if (!suspectId || !motive || clueIds.length === 0) {
    verdictDraft = {
      suspectId: String(suspectId ?? ""),
      motive: String(motive ?? ""),
      clueIds: clueIds.map(String),
    };
    const missing = [];
    if (!suspectId) missing.push("le coupable");
    if (!motive) missing.push("le mobile");
    if (clueIds.length === 0) missing.push("au moins une preuve");
    verdictError = `Il manque ${missing.join(", ")}. Complète ces choix avant de vérifier ta théorie.`;
    render();
    root.querySelector(!suspectId ? "#accused" : !motive ? "#motive" : '[name="proof"]')?.focus();
    return;
  }
  const solution = investigation.solution;
  const checks = {
    suspect: suspectId === solution.suspectId,
    motive: motive === solution.motive,
    proofs: clueIds.length === solution.clueIds.length && solution.clueIds.every((clueId) => clueIds.includes(clueId)),
  };
  const correct = Object.values(checks).every(Boolean);
  const explanation = correct
    ? "Les trois éléments correspondent aux indices de l'enquête sur la mort de Victor."
    : "Les critères marqués « à revoir » indiquent les éléments de ta théorie à reconsidérer.";
  verdictDraft = null;
  verdictError = "";
  api.update({ accusation: { suspectId, motive, clueIds, correct, checks, explanation } });
});

bindF4BoardInteractions(root, {
  onConnect: connectF4Declarations,
  onPin: accuseF4Declaration,
  onSelect: selectF4Declaration,
});

async function loadF4Board() {
  const requestId = ++f4BoardRequestId;
  try {
    const board = await api.getF4Board();
    if (requestId !== f4BoardRequestId) return false;
    f4BoardData = board;
    render();
    return true;
  } catch (error) {
    if (requestId !== f4BoardRequestId) return false;
    console.error("Impossible de charger les données F4.", error);
    showToast("Impossible de charger les déclarations.");
    return false;
  }
}

async function initializeF4() {
  await loadF4Board();
}

api.subscribe((state) => {
  render();
  if (state.activeTab === "clues" && state.seed !== loadedTraceSeed && state.seed !== loadingTraceSeed) {
    void loadTraces();
  }
});
render();
initializeF4();
if (api.getState().activeTab === "clues") void loadTraces();