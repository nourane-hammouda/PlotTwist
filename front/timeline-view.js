import { investigation as data } from "./data.js?v=f6-game-5";
import { doorwayKey, renderLockedDoorPanel } from "./locked-door-view.js?v=f2-locked-door-3";

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

function floorLabel(floor) {
  if (floor < 0) return `Sous-sol ${Math.abs(floor)}`;
  return floor === 0 ? "Rez-de-chaussée" : `Étage ${floor}`;
}

function roomImagePath(room) {
  const description = `${room.id} ${room.name} ${room.type}`.toLowerCase();
  if (/scène|scene/.test(description)) return "./assets/rooms/stage.svg";
  if (/coulisse|backstage/.test(description)) return "./assets/rooms/backstage.svg";
  if (/loge|dressing|mirror/.test(description)) return "./assets/rooms/dressing-room.svg";
  if (/régie|regie|control/.test(description)) return "./assets/rooms/control-room.svg";
  if (/foyer|lobby/.test(description)) return "./assets/rooms/foyer.svg";
  return "./assets/rooms/dressing-room.svg";
}

function routeEdgeKey(fromId, toId) {
  return [fromId, toId].sort().join("::");
}

// Ordonne les pièces d'un même étage pour que deux pièces reliées soient voisines :
// sinon un passage horizontal traverse la carte d'une pièce intermédiaire.
function orderAlongPassages(floorNodes, edges) {
  const ids = new Set(floorNodes.map((node) => node.id));
  const neighbours = new Map(floorNodes.map((node) => [node.id, []]));
  edges.forEach((edge) => {
    if (ids.has(edge.fromId) && ids.has(edge.toId)) {
      neighbours.get(edge.fromId).push(edge.toId);
      neighbours.get(edge.toId).push(edge.fromId);
    }
  });
  const byId = new Map(floorNodes.map((node) => [node.id, node]));
  const remaining = [...floorNodes];
  const ordered = [];
  while (remaining.length) {
    let current = remaining.reduce((best, node) =>
      neighbours.get(node.id).length < neighbours.get(best.id).length ? node : best);
    while (current) {
      ordered.push(current);
      remaining.splice(remaining.indexOf(current), 1);
      current = neighbours.get(current.id)
        .map((id) => byId.get(id))
        .filter((node) => remaining.includes(node))
        .sort((a, b) => a.name.localeCompare(b.name, "fr"))[0];
    }
  }
  return ordered;
}

