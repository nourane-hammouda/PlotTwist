export const investigation = {
  seed: "#AF42",
  title: "La dernière représentation",
  location: "Théâtre des Astres",
  suspects: [
    { id: "s1", name: "Éloïse Varenne", role: "Première danseuse", initial: "ÉV", note: "Elle affirme avoir quitté le théâtre avant le dernier acte." },
    { id: "s2", name: "Gabriel Moreau", role: "Régisseur lumière", initial: "GM", note: "Il contrôlait seul les lumières et les accès aux coulisses." },
    { id: "s3", name: "Léonard Faye", role: "Directeur artistique", initial: "LF", note: "La victime menaçait de révéler une affaire de plagiat." },
    { id: "s4", name: "Mina Sorel", role: "Costumière", initial: "MS", note: "Elle connaît les passages dissimulés derrière la scène." },
    { id: "s5", name: "Thomas Rivière", role: "Pianiste", initial: "TR", note: "Il est resté au piano pendant presque toute la représentation." },
  ],
  relations: [
    { from: "s1", to: "s2", kind: "Une dette ancienne", type: "solid" },
    { from: "s1", to: "s3", kind: "Rivalité", type: "dashed" },
    { from: "s1", to: "s4", kind: "Confidente", type: "solid" },
    { from: "s2", to: "s3", kind: "Conflit", type: "dashed" },
    { from: "s2", to: "s5", kind: "Complices ?", type: "dashed" },
    { from: "s3", to: "s4", kind: "Secret partagé", type: "solid" },
    { from: "s4", to: "s5", kind: "Voisins", type: "solid" },
  ],
  rooms: [
    { id: "r1", name: "La scène", floor: 0, type: "Lieu du drame", time: "22:14" },
    { id: "r2", name: "Les coulisses", floor: 0, type: "Accès réservé", time: "22:08" },
    { id: "r3", name: "La loge 3", floor: 1, type: "Loge des artistes", time: "21:52" },
    { id: "r4", name: "La régie", floor: 1, type: "Poste technique", time: "22:11" },
  ],
  doorways: [
    { fromId: "r1", toId: "r2", distanceMetres: 5.5 },
    { fromId: "r2", toId: "r3", distanceMetres: 4.0 },
    { fromId: "r2", toId: "r4", distanceMetres: 8.5 },
    { fromId: "r3", toId: "r4", distanceMetres: 6.0 },
  ],
  events: [
    { time: "21:40", title: "Le dernier rappel", description: "La troupe salue. La salle est comble." },
    { time: "21:52", title: "Une porte se referme", description: "Un témoin aperçoit une silhouette près de la loge 3." },
    { time: "22:08", title: "Lumière noire", description: "La scène s'éteint pendant exactement trois minutes." },
    { time: "22:14", title: "Le rideau tombe", description: "Le corps de Victor Delatour est découvert.", flagged: true },
    { time: "22:31", title: "Appel aux secours", description: "La police est prévenue depuis le hall." },
  ],
  declarations: [
    { id: "d1", suspectId: "s1", placeId: "r3", startTime: "21:00", endTime: "21:30", claimsAlone: true },
    { id: "d2", suspectId: "s2", placeId: "r3", startTime: "21:15", endTime: "21:25", claimsAlone: false },
    { id: "d3", suspectId: "s4", placeId: "r1", startTime: "21:40", endTime: "22:00", claimsAlone: false },
    { id: "d4", suspectId: "s4", placeId: "r4", startTime: "21:50", endTime: "22:10", claimsAlone: false },
    { id: "d5", suspectId: "s5", placeId: "r1", startTime: "21:10", endTime: "21:20", claimsAlone: false },
    { id: "d6", suspectId: "s3", placeId: "r2", startTime: "21:30", endTime: "21:40", claimsAlone: false },
    { id: "d7", suspectId: "s5", placeId: "r4", startTime: "21:20:10", endTime: "21:21", claimsAlone: false },
    { id: "d8", suspectId: "s5", placeId: "r1", startTime: "21:21:01", endTime: "21:22", claimsAlone: false },
  ],
  f4Conflicts: [
    {
      type: "SOLITUDE_CONTREDITE",
      firstDeclarationId: "d1",
      secondDeclarationId: "d2",
      overlapStartTime: "21:15",
      overlapEndTime: "21:25",
      explanation: "Un suspect affirme être seul, mais une autre déclaration signale un autre suspect au même lieu pendant ce chevauchement.",
    },
    {
      type: "UBIQUITY",
      firstDeclarationId: "d3",
      secondDeclarationId: "d4",
      overlapStartTime: "21:50",
      overlapEndTime: "22:00",
      explanation: "Le même suspect est déclaré dans deux lieux différents pendant ce chevauchement.",
    },
  ],
  f4ExpectedAccusations: {
    "d1|d2|d1": true,
    "d1|d2|d2": false,
    "d1|d3|d1": false,
    "d1|d3|d3": false,
    "d1|d4|d1": false,
    "d1|d4|d4": false,
    "d1|d5|d1": false,
    "d1|d5|d5": false,
    "d1|d6|d1": false,
    "d1|d6|d6": false,
    "d2|d3|d2": false,
    "d2|d3|d3": false,
    "d2|d4|d2": false,
    "d2|d4|d4": false,
    "d2|d5|d2": false,
    "d2|d5|d5": false,
    "d2|d6|d2": false,
    "d2|d6|d6": false,
    "d3|d4|d3": true,
    "d3|d4|d4": false,
    "d3|d5|d3": false,
    "d3|d5|d5": false,
    "d3|d6|d3": false,
    "d3|d6|d6": false,
    "d4|d5|d4": false,
    "d4|d5|d5": false,
    "d4|d6|d4": false,
    "d4|d6|d6": false,
    "d5|d6|d5": false,
    "d5|d6|d6": false,
    "d1|d7|d1": false,
    "d1|d7|d7": false,
    "d1|d8|d1": false,
    "d1|d8|d8": false,
    "d2|d7|d2": false,
    "d2|d7|d7": false,
    "d2|d8|d2": false,
    "d2|d8|d8": false,
    "d3|d7|d3": false,
    "d3|d7|d7": false,
    "d3|d8|d3": false,
    "d3|d8|d8": false,
    "d4|d7|d4": false,
    "d4|d7|d7": false,
    "d4|d8|d4": false,
    "d4|d8|d8": false,
    "d5|d7|d5": false,
    "d5|d7|d7": false,
    "d5|d8|d5": false,
    "d5|d8|d8": false,
    "d6|d7|d6": false,
    "d6|d7|d7": false,
    "d6|d8|d6": false,
    "d6|d8|d8": false,
    "d7|d8|d7": false,
    "d7|d8|d8": false,
  },
  clues: [
    { id: "clue-1", title: "Un bouton de nacre", category: "OBJET", place: "La scène", description: "Retrouvé près du rideau. Une trace de fil noir accroche encore sa tranche.", discovered: true },
    { id: "clue-2", title: "La partition annotée", category: "DOCUMENT", place: "La régie", description: "Une mesure a été réécrite à l'encre fraîche, avec une heure en marge." },
    { id: "clue-3", title: "Poussière de colophane", category: "TRACE", place: "Les coulisses", description: "Des empreintes traversent la poussière vers une porte condamnée." },
    { id: "clue-4", title: "Le billet déchiré", category: "TÉMOIGNAGE", place: "La loge 3", description: "Quelques mots subsistent : « après le dernier acte, seul·e »." },
  ],
  contextInterviews: {
    s1: [
      { id: "eloise-alibi", question: "Tu affirmes être restée dans la loge 3. Que révèle le registre du badge à 21:12 ?", answer: "Je suis restée dans la loge. Un relevé de badge ne raconte pas toute l'histoire.", traceId: "aba7e034-657a-36b0-a9be-a14e8293bec1" },
      { id: "eloise-second-access", question: "Le badge ouvre encore la scène à 21:16. Qui l'a utilisé ?", answer: "Le registre confirme un accès, pas l'identité de la personne qui est passée.", traceId: "8616e0b5-2d91-34c8-a40c-fc044bbdd4c4" },
      { id: "eloise-fibres", question: "Pourquoi des fibres de velours sont-elles relevées près de la loge ?", answer: "Je ne sais pas d'où viennent ces fibres.", traceId: "ee5d72dc-73a3-33b8-9a86-acd18fffab6c" },
      { id: "eloise-late-access", question: "Une autre ouverture de badge est enregistrée à 21:26. Que peux-tu en dire ?", answer: "Je ne me souviens pas de cette ouverture.", traceId: "c2b462cf-480b-3645-8693-f1ce6809833b" },
      { id: "eloise-glass", question: "Comment expliquer l'éclat de verre retrouvé sur la scène à 21:27 ?", answer: "Cet éclat ne prouve pas à lui seul qui se trouvait sur scène.", traceId: "3ae8d55b-2ea7-37f1-8ce6-8b2844296a71" },
      { id: "eloise-curtain-trace", question: "Une empreinte récente est relevée près du rideau. Est-ce la tienne ?", answer: "Je ne peux pas identifier cette empreinte.", traceId: "906acdca-0cd3-33f1-8cd7-025a01629712" },
    ],
    s2: [
      { id: "gabriel-stage-access", question: "Ton badge de régie ouvre la scène à 21:16. Pourquoi ?", answer: "Je gérais les accès. Un journal de badge ne dit pas qui s'est déplacé.", traceId: "cec52086-74ac-38a0-8e84-9e5c16ac4d3b" },
      { id: "gabriel-lodge-fibres", question: "Des fibres sont retrouvées près de la loge 3 à 21:21. Qu'y faisais-tu ?", answer: "La loge était un point de passage. Cela ne dit pas ce que j'y faisais.", traceId: "33cf743e-05de-316e-ab0e-69aa8d7a7477" },
      { id: "gabriel-foyer-glass", question: "Un éclat de verre est retrouvé dans le foyer. Le reconnais-tu ?", answer: "Je ne sais pas qui a laissé cet éclat.", traceId: "236360a8-a0b3-3e6c-b18f-622d8384be71" },
      { id: "gabriel-foyer-trace", question: "Une trace relie le foyer au passage vers la scène. Comment l'expliques-tu ?", answer: "Je ne peux plus prétendre que je n'ai pas traversé le foyer.", traceId: "66da1fe1-5f4c-372c-b858-370531be54c3" },
    ],
    s3: [
      { id: "leonard-partition", question: "Victor menaçait de révéler une affaire de plagiat. Que dit la partition annotée ?", answer: "Le dossier évoque une mesure réécrite à l'encre fraîche. Vérifie la partition avant de tirer une conclusion.", clueId: "clue-2" },
      { id: "leonard-alibi", question: "Où te situais-tu entre 21:30 et 21:40 ?", answer: "Ta déclaration F4 te place dans les coulisses pendant ce créneau.", declarationId: "d6" },
      { id: "leonard-conflict", question: "Quel lien le dossier relève-t-il entre toi et Gabriel ?", answer: "Le dossier indique un conflit. Compare les déclarations, sans confondre tension et preuve.", clueId: "clue-2" },
    ],
    s4: [
      { id: "mina-hidden-passage", question: "Tu connais les passages dissimulés derrière la scène. Quelle trace faut-il examiner ?", answer: "La poussière de colophane porte des empreintes vers une porte condamnée.", clueId: "clue-3" },
      { id: "mina-overlapping-claims", question: "Tes déclarations te placent sur scène puis à la régie pendant un même créneau. Comment vérifier ?", answer: "Les deux déclarations se chevauchent de 21:50 à 22:00. Compare-les sur le tableau F4.", declarationIds: ["d3", "d4"] },
      { id: "mina-button", question: "Un bouton de nacre a été retrouvé près du rideau. Que peut-il apporter ?", answer: "C'est une pièce matérielle à relier aux autres indices, pas une conclusion à elle seule.", clueId: "clue-1" },
    ],
    s5: [
      { id: "thomas-coulisses", question: "Tu dis être resté au piano. Que révèle la trace dans les coulisses à 21:15 ?", answer: "J'étais au piano pendant presque toute la représentation.", traceId: "09701a17-4c67-30f3-98b4-6bb9095b4447" },
      { id: "thomas-foyer-access", question: "Un accès est enregistré dans le foyer à 21:16. Comment l'expliques-tu ?", answer: "Le registre donne un lieu et une heure. Il reste à vérifier si j'y suis passé.", traceId: "49475dcd-c775-3454-80e1-5b1984ccdb18" },
      { id: "thomas-foyer-glass", question: "Un éclat de verre est retrouvé près du foyer à 21:17. Le reconnais-tu ?", answer: "Un éclat ne dit pas qui l'a laissé ni pourquoi.", traceId: "cf085801-b767-3434-85ce-d73c13a5fd0b" },
      { id: "thomas-footprint", question: "Une empreinte traverse le foyer vers les coulisses. Que s'est-il passé ?", answer: "Je ne peux pas expliquer cette trace depuis le piano.", traceId: "4352eca8-3b58-3075-a27d-253a9311856e" },
      { id: "thomas-second-access", question: "Un second accès est confirmé dans le foyer à 21:19. Que caches-tu ?", answer: "Ne reliez pas chaque accès à ce qui s'est passé sur scène.", traceId: "e52b4cef-bf8a-3116-88d0-d91d5ea9dcda" },
    ],
  },
  solution: { suspectId: "s4", motive: "Protéger un secret", clueIds: ["clue-1", "clue-3"] },
};

