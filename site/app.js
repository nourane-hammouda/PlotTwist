const features = [
  "F1 · Récits",
  "F2 · Lieux",
  "F3 · Traces",
  "F4 · Verdict",
  "F5 · Secrets",
  "F6 · Trajectoires",
  "F7 · Interférences",
  "F8 · Confrontation",
];
const skills = [
  { name: "Idéation", level: "Haut", values: [15, 15, 28, 20, 10, 10, null, 45], cap: 30 },
  { name: "Conception", level: "Haut", values: [65, 25, 40, 35, 20, 25, null, 45], cap: 30 },
  { name: "Spécification", level: "Haut", values: [45, 30, 35, 40, 20, 30, null, 70], cap: 30 },
  { name: "Algorithmique", level: "Haut", values: [65, 15, 5, 50, 25, 20, null, 50], cap: 25 },
  { name: "Validation", level: "Haut", values: [80, 25, 20, 50, 25, 40, null, 35], cap: 25 },
  { name: "Code", level: "Bas", values: [95, 85, 90, 75, 70, 90, null, 90], cap: 90 },
  { name: "Tests", level: "Bas", values: [90, 65, 95, 60, 65, 80, null, 85], cap: 80 },
  { name: "CI/CD", level: "Bas", values: [0, 55, 0, 40, 0, 0, null, 20], cap: 60 },
  { name: "Rédaction", level: "Bas", values: [10, 55, 78, 50, 75, 70, null, 80], cap: 60 },
  { name: "Débogage", level: "Bas", values: [85, 75, 30, 60, 35, 85, null, 70], cap: 60 },
];