function renderPlan(topology,selectedRoomId, activeFloor, compact, routePlaceIds = [], lockOverlay = null) {
  const width = compact ? 520 : 1120;
  const rowHeight = 184;
  const roomWidth = compact ? 160 : 214;
  const roomHeight = 132;
  const nodes = [...topology.nodes].sort((a, b) => b.floor - a.floor || a.name.localeCompare(b.name, "fr"));
  const floors = [...new Set(nodes.map((node) => Number(node.floor)))].sort((a, b) => b - a);
  const height = Math.max(230, 114 + floors.length * rowHeight);
  const positions = new Map();
  const routeEdges = new Set(routePlaceIds.slice(1).map((id, index) => routeEdgeKey(routePlaceIds[index], id)));
  const routeStops = new Set(routePlaceIds);

  floors.forEach((floor, floorIndex) => {
    const floorNodes = orderAlongPassages(nodes.filter((node) => Number(node.floor) === floor), topology.edges);
    const y = 108 + floorIndex * rowHeight;
    floorNodes.forEach((node, nodeIndex) => {
      positions.set(node.id, {
        x: width * (nodeIndex + 1) / (floorNodes.length + 1),
        y,
      });
    });
  });

  const floorBands = floors.map((floor, floorIndex) => {
    const y = 108 + floorIndex * rowHeight;
    const bandTop = y - (compact ? 96 : 66);
    const bandHeight = compact ? 156 : 132;
    const labelY = y - (compact ? 72 : 43);
    const countX = width - (compact ? 12 : 44);
    const isActive = activeFloor === "all" || Number(activeFloor) === floor;
    return `<g class="plan-floor ${isActive ? "" : "is-muted"}">
      <rect class="plan-floor-band" x="22" y="${bandTop}" width="${width - 44}" height="${bandHeight}" rx="18" />
      <text class="plan-floor-label" x="42" y="${labelY}">${escapeHtml(floorLabel(floor))}</text>
      <text class="plan-floor-count" x="${countX}" y="${labelY}" text-anchor="end">${floors.length > 1 ? `NIVEAU ${floor > 0 ? `+${floor}` : floor}` : "PLAN DES LIEUX"}</text>
    </g>`;
  }).join("");

  const crossFloorEdges = topology.edges
    .filter((edge) => positions.has(edge.fromId) && positions.has(edge.toId)
      && positions.get(edge.fromId).y !== positions.get(edge.toId).y)
    .sort((a, b) => (positions.get(a.fromId).x + positions.get(a.toId).x) - (positions.get(b.fromId).x + positions.get(b.toId).x));

  const edges = topology.edges.map((edge) => {
    const from = positions.get(edge.fromId);
    const to = positions.get(edge.toId);
    if (!from || !to) return "";
    const fromNode = nodes.find((node) => node.id === edge.fromId);
    const toNode = nodes.find((node) => node.id === edge.toId);
    const muted = activeFloor !== "all"
      && Number(fromNode?.floor) !== Number(activeFloor)
      && Number(toNode?.floor) !== Number(activeFloor);
    const isRoute = routeEdges.has(routeEdgeKey(edge.fromId, edge.toId));
    const isLocked = lockOverlay?.closedKeys.has(doorwayKey(edge.fromId, edge.toId)) ?? false;
    const isCritical = !isLocked && (lockOverlay?.criticalKeys.has(doorwayKey(edge.fromId, edge.toId)) ?? false);
    // Passage entre étages : on sort verticalement de la pièce et on longe l'espace entre
    // les deux bandes, pour ne jamais traverser la carte d'une autre pièce.
    // Chaque passage est légèrement décalé pour que deux tracés ne se superposent pas.
    const crossIndex = crossFloorEdges.indexOf(edge);
    const offset = crossIndex < 0 ? 0 : (crossIndex - (crossFloorEdges.length - 1) / 2) * 22;
    const midX = (from.x + to.x) / 2 + offset;
    const midY = (from.y + to.y) / 2 + offset;
    const path = from.y === to.y
      ? `M ${from.x} ${from.y} H ${to.x}`
      : `M ${from.x + offset} ${from.y} V ${midY} H ${to.x + offset} V ${to.y}`;
    const distance = Number(edge.distanceMetres);
    const label = isLocked ? "fermé" : Number.isFinite(distance) ? `${distance.toFixed(1)} m` : "? m";
    const labelX = midX;
    const labelY = from.y === to.y ? from.y : midY;
    return `<g class="plan-passage ${muted ? "is-muted" : ""} ${isRoute && !lockOverlay ? "is-route" : ""} ${isLocked ? "is-locked" : ""} ${isCritical ? "is-critical" : ""}">
      <path d="${path}" />
      <rect x="${labelX - 31}" y="${labelY - 12}" width="62" height="24" rx="9" />
      <text x="${labelX}" y="${labelY + 4}" text-anchor="middle">${label}</text>
    </g>`;
  }).join("");

  const roomNodes = nodes.map((node, index) => {
    const { x, y } = positions.get(node.id);
    const selected = node.id === selectedRoomId;
    const muted = activeFloor !== "all" && Number(activeFloor) !== Number(node.floor);
    const unreachable = lockOverlay?.unreachableIds.has(node.id) ?? false;
    const isCrime = lockOverlay?.crimePlaceId === node.id;
    const name = escapeHtml(node.name);
    const type = escapeHtml(node.type);
    const id = escapeHtml(node.id);
    const roomNumber = String(index + 1).padStart(2, "0");
    return `<g class="plan-room ${selected ? "is-selected" : ""} ${routeStops.has(node.id) && !lockOverlay ? "is-route-stop" : ""} ${muted ? "is-muted" : ""} ${unreachable ? "is-unreachable" : ""} ${isCrime ? "is-crime" : ""}" role="button" tabindex="0" aria-pressed="${selected}" aria-label="Entrer dans ${name}, ${floorLabel(node.floor)}, ${type}" data-action="enter-room" data-id="${id}">
      <rect class="plan-room-card" x="${x - roomWidth / 2}" y="${y - roomHeight / 2}" width="${roomWidth}" height="${roomHeight}" rx="13" />
      <image class="plan-room-art" href="${roomImagePath(node)}" x="${x - roomWidth / 2 + 8}" y="${y - roomHeight / 2 + 8}" width="${roomWidth - 16}" height="68" preserveAspectRatio="xMidYMid slice" />
      <rect class="plan-room-index" x="${x - roomWidth / 2 + 14}" y="${y - roomHeight / 2 + 14}" width="28" height="24" rx="7" />
      <text class="plan-room-index-text" x="${x - roomWidth / 2 + 28}" y="${y - roomHeight / 2 + 30}" text-anchor="middle">${roomNumber}</text>
      <text class="plan-room-name" x="${x}" y="${y + 39}" text-anchor="middle">${name}</text>
      <text class="plan-room-type" x="${x}" y="${y + 56}" text-anchor="middle">${type}</text>
      <circle class="plan-room-door" cx="${x + roomWidth / 2 - 13}" cy="${y + roomHeight / 2 - 13}" r="4" />
    </g>`;
  }).join("");

  if (nodes.length === 0) return `<div class="plan-empty">Aucune pièce n’est définie dans cette topologie.</div>`;
  return `<div class="plan-scroll"><svg class="place-plan" viewBox="0 0 ${width} ${height}" role="group" aria-label="Plan interactif des pièces et des passages">${floorBands}${edges}${roomNodes}</svg></div>`;
}

