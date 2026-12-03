import { investigation as data } from "./data.js?v=f4-interview-1";
import { api } from "./api.js?v=f4-interview-1";

const f8View = {
  status: "idle",
  suspects: [],
  traces: [],
  selectedTraceId: null,
  selectedSuspectId: null,
  replyBySuspect: {},
  message: "",
  requestId: 0,
  busySuspectId: null,
};

let f8LoadPromise = null;
let interviewEntrySequence = 0;

const f8StateLabels = {
  ASSURE: "Assuré",
  SUR_LA_DEFENSIVE: "Sur la défensive",
  AVEU_PARTIEL: "Aveu partiel",
  AVEU_COMPLET: "Aveu complet",
  FERME: "Fermé",
};

const f8AssessmentLabels = {
  COMPATIBLE: "La trace ne contredit pas cette version",
  CONTRADICTION: "Contradiction trouvée",
  OFF_TOPIC: "Preuve hors sujet",
  DUPLICATE: "Preuve déjà présentée",
  TERMINAL: "Confrontation terminée",
};

const f8TraceTypeLabels = {
  ACCESS_BADGE: "Badge d'accès",
  PHYSICAL_TRACE: "Trace physique",
  BROKEN_GLASS: "Verre brisé",
};

const f8SecretTypeLabels = {
  VOL: "Vol",
  CHANTAGE: "Chantage",
  MEURTRE: "Meurtre",
};