function secondsSinceMidnight(time) {
  const [hours, minutes, seconds = 0] = time.split(":").map(Number);
  return hours * 3600 + minutes * 60 + seconds;
}

function shortestDemoRoute(fromId, toId) {
  if (fromId === toId) return { placeIds: [fromId], distanceMetres: 0 };

  const distances = new Map([[fromId, 0]]);
  const previous = new Map();
  const pending = new Set(investigation.rooms.map((room) => room.id));

  while (pending.size > 0) {
    let currentId = null;
    for (const placeId of pending) {
      if (distances.has(placeId) && (currentId === null || distances.get(placeId) < distances.get(currentId))) {
        currentId = placeId;
      }
    }
    if (currentId === null || currentId === toId) break;
    pending.delete(currentId);

    for (const edge of investigation.doorways) {
      const neighborId = edge.fromId === currentId
        ? edge.toId
        : edge.toId === currentId ? edge.fromId : null;
      if (!neighborId || !pending.has(neighborId)) continue;
      const distance = distances.get(currentId) + edge.distanceMetres;
      if (distance < (distances.get(neighborId) ?? Infinity)) {
        distances.set(neighborId, distance);
        previous.set(neighborId, currentId);
      }
    }
  }

  if (!distances.has(toId)) return null;
  const placeIds = [];
  for (let placeId = toId; placeId; placeId = previous.get(placeId)) {
    placeIds.unshift(placeId);
    if (placeId === fromId) break;
  }
  return { placeIds, distanceMetres: distances.get(toId) };
}