function renderRoomInterior(root, room, topology, apiAvailable) {
  const connections = topology.edges
    .filter((edge) => edge.fromId === room.id || edge.toId === room.id)
    .map((edge) => {
      const roomId = edge.fromId === room.id ? edge.toId : edge.fromId;
      const neighbor = topology.nodes.find((node) => node.id === roomId);
      return neighbor ? { ...neighbor, distance: Number(edge.distanceMetres) } : null;
    })
    .filter(Boolean);

  root.innerHTML = `
    <div class="room-tour-heading"><div><button class="room-back" type="button" data-action="back-to-plan">← Retour au plan</button><span class="section-overline">VISITE DU LIEU · ${escapeHtml(floorLabel(room.floor))}</span><h2>${escapeHtml(room.name)}</h2><p>${escapeHtml(room.type)} · ${connections.length} accès direct${connections.length === 1 ? "" : "s"}</p></div><span class="stat-badge">${apiAvailable ? "PLAN DE L’ENQUÊTE" : "VISITE DÉMO"}</span></div>
    <section class="room-tour-layout">
      <div class="room-interior-panel"><div class="room-interior-art-wrap"><img class="room-interior-art" src="${roomImagePath(room)}" alt="Illustration de ${escapeHtml(room.name)}"><span class="room-scene-stamp">${escapeHtml(floorLabel(room.floor))}</span></div><div class="room-interior-caption"><span class="section-overline">INTÉRIEUR</span><p>${escapeHtml(room.name)} · ${escapeHtml(room.type)}</p></div></div>
      <aside class="room-tour-aside"><section class="room-tour-card"><span class="section-overline">PORTES ET PASSAGES</span><h3>Où aller ensuite ?</h3><div class="room-door-list">${connections.length ? connections.map((neighbor) => `<button type="button" class="room-door-link" data-action="enter-room" data-id="${escapeHtml(neighbor.id)}"><img class="room-door-art" src="${roomImagePath(neighbor)}" alt=""><span class="room-door-copy"><strong>${escapeHtml(neighbor.name)}</strong><small>${escapeHtml(floorLabel(neighbor.floor))} · ${Number.isFinite(neighbor.distance) ? `${neighbor.distance.toFixed(1)} m` : "distance inconnue"}</small></span><span class="room-door-arrow">→</span></button>`).join("") : "<p class=\"no-neighbors\">Aucun passage direct.</p>"}</div></section><section class="room-tour-card room-tour-note"><span class="section-overline">REPÈRES</span><div><span>Étage</span><strong>${escapeHtml(floorLabel(room.floor))}</strong></div><div><span>Type</span><strong>${escapeHtml(room.type)}</strong></div><div><span>Passages</span><strong>${connections.length}</strong></div></section></aside>
    </section>`;
}

function journeyKey(journey) {
  return `${journey.fromDeclarationId}::${journey.toDeclarationId}`;
}

function formatSeconds(seconds) {
  const rounded = Math.round(Math.abs(seconds));
  if (rounded < 60) return `${rounded} s`;
  const minutes = Math.floor(rounded / 60);
  const remainder = rounded % 60;
  return remainder ? `${minutes} min ${remainder} s` : `${minutes} min`;
}

function suspectInitials(suspect) {
  if (suspect.initial) return suspect.initial;
  return suspect.name.split(/\s+/).slice(0, 2).map((part) => part[0]).join("").toUpperCase();
}

