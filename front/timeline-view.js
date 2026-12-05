import { investigation as data } from "./data.js?v=f6-demo-2";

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
  return "./assets/rooms/dressing-room.svg";
}

function routeEdgeKey(fromId, toId) {
  return [fromId, toId].sort().join("::");
}

function renderPlan(topology, selectedRoomId, activeFloor, compact, routePlaceIds = []) {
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
    const floorNodes = nodes.filter((node) => Number(node.floor) === floor);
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
    const bendX = (from.x + to.x) / 2;
    const path = from.y === to.y
      ? `M ${from.x} ${from.y} H ${to.x}`
      : `M ${from.x} ${from.y} H ${bendX} V ${to.y} H ${to.x}`;
    const distance = Number(edge.distanceMetres);
    const label = Number.isFinite(distance) ? `${distance.toFixed(1)} m` : "? m";
    const labelX = from.y === to.y ? bendX : bendX + 25;
    const labelY = (from.y + to.y) / 2;
    return `<g class="plan-passage ${muted ? "is-muted" : ""} ${isRoute ? "is-route" : ""}">
      <path d="${path}" />
      <rect x="${labelX - 31}" y="${labelY - 12}" width="62" height="24" rx="9" />
      <text x="${labelX}" y="${labelY + 4}" text-anchor="middle">${label}</text>
    </g>`;
  }).join("");

  const roomNodes = nodes.map((node, index) => {
    const { x, y } = positions.get(node.id);
    const selected = node.id === selectedRoomId;
    const muted = activeFloor !== "all" && Number(activeFloor) !== Number(node.floor);
    const name = escapeHtml(node.name);
    const type = escapeHtml(node.type);
    const id = escapeHtml(node.id);
    const roomNumber = String(index + 1).padStart(2, "0");
    return `<g class="plan-room ${selected ? "is-selected" : ""} ${routeStops.has(node.id) ? "is-route-stop" : ""} ${muted ? "is-muted" : ""}" role="button" tabindex="0" aria-pressed="${selected}" aria-label="Entrer dans ${name}, ${floorLabel(node.floor)}, ${type}" data-action="enter-room" data-id="${id}">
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

function renderTrajectoryPanel(trajectoryState, state) {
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
  if (journeys.length === 0) {
    return {
      html: `<section class="f6-panel" role="status"><span class="section-overline">TRAJECTOIRES & ALIBIS</span><p>Aucun déplacement entre deux déclarations n’est disponible pour cette enquête.</p></section>`,
      journey: null,
    };
  }

  const suspects = [...new Map(journeys.map((journey) => [
    journey.suspectId,
    { id: journey.suspectId, name: journey.suspectName },
  ])).values()];
  const suspectId = suspects.some((suspect) => suspect.id === state.selectedF6Suspect)
    ? state.selectedF6Suspect
    : suspects[0].id;
  const suspectJourneys = journeys.filter((journey) => journey.suspectId === suspectId);
  const selectedJourney = suspectJourneys.find((journey) => journeyKey(journey) === state.selectedF6Journey)
    ?? suspectJourneys[0];
  const suspectOptions = suspects.map((suspect) => `
    <option value="${escapeHtml(suspect.id)}" ${suspect.id === suspectId ? "selected" : ""}>${escapeHtml(suspect.name)}</option>`).join("");
  const suspect = data.suspects.find((item) => item.id === suspectId);
  const feasible = selectedJourney.feasible;
  const minimumSeconds = Number(selectedJourney.minimumTravelSeconds);
  const availableSeconds = Number(selectedJourney.availableSeconds);
  const comparisonWidth = selectedJourney.routeFound && minimumSeconds > 0
    ? Math.max(0, Math.min(100, availableSeconds / minimumSeconds * 100))
    : selectedJourney.fromPlaceId === selectedJourney.toPlaceId ? 100 : 0;
  const comparisonLabel = selectedJourney.fromPlaceId === selectedJourney.toPlaceId
    ? "Même lieu · aucun trajet"
    : !selectedJourney.routeFound
      ? "Passage introuvable"
      : `${formatSeconds(minimumSeconds)} nécessaires`;
  const travelSummary = selectedJourney.routeFound
    ? `Trajet minimal : ${Number(selectedJourney.distanceMetres).toFixed(1)} m · ${formatSeconds(selectedJourney.minimumTravelSeconds)} à 1,4 m/s`
    : "Aucun chemin ne relie ces deux pièces sur le plan.";
  const availability = selectedJourney.availableSeconds < 0
    ? selectedJourney.fromPlaceId === selectedJourney.toPlaceId
      ? `Les présences se chevauchent dans ${escapeHtml(selectedJourney.fromPlaceName)}.`
      : `${formatSeconds(selectedJourney.availableSeconds)} de chevauchement entre les déclarations.`
    : `${formatSeconds(selectedJourney.availableSeconds)} disponibles entre les déclarations.`;
  const explanation = !selectedJourney.routeFound
    ? "Le suspect ne peut pas rejoindre ce lieu par les passages connus."
    : selectedJourney.fromPlaceId === selectedJourney.toPlaceId
      ? "Aucun déplacement n’est nécessaire : les deux déclarations concernent le même lieu."
    : selectedJourney.availableSeconds < 0
      ? "Les deux lieux sont revendiqués pendant des créneaux qui se chevauchent."
      : feasible
        ? "Le temps disponible suffit pour parcourir le trajet le plus court."
        : "Le suspect n’a pas assez de temps pour rejoindre le lieu suivant.";
  const journeyCards = suspectJourneys.map((journey, index) => {
    const journeyId = journeyKey(journey);
    const selected = journey === selectedJourney;
    return `<button type="button" class="f6-journey-choice ${selected ? "is-selected" : ""} ${journey.feasible ? "is-feasible" : "is-impossible"}" data-action="select-f6-journey" data-id="${escapeHtml(journeyId)}" aria-pressed="${selected}">
      <span class="f6-choice-number">${String(index + 1).padStart(2, "0")}</span>
      <span class="f6-choice-route"><strong>${escapeHtml(journey.fromPlaceName)}</strong><i aria-hidden="true">→</i><strong>${escapeHtml(journey.toPlaceName)}</strong></span>
      <span class="f6-choice-time">${escapeHtml(journey.fromEndTime)} <i aria-hidden="true">→</i> ${escapeHtml(journey.toStartTime)}</span>
      <span class="f6-choice-status">${journey.feasible ? "À temps" : "Impossible"}</span>
    </button>`;
  }).join("");

  return {
    journey: selectedJourney,
    html: `<section class="f6-panel" aria-labelledby="f6-title">
      <div class="f6-panel-heading"><div><span class="section-overline">ENQUÊTE SPATIO-TEMPORELLE · F6</span><h3 id="f6-title">Peut-il arriver à temps ?</h3><p>Suivez les déclarations. Un alibi résiste-t-il au trajet ?</p></div><span class="f6-speed">À pied · 1,4 m/s</span></div>
      ${trajectoryState.isDemo ? '<p class="f6-demo-note" role="status">Aperçu démo : l’API est indisponible, ces résultats sont calculés depuis les données fictives de l’enquête.</p>' : ""}
      <div class="f6-selectors">
        <label class="f6-suspect-picker" for="f6-suspect"><span class="f6-suspect-avatar" aria-hidden="true">${escapeHtml(suspect?.initial ?? selectedJourney.suspectName.slice(0, 1))}</span><span class="f6-suspect-copy"><small>SUSPECT EXAMINÉ</small><select id="f6-suspect">${suspectOptions}</select></span></label>
        <span class="f6-prompt">Choisis un déplacement pour mener la vérification</span>
      </div>
      <div class="f6-journey-choices" role="group" aria-label="Déplacements de ${escapeHtml(selectedJourney.suspectName)}">${journeyCards}</div>
      <div class="f6-caseboard" aria-live="polite">
        <article class="f6-location-card">
          <div class="f6-location-art" style="--f6-room-art:url('${roomImagePath({ id: selectedJourney.fromPlaceId, name: selectedJourney.fromPlaceName })}')"><span>DERNIÈRE PRÉSENCE</span><strong>${escapeHtml(selectedJourney.fromEndTime)}</strong></div>
          <div class="f6-location-copy"><span>IL/ELLE DIT ÊTRE À</span><strong>${escapeHtml(selectedJourney.fromPlaceName)}</strong><small>De ${escapeHtml(selectedJourney.fromStartTime)} à ${escapeHtml(selectedJourney.fromEndTime)}</small></div>
        </article>
        <div class="f6-time-check ${feasible ? "is-feasible" : "is-impossible"}">
          <span class="f6-time-check-label">LE TEMPS EST COMPTÉ</span>
          <div class="f6-time-line" role="img" aria-label="${escapeHtml(availability)}; ${escapeHtml(comparisonLabel)}">
            <span class="f6-time-fill" style="--f6-time-fill:${comparisonWidth}%"></span>
            <i aria-hidden="true">⌁</i>
          </div>
          <strong>${escapeHtml(availability)}</strong>
          <small>${escapeHtml(comparisonLabel)}</small>
          <span class="f6-route-note">${escapeHtml(travelSummary)}</span>
        </div>
        <article class="f6-location-card">
          <div class="f6-location-art" style="--f6-room-art:url('${roomImagePath({ id: selectedJourney.toPlaceId, name: selectedJourney.toPlaceName })}')"><span>PROCHAINE PRÉSENCE</span><strong>${escapeHtml(selectedJourney.toStartTime)}</strong></div>
          <div class="f6-location-copy"><span>IL/ELLE AFFIRME ÊTRE À</span><strong>${escapeHtml(selectedJourney.toPlaceName)}</strong><small>De ${escapeHtml(selectedJourney.toStartTime)} à ${escapeHtml(selectedJourney.toEndTime)}</small></div>
        </article>
      </div>
      <div class="f6-verdict ${feasible ? "is-feasible" : "is-impossible"}" role="status"><strong><span aria-hidden="true">${feasible ? "✓" : "!"}</span>${feasible ? "ALIBI PLAUSIBLE" : "ALIBI MIS À L’ÉPREUVE"}</strong><span>${explanation}</span></div>
    </section>`,
  };
}

export function renderTimeline(root, state, topologyState, trajectoryState) {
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
  const trajectoryPanel = renderTrajectoryPanel(trajectoryState, state);
  const routePlaceIds = trajectoryPanel.journey?.routePlaceIds ?? [];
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
      ${trajectoryPanel.html}
      <div class="place-board-heading"><div><span class="section-overline">PLAN INTERACTIF</span><h3>Le bâtiment</h3></div><div class="map-legend"><span><i class="legend-room"></i> Pièce</span><span><i class="legend-link"></i> Passage</span>${routePlaceIds.length > 1 ? `<span><i class="legend-route"></i> Trajet le plus court</span>` : ""}</div></div>
      <div class="place-map-frame">${renderPlan(topology, selectedRoom?.id, activeFloor, root.clientWidth < 860, routePlaceIds)}</div>
      <div class="place-footer"><div class="topology-status ${apiAvailable ? "is-live" : "is-demo"}" role="status"><span>${connectionMessage}</span>${apiAvailable ? "" : `<button type="button" data-action="retry-topology" ${topologyState.status === "loading" ? "disabled" : ""}>Réessayer</button>`}</div>
        ${selectedRoom ? `<aside class="place-detail"><div class="place-detail-main"><span class="section-overline">LIEU SÉLECTIONNÉ</span><h3>${escapeHtml(selectedRoom.name)}</h3><span>${escapeHtml(floorLabel(selectedRoom.floor))} · ${escapeHtml(selectedRoom.type)}</span></div><div class="place-neighbors"><span class="section-overline">ACCÈS DIRECTS</span><div>${neighbors.length ? neighbors.map((neighbor) => `<button type="button" class="neighbor-link" data-action="select-room" data-id="${escapeHtml(neighbor.id)}"><span>${escapeHtml(neighbor.name)}</span><strong>${Number.isFinite(neighbor.distance) ? `${neighbor.distance.toFixed(1)} m` : "?"}</strong></button>`).join("") : "<span class=\"no-neighbors\">Aucun passage direct.</span>"}</div></div></aside>` : ""}
      </div>
    </section>`;
}