const featureDetails = [
  {
    code: "F1",
    name: "Récits",
    title: "Profils et récits déclarés",
    owner: "Nourane Hammouda",
    release: "v0.1.0 · release taguée",
    aiIndex: 0,
    diagram: "../doc/diagrams/f1-class-model.svg",
    diagramAlt: "Diagramme de classes F1 : profils, événements, service et persistance",
    introduction: "F1 structure les versions subjectives des suspects : qui déclare un événement, à quel moment, et quelles personnes y prennent part.",
    sections: [
      {
        label: "Données représentées",
        text: "Un profil contient le nom, le rôle et la biographie d’un suspect. Un récit porte un titre, une description, un instant, un type (lieu, activité, relation ou alibi), une personne déclarante et ses participants.",
      },
      {
        label: "Règles et graphe",
        text: "Chaque récit implique de 1 à 4 participants distincts, et la personne qui le déclare doit en faire partie. Le multigraphe relie les participants d’un même récit sans fusionner les liens provenant d’événements différents.",
      },
      {
        label: "Parcours d’enquête",
        text: "Le joueur consulte les profils et les récits associés à la graine #AF42. Ces déclarations forment la matière narrative à comparer aux lieux et aux preuves, sans confondre un témoignage avec un fait établi.",
      },
      {
        label: "API et vérification",
        text: "L’API permet de lire et créer des profils et événements, puis de consulter le résumé du graphe sous /api/v1/f1. Les contrôles portent notamment sur les participants, leur nombre et l’appartenance du déclarant au récit.",
      },
    ],
  },
  {
    code: "F2",
    name: "Lieux",
    title: "Plan des lieux et topologie",
    owner: "Chaïma Mabrouki",
    release: "v0.1.0 · release taguée",
    aiIndex: 1,
    diagram: "../doc/diagrams/f2-classes.svg",
    diagramAlt: "Diagramme de classes F2 : graphe spatial, ports et adaptateurs",
    introduction: "F2 décrit les espaces de l’enquête et les passages qui les relient afin que le joueur puisse explorer le bâtiment et situer les événements.",
    sections: [
      {
        label: "Données représentées",
        text: "Chaque pièce possède un identifiant, un nom, un étage et un type. Chaque passage est une arête non orientée, pondérée par sa distance en mètres.",
      },
      {
        label: "Règles et graphe",
        text: "Les identifiants de pièce sont uniques et les distances doivent être finies et strictement positives. Le graphe permet de retrouver les voisins directs et de vérifier que toutes les pièces sont reliées; les plus courts chemins relèvent d’une feature ultérieure.",
      },
      {
        label: "Parcours d’enquête",
        text: "Le joueur filtre les niveaux, sélectionne une pièce sur le plan, consulte son type et ses accès directs, puis peut suivre un passage vers une pièce voisine.",
      },
      {
        label: "API et vérification",
        text: "Les routes /api/v1/places exposent la liste, le détail d’une pièce avec ses voisines et la topologie complète (nœuds, passages et connexité). Les tests couvrent les distances, les voisins et la connexité du graphe.",
      },
    ],
  },
  {
    code: "F3",
    name: "Traces",
    title: "Traces matérielles horodatées",
    owner: "Ornela Mothu",
    release: "v0.1.0 · release taguée",
    aiIndex: 2,
    diagram: "../doc/diagrams/f3-classes.svg",
    diagramAlt: "Diagramme de classes F3 : traces, service et persistance",
    introduction: "F3 consigne les éléments matériels de l’enquête pour les confronter aux récits et aider le joueur à distinguer un indice d’une simple déclaration.",
    sections: [
      {
        label: "Données représentées",
        text: "Une trace enregistre un type, un horodatage, une source matérielle et le fait auquel elle est liée. Son emplacement est facultatif; chaque trace est rattachée à une graine d’enquête.",
      },
      {
        label: "Règles et traçabilité",
        text: "Le type, l’horodatage, la source et le fait lié sont obligatoires. Le lieu peut rester absent si l’indice n’a pas été localisé. La validation rejette les champs requis manquants ou vides.",
      },
      {
        label: "Parcours d’enquête",
        text: "Le joueur parcourt et recherche les traces, peut en consigner une nouvelle, puis ajoute les indices pertinents à son carnet. Les exemples incluent badge d’accès, verre brisé et trace physique.",
      },
      {
        label: "API et vérification",
        text: "GET et POST /api/v1/f3/traces lisent et enregistrent les traces pour une graine donnée. Les tests de service et d’API vérifient le contrat de création et de consultation.",
      },
    ],
  },
  {
    code: "F4",
    name: "Verdict",
    title: "Validation initiale d’incohérence",
    owner: "Zaineb BenMahmoud",
    release: "v0.1.0 · release taguée",
    aiIndex: 3,
    diagram: "../doc/diagrams/f4-classes.svg",
    diagramAlt: "Diagramme de classes F4 : détection des conflits et validation d’accusation",
    introduction: "F4 transforme deux déclarations incompatibles en une déduction que le joueur peut soumettre à vérification.",
    sections: [
      {
        label: "Données représentées",
        text: "Une déclaration associe un suspect à un lieu et à un intervalle horaire, et peut préciser que le suspect affirme être seul.",
      },
      {
        label: "Détection des conflits",
        text: "Le détecteur compare les intervalles qui se chevauchent. Il relève une ubiquité lorsqu’un suspect est déclaré dans deux lieux différents au même moment, ou une solitude contredite lorsqu’une autre personne est signalée au même lieu.",
      },
      {
        label: "Parcours du verdict",
        text: "Le joueur choisit deux déclarations en conflit et désigne celle du menteur. La validation vérifie que les déclarations sont incompatibles et que le menteur désigné correspond à la vérité terrain; elle renvoie un résultat correct ou incorrect.",
      },
      {
        label: "API et vérification",
        text: "L’API /api/v1/f4 expose les déclarations, les conflits détectés et la soumission d’une accusation. Les tests couvrent la détection des conflits et la comparaison avec la vérité terrain.",
      },
    ],
  },
  {
    code: "F5",
    name: "Secrets",
    title: "Motifs de mensonges et complots secondaires",
    owner: "Nourane Hammouda",
    release: "v0.2.0 · intégrée sur develop, tag à créer",
    aiIndex: 4,
    diagram: "../doc/diagrams/f5-classes.svg",
    diagramAlt: "Diagramme de classes F5 : génération, service, API et persistance",
    introduction: "F5 construit des chemins de co-participation entre suspects et les présente comme des complots secondaires, distincts de la résolution du meurtre.",
    report: "../doc/feature-f5.md",
    sections: [
      {
        label: "Données utilisées",
        text: "F5 réutilise les profils et événements de F1. Les participants d’un même événement relient les suspects dans un graphe non orienté.",
      },
      {
        label: "Algorithme",
        text: "Un parcours en largeur (BFS) cherche des chemins les plus courts entre les suspects sélectionnés. Le tri des voisins rend le résultat déterministe lorsqu’il existe plusieurs chemins équivalents.",
      },
      {
        label: "Résultat et parcours",
        text: "Les complots sont classés THEFT (vol) ou BLACKMAIL (chantage), puis affichés dans l’onglet Suspects & relations. Ils n’ajoutent ni suspects ni événements F1.",
      },
      {
        label: "API et limite métier",
        text: "GET /api/v1/f5/plots, GET /api/v1/f5/summary et POST /api/v1/f5/generate exposent les complots; les résultats sont persistés. Les motifs et textes sont prédéfinis : un chemin BFS ne prouve pas qu’un secret s’est réellement produit.",
      },
    ],
  },
  {
    code: "F6",
    name: "Trajectoires",
    title: "Trajectoires et cinématique",
    owner: "Chaïma Mabrouki",
    release: "v0.2.0 · intégrée sur develop, tag à créer",
    aiIndex: 5,
    diagram: "../doc/diagrams/f6-architecture.svg",
    diagramAlt: "Architecture F6 : analyse des déclarations et du graphe spatial",
    introduction: "F6 vérifie si un suspect avait assez de temps pour rejoindre un lieu depuis sa déclaration précédente.",
    report: "../doc/features/F6-trajectoires.md",
    sections: [
      {
        label: "Données utilisées",
        text: "F6 lit les déclarations F4 et le plan spatial F2. Elle ne modifie pas les alibis et n’ajoute pas de table.",
      },
      {
        label: "Algorithme",
        text: "Dijkstra calcule le plus court chemin entre les pièces. La distance est convertie en durée de marche avec une vitesse fixe de 1,4 m/s, puis comparée au temps disponible.",
      },
      {
        label: "Parcours joueur",
        text: "Dans l’onglet Chronologie, le joueur choisit un suspect et un trajet, répond Possible ou Impossible, puis découvre l’explication et le verdict.",
      },
      {
        label: "API et limites",
        text: "GET /api/v1/f6/trajectories fournit les trajets et mesures. La vitesse est fixe, les heures F4 n’ont pas de date et les créneaux traversant minuit ne sont pas pris en charge par F4.",
      },
    ],
  },
  {
    code: "F7",
    name: "Interférences",
    title: "Détection des interférences temporelles",
    owner: "Ornela Mothu",
    release: "v0.2.0 · intégrée sur develop, tag à créer",
    diagram: "../doc/diagrams/f7-interferences.svg",
    diagramAlt: "Flux F7 : alibis et traces comparés par les relations d’Allen",
    introduction: "F7 signale des incompatibilités possibles entre des alibis et des traces sans décider automatiquement qui ment.",
    report: "../doc/F7-specification.md",
    sections: [
      {
        label: "Relations temporelles",
        text: "Les intervalles sont comparés selon les 13 relations d’Allen. Un simple contact entre deux créneaux n’est pas considéré comme un chevauchement.",
      },
      {
        label: "Types signalés",
        text: "F7 détecte l’ubiquité d’un même suspect, une solitude contredite par un autre suspect et une solitude contredite par une trace située.",
      },
      {
        label: "Données réellement branchées",
        text: "F7 lit les événements F1 de type LOCATION ou ALIBI, à participant unique et avec lieu. Une fin absente vaut 15 minutes; les traces F3 sont élargies d’une tolérance d’une minute.",
      },
      {
        label: "API et interface",
        text: "GET /api/v1/f7/interferences?seed=... est affiché dans le carnet d’indices. Ces interférences sont des signaux à vérifier, pas une preuve de culpabilité.",
      },
    ],
  },
  {
    code: "F8",
    name: "Confrontation",
    title: "Mécanique de confrontation",
    owner: "Zaineb BenMahmoud",
    release: "v0.2.0 · intégrée sur develop, tag à créer",
    aiIndex: 7,
    diagram: "../doc/diagrams/f8-classes.svg",
    diagramAlt: "Diagramme de classes F8 : moteur de confrontation et adaptateurs",
    introduction: "F8 transforme une preuve présentée à un suspect en réaction, évolution du sang-froid et révélation possible d’un secret secondaire.",
    report: "../doc/feature-f8.md",
    sections: [
      {
        label: "Données et état",
        text: "F8 lit les déclarations F4, garde ses profils et traces en fixture, et récupère les secrets dans les complots F5. Un automate déterministe maintient cinq états par suspect.",
      },
      {
        label: "Règles de confrontation",
        text: "Une preuve est classée compatible, contradictoire, hors sujet, doublon ou terminale. Selon le résultat, le suspect perd ou regagne du sang-froid, change de version ou révèle progressivement un secret.",
      },
      {
        label: "Parcours joueur",
        text: "L’étape Confronter est intégrée à la vue de vérification avant l’accusation F4. Une réinitialisation reconstruit les états de confrontation.",
      },
      {
        label: "API et limites",
        text: "GET /api/v1/f8/suspects et /traces, POST /confrontations et /reset. L’état reste en mémoire, la narration F5 reste provisoire et Mina n’est pas confrontable dans ce périmètre. F8 ne désigne pas le meurtrier.",
      },
    ],
  },
];

