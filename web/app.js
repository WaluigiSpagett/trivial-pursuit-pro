(() => {
  "use strict";

  const CATEGORIES = [
    { id: "geography", name: "Geography", short: "GEO", color: "#1d63dc", dark: "#1448a5", lightInk: false },
    { id: "entertainment", name: "TV Shows & Movies", short: "TV", color: "#d63585", dark: "#a62164", lightInk: false },
    { id: "history", name: "History", short: "HIS", color: "#d99b08", dark: "#8c6100", lightInk: true },
    { id: "arts", name: "Art & Literature", short: "ART", color: "#8d4b22", dark: "#683415", lightInk: false },
    { id: "science", name: "Science & Nature", short: "SCI", color: "#178241", dark: "#0f5f2e", lightInk: false },
    { id: "sports", name: "Sports & Leisure", short: "SPO", color: "#e05a14", dark: "#b24209", lightInk: false },
  ];

  const CATEGORY_MAP = Object.fromEntries(CATEGORIES.map((c) => [c.id, c]));
  const STORAGE_SEEN_KEY = "tp_modern_seen_v1";
  const STORAGE_PLAYERS_KEY = "tp_modern_players_v1";

  const ALL_QUESTIONS = Array.isArray(window.TRIVIAL_QUESTIONS) ? window.TRIVIAL_QUESTIONS : [];

  const state = {
    mode: "single", // "single" | "fullcard"
    era: "all", // "all" | "modern" | "classic"
    difficulty: "all", // "all" | "fiendish"
    seenIds: loadSeenSet(),
    activeCategory: null,
    currentQuestion: null,
    isFlipped: false,
    drawnCount: 0,
    fullCardCounter: 0,
    fullCardItems: [],
    fullCardFlipped: false,
    players: loadPlayers(),
  };

  // DOM references
  const els = {
    modeSingleBtn: document.getElementById("modeSingleBtn"),
    modeCardBtn: document.getElementById("modeCardBtn"),
    trackerToggleBtn: document.getElementById("trackerToggleBtn"),
    resetDeckBtn: document.getElementById("resetDeckBtn"),
    randomCategoryBtn: document.getElementById("randomCategoryBtn"),
    deckStatsLabel: document.getElementById("deckStatsLabel"),
    wedgeDrawer: document.getElementById("wedgeDrawer"),
    addPlayerForm: document.getElementById("addPlayerForm"),
    playerNameInput: document.getElementById("playerNameInput"),
    playersGrid: document.getElementById("playersGrid"),
    categoryPicker: document.getElementById("categoryPicker"),
    singleStage: document.getElementById("singleStage"),
    singleCard: document.getElementById("singleCard"),
    frontBand: document.getElementById("frontBand"),
    backBand: document.getElementById("backBand"),
    frontCategoryName: document.getElementById("frontCategoryName"),
    backCategoryName: document.getElementById("backCategoryName"),
    frontBadges: document.getElementById("frontBadges"),
    emptyPrompt: document.getElementById("emptyPrompt"),
    questionView: document.getElementById("questionView"),
    questionNumberTag: document.getElementById("questionNumberTag"),
    questionSourceTag: document.getElementById("questionSourceTag"),
    questionText: document.getElementById("questionText"),
    answerText: document.getElementById("answerText"),
    detailText: document.getElementById("detailText"),
    backQuestionRecap: document.getElementById("backQuestionRecap"),
    flipToAnswerBtn: document.getElementById("flipToAnswerBtn"),
    flipToQuestionBtn: document.getElementById("flipToQuestionBtn"),
    nextSameCategoryBtn: document.getElementById("nextSameCategoryBtn"),
    nextSameLabel: document.getElementById("nextSameLabel"),
    fullCardStage: document.getElementById("fullCardStage"),
    fullCardNumber: document.getElementById("fullCardNumber"),
    flipFullCardBtn: document.getElementById("flipFullCardBtn"),
    flipFullCardLabel: document.getElementById("flipFullCardLabel"),
    drawNewFullCardBtn: document.getElementById("drawNewFullCardBtn"),
    fullCardInner: document.getElementById("fullCardInner"),
    fullCardFrontList: document.getElementById("fullCardFrontList"),
    fullCardBackList: document.getElementById("fullCardBackList"),
    toast: document.getElementById("toast"),
  };

  let toastTimer = null;

  function loadSeenSet() {
    try {
      const raw = localStorage.getItem(STORAGE_SEEN_KEY);
      if (!raw) return new Set();
      const parsed = JSON.parse(raw);
      return new Set(Array.isArray(parsed) ? parsed : []);
    } catch {
      return new Set();
    }
  }

  function saveSeenSet() {
    try {
      localStorage.setItem(STORAGE_SEEN_KEY, JSON.stringify([...state.seenIds]));
    } catch {
      // ignore storage quota errors
    }
  }

  function loadPlayers() {
    try {
      const raw = localStorage.getItem(STORAGE_PLAYERS_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (Array.isArray(parsed) && parsed.length > 0) return parsed;
      }
    } catch {
      // ignore
    }
    return [
      { id: "p1", name: "Player 1", wedges: [] },
      { id: "p2", name: "Player 2", wedges: [] },
    ];
  }

  function savePlayers() {
    try {
      localStorage.setItem(STORAGE_PLAYERS_KEY, JSON.stringify(state.players));
    } catch {
      // ignore
    }
  }

  function showToast(message) {
    els.toast.textContent = message;
    els.toast.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      els.toast.classList.add("hidden");
    }, 2600);
  }

  function matchesFilters(q) {
    if (state.era !== "all" && q.era !== state.era) return false;
    if (state.difficulty === "fiendish" && q.difficulty !== "fiendish") return false;
    return true;
  }

  function getFilteredQuestions(categoryId = null) {
    return ALL_QUESTIONS.filter((q) => {
      if (categoryId && q.category !== categoryId) return false;
      return matchesFilters(q);
    });
  }

  function getUnseenQuestions(categoryId = null) {
    return getFilteredQuestions(categoryId).filter((q) => !state.seenIds.has(q.id));
  }

  function pickRandomItem(list) {
    return list[Math.floor(Math.random() * list.length)];
  }

  function applyCategoryTheme(categoryId) {
    const meta = CATEGORY_MAP[categoryId];
    if (!meta) return;
    document.documentElement.style.setProperty("--active-accent", meta.color);
    document.documentElement.style.setProperty("--active-accent-dark", meta.dark);

    els.frontBand.classList.toggle("light-ink", meta.lightInk);
    els.backBand.classList.toggle("light-ink", meta.lightInk);
    els.nextSameCategoryBtn.classList.toggle("light-ink", meta.lightInk);
  }

  function updateCategoryCountsAndStats() {
    let totalMatching = 0;
    let totalUnseen = 0;

    CATEGORIES.forEach((cat) => {
      const matching = getFilteredQuestions(cat.id);
      const unseen = matching.filter((q) => !state.seenIds.has(q.id));
      totalMatching += matching.length;
      totalUnseen += unseen.length;

      const countEl = document.querySelector(`[data-count="${cat.id}"]`);
      const btnEl = document.querySelector(`.cat-btn[data-category="${cat.id}"]`);
      if (countEl) {
        countEl.textContent =
          matching.length === 0
            ? "0 in filter"
            : `${unseen.length} / ${matching.length} left`;
      }
      if (btnEl) {
        btnEl.classList.toggle("exhausted", unseen.length === 0);
        btnEl.classList.toggle("selected", state.activeCategory === cat.id);
      }
    });

    els.deckStatsLabel.textContent = `${totalUnseen} / ${totalMatching} unseen`;
  }

  function drawQuestionForCategory(categoryId) {
    const meta = CATEGORY_MAP[categoryId];
    if (!meta) return;

    const matching = getFilteredQuestions(categoryId);
    if (matching.length === 0) {
      showToast(`No ${meta.name} questions match the current filter.`);
      return;
    }

    let pool = matching.filter((q) => !state.seenIds.has(q.id));
    if (pool.length === 0) {
      // Automatically recycle only this category so game night never stalls
      matching.forEach((q) => state.seenIds.delete(q.id));
      saveSeenSet();
      pool = matching;
      showToast(`All ${meta.name} cards seen — reshuffled ${meta.name} deck!`);
    }

    const picked = pickRandomItem(pool);
    state.activeCategory = categoryId;
    state.currentQuestion = picked;
    state.seenIds.add(picked.id);
    state.drawnCount += 1;
    state.isFlipped = false;
    saveSeenSet();

    renderSingleCard();
    updateCategoryCountsAndStats();
  }

  function renderSingleCard() {
    const q = state.currentQuestion;
    if (!q) {
      els.emptyPrompt.classList.remove("hidden");
      els.questionView.classList.add("hidden");
      els.flipToAnswerBtn.disabled = true;
      els.singleCard.classList.remove("is-flipped");
      return;
    }

    const meta = CATEGORY_MAP[q.category];
    applyCategoryTheme(q.category);

    // Reset flip state and trigger crisp deal animation
    els.singleCard.classList.remove("is-flipped", "is-dealing");
    void els.singleCard.offsetWidth;
    els.singleCard.classList.add("is-dealing");

    els.emptyPrompt.classList.add("hidden");
    els.questionView.classList.remove("hidden");
    els.flipToAnswerBtn.disabled = false;

    els.frontCategoryName.textContent = meta.name;
    els.backCategoryName.textContent = `${meta.name} — Answer`;

    els.frontBadges.innerHTML = "";
    const eraBadge = document.createElement("span");
    eraBadge.className = "badge-pill";
    eraBadge.textContent = q.era === "modern" ? "Updated" : "Classic";
    els.frontBadges.appendChild(eraBadge);

    const diffBadge = document.createElement("span");
    diffBadge.className = `badge-pill ${q.difficulty === "fiendish" ? "fiendish" : ""}`;
    diffBadge.textContent = q.difficulty === "fiendish" ? "Fiendish" : "Quiz Pro";
    els.frontBadges.appendChild(diffBadge);

    els.questionNumberTag.textContent = `${q.id.toUpperCase()} · Draw #${state.drawnCount}`;
    els.questionSourceTag.textContent = `Source: ${q.source}`;
    els.questionText.textContent = q.question;

    els.answerText.textContent = q.answer;
    els.detailText.textContent = q.detail;
    els.backQuestionRecap.textContent = q.question;
    els.nextSameLabel.textContent = `Next ${meta.name}`;
  }

  function setSingleFlipped(flipped) {
    if (!state.currentQuestion) return;
    state.isFlipped = flipped;
    els.singleCard.classList.toggle("is-flipped", flipped);
  }

  function toggleSingleFlip() {
    if (!state.currentQuestion) return;
    setSingleFlipped(!state.isFlipped);
  }

  /* ---------- Full 6-Category Card Mode ---------- */
  function drawFullSixCard() {
    const items = [];
    let recycledAny = false;

    for (const cat of CATEGORIES) {
      const matching = getFilteredQuestions(cat.id);
      if (matching.length === 0) {
        items.push({ cat, q: null });
        continue;
      }
      let pool = matching.filter((q) => !state.seenIds.has(q.id));
      if (pool.length === 0) {
        matching.forEach((q) => state.seenIds.delete(q.id));
        pool = matching;
        recycledAny = true;
      }
      const picked = pickRandomItem(pool);
      state.seenIds.add(picked.id);
      items.push({ cat, q: picked });
    }

    saveSeenSet();
    state.fullCardCounter += 1;
    state.fullCardItems = items;
    state.fullCardFlipped = false;

    if (recycledAny) {
      showToast("Reshuffled completed category deck(s) for this card.");
    }

    renderFullCard();
    updateCategoryCountsAndStats();
  }

  function renderFullCard() {
    els.fullCardNumber.textContent = `Physical Deck Card #${state.fullCardCounter}`;
    els.fullCardInner.classList.toggle("is-flipped", state.fullCardFlipped);
    els.flipFullCardLabel.textContent = state.fullCardFlipped
      ? "Flip Back to Questions"
      : "Flip Card for Answers";

    els.fullCardFrontList.innerHTML = "";
    els.fullCardBackList.innerHTML = "";

    state.fullCardItems.forEach(({ cat, q }) => {
      const frontRow = document.createElement("div");
      frontRow.className = "fullcard-row";
      frontRow.innerHTML = `
        <div class="row-badge cat-${cat.id}">${cat.short}</div>
        <div class="row-content">
          <div class="row-header">
            <span class="row-cat-title">${cat.name}</span>
            <span class="row-source">${q ? escapeHtml(q.source) : "No match in filter"}</span>
          </div>
          <p class="row-q-text">${q ? escapeHtml(q.question) : "No question matches the active filters."}</p>
        </div>
      `;
      els.fullCardFrontList.appendChild(frontRow);

      const backRow = document.createElement("div");
      backRow.className = "fullcard-row";
      backRow.innerHTML = `
        <div class="row-badge cat-${cat.id}">${cat.short}</div>
        <div class="row-content">
          <div class="row-header">
            <span class="row-cat-title">${cat.name}</span>
            <span class="row-source">${q ? (q.difficulty === "fiendish" ? "Fiendish" : "Quiz Pro") : ""}</span>
          </div>
          <p class="row-a-text">${q ? escapeHtml(q.answer) : "—"}</p>
          ${q ? `<p class="row-detail">${escapeHtml(q.detail)}</p>` : ""}
        </div>
      `;
      els.fullCardBackList.appendChild(backRow);
    });
  }

  function escapeHtml(str) {
    return String(str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  /* ---------- Mode Switching ---------- */
  function setMode(mode) {
    state.mode = mode;
    const isSingle = mode === "single";

    els.modeSingleBtn.classList.toggle("active", isSingle);
    els.modeCardBtn.classList.toggle("active", !isSingle);
    els.categoryPicker.classList.toggle("hidden", !isSingle);
    els.singleStage.classList.toggle("hidden", !isSingle);
    els.fullCardStage.classList.toggle("hidden", isSingle);
    els.randomCategoryBtn.classList.toggle("hidden", !isSingle);

    if (!isSingle && state.fullCardItems.length === 0) {
      drawFullSixCard();
    }
  }

  /* ---------- Wedge Tracker ---------- */
  function renderPlayers() {
    els.playersGrid.innerHTML = "";
    state.players.forEach((player) => {
      const card = document.createElement("div");
      const earnedSet = new Set(player.wedges);
      card.className = `player-card ${earnedSet.size === 6 ? "winner" : ""}`;

      const headerRow = document.createElement("div");
      headerRow.className = "player-row";
      headerRow.innerHTML = `
        <span class="player-name">${escapeHtml(player.name)}</span>
        <span class="player-score">${earnedSet.size}/6 ${earnedSet.size === 6 ? "★" : ""}</span>
      `;

      const removeBtn = document.createElement("button");
      removeBtn.type = "button";
      removeBtn.className = "remove-player-btn";
      removeBtn.title = "Remove player";
      removeBtn.textContent = "✕";
      removeBtn.addEventListener("click", () => {
        state.players = state.players.filter((p) => p.id !== player.id);
        savePlayers();
        renderPlayers();
      });
      headerRow.appendChild(removeBtn);

      const wedgesRow = document.createElement("div");
      wedgesRow.className = "wedge-pills";
      CATEGORIES.forEach((cat) => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = `wedge-toggle ${earnedSet.has(cat.id) ? "earned" : ""}`;
        btn.dataset.cat = cat.id;
        btn.title = `${cat.name} wedge`;
        btn.setAttribute("aria-label", `Toggle ${cat.name} wedge for ${player.name}`);
        btn.setAttribute("aria-pressed", earnedSet.has(cat.id) ? "true" : "false");
        btn.addEventListener("click", () => {
          if (earnedSet.has(cat.id)) {
            player.wedges = player.wedges.filter((w) => w !== cat.id);
          } else {
            player.wedges = [...player.wedges, cat.id];
            if (player.wedges.length === 6) {
              showToast(`${player.name} completed all 6 wedges!`);
            }
          }
          savePlayers();
          renderPlayers();
        });
        wedgesRow.appendChild(btn);
      });

      card.appendChild(headerRow);
      card.appendChild(wedgesRow);
      els.playersGrid.appendChild(card);
    });
  }

  /* ---------- Event Listeners ---------- */
  els.categoryPicker.addEventListener("click", (e) => {
    const btn = e.target.closest(".cat-btn");
    if (!btn) return;
    drawQuestionForCategory(btn.dataset.category);
  });

  els.flipToAnswerBtn.addEventListener("click", () => setSingleFlipped(true));
  els.flipToQuestionBtn.addEventListener("click", () => setSingleFlipped(false));

  els.nextSameCategoryBtn.addEventListener("click", () => {
    if (state.activeCategory) {
      drawQuestionForCategory(state.activeCategory);
    }
  });

  els.randomCategoryBtn.addEventListener("click", () => {
    const available = CATEGORIES.filter((c) => getUnseenQuestions(c.id).length > 0);
    const pool = available.length > 0 ? available : CATEGORIES;
    const picked = pickRandomItem(pool);
    drawQuestionForCategory(picked.id);
  });

  els.modeSingleBtn.addEventListener("click", () => setMode("single"));
  els.modeCardBtn.addEventListener("click", () => setMode("fullcard"));

  els.flipFullCardBtn.addEventListener("click", () => {
    state.fullCardFlipped = !state.fullCardFlipped;
    els.fullCardInner.classList.toggle("is-flipped", state.fullCardFlipped);
    els.flipFullCardLabel.textContent = state.fullCardFlipped
      ? "Flip Back to Questions"
      : "Flip Card for Answers";
  });

  els.drawNewFullCardBtn.addEventListener("click", drawFullSixCard);

  els.trackerToggleBtn.addEventListener("click", () => {
    const willShow = els.wedgeDrawer.classList.contains("hidden");
    els.wedgeDrawer.classList.toggle("hidden", !willShow);
    els.trackerToggleBtn.classList.toggle("active", willShow);
    els.trackerToggleBtn.setAttribute("aria-expanded", String(willShow));
  });

  els.addPlayerForm.addEventListener("submit", (e) => {
    e.preventDefault();
    const name = els.playerNameInput.value.trim();
    if (!name) return;
    state.players.push({
      id: `p_${Date.now()}`,
      name,
      wedges: [],
    });
    els.playerNameInput.value = "";
    savePlayers();
    renderPlayers();
  });

  els.resetDeckBtn.addEventListener("click", () => {
    state.seenIds.clear();
    saveSeenSet();
    updateCategoryCountsAndStats();
    showToast(`Deck reset — all ${ALL_QUESTIONS.length} questions ready to draw!`);
  });

  // Era & Difficulty filter pills
  document.querySelectorAll(".filter-pill[data-era]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.era = btn.dataset.era;
      document
        .querySelectorAll(".filter-pill[data-era]")
        .forEach((b) => b.classList.toggle("active", b === btn));
      updateCategoryCountsAndStats();
      if (state.mode === "fullcard") {
        drawFullSixCard();
      }
    });
  });

  document.querySelectorAll(".filter-pill[data-difficulty]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.difficulty = btn.dataset.difficulty;
      document
        .querySelectorAll(".filter-pill[data-difficulty]")
        .forEach((b) => b.classList.toggle("active", b === btn));
      updateCategoryCountsAndStats();
      if (state.mode === "fullcard") {
        drawFullSixCard();
      }
    });
  });

  // Keyboard shortcuts
  document.addEventListener("keydown", (e) => {
    if (e.target && (e.target.tagName === "INPUT" || e.target.tagName === "TEXTAREA")) {
      return;
    }

    if (state.mode === "single") {
      if (e.key >= "1" && e.key <= "6") {
        const idx = Number(e.key) - 1;
        drawQuestionForCategory(CATEGORIES[idx].id);
      } else if (e.code === "Space" && state.currentQuestion) {
        e.preventDefault();
        toggleSingleFlip();
      } else if ((e.key === "n" || e.key === "N") && state.activeCategory) {
        drawQuestionForCategory(state.activeCategory);
      } else if (e.key === "r" || e.key === "R") {
        els.randomCategoryBtn.click();
      }
    } else if (state.mode === "fullcard") {
      if (e.code === "Space") {
        e.preventDefault();
        els.flipFullCardBtn.click();
      } else if (e.key === "n" || e.key === "N") {
        drawFullSixCard();
      }
    }
  });

  // Initialise
  updateCategoryCountsAndStats();
  renderPlayers();
})();