function renderSuspectToken(suspect, index, large = false) {
  return `<span class="f6-suspect-token ${large ? "is-large" : ""}" data-suspect="${index % 5}" aria-hidden="true">
    <span>${escapeHtml(suspectInitials(suspect))}</span><i>✦</i>
  </span>`;
}

function renderSuspectRoster(suspects, selectedId, journeyCounts) {
  return `<div class="f6-cast" role="group" aria-label="Choisir le suspect à examiner">${suspects.map((suspect, index) => {
    const count = journeyCounts.get(suspect.id) ?? 0;
    const selected = suspect.id === selectedId;
    return `<button type="button" class="f6-cast-card ${selected ? "is-selected" : ""} ${count ? "" : "has-no-journey"}" data-action="select-f6-suspect" data-id="${escapeHtml(suspect.id)}" aria-pressed="${selected}" aria-label="${escapeHtml(suspect.name)}${count ? `, ${count} déplacement${count > 1 ? "s" : ""}` : ", aucun déplacement à examiner"}">
    ${renderSuspectToken(suspect, index)}
    <span class="f6-cast-copy"><strong>${escapeHtml(suspect.name)}</strong><small>${escapeHtml(suspect.role ?? "Suspect")}</small></span>
    <span class="f6-cast-count">${count ? `${count} trajet${count > 1 ? "s" : ""}` : "En attente"}</span>
    </button>`;
  }).join("")}</div>`;
}

function formatMetres(distance) {
  const value = Number(distance);
  return Number.isFinite(value) ? `${value.toFixed(1).replace(".", ",")} m` : "? m";
}