const average = (values) => {
  const availableValues = values.filter(Number.isFinite);
  return availableValues.length
    ? availableValues.reduce((sum, value) => sum + value, 0) / availableValues.length
    : null;
};
const formatPercent = (value) => Number.isFinite(value)
  ? `${value.toLocaleString("fr-FR", {
    minimumFractionDigits: 1,
    maximumFractionDigits: 1,
  })} %`
  : "N/D";
function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

const skillAverages = skills.map((skill) => average(skill.values));
const overallAverage = average(skillAverages);
const featureAverages = features.map((_, index) =>
  average(skills.map((skill) => skill.values[index])),
);

document.querySelector("#overall-average").textContent = formatPercent(overallAverage);
document.querySelector("#feature-averages").innerHTML = featureAverages.map((value, index) => `
  <div class="feature-average">
    <span>${features[index]}</span>
    <strong>${formatPercent(value)}</strong>
    <small>moyenne estimée</small>
  </div>
`).join("");

document.querySelector("#ia-table-body").innerHTML = skills.map((skill, index) => {
  const mean = skillAverages[index];
  const capUse = mean === null ? 0 : Math.min(100, (mean / skill.cap) * 100);
  return `
    <tr>
      <td>${skill.name}</td>
      ${skill.values.map((value) => `<td>${Number.isFinite(value) ? `${value} %` : "N/D"}</td>`).join("")}
      <td class="average-cell">${formatPercent(mean)}</td>
      <td class="cap-cell">
        <div class="cap-meter">
          <span>${skill.cap} %</span>
          <span class="cap-track" aria-hidden="true"><span style="width:${capUse}%"></span></span>
        </div>
      </td>
    </tr>
  `;
}).join("");