export function createDemoTrajectories() {
  const suspectsById = new Map(investigation.suspects.map((suspect) => [suspect.id, suspect]));
  const placesById = new Map(investigation.rooms.map((room) => [room.id, room]));
  const claimsBySuspect = new Map();

  for (const claim of investigation.declarations) {
    const claims = claimsBySuspect.get(claim.suspectId) ?? [];
    claims.push(claim);
    claimsBySuspect.set(claim.suspectId, claims);
  }

  // Même règle que TrajectoryAnalyzer côté serveur, pour que l'aperçu démo donne les mêmes verdicts.
  const start = (claim) => secondsSinceMidnight(claim.startTime);
  const end = (claim) => secondsSinceMidnight(claim.endTime);
  const byChronology = (left, right) =>
    start(left) - start(right) || end(left) - end(right) || left.id.localeCompare(right.id);
  const latestEnding = (candidates) => candidates.reduce((best, claim) =>
    best === null
      || end(claim) - end(best) > 0
      || (end(claim) === end(best) && (start(claim) - start(best) > 0
        || (start(claim) === start(best) && claim.id.localeCompare(best.id) > 0)))
      ? claim
      : best, null);

  const pairsFor = (claims) => {
    const pairs = [];
    claims.forEach((to, toIndex) => {
      const earlier = claims.slice(0, toIndex);
      const overlapping = earlier.filter((from) => start(from) < end(to) && start(to) < end(from));
      const conflicting = overlapping.filter((from) => from.placeId !== to.placeId);
      if (conflicting.length > 0) {
        conflicting.forEach((from) => pairs.push([from, to]));
        return;
      }
      const previous = overlapping.length > 0
        ? latestEnding(overlapping)
        : latestEnding(earlier.filter((from) => end(from) <= start(to)));
      if (previous) pairs.push([previous, to]);
    });
    return pairs;
  };

  return [...claimsBySuspect].sort(([left], [right]) => left.localeCompare(right)).flatMap(([suspectId, claims]) => {
    claims.sort(byChronology);
    const suspect = suspectsById.get(suspectId);
    return pairsFor(claims).map(([from, to]) => {
      const fromPlace = placesById.get(from.placeId);
      const toPlace = placesById.get(to.placeId);
      const route = shortestDemoRoute(from.placeId, to.placeId);
      const availableSeconds = secondsSinceMidnight(to.startTime) - secondsSinceMidnight(from.endTime);
      const minimumTravelSeconds = route ? route.distanceMetres / 1.4 : 0;
      return {
        suspectId,
        suspectName: suspect.name,
        fromDeclarationId: from.id,
        fromPlaceId: from.placeId,
        fromPlaceName: fromPlace.name,
        fromStartTime: from.startTime,
        fromEndTime: from.endTime,
        toDeclarationId: to.id,
        toPlaceId: to.placeId,
        toPlaceName: toPlace.name,
        toStartTime: to.startTime,
        toEndTime: to.endTime,
        routePlaceIds: route?.placeIds ?? [],
        routeFound: route !== null,
        distanceMetres: route ? route.distanceMetres : null,
        availableSeconds,
        minimumTravelSeconds: route ? route.distanceMetres / 1.4 : null,
        feasible: route !== null && (from.placeId === to.placeId || availableSeconds >= minimumTravelSeconds),
      };
    });
  });
}