function renderTrajectoryPanel(trajectoryState, state, topology, f4Board) {
  if (trajectoryState.status === "loading" || trajectoryState.status === "idle") {
    return {
      html: `<section class="f6-panel" role="status"><span class="section-overline">TRAJECTOIRES & ALIBIS</span><p>Calcul des trajets à partir des déclarations et du plan…</p></section>`,
      journey: null,
    };
  }
  if (trajectoryState.status === "error") {
    return {
      html: `<section class="f6-panel f6-panel-error" role="alert"><div><span class="section-overline">TRAJECTOIRES & ALIBIS</span><p>Impossible de vérifier les déplacements : ${escapeHtml(trajectoryState.error?.message ?? "erreur inconnue")}.</p></div><button type="button" data-action="retry-f6">Réessayer</button></section>`,
      journey: null,
    };
  }

  const journeys = trajectoryState.data ?? [];
  const placesById = new Map(topology.nodes.map((node) => [node.id, node]));
  const declarations = Array.isArray(f4Board?.declarations) && f4Board.declarations.length > 0
    ? f4Board.declarations
    : trajectoryState.isDemo
      ? data.declarations.map((declaration) => ({
        ...declaration,
        placeName: placesById.get(declaration.placeId)?.name ?? declaration.placeId,
      }))
      : [];
  const declarationsBySuspect = new Map();
  for (const declaration of declarations) {
    const list = declarationsBySuspect.get(declaration.suspectId) ?? [];
    list.push(declaration);
    declarationsBySuspect.set(declaration.suspectId, list);
  }
  const journeyCounts = new Map();
  for (const journey of journeys) {
    journeyCounts.set(journey.suspectId, (journeyCounts.get(journey.suspectId) ?? 0) + 1);
  }
  const apiSuspects = [...new Map(journeys.map((journey) => [
    journey.suspectId,
    { id: journey.suspectId, name: journey.suspectName, role: "Suspect" },
  ])).values()];
  const suspectsById = new Map(data.suspects.map((suspect) => [suspect.id, suspect]));
  const suspects = [
    ...data.suspects,
    ...apiSuspects.filter((suspect) => !suspectsById.has(suspect.id)),
  ];
  const selectableSuspects = journeys.length > 0
    ? suspects.filter((suspect) => journeyCounts.has(suspect.id))
    : suspects;
  const preferredJourney = journeys.find((journey) =>
    journey.fromPlaceId !== journey.toPlaceId
      && journey.availableSeconds >= 0
      && journey.minimumTravelSeconds > 0);
  const suspectId = selectableSuspects.some((suspect) => suspect.id === state.selectedF6Suspect)
    ? state.selectedF6Suspect
    : (selectableSuspects.find((suspect) => suspect.id === preferredJourney?.suspectId)
      ?? selectableSuspects[0]).id;
  const suspectJourneys = journeys.filter((journey) => journey.suspectId === suspectId);
  const suspect = suspects.find((item) => item.id === suspectId);
  const cast = renderSuspectRoster(selectableSuspects, suspectId, journeyCounts);
  const instruction = `<div class="f6-mission"><strong>F6 vérifie si le suspect avait le temps de rejoindre le lieu suivant.</strong><small>F4 fournit les horaires, F2 les distances. À toi de comparer les deux.</small></div>`;
  const demoNotice = trajectoryState.isDemo ? '<p class="f6-demo-note" role="status">Aperçu démo : l’API est indisponible, ces résultats sont calculés depuis les données fictives de l’enquête.</p>' : "";

  if (suspectJourneys.length === 0) {
    const knownClaims = declarationsBySuspect.get(suspect.id) ?? [];
    const claimSummary = knownClaims.length > 0
      ? knownClaims.map((claim) => `<span class="f6-single-claim">Présence déclarée : <strong>${escapeHtml(claim.placeName ?? placesById.get(claim.placeId)?.name ?? claim.placeId)}</strong> (${escapeHtml(claim.startTime)} — ${escapeHtml(claim.endTime)})</span>`).join("")
      : "";
    return {
      journey: null,
      html: `<section class="f6-panel" aria-labelledby="f6-title">
        <div class="f6-panel-heading"><div><span class="section-overline">ENQUÊTE SPATIO-TEMPORELLE · F6</span><h3 id="f6-title">Les alibis tiennent-ils la route ?</h3></div><span class="f6-speed">Marche · 1,4 m/s</span></div>
        ${demoNotice}${instruction}<div class="f6-step-label">1 · Choisir un suspect</div>${cast}
        <div class="f6-no-journey" role="status"><span aria-hidden="true">◷</span><div><strong>Une seule déclaration enregistrée</strong><p>Il faut au moins deux présences pour vérifier si ${escapeHtml(suspect.name)} pouvait rejoindre un lieu suivant.</p>${claimSummary}</div></div>
      </section>`,
    };
  }
  const selectedJourney = suspectJourneys.find((journey) => journeyKey(journey) === state.selectedF6Journey)
    ?? suspectJourneys[0];
  const feasible = selectedJourney.feasible;
  const minimumSeconds = Number(selectedJourney.minimumTravelSeconds ?? 0);
  const availableSeconds = Number(selectedJourney.availableSeconds);
  const comparisonWidth = selectedJourney.routeFound && minimumSeconds > 0
    ? Math.max(0, Math.min(100, availableSeconds / minimumSeconds * 100))
    : selectedJourney.fromPlaceId === selectedJourney.toPlaceId ? 100 : 0;
  const comparisonLabel = selectedJourney.fromPlaceId === selectedJourney.toPlaceId
    ? "Même lieu · aucun trajet"
    : !selectedJourney.routeFound
      ? "Passage introuvable"
      : `${formatMetres(selectedJourney.distanceMetres)} · ${formatSeconds(minimumSeconds)} nécessaires`;
  const claimsOverlap = availableSeconds < 0 && selectedJourney.fromPlaceId !== selectedJourney.toPlaceId;
  const answerKey = journeyKey(selectedJourney);
  const submittedAnswer = state.f6Answers?.[answerKey];
  const hasAnswered = submittedAnswer === "possible" || submittedAnswer === "impossible";
  const answerIsCorrect = hasAnswered && (submittedAnswer === "possible") === feasible;
  const routeNames = (selectedJourney.routePlaceIds ?? [])
    .map((placeId) => placesById.get(placeId)?.name ?? placeId);
  const travelSummary = !selectedJourney.routeFound
    ? "Aucun chemin ne relie ces deux pièces sur le plan."
    : selectedJourney.fromPlaceId === selectedJourney.toPlaceId
      ? "Les deux déclarations concernent la même pièce."
      : `Itinéraire : ${routeNames.join(" → ")}.`;
  const availability = selectedJourney.availableSeconds < 0
    ? claimsOverlap
      ? `La 2e déclaration commence ${formatSeconds(Math.abs(availableSeconds))} avant la fin de la 1re.`
      : `Les deux déclarations se chevauchent dans le même lieu.`
    : `${formatSeconds(selectedJourney.availableSeconds)} disponibles entre les déclarations.`;
  const explanation = !selectedJourney.routeFound
    ? "Le suspect ne peut pas rejoindre ce lieu par les passages connus."
    : selectedJourney.fromPlaceId === selectedJourney.toPlaceId
      ? "Aucun déplacement n’est nécessaire : les deux déclarations concernent le même lieu."
      : claimsOverlap
        ? "Deux lieux différents au même moment : l’alibi est incohérent."
        : selectedJourney.availableSeconds < 0
          ? "Les déclarations se chevauchent, mais le suspect reste dans le même lieu."
          : feasible
            ? "Le temps disponible suffit pour parcourir le trajet le plus court."
            : "Le suspect n’a pas assez de temps pour rejoindre le lieu suivant.";
  const journeyCards = suspectJourneys.map((journey, index) => {
    const journeyId = journeyKey(journey);
    const selected = journey === selectedJourney;
    const picked = state.f6Answers?.[journeyId];
    const badge = picked === "possible" || picked === "impossible"
      ? `<span class="f6-choice-badge ${(picked === "possible") === journey.feasible ? "is-correct" : "is-incorrect"}">${(picked === "possible") === journey.feasible ? "✓ Juste" : "✕ À revoir"}</span>`
      : "";
    return `<button type="button" class="f6-journey-choice ${selected ? "is-selected" : ""}" data-action="select-f6-journey" data-id="${escapeHtml(journeyId)}" aria-pressed="${selected}">
      <span class="f6-choice-number">${String(index + 1).padStart(2, "0")}</span>
      <span class="f6-choice-route"><strong>${escapeHtml(journey.fromPlaceName)}</strong><i aria-hidden="true">→</i><strong>${escapeHtml(journey.toPlaceName)}</strong></span>
      <span class="f6-choice-time">${escapeHtml(journey.fromEndTime)} → ${escapeHtml(journey.toStartTime)}</span>
      ${badge}
    </button>`;
  }).join("");
  const answerFeedback = hasAnswered
    ? `<div class="f6-answer-feedback ${answerIsCorrect ? "is-correct" : "is-incorrect"}" role="status" aria-live="polite">
        <strong>${answerIsCorrect ? "Bien vu !" : "Pas tout à fait."} L’alibi est ${feasible ? "possible" : "impossible"}.</strong>
        <span>${explanation}</span>
      </div>`
    : "";
  const answerPrompt = `<div class="f6-answer-prompt">
    <div class="f6-answer-header">
      <strong>Alors, tu en penses quoi ?</strong>
      ${selectedJourney.routeFound && selectedJourney.fromPlaceId !== selectedJourney.toPlaceId ? '<button type="button" class="f6-plan-link" data-action="scroll-to-plan">Voir le trajet sur le plan ↓</button>' : ""}
    </div>
    <div role="group" aria-label="Ta réponse sur la possibilité du trajet">
      <button type="button" class="f6-answer-button is-possible ${submittedAnswer === "possible" ? "is-picked" : ""}" data-action="answer-f6" data-id="${escapeHtml(answerKey)}" data-answer="possible" aria-pressed="${submittedAnswer === "possible"}">✓ Possible</button>
      <button type="button" class="f6-answer-button is-impossible ${submittedAnswer === "impossible" ? "is-picked" : ""}" data-action="answer-f6" data-id="${escapeHtml(answerKey)}" data-answer="impossible" aria-pressed="${submittedAnswer === "impossible"}">✕ Impossible</button>
    </div>
    ${answerFeedback}
  </div>`;

  return {
    journey: selectedJourney,
    html: `<section class="f6-panel" aria-labelledby="f6-title">
      <div class="f6-panel-heading"><div><span class="section-overline">ENQUÊTE SPATIO-TEMPORELLE · F6</span><h3 id="f6-title">Les alibis tiennent-ils la route ?</h3></div><span class="f6-speed">Marche · 1,4 m/s</span></div>
      ${demoNotice}${instruction}
      <div class="f6-step-label">1 · Choisir un suspect</div>${cast}
      <div class="f6-step-label">2 · Choisir un trajet</div>
      <div class="f6-journey-choices" role="group" aria-label="Choisir le trajet à vérifier">${journeyCards}</div>
      <div class="f6-step-label">3 · Comparer et répondre</div>
      <div class="f6-caseboard">
        <article class="f6-location-card">
          <div class="f6-location-art" style="--f6-room-art:url('${roomImagePath({ id: selectedJourney.fromPlaceId, name: selectedJourney.fromPlaceName })}')"><span>DÉCLARATION 1</span></div>
          <div class="f6-location-copy"><span>IL/ELLE DIT ÊTRE À</span><strong>${escapeHtml(selectedJourney.fromPlaceName)}</strong><small>${escapeHtml(selectedJourney.fromStartTime)} — ${escapeHtml(selectedJourney.fromEndTime)}</small></div>
        </article>
        <div class="f6-time-check ${hasAnswered ? (feasible ? "is-feasible" : "is-impossible") : ""}">
          ${claimsOverlap ? '<div class="f6-overlap-visual" role="img" aria-label="Les déclarations se chevauchent"><span></span><i></i></div>' : '<div class="f6-route-visual" aria-hidden="true"><span></span><svg class="f6-traveler" viewBox="0 0 24 24"><circle cx="12" cy="4" r="2.5"/><path d="m10 8 3 3 4 1m-7-4-3 5 4 2-1 6m3-9-2 4 4 2 2 4"/></svg></div>'}
          <span class="f6-time-check-label">${claimsOverlap ? "CHEVAUCHEMENT DES HORAIRES" : "TEMPS POUR LE TRAJET"}</span>
          ${claimsOverlap ? "" : `<div class="f6-time-line" role="img" aria-label="${escapeHtml(availability)}; ${escapeHtml(comparisonLabel)}">
            <span class="f6-time-fill" style="--f6-time-fill:${comparisonWidth}%"></span>
            <i aria-hidden="true">⌁</i>
          </div>`}
          <strong>${escapeHtml(availability)}</strong>
          ${claimsOverlap ? `<small>Fin du 1er alibi : ${escapeHtml(selectedJourney.fromEndTime)} · début du 2e : ${escapeHtml(selectedJourney.toStartTime)}</small><span class="f6-route-note">${escapeHtml(travelSummary)}</span>` : `<small>${escapeHtml(comparisonLabel)}</small><span class="f6-route-note">${escapeHtml(travelSummary)}</span>`}
        </div>
        <article class="f6-location-card">
          <div class="f6-location-art" style="--f6-room-art:url('${roomImagePath({ id: selectedJourney.toPlaceId, name: selectedJourney.toPlaceName })}')"><span>DÉCLARATION 2</span></div>
          <div class="f6-location-copy"><span>IL/ELLE DIT ENSUITE ÊTRE À</span><strong>${escapeHtml(selectedJourney.toPlaceName)}</strong><small>${escapeHtml(selectedJourney.toStartTime)} — ${escapeHtml(selectedJourney.toEndTime)}</small></div>
        </article>
      </div>
      ${answerPrompt}
    </section>`,
  };
}