function renderRadarChart(svg, values, chartTitle) {
  const namespace = "http://www.w3.org/2000/svg";
  const center = { x: 330, y: 272 };
  const radius = 174;
  const pointAt = (index, value, max = 100) => {
    const angle = -Math.PI / 2 + (index * 2 * Math.PI) / skills.length;
    const distance = radius * (value / max);
    return {
      x: center.x + Math.cos(angle) * distance,
      y: center.y + Math.sin(angle) * distance,
    };
  };
  const add = (name, attributes, parent = svg) => {
    const element = document.createElementNS(namespace, name);
    for (const [key, value] of Object.entries(attributes)) element.setAttribute(key, value);
    parent.append(element);
    return element;
  };

  svg.replaceChildren();
  const title = add("title", { id: `${svg.id}-title` });
  title.textContent = chartTitle;
  const description = add("desc", { id: `${svg.id}-description` });
  description.textContent = "Le polygone plein indique la part IA estimée; le contour pointillé indique le plafond de l’équipe.";
  svg.setAttribute("aria-labelledby", `${title.id} ${description.id}`);

  for (const tick of [20, 40, 60, 80, 100]) {
    const points = skills.map((_, index) => {
      const point = pointAt(index, tick);
      return `${point.x},${point.y}`;
    }).join(" ");
    add("polygon", { points, class: "radar-ring" });
    const label = add("text", { x: center.x + 5, y: center.y - (radius * tick) / 100 + 4, class: "radar-tick" });
    label.textContent = `${tick}`;
  }

  skills.forEach((skill, index) => {
    const outer = pointAt(index, 100);
    const labelPoint = pointAt(index, 128);
    add("line", { x1: center.x, y1: center.y, x2: outer.x, y2: outer.y, class: "radar-axis" });
    const label = add("text", {
      x: labelPoint.x,
      y: labelPoint.y,
      class: "radar-label",
      "text-anchor": labelPoint.x < center.x - 12 ? "end" : labelPoint.x > center.x + 12 ? "start" : "middle",
    });
    label.textContent = skill.name;
  });

  const capPoints = skills.map((skill, index) => {
    const point = pointAt(index, skill.cap);
    return `${point.x},${point.y}`;
  }).join(" ");
  add("polygon", { points: capPoints, class: "radar-cap" });

  const averagePoints = values.map((value, index) => {
    const point = pointAt(index, value);
    return `${point.x},${point.y}`;
  }).join(" ");
  add("polygon", { points: averagePoints, class: "radar-average" });
  values.forEach((value, index) => {
    const point = pointAt(index, value);
    add("circle", { cx: point.x, cy: point.y, r: 4, class: "radar-point" });
  });
}

