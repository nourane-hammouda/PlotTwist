import { investigation } from "./data.js?v=f4-interview-1";

const STORAGE_KEY = "plottwist.game-state";
const USE_MOCK = false;
const API_BASE_URL = new URLSearchParams(window.location.search).get("api") || "/api/v1";

const initialState = {
  sessionId: "demo-0241",
  seed: "#AF42",
  discoveredClues: ["clue-1"],
  selectedSuspect: "s1",
  selectedRoom: "r1",
  activeTab: "overview",
  activeRoomId: null,
  mapFloor: "all",
  interviewSuspect: "s2",
  interviewHistoryBySuspect: {},
  accusation: null,
  f4Accusation: null,
  f6Answers: {},
  planMode: "trajectory",
  lockedDoorPuzzleId: null,
  lockedDoorClosed: [],
  lockedDoorAnswer: [],
};

function readState() {
  const saved = localStorage.getItem(STORAGE_KEY);
  if (!saved) return initialState;
  try {
    const savedState = JSON.parse(saved);
    const storedState = { ...savedState };
    delete storedState.f4DiscoveriesBySeed;
    if (storedState.f4Accusation?.conflictType !== undefined) {
      storedState.f4Accusation = null;
    }
    return {
      ...initialState,
      ...storedState,
      seed: !storedState.seed
        || storedState.seed === "NIGHT-8842"
        || storedState.seed === "#B731"
        || storedState.seed.startsWith("#AUTO-")
          ? initialState.seed
          : storedState.seed,
    };
  } catch (error) {
    console.error("Impossible de lire la sauvegarde PlotTwist.", error);
    return initialState;
  }
}

let state = readState();
const listeners = new Set();

function setState(patch) {
  state = { ...state, ...patch };
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  listeners.forEach((listener) => listener(state));
  return state;
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      Accept: "application/json",
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });
  if (!response.ok) {
    const contentType = response.headers.get("Content-Type") ?? "";
    const body = contentType.includes("application/json") ? await response.text() : "";
    throw new Error(`Erreur API ${response.status}${body ? ` : ${body}` : ""}`);
  }
  if (response.status === 204) return null;
  return response.json();
}

export const api = {
  getState: () => state,
  subscribe(listener) {
    listeners.add(listener);
    return () => listeners.delete(listener);
  },
  update(patch) {
    return setState(patch);
  },
  get(path) {
    return request(path);
  },
  post(path, body) {
    return request(path, { method: "POST", body: JSON.stringify(body) });
  },
  async getF4Board() {
    if (USE_MOCK) {
      const suspectsById = new Map(investigation.suspects.map((suspect) => [suspect.id, suspect]));
      const placesById = new Map(investigation.rooms.map((place) => [place.id, place]));
      return {
        declarations: investigation.declarations.map((declaration) => ({
          ...declaration,
          suspectName: suspectsById.get(declaration.suspectId).name,
          placeName: placesById.get(declaration.placeId).name,
        })),
      };
    }

    const declarations = await request("/f4/declarations");
    return { declarations };
  },
  getF6Trajectories() {
    return request("/f6/trajectories");
  },
  async submitF4Accusation(accusation) {
    if (USE_MOCK) {
      const [firstId, secondId] = [
        accusation.firstDeclarationId,
        accusation.secondDeclarationId,
      ].sort();
      const key = `${firstId}|${secondId}|${accusation.designatedLiarDeclarationId}`;
      const correct = investigation.f4ExpectedAccusations[key];
      if (typeof correct !== "boolean") {
        throw new Error(`Aucune réponse de démonstration pour l'accusation ${key}.`);
      }
      return { correct };
    }

    const result = await request("/f4/accusations", {
      method: "POST",
      body: JSON.stringify(accusation),
    });
    if (!result || typeof result.correct !== "boolean") {
      throw new Error("La réponse du serveur doit contenir un verdict booléen.");
    }
    return result;
  },
  getF8Suspects() {
    return request("/f8/suspects");
  },
  getF8Traces() {
    return request("/f8/traces");
  },
  confrontF8(suspectId, traceId) {
    return request("/f8/confrontations", {
      method: "POST",
      body: JSON.stringify({ suspectId, traceId }),
    });
  },
  resetF8() {
    return request("/f8/reset", { method: "POST" });
  },
  listTraces(seed) {
    return request(`/f3/traces?seed=${encodeURIComponent(seed)}`);
  },
  createTrace(seed, trace) {
    return request(`/f3/traces?seed=${encodeURIComponent(seed)}`, {
      method: "POST",
      body: JSON.stringify(trace),
    });
  },
    listInterferences(seed) {
    return request(`/f7/interferences?seed=${encodeURIComponent(seed)}`);
  },
  async startSession(seed) {
    const session = await request("/sessions", {
      method: "POST",
      body: JSON.stringify({ seed }),
    });
    return setState({
      sessionId: session.sessionId,
      seed: session.seed,
      discoveredClues: [],
      accusation: null,
    });
  },
};