export function renderTimeline(root, state, topologyState, trajectoryState, f4Board = null, lockedDoorState = null) {
  const apiAvailable = topologyState.status === "ready";
  const topology = apiAvailable
    ? topologyState.data
    : {
      nodes: data.rooms.map(({ id, name, type, floor }) => ({ id, name, type, floor })),
      edges: data.doorways,
      connected: true,
    };
  const selectedRoom = topology.nodes.find((room) => room.id === state.selectedRoom) ?? topology.nodes[0];
  const activeRoom = topology.nodes.find((room) => room.id === state.activeRoomId);
  if (activeRoom) {
    renderRoomInterior(root, activeRoom, topology, apiAvailable);
    return;
  }
  const trajectoryPanel = renderTrajectoryPanel(trajectoryState, state, topology, f4Board);
  const routePlaceIds = trajectoryPanel.journey?.routePlaceIds ?? [];
  const lockedDoorPanel = apiAvailable && lockedDoorState
    ? renderLockedDoorPanel(lockedDoorState, state, topology)
    : { html: "", overlay: null };
  const planMode = state.planMode === "locked-door" && lockedDoorPanel.overlay ? "locked-door" : "trajectory";
  const lockOverlay = planMode === "locked-door" ? lockedDoorPanel.overlay : null;
  const floors = [...new Set(topology.nodes.map((room) => Number(room.floor)))].sort((a, b) => b - a);
  const activeFloor = state.mapFloor ?? "all";
  const floorTabs = [
    `<button class="floor-tab ${activeFloor === "all" ? "is-active" : ""}" type="button" data-action="select-floor" data-id="all" aria-pressed="${activeFloor === "all"}">Tous les niveaux</button>`,
    ...floors.map((floor) => `<button class="floor-tab ${Number(activeFloor) === floor ? "is-active" : ""}" type="button" data-action="select-floor" data-id="${floor}" aria-pressed="${Number(activeFloor) === floor}">${escapeHtml(floorLabel(floor))}</button>`),
  ].join("");
  const neighbors = selectedRoom
    ? topology.edges
      .filter((edge) => edge.fromId === selectedRoom.id || edge.toId === selectedRoom.id)
      .map((edge) => {
        const neighborId = edge.fromId === selectedRoom.id ? edge.toId : edge.fromId;
        const neighbor = topology.nodes.find((room) => room.id === neighborId);
        return neighbor ? { ...neighbor, distance: Number(edge.distanceMetres) } : null;
      })
      .filter(Boolean)
    : [];
  const modeText = apiAvailable ? "API CONNECTÉE" : "MODE DÉMO · DONNÉES FICTIVES";
  const connectionMessage = apiAvailable
    ? "Topologie chargée depuis l’API."
    : topologyState.status === "loading"
      ? "Connexion à l’API…"
      : topologyState.status === "error"
        ? `API indisponible : ${escapeHtml(topologyState.error?.message ?? "erreur inconnue")}. La démo reste disponible.`
        : "Données de démonstration.";

  root.innerHTML = `
    <div class="view-header"><div><span class="section-overline">02 / ESPACE</span><h2>Plan des lieux</h2><p>Cliquez sur une pièce pour entrer et inspecter l’intérieur.</p></div><span class="stat-badge">${modeText}</span></div>
    <section class="place-experience">
      <div class="place-toolbar"><div class="floor-tabs" role="group" aria-label="Filtrer les niveaux">${floorTabs}</div><div class="place-stats"><span><strong>${topology.nodes.length}</strong> lieux</span><span><strong>${topology.edges.length}</strong> passages</span><span class="connectivity ${topology.connected ? "is-connected" : "is-disconnected"}"><i></i>${topology.connected ? "Connexe" : "À relier"}</span></div></div>
      ${apiAvailable && lockedDoorState ? `<div class="plan-mode-tabs" role="tablist" aria-label="Énigmes du plan"><button type="button" role="tab" class="plan-mode-tab ${planMode === "trajectory" ? "is-active" : ""}" aria-selected="${planMode === "trajectory"}" data-action="select-plan-mode" data-id="trajectory">Les alibis tiennent-ils la route ?</button><button type="button" role="tab" class="plan-mode-tab ${planMode === "locked-door" ? "is-active" : ""}" aria-selected="${planMode === "locked-door"}" data-action="select-plan-mode" data-id="locked-door">La porte verrouillée</button></div>` : ""}
      ${planMode === "locked-door" ? lockedDoorPanel.html : trajectoryPanel.html}
      <div class="place-board-heading" id="f6-building-plan"><div><span class="section-overline">PLAN INTERACTIF</span><h3>Le bâtiment</h3></div><div class="map-legend"><span><i class="legend-room"></i> Pièce</span><span><i class="legend-link"></i> Passage</span>${lockOverlay ? `<span><i class="legend-locked"></i> Porte fermée</span><span><i class="legend-critical"></i> Passage critique</span><span><i class="legend-cut"></i> Pièce coupée</span>` : routePlaceIds.length > 1 ? `<span><i class="legend-route"></i> Trajet le plus court</span>` : ""}</div></div>
      <div class="place-map-frame">${renderPlan(topology, selectedRoom?.id, activeFloor, root.clientWidth < 860, planMode === "trajectory" ? routePlaceIds : [], lockOverlay)}</div>
      <div class="place-footer"><div class="topology-status ${apiAvailable ? "is-live" : "is-demo"}" role="status"><span>${connectionMessage}</span>${apiAvailable ? "" : `<button type="button" data-action="retry-topology" ${topologyState.status === "loading" ? "disabled" : ""}>Réessayer</button>`}</div>
        ${selectedRoom ? `<aside class="place-detail"><div class="place-detail-main"><span class="section-overline">LIEU SÉLECTIONNÉ</span><h3>${escapeHtml(selectedRoom.name)}</h3><span>${escapeHtml(floorLabel(selectedRoom.floor))} · ${escapeHtml(selectedRoom.type)}</span></div><div class="place-neighbors"><span class="section-overline">ACCÈS DIRECTS</span><div>${neighbors.length ? neighbors.map((neighbor) => `<button type="button" class="neighbor-link" data-action="select-room" data-id="${escapeHtml(neighbor.id)}"><span>${escapeHtml(neighbor.name)}</span><strong>${Number.isFinite(neighbor.distance) ? `${neighbor.distance.toFixed(1)} m` : "?"}</strong></button>`).join("") : "<span class=\"no-neighbors\">Aucun passage direct.</span>"}</div></div></aside>` : ""}
      </div>
    </section>`;
}