function renderFeatureDetail(index) {
  const feature = featureDetails[index];
  if (!feature) throw new RangeError(`Aucune feature ne correspond à l’index ${index}.`);
  const hasAiEstimate = Number.isInteger(feature.aiIndex);
  const featureAverage = hasAiEstimate ? featureAverages[feature.aiIndex] : null;

  const panel = document.querySelector("#feature-detail");
  panel.innerHTML = `
    <div class="feature-detail-header">
      <div>
        <span class="feature-detail-kicker">${feature.code} · ${escapeHtml(feature.name.toLocaleUpperCase("fr"))} / DÉTAIL DE LA FEATURE</span>
        <h3 id="feature-detail-title" tabindex="-1">${escapeHtml(feature.title)}</h3>
        <p>${escapeHtml(feature.introduction)}</p>
        ${feature.report ? `<a class="feature-report-link" href="${escapeHtml(feature.report)}">Lire la fiche technique complète ↗</a>` : ""}
      </div>
      <button class="feature-detail-close" type="button" data-action="close-feature-detail" aria-label="Fermer le détail de ${feature.code}">Fermer <span aria-hidden="true">×</span></button>
    </div>
    <div class="feature-detail-meta">
      <span><small>RESPONSABLE</small><strong>${escapeHtml(feature.owner)}</strong></span>
      <span><small>ÉTAT</small><strong>${escapeHtml(feature.release)}</strong></span>
      ${hasAiEstimate ? `<span><small>PART IA MOYENNE</small><strong>${formatPercent(featureAverage)}</strong></span>` : ""}
    </div>
    <div class="feature-detail-layout${hasAiEstimate ? "" : " feature-detail-layout-no-ai"}">
      <div class="feature-detail-sections">
        ${feature.sections.map((section) => `
          <article class="feature-detail-block">
            <h4>${escapeHtml(section.label)}</h4>
            <p>${escapeHtml(section.text)}</p>
          </article>
        `).join("")}
      </div>
      ${hasAiEstimate ? `<aside class="feature-detail-ai" aria-labelledby="feature-ai-title">
        <div class="feature-ai-heading">
          <div><span>TRANSPARENCE / ${feature.code}</span><h4 id="feature-ai-title">Contribution de l’IA</h4></div>
          <strong>${formatPercent(featureAverage)}</strong>
        </div>
        <p class="feature-ai-note">Estimation déclarée par compétence dans le rapport de la feature, comparée au plafond commun de l’équipe.</p>
        <svg id="feature-radar-chart" viewBox="0 0 760 560" role="img"></svg>
        <div class="chart-legend feature-ai-detail-legend"><span><i class="legend-average"></i>Part IA estimée</span><span><i class="legend-cap"></i>Plafond équipe</span></div>
        <ul class="feature-ai-values">
          ${skills.map((skill, skillIndex) => {
            const value = skill.values[feature.aiIndex];
            const exceedsCap = value > skill.cap;
            return `<li class="${exceedsCap ? "is-over-cap" : ""}">
              <span>${escapeHtml(skill.name)}</span><strong>${value} %</strong>
              <small>Plafond ${skill.cap} %${exceedsCap ? " · au-dessus" : ""}</small>
            </li>`;
          }).join("")}
        </ul>
      </aside>` : ""}
    </div>
    ${feature.diagram ? `<figure class="feature-detail-diagram">
      <img src="${escapeHtml(feature.diagram)}" alt="${escapeHtml(feature.diagramAlt)}" loading="lazy" />
      <figcaption>${escapeHtml(feature.diagramAlt)}</figcaption>
    </figure>` : ""}`;
  panel.hidden = false;

  document.querySelectorAll(".feature-card[data-feature-index]").forEach((card) => {
    const selected = Number(card.dataset.featureIndex) === index;
    card.classList.toggle("is-selected", selected);
    card.querySelector(".feature-card-action").setAttribute("aria-expanded", String(selected));
  });

  if (hasAiEstimate) {
    const featureValues = skills.map((skill) => skill.values[feature.aiIndex]);
    renderRadarChart(
      panel.querySelector("#feature-radar-chart"),
      featureValues,
      `${feature.code} ${feature.name} : contribution IA estimée par compétence`,
    );
  }
  const behavior = window.matchMedia("(prefers-reduced-motion: reduce)").matches ? "auto" : "smooth";
  panel.scrollIntoView({ behavior, block: "start" });
  panel.querySelector("#feature-detail-title").focus({ preventScroll: true });
}

function closeFeatureDetail() {
  const panel = document.querySelector("#feature-detail");
  const selectedAction = document.querySelector(".feature-card.is-selected .feature-card-action");
  panel.hidden = true;
  panel.replaceChildren();
  document.querySelectorAll(".feature-card[data-feature-index]").forEach((card) => {
    card.classList.remove("is-selected");
    card.querySelector(".feature-card-action").setAttribute("aria-expanded", "false");
  });
  selectedAction?.focus({ preventScroll: true });
}

document.querySelectorAll(".feature-card[data-feature-index]").forEach((card) => {
  card.addEventListener("click", () => renderFeatureDetail(Number(card.dataset.featureIndex)));
});

document.querySelector("#feature-detail").addEventListener("click", (event) => {
  if (event.target.closest("[data-action='close-feature-detail']")) closeFeatureDetail();
});

renderRadarChart(
  document.querySelector("#ia-chart"),
  skillAverages,
  "Moyenne des sept estimations disponibles : part IA estimée par compétence",
);
