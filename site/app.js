const features = ["Récits", "Lieux", "Traces", "Verdict"];
const skills = [
  { name: "Idéation", level: "Haut", values: [15, 15, 28, 20], cap: 30 },
  { name: "Conception", level: "Haut", values: [65, 25, 40, 35], cap: 30 },
  { name: "Spécification", level: "Haut", values: [45, 30, 35, 40], cap: 30 },
  { name: "Algorithmique", level: "Haut", values: [65, 15, 5, 50], cap: 25 },
  { name: "Validation", level: "Haut", values: [80, 25, 20, 50], cap: 25 },
  { name: "Code", level: "Bas", values: [95, 85, 90, 75], cap: 90 },
  { name: "Tests", level: "Bas", values: [90, 65, 95, 60], cap: 80 },
  { name: "CI/CD", level: "Bas", values: [0, 55, 0, 40], cap: 60 },
  { name: "Rédaction", level: "Bas", values: [10, 55, 78, 50], cap: 60 },
  { name: "Débogage", level: "Bas", values: [85, 75, 30, 60], cap: 60 },
];

const featureDetails = [
  {
    code: "F1",
    name: "Récits",
    title: "Profils et récits déclarés",
    owner: "Nourane Hammouda",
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
];

const average = (values) => values.reduce((sum, value) => sum + value, 0) / values.length;
const formatPercent = (value) => `${value.toLocaleString("fr-FR", {
  minimumFractionDigits: 1,
  maximumFractionDigits: 1,
})} %`;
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
  const capUse = Math.min(100, (mean / skill.cap) * 100);
  return `
    <tr>
      <td>${skill.name}</td>
      ${skill.values.map((value) => `<td>${value} %</td>`).join("")}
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

  const panel = document.querySelector("#feature-detail");
  panel.innerHTML = `
    <div class="feature-detail-header">
      <div>
        <span class="feature-detail-kicker">${feature.code} · ${escapeHtml(feature.name.toLocaleUpperCase("fr"))} / DÉTAIL DE LA FEATURE</span>
        <h3 id="feature-detail-title" tabindex="-1">${escapeHtml(feature.title)}</h3>
        <p>${escapeHtml(feature.introduction)}</p>
      </div>
      <button class="feature-detail-close" type="button" data-action="close-feature-detail" aria-label="Fermer le détail de ${feature.code}">Fermer <span aria-hidden="true">×</span></button>
    </div>
    <div class="feature-detail-meta">
      <span><small>RESPONSABLE</small><strong>${escapeHtml(feature.owner)}</strong></span>
      <span><small>PART IA MOYENNE</small><strong>${formatPercent(featureAverages[index])}</strong></span>
    </div>
    <div class="feature-detail-layout">
      <div class="feature-detail-sections">
        ${feature.sections.map((section) => `
          <article class="feature-detail-block">
            <h4>${escapeHtml(section.label)}</h4>
            <p>${escapeHtml(section.text)}</p>
          </article>
        `).join("")}
      </div>
      <aside class="feature-detail-ai" aria-labelledby="feature-ai-title">
        <div class="feature-ai-heading">
          <div><span>TRANSPARENCE / ${feature.code}</span><h4 id="feature-ai-title">Contribution de l’IA</h4></div>
          <strong>${formatPercent(featureAverages[index])}</strong>
        </div>
        <p class="feature-ai-note">Estimation par compétence pour cette feature, comparée au plafond commun de l’équipe.</p>
        <svg id="feature-radar-chart" viewBox="0 0 760 560" role="img"></svg>
        <div class="chart-legend feature-ai-detail-legend"><span><i class="legend-average"></i>Part IA estimée</span><span><i class="legend-cap"></i>Plafond équipe</span></div>
        <ul class="feature-ai-values">
          ${skills.map((skill, skillIndex) => {
            const value = skill.values[index];
            const exceedsCap = value > skill.cap;
            return `<li class="${exceedsCap ? "is-over-cap" : ""}">
              <span>${escapeHtml(skill.name)}</span><strong>${value} %</strong>
              <small>Plafond ${skill.cap} %${exceedsCap ? " · au-dessus" : ""}</small>
            </li>`;
          }).join("")}
        </ul>
      </aside>
    </div>`;
  panel.hidden = false;

  document.querySelectorAll(".feature-card[data-feature-index]").forEach((card) => {
    const selected = Number(card.dataset.featureIndex) === index;
    card.classList.toggle("is-selected", selected);
    card.querySelector(".feature-card-action").setAttribute("aria-expanded", String(selected));
  });

  const featureValues = skills.map((skill) => skill.values[index]);
  renderRadarChart(
    panel.querySelector("#feature-radar-chart"),
    featureValues,
    `${feature.code} ${feature.name} : contribution IA estimée par compétence`,
  );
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
  "Moyenne des quatre features : part IA estimée par compétence",
);