function escapeF8(value) {
  return String(value ?? "").replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

function f8TimeMinutes(value) {
  const [hours, minutes] = value.split(":").map(Number);
  return hours * 60 + minutes;
}

function f8TimeLabel(timestamp) {
  return new Intl.DateTimeFormat("fr-FR", {
    hour: "2-digit",
    minute: "2-digit",
    timeZone: "Europe/Paris",
  }).format(new Date(timestamp));
}

function f8VisibleVersion(suspect) {
  const activeVersion = suspect.activeVersion ?? [];
  return activeVersion.length > 0 ? activeVersion : suspect.lastVersion ?? [];
}

function f8VersionLabel(versionId) {
  if (!versionId) return "";
  if (versionId === "principal") return "Version principale";
  const fallbackNumber = versionId.match(/(?:repli|fallback)-(\d+)$/i)?.[1];
  return fallbackNumber ? `Repli ${fallbackNumber}` : versionId;
}

function f8NumberLabel(value) {
  return Number(value).toLocaleString("fr-FR", { maximumFractionDigits: 2 });
}

function f8SignedNumberLabel(value) {
  const amount = Number(value);
  return `${amount > 0 ? "+" : ""}${f8NumberLabel(amount)}`;
}

function f8TimeSlots() {
  const boundaries = [...new Set(f8View.suspects.flatMap((suspect) =>
    f8VisibleVersion(suspect).flatMap(({ startTime, endTime }) => [
      f8TimeMinutes(startTime),
      f8TimeMinutes(endTime),
    ]),
  ))].sort((first, second) => first - second);

  return boundaries.slice(0, -1).map((start, index) => {
    const end = boundaries[index + 1];
    return {
      startTime: `${String(Math.floor(start / 60)).padStart(2, "0")}:${String(start % 60).padStart(2, "0")}`,
      endTime: `${String(Math.floor(end / 60)).padStart(2, "0")}:${String(end % 60).padStart(2, "0")}`,
    };
  });
}

function f8DeclarationForSlot(suspect, slot) {
  return f8VisibleVersion(suspect).find(({ startTime, endTime }) =>
    startTime <= slot.startTime && endTime >= slot.endTime,
  );
}

function f8RenderMarkup() {
  if (f8View.status === "loading" || f8View.status === "idle") {
    return `<section class="f8-confrontation" id="f8-step" aria-labelledby="f8-heading"><header class="f8-heading"><div><span class="f8-overline">ÉTAPE 3 / INTERROGER</span><h2 id="f8-heading">Confronter un alibi</h2></div></header><p class="f8-message" role="status">Chargement des suspects et des traces…</p></section>`;
  }
  if (f8View.status === "error") {
    return `<section class="f8-confrontation" id="f8-step" aria-labelledby="f8-heading"><header class="f8-heading"><div><span class="f8-overline">ÉTAPE 3 / INTERROGER</span><h2 id="f8-heading">Confronter un alibi</h2></div></header><p class="f8-message f8-message--error" role="alert">${escapeF8(f8View.message)}</p><button class="f8-button" type="button" data-f8-retry>Réessayer</button></section>`;
  }

  const slots = f8TimeSlots();
  const selectedTrace = f8View.traces.find((trace) => trace.id === f8View.selectedTraceId);
  const selectedTraceSuspect = f8View.suspects.find(
    (suspect) => suspect.id === selectedTrace?.subjectSuspectId,
  );
  const slotHeadings = slots.map((slot) =>
    `<th scope="col">${escapeF8(slot.startTime)}–${escapeF8(slot.endTime)}</th>`,
  ).join("");
  const suspectRows = f8View.suspects.map((suspect) => {
    const stateLabel = f8StateLabels[suspect.state] ?? suspect.state;
    const exhausted = suspect.versionsExhausted;
    const gaugeRatio = suspect.composure / suspect.initialComposure;
    const gaugeLevel = gaugeRatio > 0.66 ? "high" : gaugeRatio > 0.33 ? "medium" : "low";
    const cells = slots.map((slot) => {
      const declaration = f8DeclarationForSlot(suspect, slot);
      const contradicted = Boolean(declaration?.contradicted);
      const cellClasses = [
        "f8-alibi-cell",
        contradicted ? "f8-alibi-cell--contradicted" : "",
        exhausted ? "f8-alibi-cell--exhausted" : "",
      ].filter(Boolean).join(" ");
      const place = declaration ? escapeF8(declaration.placeName) : "—";
      return `<td><div class="${cellClasses}"${contradicted ? ' aria-label="Déclaration contredite par une preuve"' : ""}><span>${exhausted ? `<s>${place}</s>` : place}</span></div></td>`;
    }).join("");
    const versionLabel = exhausted
      ? `<span class="f8-version-exhausted">Plus aucune version ne tient</span>${suspect.lastVersionId ? `<s class="f8-version-removed">${escapeF8(f8VersionLabel(suspect.lastVersionId))}</s>` : ""}`
      : escapeF8(f8VersionLabel(suspect.activeVersionId));
    const selected = f8View.selectedSuspectId === suspect.id;
    const confrontationDisabled = Boolean(f8View.busySuspectId)
      || !selectedTrace
      || !selected;
    const targetName = selectedTraceSuspect?.name ?? selectedTrace?.subjectSuspectId;
    const confrontationHint = !selectedTrace
      ? "Choisis une preuve dans la liste."
      : selectedTrace.subjectSuspectId === suspect.id
        ? "La date et le lieu seront comparés à sa version."
        : `Cette preuve concerne ${escapeF8(targetName)} : ici, elle sera hors sujet.`;
    return `<tr class="${selected ? "f8-suspect-row--selected" : ""}">
      <th class="f8-suspect-cell" scope="row"><strong>${escapeF8(suspect.name)}</strong><span class="f8-state f8-state--${escapeF8(suspect.state.toLowerCase())}">${escapeF8(stateLabel)}</span><div class="f8-gauge f8-gauge--${gaugeLevel}"><span class="f8-gauge-label">Sang-froid</span><progress max="${escapeF8(suspect.initialComposure)}" value="${escapeF8(suspect.composure)}" aria-label="Sang-froid de ${escapeF8(suspect.name)}"></progress><span>${escapeF8(suspect.composure)} / ${escapeF8(suspect.initialComposure)}</span></div></th>
      <td class="f8-version-cell">${versionLabel}</td>
      ${cells}
      <td class="f8-action-cell" data-f8-drop-suspect="${escapeF8(suspect.id)}">
        <div class="f8-action-controls">
          <button class="f8-button f8-button--select${selected ? " f8-button--select-active" : ""}" type="button" data-f8-select-suspect="${escapeF8(suspect.id)}" aria-pressed="${selected}"${f8View.busySuspectId ? " disabled" : ""}>${selected ? "Suspect choisi" : `Choisir ${escapeF8(suspect.name)}`}</button>
          <button class="f8-button" type="button" data-f8-confront-suspect="${escapeF8(suspect.id)}"${confrontationDisabled ? " disabled" : ""}>Présenter la preuve</button>
        </div>
        <small>${confrontationHint}</small>
      </td>
    </tr>
    `;
  }).join("");
  const responseCards = f8View.suspects.map((suspect) => {
    const journalEntries = suspect.journal ?? [];
    const latestReply = f8View.replyBySuspect[suspect.id] ?? journalEntries[0];
    const secret = suspect.revealedSecret;
    if (!latestReply && !secret && !suspect.nextParticipantName && journalEntries.length === 0) return "";
    const assessmentLabel = latestReply
      ? f8AssessmentLabels[latestReply.assessment] ?? latestReply.assessment
      : "";
    const assessmentClass = latestReply?.assessment?.toLowerCase() ?? "";
    const journal = journalEntries.length > 0
      ? `<section class="f8-journal" aria-label="Journal de confrontation de ${escapeF8(suspect.name)}"><h4>Journal de confrontation</h4><ol>${journalEntries.map((entry) => `<li class="f8-journal-entry"><div><strong>${escapeF8(entry.traceSource)}</strong><span>${escapeF8(f8TraceTypeLabels[entry.traceType] ?? entry.traceType)} · ${escapeF8(f8TimeLabel(entry.traceTimestamp))}</span></div><small>${escapeF8(entry.suspectName)} · ${escapeF8(f8AssessmentLabels[entry.assessment] ?? entry.assessment)} · ${escapeF8(f8StateLabels[entry.state] ?? entry.state)}</small><p>${escapeF8(entry.reply)}</p><small>Sang-froid : ${escapeF8(f8NumberLabel(entry.composureBefore))} → ${escapeF8(f8NumberLabel(entry.composureAfter))} (${escapeF8(f8SignedNumberLabel(entry.composureChange))})</small></li>`).join("")}</ol></section>`
      : "";
    return `<article class="f8-response-card">
      ${assessmentLabel ? `<span class="f8-assessment f8-assessment--${escapeF8(assessmentClass)}">${escapeF8(assessmentLabel)}</span>` : ""}
      ${latestReply ? `<p class="f8-reply" role="status"><strong>${escapeF8(suspect.name)} :</strong> ${escapeF8(latestReply.reply)} <span class="f8-state-label">${escapeF8(f8StateLabels[latestReply.state] ?? latestReply.state)}</span></p>` : ""}
      ${secret ? `<div class="f8-secret"><span class="f8-overline">SECRET RÉVÉLÉ · ${escapeF8(f8SecretTypeLabels[secret.type] ?? secret.type)}</span><h3>${escapeF8(secret.title)}</h3>${secret.provisional ? `<p class="f8-provisional-note">Fixture provisoire · narration à valider jeudi avec Nourane.</p>` : ""}${secret.participants?.length ? `<p class="f8-secret-participants">Participants : <strong>${escapeF8(secret.participants.join(" → "))}</strong></p>` : ""}${secret.description ? `<p>${escapeF8(secret.description)}</p>` : ""}${suspect.nextParticipantName ? `<p class="f8-next-link">Maillon suivant : <strong>${escapeF8(suspect.nextParticipantName)}</strong></p>` : ""}</div>` : ""}
      ${journal}
    </article>`;
  }).join("");

  const traceCards = f8View.traces.map((trace) => {
    const selected = trace.id === f8View.selectedTraceId;
    const subjectName = f8View.suspects.find((suspect) => suspect.id === trace.subjectSuspectId)?.name
      ?? trace.subjectSuspectId;
    return `<button class="f8-trace${selected ? " f8-trace--selected" : ""}" type="button" draggable="true" data-f8-select-trace="${escapeF8(trace.id)}" aria-pressed="${selected}" aria-label="Sélectionner ${escapeF8(f8TraceTypeLabels[trace.type] ?? trace.type)} à ${escapeF8(f8TimeLabel(trace.timestamp))}">
      <span class="f8-trace-meta">${escapeF8(f8TraceTypeLabels[trace.type] ?? trace.type)} · ${escapeF8(f8TimeLabel(trace.timestamp))}</span>
      <strong>${escapeF8(trace.source)}</strong>
      <span>${escapeF8(trace.linkedFact)}</span>
      <small>${escapeF8(trace.locationName ?? "Lieu inconnu")}</small>
      <small>Concerne ${escapeF8(subjectName)}</small>
    </button>`;
  }).join("");

  return `<section class="f8-confrontation" id="f8-step" aria-labelledby="f8-heading">
    <header class="f8-heading"><div><span class="f8-overline">ÉTAPE 3 / CONFRONTER</span><h2 id="f8-heading">Tester un alibi avec une preuve</h2><p>L'aveu d'Éloïse porte sur un secret secondaire partagé avec Gabriel; il ne désigne pas le meurtrier de Victor Delatour.</p></div><button class="f8-button f8-button--quiet" type="button" data-f8-reset${f8View.busySuspectId ? " disabled" : ""}>Recommencer F8</button></header>
    ${f8View.message ? `<p class="f8-message" role="status">${escapeF8(f8View.message)}</p>` : ""}
    <div class="f8-how-to">
      <p><strong>À faire :</strong> choisis une preuve, clique sur « Choisir » pour le suspect, puis sur « Présenter la preuve ». Tu peux aussi glisser une preuve sur n'importe quelle ligne. Au clavier, sélectionne la preuve et le suspect avec Entrée, puis active « Présenter la preuve ». Les questions de l'étape Verdict peuvent aussi lancer directement le test de la preuve liée.</p>
      <p class="f8-how-to-note">Une preuve destinée à un autre suspect est classée hors sujet : elle ne contredit pas sa version. Le tableau montre les lieux déclarés; il ne choisit pas l'heure de la preuve.</p>
    </div>
    <div class="f8-evidence-area"><div class="f8-evidence-heading"><div><h3>1 · Choisis une preuve</h3><p>${selectedTrace ? `Sélection : ${escapeF8(selectedTrace.source)} · ${escapeF8(f8TimeLabel(selectedTrace.timestamp))} · concerne ${escapeF8(selectedTraceSuspect?.name ?? selectedTrace.subjectSuspectId)}.` : "Commence par le badge d'accès de 21:12; il contredit le premier alibi d'Éloïse."}</p></div></div><div class="f8-traces">${traceCards}</div></div>
    <div class="f8-evidence-heading f8-board-heading"><div><h3>2 · Choisis un suspect et présente la preuve</h3><p>Choisis sa ligne, puis clique sur « Présenter la preuve ». Tu peux aussi tester une preuve hors sujet.</p></div></div>
    <div class="f8-grid-scroll"><table class="f8-grid"><thead><tr><th scope="col">Suspect · sang-froid</th><th scope="col">Version défendue</th>${slotHeadings}<th scope="col">Action</th></tr></thead><tbody>${suspectRows}</tbody></table></div>
    ${responseCards ? `<div class="f8-response-area" tabindex="-1" aria-live="polite"><h3>3 · Lis la réaction</h3><div class="f8-response-list">${responseCards}</div></div>` : ""}
    <div class="f8-live-message" aria-live="polite">${f8View.message ? escapeF8(f8View.message) : ""}</div>
  </section>`;
}

function f8ReplaceSection(root) {
  root.querySelector(".f8-confrontation")?.replaceWith(
    new DOMParser().parseFromString(f8RenderMarkup(), "text/html").body.firstElementChild,
  );
}

function f8Load(root) {
  if (f8View.status === "ready") return Promise.resolve();
  if (f8View.status === "loading") return f8LoadPromise ?? Promise.resolve();
  if (f8View.status !== "idle") return Promise.resolve();

  f8View.status = "loading";
  f8ReplaceSection(root);
  const requestId = ++f8View.requestId;
  f8LoadPromise = Promise.all([api.getF8Suspects(), api.getF8Traces()])
    .then(([suspects, traces]) => {
      if (requestId !== f8View.requestId) return;
      if (!Array.isArray(suspects) || !Array.isArray(traces)) {
        throw new Error("La réponse F8 ne contient pas les suspects et les traces attendus.");
      }
      const suspectIds = new Set(suspects.map((suspect) => suspect?.id));
      if (traces.some((trace) => (
        typeof trace?.subjectSuspectId !== "string"
        || !suspectIds.has(trace.subjectSuspectId)
      ))) {
        throw new Error(
          "L'API F8 ne précise pas le suspect de chaque preuve. Redémarre l'application depuis le code actuel.",
        );
      }
      f8View.suspects = suspects;
      f8View.traces = traces;
      f8View.status = "ready";
      f8View.message = "";
      f8ReplaceSection(root);
    })
    .catch((error) => {
      if (requestId !== f8View.requestId) return;
      f8View.status = "error";
      f8View.message = `Impossible de charger la confrontation : ${error.message}`;
      f8ReplaceSection(root);
    })
    .finally(() => {
      f8LoadPromise = null;
    });
  return f8LoadPromise;
}

async function f8Confront(root, suspectId, traceId, restoreFocus = false) {
  if (f8View.busySuspectId || !traceId) return null;
  f8View.busySuspectId = suspectId;
  f8View.message = "La preuve est présentée au suspect…";
  f8ReplaceSection(root);

  try {
    const result = await api.confrontF8(suspectId, traceId);
    const suspects = await api.getF8Suspects();
    if (!Array.isArray(suspects)) {
      throw new Error("La réponse API des suspects est invalide.");
    }
    f8View.suspects = suspects;
    f8View.replyBySuspect = {
      ...f8View.replyBySuspect,
      [suspectId]: result,
    };
    f8View.selectedTraceId = null;
    f8View.selectedSuspectId = null;
    f8View.message = "";
    return result;
  } catch (error) {
    f8View.message = `La confrontation a échoué : ${error.message}`;
    return null;
  } finally {
    f8View.busySuspectId = null;
    f8ReplaceSection(root);
    if (restoreFocus) {
      const traceButtons = [...root.querySelectorAll("[data-f8-select-trace]")];
      (traceButtons.find((button) => button.dataset.f8SelectTrace === f8View.selectedTraceId)
        ?? traceButtons[0])
        ?.focus();
    }
  }
}

async function f8Reset(root) {
  f8View.busySuspectId = "reset";
  f8View.message = "Réinitialisation des confrontations…";
  f8ReplaceSection(root);
  try {
    await api.resetF8();
    const suspects = await api.getF8Suspects();
    if (!Array.isArray(suspects)) {
      throw new Error("La réponse API des suspects est invalide.");
    }
    f8View.suspects = suspects;
    f8View.replyBySuspect = {};
    f8View.selectedTraceId = null;
    f8View.selectedSuspectId = null;
    f8View.message = "Les trois confrontations ont été réinitialisées.";
    api.update({ interviewHistoryBySuspect: {} });
  } catch (error) {
    f8View.message = `La réinitialisation a échoué : ${error.message}`;
  } finally {
    f8View.busySuspectId = null;
    f8ReplaceSection(root);
  }
}

function updateInterviewHistory(suspectId, updateEntry) {
  const historyBySuspect = api.getState().interviewHistoryBySuspect ?? {};
  const history = historyBySuspect[suspectId] ?? [];
  const nextHistory = history.map((entry) => (
    updateEntry(entry) ?? entry
  ));
  api.update({
    interviewHistoryBySuspect: {
      ...historyBySuspect,
      [suspectId]: nextHistory,
    },
  });
}

function askContextQuestion(root, suspectId, questionId) {
  const question = data.contextInterviews[suspectId]?.find((item) => item.id === questionId);
  if (!question) return;

  const historyBySuspect = api.getState().interviewHistoryBySuspect ?? {};
  const history = historyBySuspect[suspectId] ?? [];
  if (history.some((entry) => entry.questionId === questionId)) return;

  const entry = {
    id: `${Date.now()}-${++interviewEntrySequence}`,
    questionId,
    question: question.question,
    answer: question.answer,
    traceId: question.traceId ?? null,
    clueId: question.clueId ?? null,
    declarationIds: question.declarationIds ?? (question.declarationId ? [question.declarationId] : []),
  };
  api.update({
    interviewHistoryBySuspect: {
      ...historyBySuspect,
      [suspectId]: [...history, entry],
    },
  });
  [...root.querySelectorAll("[data-context-entry-id]")]
    .find((card) => card.dataset.contextEntryId === entry.id)
    ?.focus();
}

async function testContextProof(root, suspectId, entryId) {
  const history = api.getState().interviewHistoryBySuspect?.[suspectId] ?? [];
  const entry = history.find((item) => item.id === entryId);
  if (!entry?.traceId || entry.proofResult || f8View.busySuspectId) return;

  await f8Load(root);
  if (f8View.status !== "ready") return;

  const trace = f8View.traces.find((item) => item.id === entry.traceId);
  if (!trace || trace.subjectSuspectId !== suspectId) {
    f8View.message = "La preuve liée à cette question ne correspond pas au suspect sélectionné.";
    f8ReplaceSection(root);
    return;
  }

  const result = await f8Confront(root, suspectId, trace.id, true);
  if (!result) return;

  updateInterviewHistory(suspectId, (item) => item.id === entryId
    ? {
      ...item,
      proofResult: {
        assessment: result.assessment,
        reply: result.reply,
        state: result.state,
        composure: result.composure,
        traceSource: trace.source,
      },
    }
    : null);
  const responseArea = root.querySelector(".f8-response-area");
  responseArea?.scrollIntoView({ behavior: "smooth", block: "start" });
  responseArea?.focus({ preventScroll: true });
}

function reviewContextClue(root, clueId) {
  const input = [...root.querySelectorAll('input[name="proof"]')]
    .find((item) => item.value === clueId);
  if (!input) {
    console.error(`La preuve F4 ${clueId} n'est pas présente dans le formulaire d'accusation.`);
    return;
  }

  const choice = input.closest(".f4-proof-choice");
  choice?.scrollIntoView({ behavior: "smooth", block: "center" });
  input.focus({ preventScroll: true });
  choice?.classList.add("f4-proof-choice--context-target");
  window.setTimeout(() => choice?.classList.remove("f4-proof-choice--context-target"), 1800);
}

function reviewContextDeclaration(root, declarationId) {
  const card = [...root.querySelectorAll("[data-f4-card]")]
    .find((item) => item.dataset.declarationId === declarationId);
  if (!card) {
    console.error(`La déclaration F4 ${declarationId} n'est pas présente dans le tableau.`);
    return;
  }

  card.scrollIntoView({ behavior: "smooth", block: "center" });
  card.focus({ preventScroll: true });
  card.classList.add("f4-declaration-card--context-target");
  window.setTimeout(() => card.classList.remove("f4-declaration-card--context-target"), 1800);
}

function f4ContextInterviewMarkup(contextSuspect, state) {
  const questions = data.contextInterviews[contextSuspect.id] ?? [];
  const history = state.interviewHistoryBySuspect?.[contextSuspect.id] ?? [];
  const askedQuestionIds = new Set(history.map((entry) => entry.questionId));
  const questionButtons = questions.map((question, index) => {
    const alreadyAsked = askedQuestionIds.has(question.id);
    const route = question.traceId ? "F8 · tester une preuve"
      : question.clueId ? "F4 · examiner un indice"
        : "F4 · revoir une déclaration";
    return `<button class="f4-interview-question${alreadyAsked ? " f4-interview-question--asked" : ""}" type="button" data-context-question="${escapeF8(question.id)}" data-context-suspect="${escapeF8(contextSuspect.id)}"${alreadyAsked ? " disabled" : ""}>
      <span class="f4-interview-question-number">QUESTION ${String(index + 1).padStart(2, "0")}</span>
      <strong>${escapeF8(question.question)}</strong>
      <small>${route}${alreadyAsked ? " · réponse dans l'historique" : ""}</small>
    </button>`;
  }).join("");
  const entries = history.map((entry, index) => {
    const trace = f8View.traces.find((item) => item.id === entry.traceId);
    const suspect = f8View.suspects.find((item) => item.id === contextSuspect.id);
    const traceAlreadyUsed = Boolean(trace && suspect?.usedTraceIds?.includes(trace.id));
    const proofResult = entry.proofResult;
    const proofAction = entry.traceId
      ? proofResult
        ? `<div class="f4-interview-proof-result"><strong>${escapeF8(f8AssessmentLabels[proofResult.assessment] ?? proofResult.assessment)} · ${escapeF8(f8StateLabels[proofResult.state] ?? proofResult.state)}</strong><p>${escapeF8(proofResult.reply)}</p><small>${escapeF8(proofResult.traceSource)} · Sang-froid : ${escapeF8(f8NumberLabel(proofResult.composure))}</small></div>`
        : `<button class="f4-interview-proof-button" type="button" data-context-test-trace="${escapeF8(entry.traceId)}" data-context-entry="${escapeF8(entry.id)}" data-context-suspect="${escapeF8(contextSuspect.id)}"${traceAlreadyUsed || f8View.busySuspectId ? " disabled" : ""}>${traceAlreadyUsed ? "Preuve déjà présentée · consulter le journal F8" : "Tester cette preuve avec " + escapeF8(contextSuspect.name)}</button>`
      : entry.clueId
        ? `<button class="f4-interview-proof-button" type="button" data-context-review-clue="${escapeF8(entry.clueId)}">Examiner cette preuve dans l'accusation</button>`
        : (entry.declarationIds ?? []).map((id) =>
          `<button class="f4-interview-proof-button f4-interview-proof-button--quiet" type="button" data-context-review-declaration="${escapeF8(id)}">Voir la déclaration ${escapeF8(id)}</button>`,
        ).join("");
    return `<article class="f4-interview-entry" data-context-entry-id="${escapeF8(entry.id)}" tabindex="-1">
      <span class="f4-interview-entry-number">ÉCHANGE ${String(index + 1).padStart(2, "0")}</span>
      <h4>${escapeF8(entry.question)}</h4>
      <p class="f4-interview-answer"><strong>${escapeF8(contextSuspect.name)} :</strong> ${escapeF8(entry.answer)}</p>
      ${proofResult ? "" : `<small class="f4-interview-provisional">Réplique de démonstration · narration à valider</small>`}
      <div class="f4-interview-proof-actions">${proofAction}</div>
    </article>`;
  }).join("");
  const target = questions.some((question) => question.traceId);

  return `<div class="f4-interview-content">
    <div class="f4-interview-profile"><span class="f4-interview-profile-label">${escapeF8(contextSuspect.role)} · REPÈRE DU DOSSIER</span><p>${escapeF8(contextSuspect.note)}</p></div>
    <div class="f4-interview-columns">
      <section class="f4-interview-questions" aria-labelledby="f4-interview-questions-title">
        <div class="f4-interview-section-heading"><h3 id="f4-interview-questions-title">Questions disponibles</h3><span>${questions.length - askedQuestionIds.size} restantes</span></div>
        <div class="f4-interview-question-list">${questionButtons}</div>
      </section>
      <section class="f4-interview-history" aria-labelledby="f4-interview-history-title" aria-live="polite">
        <div class="f4-interview-section-heading"><h3 id="f4-interview-history-title">Historique · ${escapeF8(contextSuspect.name)}</h3><span>${history.length} échange${history.length === 1 ? "" : "s"}</span></div>
        ${entries || `<p class="f4-interview-empty">${target ? "Choisis une question. Sa réponse restera ici; tu pourras ensuite tester la preuve associée dans F8." : "Choisis une question pour consulter une piste du dossier, puis ouvre la preuve F4 correspondante."}</p>`}
      </section>
    </div>
  </div>`;
}

const f4VhsPlayback = {
  start: 0,
  end: 0,
  current: 0,
  speed: 1,
  playing: false,
  interval: null,
  lastTick: 0,
  boardKey: "",
};

function timeToMinutes(time) {
  const [hours, minutes] = time.split(":").map(Number);
  return hours * 60 + minutes;
}

function minutesToTime(minutes) {
  const wholeMinutes = Math.floor(minutes);
  const hours = Math.floor(wholeMinutes / 60);
  const remainder = wholeMinutes % 60;
  return `${String(hours).padStart(2, "0")}:${String(remainder).padStart(2, "0")}`;
}

function stopF4VhsPlayback() {
  if (f4VhsPlayback.interval !== null) {
    clearInterval(f4VhsPlayback.interval);
    f4VhsPlayback.interval = null;
  }
  f4VhsPlayback.playing = false;
}

function prepareF4Vhs(board) {
  const declarations = board?.declarations ?? [];
  if (declarations.length === 0) return null;

  const start = Math.min(...declarations.map((declaration) => timeToMinutes(declaration.startTime)));
  const end = Math.max(...declarations.map((declaration) => timeToMinutes(declaration.endTime)));
  const boardKey = declarations
    .map((declaration) => `${declaration.id}:${declaration.startTime}:${declaration.endTime}`)
    .join("|");

  if (boardKey !== f4VhsPlayback.boardKey) {
    stopF4VhsPlayback();
    f4VhsPlayback.boardKey = boardKey;
    f4VhsPlayback.start = start;
    f4VhsPlayback.end = end;
    f4VhsPlayback.current = start;
    f4VhsPlayback.speed = 1;
  }

  const declarationsBySuspect = new Map();
  declarations.forEach((declaration) => {
    if (!declarationsBySuspect.has(declaration.suspectId)) {
      declarationsBySuspect.set(declaration.suspectId, {
        name: declaration.suspectName,
        declarations: [],
      });
    }
    declarationsBySuspect.get(declaration.suspectId).declarations.push(declaration);
  });

  const rows = [...declarationsBySuspect.values()].map((suspect) => {
    const tracks = [];
    const blocks = suspect.declarations
      .slice()
      .sort((first, second) => timeToMinutes(first.startTime) - timeToMinutes(second.startTime))
      .map((declaration) => {
        const declarationStart = timeToMinutes(declaration.startTime);
        const declarationEnd = timeToMinutes(declaration.endTime);
        let trackIndex = tracks.findIndex((trackEnd) => trackEnd <= declarationStart);
        if (trackIndex === -1) trackIndex = tracks.length;
        tracks[trackIndex] = declarationEnd;
        return { declaration, trackIndex };
      });
    return { name: suspect.name, blocks, trackCount: Math.max(1, tracks.length) };
  });

  return { declarations, start, end, rows };
}

function f4VhsMarkup(board) {
  if (!board) {
    return `
      <section class="f4-vhs" id="f4-vhs-step" aria-labelledby="f4-vhs-title">
        <h2 class="f4-vhs-title" id="f4-vhs-title">Frise des alibis</h2>
        <p class="f4-vhs-loading" role="status">Chargement de la frise…</p>
      </section>`;
  }

  const model = prepareF4Vhs(board);
  if (!model) {
    return `
      <section class="f4-vhs" id="f4-vhs-step" aria-labelledby="f4-vhs-title">
        <h2 class="f4-vhs-title" id="f4-vhs-title">Frise des alibis</h2>
        <p class="f4-vhs-loading" role="status">Aucune déclaration à afficher.</p>
      </section>`;
  }

  const duration = model.end - model.start;
  const positionFor = (minute) => `${((minute - model.start) / duration) * 100}%`;
  const ticks = [];
  for (let minute = model.start; minute < model.end; minute += 10) ticks.push(minute);
  if (ticks[ticks.length - 1] !== model.end) ticks.push(model.end);

  const tickMarkup = ticks.map((minute, index) => {
    const edge = index === 0 ? "f4-vhs-tick--start" : index === ticks.length - 1 ? "f4-vhs-tick--end" : "";
    return `
      <span class="f4-vhs-tick ${edge}" style="left:${positionFor(minute)}">${minutesToTime(minute)}</span>`;
  }).join("");
  const rows = model.rows.map((row) => {
    const laneHeight = row.trackCount * 30 + 4;
    const blocks = row.blocks.map(({ declaration, trackIndex }) => {
      const declarationStart = timeToMinutes(declaration.startTime);
      const declarationEnd = timeToMinutes(declaration.endTime);
      return `
        <span
          class="f4-vhs-block"
          role="img"
          aria-label="${declaration.placeName}, ${declaration.startTime} à ${declaration.endTime}"
          title="${declaration.placeName} · ${declaration.startTime}–${declaration.endTime}"
          style="left:${positionFor(declarationStart)};width:${((declarationEnd - declarationStart) / duration) * 100}%;top:${trackIndex * 30 + 3}px"
        >${declaration.placeName}</span>`;
    }).join("");

    return `
      <div class="f4-vhs-row" role="group" aria-label="${row.name}">
        <span class="f4-vhs-suspect">${row.name}</span>
        <div class="f4-vhs-lane" style="height:${laneHeight}px">
          ${blocks}
          <span class="f4-vhs-playhead" data-f4-vhs-playhead aria-hidden="true"></span>
        </div>
      </div>`;
  }).join("");

  return `
    <section class="f4-vhs" id="f4-vhs-step" aria-labelledby="f4-vhs-title" data-f4-vhs>
      <div class="f4-vhs-heading">
        <div>
          <span class="f4-vhs-kicker">ÉTAPE 1 / OBSERVER</span>
          <h2 class="f4-vhs-title" id="f4-vhs-title">Frise des alibis</h2>
          <p class="f4-vhs-description">Chaque barre montre où un suspect dit se trouver. La lecture déplace le repère horaire; ce n'est pas une vidéo.</p>
        </div>
        <div class="f4-vhs-timecode">
          <span class="f4-vhs-rec">● REC</span>
          <time data-f4-vhs-timecode aria-live="off">${minutesToTime(f4VhsPlayback.current)}</time>
        </div>
      </div>
      <div class="f4-vhs-controls" role="group" aria-label="Commandes de la frise des alibis">
        <button type="button" data-f4-vhs-control="rewind" aria-label="Revenir au début de la frise">⏮</button>
        <button type="button" data-f4-vhs-control="toggle" aria-label="${f4VhsPlayback.playing ? "Mettre en pause" : "Lancer la lecture"}" aria-pressed="${f4VhsPlayback.playing}">${f4VhsPlayback.playing ? "⏸" : "▶"}</button>
        <button type="button" data-f4-vhs-control="forward" aria-label="Avancer à la fin de la frise">⏭</button>
        <button type="button" class="f4-vhs-speed" data-f4-vhs-control="speed" aria-label="Vitesse de lecture ×${f4VhsPlayback.speed}" aria-pressed="${f4VhsPlayback.speed === 2}">×${f4VhsPlayback.speed}</button>
        <span class="f4-vhs-announcement" data-f4-vhs-announcement role="status" aria-live="polite">${f4VhsPlayback.playing ? "Lecture en cours." : "Lecture en pause."}</span>
      </div>
      <div class="f4-vhs-screen" data-f4-vhs-screen>
        <div class="f4-vhs-track-scroll" role="region" aria-label="Frise des déclarations, défilement horizontal possible" tabindex="0">
          <div class="f4-vhs-track-grid">
            <div class="f4-vhs-ruler">
              <span class="f4-vhs-suspect-label">HEURE</span>
              <div class="f4-vhs-axis">
                ${tickMarkup}
                <span class="f4-vhs-playhead f4-vhs-playhead--marker" data-f4-vhs-playhead aria-hidden="true"></span>
              </div>
            </div>
            ${rows}
          </div>
        </div>
      </div>
    </section>`;
}

function updateF4Vhs(root, announcement) {
  const screen = root.querySelector("[data-f4-vhs-screen]");
  if (!screen) return;

  const duration = f4VhsPlayback.end - f4VhsPlayback.start;
  const progress = duration > 0
    ? Math.max(0, Math.min(100, ((f4VhsPlayback.current - f4VhsPlayback.start) / duration) * 100))
    : 0;
  root.querySelectorAll("[data-f4-vhs-playhead]").forEach((playhead) => {
    playhead.style.left = `${progress}%`;
  });

  const timecode = root.querySelector("[data-f4-vhs-timecode]");
  if (timecode) timecode.textContent = minutesToTime(f4VhsPlayback.current);

  const toggle = root.querySelector('[data-f4-vhs-control="toggle"]');
  if (toggle) {
    toggle.textContent = f4VhsPlayback.playing ? "⏸" : "▶";
    toggle.setAttribute("aria-label", f4VhsPlayback.playing ? "Mettre en pause" : "Lancer la lecture");
    toggle.setAttribute("aria-pressed", String(f4VhsPlayback.playing));
  }
  const speed = root.querySelector('[data-f4-vhs-control="speed"]');
  if (speed) {
    speed.textContent = `×${f4VhsPlayback.speed}`;
    speed.setAttribute("aria-label", `Vitesse de lecture ×${f4VhsPlayback.speed}`);
    speed.setAttribute("aria-pressed", String(f4VhsPlayback.speed === 2));
  }

  const status = root.querySelector("[data-f4-vhs-announcement]");
  if (status && announcement) status.textContent = announcement;
}

function startF4VhsPlayback(root) {
  if (f4VhsPlayback.current >= f4VhsPlayback.end) {
    f4VhsPlayback.current = f4VhsPlayback.start;
  }
  f4VhsPlayback.playing = true;
  f4VhsPlayback.lastTick = performance.now();
  f4VhsPlayback.interval = setInterval(() => {
    if (!root.querySelector("[data-f4-vhs-screen]")) {
      stopF4VhsPlayback();
      return;
    }

    const now = performance.now();
    f4VhsPlayback.current += ((now - f4VhsPlayback.lastTick) / 1000) * f4VhsPlayback.speed;
    f4VhsPlayback.lastTick = now;
    if (f4VhsPlayback.current >= f4VhsPlayback.end) {
      f4VhsPlayback.current = f4VhsPlayback.end;
      stopF4VhsPlayback();
      updateF4Vhs(root, "Fin de l’enregistrement.");
      return;
    }
    updateF4Vhs(root);
  }, 1000 / 30);
}

function f4DeclarationCard(declaration, state) {
  const accusation = state.f4Accusation?.firstDeclarationId ? state.f4Accusation : null;
  const linked = Boolean(accusation?.firstDeclarationId && accusation?.secondDeclarationId);
  const connected = linked && (
    accusation.firstDeclarationId === declaration.id
    || accusation.secondDeclarationId === declaration.id
  );
  const selected = !linked && accusation?.firstDeclarationId === declaration.id;
  const accused = accusation?.designatedLiarDeclarationId === declaration.id;
  const pin = connected ? `
    <button
      class="f4-lie-pin ${accused ? "f4-lie-pin--selected" : ""}"
      type="button"
      data-f4-pin="${declaration.id}"
      aria-pressed="${accused}"
      aria-label="Désigner ${declaration.suspectName} comme menteur"
      ${accusation.status === "checking" || accusation.status === "complete" ? "disabled" : ""}
    >${accused ? "⚑ MENSONGE DÉSIGNÉ" : "⚑ DÉSIGNER LE MENSONGE"}</button>` : "";
  const chooseDeclaration = !linked ? `
    <button
      class="f4-select-declaration ${selected ? "f4-select-declaration--selected" : ""}"
      type="button"
      data-f4-select-declaration="${declaration.id}"
      aria-pressed="${selected}"
    >${selected ? "1re déclaration choisie" : "Choisir cette déclaration"}</button>` : "";
  const alone = declaration.claimsAlone ? "<span class=\"f4-alone-claim\">AFFIRME ÊTRE SEUL·E</span>" : "";

  return `
    <article
      class="f4-declaration-card ${connected ? "f4-declaration-card--connected" : ""} ${selected ? "f4-declaration-card--selected" : ""} ${accused ? "f4-declaration-card--accused" : ""}"
      data-f4-card
      data-declaration-id="${declaration.id}"
      tabindex="0"
      role="group"
      aria-label="${declaration.suspectName}, ${declaration.placeName}, de ${declaration.startTime} à ${declaration.endTime}. Utilisez Entrée pour relier cette fiche."
      aria-describedby="f4-board-instructions"
    >
      <span class="f4-card-pin" aria-hidden="true">●</span>
      <span class="f4-card-suspect">${declaration.suspectName}</span>
      <span class="f4-card-place">${declaration.placeName}</span>
      <span class="f4-card-time">${declaration.startTime} – ${declaration.endTime}</span>
      ${alone}
      ${chooseDeclaration}
      ${pin}
    </article>`;
}

function f4ConflictExplanationMarkup(state) {
  const accusation = state.f4Accusation;
  const checking = accusation?.status === "checking";
  const failed = accusation?.status === "error";
  const result = checking
    ? "Comparaison avec la vérité terrain en cours…"
    : failed
      ? accusation.error
      : accusation?.correct === true
        ? "La paire est en conflit et la bonne déclaration mensongère est désignée."
        : accusation?.correct === false
          ? "Cette réponse est incorrecte. Essayez le drapeau de l'autre fiche, ou effacez le lien pour recommencer."
          : "Cliquez sur « Désigner le mensonge » dans la fiche qui ment.";
  const heading = checking
    ? "Vérification en cours"
    : failed
      ? "Vérification impossible"
      : accusation?.correct === true
        ? "Déduction validée"
        : accusation?.correct === false
          ? "Déduction incorrecte"
          : "Vérifier la déduction";
  return `
    <div class="f4-conflict-explanation-panel" role="status" aria-live="polite">
      <strong>${heading}</strong>
      <p>${result}</p>
    </div>`;
}

function f4BoardMarkup(state, board) {
  if (!board) {
    return `
      <section class="f4-board-shell" id="f4-board-step" aria-labelledby="f4-board-title">
        <h2 class="f4-board-title" id="f4-board-title">Tableau des déclarations</h2>
        <p class="f4-board-status" role="status" aria-live="polite">Chargement des fiches…</p>
      </section>`;
  }

  const accusation = state.f4Accusation?.firstDeclarationId ? state.f4Accusation : null;
  const firstId = accusation?.firstDeclarationId;
  const secondId = accusation?.secondDeclarationId;
  const linked = Boolean(firstId && secondId);
  const threadClass = accusation?.status === "checking"
    ? "f4-thread--pending"
    : accusation?.correct === true
      ? "f4-thread--true"
      : accusation?.correct === false
        ? "f4-thread--broken"
        : "f4-thread--red";
  const status = accusation?.status === "error"
    ? accusation.error
    : accusation?.status === "checking"
      ? "Vérification de votre déduction…"
      : accusation?.correct === true
        ? "La déduction est correcte : le conflit existe et le bon menteur est désigné."
        : accusation?.correct === false
          ? "Cette déduction est incorrecte. Vous pouvez réessayer."
          : linked
            ? "Clique sur le drapeau de la fiche mensongère. Pour recommencer, efface le lien."
            : accusation?.status === "selecting"
              ? "Première déclaration choisie. Choisis une deuxième fiche pour relier les deux versions."
              : "Choisis une déclaration, puis une seconde. Ensuite, désigne celle qui ment.";
  const cards = board.declarations.map((declaration) => f4DeclarationCard(declaration, state)).join("");
  const thread = linked
    ? `<line class="f4-thread ${threadClass}" data-f4-thread data-first-id="${firstId}" data-second-id="${secondId}" />`
    : "";
  const conflictExplanation = linked
    ? f4ConflictExplanationMarkup(state)
    : "";

  return `
    <section class="f4-board-shell" id="f4-board-step" aria-labelledby="f4-board-title">
      <div class="f4-board-heading">
        <div>
          <span class="f4-board-kicker">ÉTAPE 2 / COMPARER</span>
          <h2 class="f4-board-title" id="f4-board-title">Relier deux déclarations en conflit</h2>
          <p class="f4-board-instructions" id="f4-board-instructions">
            1. Clique « Choisir cette déclaration » sur une fiche. 2. Choisis une seconde fiche dont l'heure chevauche la première. 3. Clique sur « Désigner le mensonge » dans la fiche qui ment. Exemple : Éloïse dit être seule dans la loge 3, où Gabriel se place aussi. Au clavier, utilise Tab puis Entrée sur ces boutons.
          </p>
        </div>
        <div class="f4-board-heading-tools">
          ${accusation ? `<button class="f4-clear-link" type="button" data-action="clear-f4-link"${accusation.status === "checking" ? " disabled" : ""}>${linked ? "Effacer le lien" : "Annuler la sélection"}</button>` : ""}
          <span class="f4-board-count">${board.declarations.length} FICHES</span>
        </div>
      </div>
      <div class="f4-board-stage" data-f4-stage>
        <svg class="f4-thread-layer" data-f4-svg aria-hidden="true">
          ${thread}
          <line class="f4-thread f4-thread--drawing" data-f4-drag-thread hidden />
        </svg>
        <div class="f4-declaration-grid">${cards}</div>
      </div>
      ${linked ? `<p class="f4-pair-instruction">Le trait relie les deux fiches. Choisis le drapeau « Désigner le mensonge » directement sur celle qui ment.</p>` : ""}
      ${conflictExplanation}
      <p class="f4-board-status" role="status" aria-live="polite" aria-atomic="true">${status}</p>
    </section>`;
}

function f4CaseMarkup() {
  return `
    <section class="f4-case-brief" aria-labelledby="f4-case-title">
      <span class="f4-board-kicker">FIXTURE · ${data.seed}</span>
      <h3 id="f4-case-title">${data.title}</h3>
      <p>Enquête principale : le meurtre de Victor Delatour. Les alibis et les preuves vous aideront à construire votre déduction.</p>
    </section>`;
}

function positionThread(root, line, firstId, secondId, endPoint) {
  const stage = root.querySelector("[data-f4-stage]");
  const first = root.querySelector(`[data-f4-card][data-declaration-id="${firstId}"]`);
  if (!stage || !first || !line) return;

  const stageRect = stage.getBoundingClientRect();
  const firstRect = first.getBoundingClientRect();
  const startX = firstRect.left - stageRect.left + firstRect.width / 2;
  const startY = firstRect.top - stageRect.top + firstRect.height / 2;
  let endX = endPoint?.x;
  let endY = endPoint?.y;

  if (secondId) {
    const second = root.querySelector(`[data-f4-card][data-declaration-id="${secondId}"]`);
    if (!second) return;
    const secondRect = second.getBoundingClientRect();
    endX = secondRect.left - stageRect.left + secondRect.width / 2;
    endY = secondRect.top - stageRect.top + secondRect.height / 2;
  }

  const svg = line.ownerSVGElement;
  svg.setAttribute("viewBox", `0 0 ${stageRect.width} ${stageRect.height}`);
  line.setAttribute("x1", String(startX));
  line.setAttribute("y1", String(startY));
  line.setAttribute("x2", String(endX));
  line.setAttribute("y2", String(endY));
}

export function bindF4BoardInteractions(root, handlers) {
  if (root.dataset.f4BoardInteractionsBound) return;
  root.dataset.f4BoardInteractionsBound = "true";

  let pointerSourceId = null;
  let keyboardSourceId = null;

  root.addEventListener("pointerdown", (event) => {
    const card = event.target.closest("[data-f4-card]");
    if (!card || event.target.closest("button") || event.button !== 0) return;

    pointerSourceId = card.dataset.declarationId;
    const line = root.querySelector("[data-f4-drag-thread]");
    const stage = root.querySelector("[data-f4-stage]");
    if (line && stage) {
      line.hidden = false;
      positionThread(root, line, pointerSourceId, null, {
        x: event.clientX - stage.getBoundingClientRect().left,
        y: event.clientY - stage.getBoundingClientRect().top,
      });
      card.setPointerCapture(event.pointerId);
    }
  });

  root.addEventListener("pointermove", (event) => {
    if (!pointerSourceId) return;
    const line = root.querySelector("[data-f4-drag-thread]");
    const stage = root.querySelector("[data-f4-stage]");
    if (!line || !stage) return;
    const stageRect = stage.getBoundingClientRect();
    positionThread(root, line, pointerSourceId, null, {
      x: event.clientX - stageRect.left,
      y: event.clientY - stageRect.top,
    });
  });

  root.addEventListener("pointerup", (event) => {
    if (!pointerSourceId) return;
    const sourceId = pointerSourceId;
    pointerSourceId = null;
    keyboardSourceId = null;
    root.querySelectorAll(".f4-declaration-card--keyboard-source")
      .forEach((card) => card.classList.remove("f4-declaration-card--keyboard-source"));
    const line = root.querySelector("[data-f4-drag-thread]");
    if (line) line.hidden = true;

    const target = document.elementFromPoint(event.clientX, event.clientY)?.closest("[data-f4-card]");
    const targetId = target?.dataset.declarationId;
    if (targetId && targetId !== sourceId) handlers.onConnect(sourceId, targetId);
  });

  root.addEventListener("pointercancel", () => {
    pointerSourceId = null;
    const line = root.querySelector("[data-f4-drag-thread]");
    if (line) line.hidden = true;
  });

  root.addEventListener("keydown", (event) => {
    if (event.key !== "Enter" && event.key !== " ") return;
    const card = event.target.closest("[data-f4-card]");
    if (!card || event.target.closest("button")) return;
    event.preventDefault();

    const declarationId = card.dataset.declarationId;
    if (!keyboardSourceId) {
      keyboardSourceId = declarationId;
      card.classList.add("f4-declaration-card--keyboard-source");
      const status = root.querySelector(".f4-board-status");
      if (status) status.textContent = `Première fiche sélectionnée : ${card.querySelector(".f4-card-suspect").textContent}. Placez le focus sur la seconde et appuyez sur Entrée.`;
      return;
    }

    const firstId = keyboardSourceId;
    root.querySelector(`[data-f4-card][data-declaration-id="${firstId}"]`)
      ?.classList.remove("f4-declaration-card--keyboard-source");
    keyboardSourceId = null;
    if (firstId !== declarationId) {
      handlers.onConnect(firstId, declarationId);
    } else {
      const status = root.querySelector(".f4-board-status");
      if (status) status.textContent = "Choisissez deux fiches différentes.";
    }
  });

  root.addEventListener("click", (event) => {
    const vhsControl = event.target.closest("[data-f4-vhs-control]");
    if (vhsControl) {
      const { f4VhsControl } = vhsControl.dataset;
      if (f4VhsControl === "toggle") {
        if (f4VhsPlayback.playing) {
          stopF4VhsPlayback();
          updateF4Vhs(root, "Lecture mise en pause.");
        } else {
          startF4VhsPlayback(root);
          updateF4Vhs(root, "Lecture en cours.");
        }
      } else if (f4VhsControl === "rewind") {
        stopF4VhsPlayback();
        f4VhsPlayback.current = f4VhsPlayback.start;
        updateF4Vhs(root, "Retour au début de la frise.");
      } else if (f4VhsControl === "forward") {
        stopF4VhsPlayback();
        f4VhsPlayback.current = f4VhsPlayback.end;
        updateF4Vhs(root, "Fin de l’enregistrement.");
      } else if (f4VhsControl === "speed") {
        f4VhsPlayback.speed = f4VhsPlayback.speed === 1 ? 2 : 1;
        updateF4Vhs(root, `Vitesse ×${f4VhsPlayback.speed}.`);
      }
      return;
    }

    const pin = event.target.closest("[data-f4-pin]");
    if (pin && !pin.disabled) handlers.onPin(pin.dataset.f4Pin);
    const declarationChoice = event.target.closest("[data-f4-select-declaration]");
    if (declarationChoice && !declarationChoice.disabled) {
      handlers.onSelect(declarationChoice.dataset.f4SelectDeclaration);
    }
  });

  root.addEventListener("click", (event) => {
    const contextQuestion = event.target.closest("[data-context-question]");
    if (contextQuestion) {
      askContextQuestion(
        root,
        contextQuestion.dataset.contextSuspect,
        contextQuestion.dataset.contextQuestion,
      );
      return;
    }

    const contextTrace = event.target.closest("[data-context-test-trace]");
    if (contextTrace && !contextTrace.disabled) {
      void testContextProof(
        root,
        contextTrace.dataset.contextSuspect,
        contextTrace.dataset.contextEntry,
      );
      return;
    }

    const contextClue = event.target.closest("[data-context-review-clue]");
    if (contextClue) {
      reviewContextClue(root, contextClue.dataset.contextReviewClue);
      return;
    }

    const contextDeclaration = event.target.closest("[data-context-review-declaration]");
    if (contextDeclaration) {
      reviewContextDeclaration(root, contextDeclaration.dataset.contextReviewDeclaration);
      return;
    }

    const retry = event.target.closest("[data-f8-retry]");
    if (retry) {
      f8View.status = "idle";
      f8View.message = "";
      f8Load(root);
      return;
    }

    const reset = event.target.closest("[data-f8-reset]");
    if (reset && !reset.disabled) {
      void f8Reset(root);
      return;
    }

    const trace = event.target.closest("[data-f8-select-trace]");
    if (trace) {
      const selectedTraceId = trace.dataset.f8SelectTrace;
      const restoreFocus = event.detail === 0;
      const selectedTrace = f8View.traces.find((candidate) => candidate.id === selectedTraceId);
      f8View.selectedTraceId = selectedTraceId;
      f8View.selectedSuspectId ??= selectedTrace?.subjectSuspectId ?? null;
      f8View.message = "";
      f8ReplaceSection(root);
      if (restoreFocus) {
        [...root.querySelectorAll("[data-f8-select-trace]")]
          .find((button) => button.dataset.f8SelectTrace === selectedTraceId)
          ?.focus();
      }
      return;
    }

    const suspect = event.target.closest("[data-f8-select-suspect]");
    if (suspect && !suspect.disabled) {
      f8View.selectedSuspectId = suspect.dataset.f8SelectSuspect;
      f8View.message = "";
      f8ReplaceSection(root);
      return;
    }

    const confrontationButton = event.target.closest("[data-f8-confront-suspect]");
    if (confrontationButton && !confrontationButton.disabled) {
      void f8Confront(
        root,
        confrontationButton.dataset.f8ConfrontSuspect,
        f8View.selectedTraceId,
        event.detail === 0,
      );
    }
  });

  root.addEventListener("dragstart", (event) => {
    const trace = event.target.closest("[data-f8-select-trace]");
    if (!trace || !event.dataTransfer) return;
    event.dataTransfer.setData("text/plain", trace.dataset.f8SelectTrace);
    event.dataTransfer.effectAllowed = "move";
  });

  root.addEventListener("dragover", (event) => {
    if (!event.target.closest("[data-f8-drop-suspect]")) return;
    event.preventDefault();
    if (event.dataTransfer) event.dataTransfer.dropEffect = "move";
  });

  root.addEventListener("drop", (event) => {
    const target = event.target.closest("[data-f8-drop-suspect]");
    if (!target || !event.dataTransfer) return;
    event.preventDefault();
    const traceId = event.dataTransfer.getData("text/plain");
    const trace = f8View.traces.find((candidate) => candidate.id === traceId);
    if (!trace) return;
    f8View.selectedTraceId = traceId;
    f8View.selectedSuspectId = target.dataset.f8DropSuspect;
    void f8Confront(root, target.dataset.f8DropSuspect, traceId);
  });

  root.addEventListener("submit", (event) => {
    if (!event.target.matches("[data-f4-form]")) return;
    event.preventDefault();
  });

  const drawSavedThread = () => {
    const line = root.querySelector("[data-f4-thread]");
    if (!line) return;
    positionThread(root, line, line.dataset.firstId, line.dataset.secondId);
  };
  root.addEventListener("f4-board-rendered", drawSavedThread);
}

export function renderVerdict(root, state, f4Board) {
  const contextSuspect = data.suspects.find((suspect) => suspect.id === state.interviewSuspect) ?? data.suspects[0];
  const contextSuspects = data.suspects.map((suspect) =>
    `<option value="${escapeF8(suspect.id)}" ${contextSuspect.id === suspect.id ? "selected" : ""}>${escapeF8(suspect.name)}</option>`,
  ).join("");
  const contextInterview = f4ContextInterviewMarkup(contextSuspect, state);
  const draft = state.accusationDraft ?? state.accusation;
  const checks = state.accusation?.checks ?? {};
  const suspects = data.suspects.map((suspect) => `<option value="${escapeF8(suspect.id)}" ${draft?.suspectId === suspect.id ? "selected" : ""}>${escapeF8(suspect.name)}</option>`).join("");
  const proofs = data.clues.map((clue) => `
    <label class="proof-choice f4-proof-choice">
      <input type="checkbox" name="proof" value="${escapeF8(clue.id)}" ${draft?.clueIds?.includes(clue.id) ? "checked" : ""} />
      <span><strong>${escapeF8(clue.title)}</strong><small>${escapeF8(clue.place)} · ${escapeF8(clue.description)}</small></span>
    </label>`).join("");
  const result = state.accusation && !state.accusationDraft ? `
    <div class="verdict-result ${state.accusation.correct ? "" : "wrong"} f4-verdict-result" data-verdict-result role="status" aria-live="polite">
      <strong>${state.accusation.correct ? "Votre déduction est juste." : "Certains éléments sont à revoir."}</strong>
      <div class="verdict-checks">
        <span class="${checks.suspect ? "match" : ""}">Coupable : ${checks.suspect ? "correct" : "à revoir"}</span>
        <span class="${checks.motive ? "match" : ""}">Mobile : ${checks.motive ? "correct" : "à revoir"}</span>
        <span class="${checks.proofs ? "match" : ""}">Preuves : ${checks.proofs ? "correctes" : "à revoir"}</span>
      </div>
      <p>${escapeF8(state.accusation.explanation)}</p>
    </div>` : "";
  const clearVerdict = state.accusation || state.accusationDraft
    ? `<button class="secondary-button f4-clear-verdict" type="button" data-action="clear-accusation">Effacer ma théorie</button>`
    : "";
  const verdictError = state.accusationError
    ? `<p class="f4-verdict-error" role="alert">${escapeF8(state.accusationError)}</p>`
    : "";
  const f4VhsMarkupHtml = f4VhsMarkup(f4Board);
  const f4BoardMarkupHtml = f4BoardMarkup(state, f4Board);
  root.innerHTML = `
    <div class="view-header"><div><span class="section-overline">04 / CONFRONTATION & DÉDUCTION</span><h2>La vérité résiste aux questions.</h2><p>Interrogez, confrontez les faits, puis assumez votre théorie.</p></div><span class="stat-badge">DÉNOUEMENT À ÉCRIRE</span></div>
    ${f4CaseMarkup()}
    <nav class="f4-journey" aria-label="Parcours d'enquête">
      <a class="f4-journey-step" href="#f4-vhs-step"><span>01</span><strong>Observer</strong><small>Lire les alibis</small></a>
      <a class="f4-journey-step" href="#f4-board-step"><span>02</span><strong>Comparer</strong><small>Relier deux déclarations</small></a>
      <a class="f4-journey-step" href="#f8-step"><span>03</span><strong>Confronter</strong><small>Présenter une preuve</small></a>
      <a class="f4-journey-step" href="#f4-verdict-step"><span>04</span><strong>Accuser</strong><small>Rendre le verdict du meurtre</small></a>
    </nav>
    ${f4VhsMarkupHtml}
    ${f4BoardMarkupHtml}
    ${f8RenderMarkup()}
    <section class="f4-verdict-step" id="f4-verdict-step" aria-labelledby="f4-verdict-title">
      <header class="f4-verdict-heading"><span class="f4-board-kicker">ÉTAPE 4 / LE MEURTRE DE VICTOR DELATOUR</span><h2 id="f4-verdict-title">À vous de rendre le verdict</h2><p>Cette étape concerne le meurtre, pas le secret secondaire révélé en F8. Choisissez un coupable, un mobile et les preuves qui soutiennent votre théorie; chaque élément sera vérifié séparément.</p></header>
      <div class="interview-layout">
      <section class="panel interview-panel f4-context-panel" aria-labelledby="f4-context-title">
        <div class="panel-heading"><div><h2 id="f4-context-title">Interroger et vérifier</h2><p>Choisis un suspect, pose plusieurs questions et conserve chaque réponse.</p></div><span class="section-overline">PARCOURS LIBRE</span></div>
        <div class="f4-context-guide"><strong>Comment jouer ?</strong><p>1. Choisis une question. 2. Lis la réponse dans l'historique. 3. Clique sur la preuve liée pour la tester dans F8. Pour Léonard et Mina, les pistes renvoient honnêtement aux preuves et déclarations F4 : aucun aveu F8 n'est inventé.</p></div>
        <div class="f4-context-suspect"><label class="field-label" for="interview-suspect">Examiner le dossier de</label><select class="field-select" id="interview-suspect">${contextSuspects}</select></div>
        ${contextInterview}
      </section>
      <form class="panel verdict-panel f4-verdict-panel" data-action="accuse" aria-labelledby="f4-verdict-form-title">
        <span class="section-overline">VOTRE THÉORIE · 3 CHOIX</span><h3 id="f4-verdict-form-title">Formuler une accusation</h3>
        <p>1. Qui a tué Victor ? 2. Quel mobile correspond aux indices ? 3. Quelles preuves appuient cette piste ? Après validation, tu verras lequel de ces trois éléments est à revoir.</p>
        <label class="field-label" for="accused">1 · Qui est responsable de la mort de Victor ?</label>
        <select class="field-select" id="accused" name="suspectId"><option value="">Choisir un suspect…</option>${suspects}</select>
        <label class="field-label" for="motive">2 · Quel mobile est le plus plausible ?</label>
        <select class="field-select" id="motive" name="motive"><option value="">Choisir un mobile…</option><option value="Protéger un secret" ${draft?.motive === "Protéger un secret" ? "selected" : ""}>Protéger un secret</option><option value="Jalousie artistique" ${draft?.motive === "Jalousie artistique" ? "selected" : ""}>Jalousie artistique</option><option value="Intérêt financier" ${draft?.motive === "Intérêt financier" ? "selected" : ""}>Intérêt financier</option></select>
        <fieldset class="f4-proof-fieldset" aria-describedby="f4-proof-help">
          <legend class="field-label">3 · Quelles preuves soutiennent cette accusation ?</legend>
          <p id="f4-proof-help" class="f4-proof-help">Les mêmes preuves restent disponibles pour chaque suspect : tu compares toutes les pistes aux mêmes faits. Lis le lieu et la description; les preuves F8 du vol secondaire ne désignent pas le meurtrier.</p>
          <div class="proof-choice-list">${proofs}</div>
        </fieldset>
        ${verdictError}
        <button class="primary-button" type="submit">Vérifier ma théorie <span>↗</span></button>
        ${clearVerdict}
        ${result}
      </form>
      </div>
    </section>`;
  f8Load(root);
  root.dispatchEvent(new Event("f4-board-rendered"));
}
