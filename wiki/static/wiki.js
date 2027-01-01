// Search, filters and pickers. Every page reads fine without this file.
(() => {
  "use strict";
  const all = (selector, root = document) => [...root.querySelectorAll(selector)];
  const one = (selector, root = document) => root.querySelector(selector);
  document.documentElement.classList.add("js");

  const press = (buttons, chosen) =>
    buttons.forEach((button) => button.setAttribute("aria-pressed", String(button === chosen)));

  // ---- search over every page ----

  const plain = (text) => text.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
  const LIMIT = 8;

  /** Best matches first: titles that start with the words, then titles that hold them, then keywords. */
  const find = (query) => {
    const words = plain(query).split(/\s+/).filter(Boolean);
    if (!words.length) return null;
    const scored = [];
    (window.WIKI_INDEX || []).forEach(([title, kind, href, keywords], order) => {
      const name = plain(title);
      const text = `${name} ${plain(kind)} ${plain(keywords)}`;
      if (!words.every((word) => text.includes(word))) return;
      const whole = words.join(" ");
      let score = name === whole ? 0 : name.startsWith(whole) ? 1 : ` ${name}`.includes(` ${whole}`) ? 2 : name.includes(whole) ? 3 : 4;
      if (kind === "Recipe") score += 0.5;
      scored.push([score, order, title, kind, href]);
    });
    return scored.sort((a, b) => a[0] - b[0] || a[1] - b[1]).slice(0, LIMIT);
  };

  all("[data-search]").forEach((form) => {
    const input = one("input", form);
    const results = one(".search__results", form);
    const root = document.body.dataset.root;

    const show = () => {
      const hits = find(input.value);
      results.hidden = !hits;
      if (!hits) return;
      results.replaceChildren(...(hits.length ? hits.map(([, , title, kind, href]) => {
        const link = document.createElement("a");
        const note = document.createElement("span");
        link.href = root + href;
        link.textContent = title;
        note.textContent = kind;
        link.append(note);
        return link;
      }) : [Object.assign(document.createElement("p"), { textContent: "Nothing matches. Try a planet, creature or item name." })]));
    };

    input.addEventListener("input", show);
    input.addEventListener("focus", show);
    form.addEventListener("submit", (event) => {
      event.preventDefault();
      const first = one("a", results);
      if (first && !results.hidden) location.href = first.href;
    });
    form.addEventListener("keydown", (event) => {
      if (event.key === "Escape") {
        results.hidden = true;
        return;
      }
      if (event.key !== "ArrowDown" && event.key !== "ArrowUp") return;
      const stops = [input, ...all("a", results)];
      const next = stops[stops.indexOf(document.activeElement) + (event.key === "ArrowDown" ? 1 : -1)];
      if (next) {
        event.preventDefault();
        next.focus();
      }
    });
    results.addEventListener("click", () => { results.hidden = true; });
    document.addEventListener("click", (event) => { if (!form.contains(event.target)) results.hidden = true; });
    form.addEventListener("focusout", (event) => {
      if (event.relatedTarget && !form.contains(event.relatedTarget)) results.hidden = true;
    });
  });

  // ---- creature filters ----

  all("[data-filters]").forEach((box) => {
    box.hidden = false;
    const cards = all("[data-cards] > *");
    const count = one("[data-count]");
    const chosen = { world: "", temper: "" };
    box.addEventListener("click", (event) => {
      const button = event.target.closest("[data-filter]");
      if (!button) return;
      const { filter, value } = button.dataset;
      chosen[filter] = value;
      press(all(`[data-filter="${filter}"]`, box), button);
      cards.forEach((card) => {
        card.hidden = Object.entries(chosen).some(([key, want]) => want && card.dataset[key] !== want);
      });
      const shown = cards.filter((card) => !card.hidden).length;
      count.textContent = shown ? `Showing ${shown} of ${cards.length}` : "No creature fits both filters. Try another place or temper.";
    });
  });

  // ---- looks of a creature ----

  all("[data-viewer]").forEach((viewer) => {
    const pictures = all("img", viewer);
    const buttons = all("button", viewer);
    one(".chips", viewer).hidden = false;
    buttons.forEach((button, index) => button.addEventListener("click", () => {
      press(buttons, button);
      pictures.forEach((picture, i) => { picture.hidden = i !== index; });
    }));
  });

  // ---- console panels ----

  all("[data-console]").forEach((console) => {
    const buttons = all("[data-panel]", console);
    const panels = all("[data-panel-text]", console);
    all("[data-with-script]").forEach((note) => { note.hidden = false; });
    one(".console-panels", console).setAttribute("aria-live", "polite");
    const open = (index) => {
      press(buttons, buttons[index]);
      panels.forEach((panel, i) => { panel.hidden = i !== index; });
    };
    buttons.forEach((button, index) => button.addEventListener("click", () => open(index)));
    open(Number(console.dataset.start));
  });

  // ---- radiation against suit pieces ----

  all("[data-radiation]").forEach((section) => {
    const perPiece = Number(section.dataset.radiation);
    const buttons = all("button", section);
    one(".chips", section).hidden = false;
    buttons.forEach((button, pieces) => button.addEventListener("click", () => {
      press(buttons, button);
      all("[data-zone]", section).forEach((zone) => {
        const exposure = Math.max(0, Number(zone.dataset.zone) - perPiece * pieces);
        one("strong", zone).textContent = exposure < 0.001 ? "Safe" : `Lose ${Math.round(exposure * 150) / 10} hearts a minute`;
        one(".bar__track span", zone).style.width = `${Math.round(exposure * 100)}%`;
      });
    }));
  });

  // ---- recipe finder ----

  all("[data-finder]").forEach((box) => {
    box.hidden = false;
    const input = one("input", box);
    const count = one("[data-count]", box);
    const cards = all("[data-recipes] .recipe").map((card) => [card, plain(card.textContent)]);
    input.addEventListener("input", () => {
      const words = plain(input.value).split(/\s+/).filter(Boolean);
      let shown = 0;
      cards.forEach(([card, text]) => {
        card.hidden = !words.every((word) => text.includes(word));
        if (!card.hidden) shown += 1;
      });
      count.textContent = words.length ? (shown ? `${shown} found` : "No recipe matches. Some blocks are in the creative inventory only.") : "";
    });
  });
})();
