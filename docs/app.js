const API_BASE = "https://rubina-kitchen-api.rubina-kitchen-98iam.workers.dev";
const SHA256_RE = /^[0-9a-f]{64}$/i;

function formatBytes(bytes) {
  if (!Number.isFinite(bytes) || bytes <= 0) return "";
  const mb = bytes / (1024 * 1024);
  return `${mb.toFixed(1)} MB`;
}

function isValidRelease(data) {
  return (
    data &&
    typeof data.versionName === "string" &&
    data.versionName.trim().length > 0 &&
    Number.isInteger(data.versionCode) &&
    typeof data.apkUrl === "string" &&
    data.apkUrl.startsWith("https://") &&
    typeof data.sha256 === "string" &&
    SHA256_RE.test(data.sha256)
  );
}

function setText(id, value) {
  const el = document.getElementById(id);
  if (el && value) el.textContent = value;
}

function applyRelease(appKey, data) {
  const versionLabel = `v${data.versionName}`;
  const sizeLabel = formatBytes(data.sizeBytes);

  if (appKey === "customer") {
    setText("heroVersionText", `${versionLabel} live`);
    setText("previewVersion", versionLabel);
    setText("previewCode", String(data.versionCode));
    if (sizeLabel) {
      setText("previewCustomerSize", sizeLabel);
      setText("heroMeta", `Android 8.0+ · ${sizeLabel} · Signed APK`);
    }
    const heroBtn = document.getElementById("heroCustomerBtn");
    if (heroBtn) heroBtn.href = data.apkUrl;
  } else if (appKey === "kitchen" && sizeLabel) {
    setText("previewKitchenSize", sizeLabel);
  }

  setText(`${appKey}Version`, versionLabel);
  if (sizeLabel) setText(`${appKey}Size`, sizeLabel);
  if (typeof data.notes === "string" && data.notes.trim()) {
    setText(`${appKey}Notes`, data.notes.trim());
  }
  setText(`${appKey}Sha`, data.sha256.toLowerCase());

  const dlBtn = document.getElementById(`${appKey}DownloadBtn`);
  if (dlBtn) dlBtn.href = data.apkUrl;
}

async function fetchRelease(appKey) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 7000);
  try {
    const res = await fetch(`${API_BASE}/app/version?app=${encodeURIComponent(appKey)}`, {
      cache: "no-store",
      signal: controller.signal,
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    if (!isValidRelease(data)) throw new Error("Invalid release manifest");
    return data;
  } finally {
    clearTimeout(timer);
  }
}

async function hydrateReleases() {
  const note = document.getElementById("feedNote");
  const results = await Promise.allSettled([
    fetchRelease("customer"),
    fetchRelease("kitchen"),
  ]);

  let synced = 0;
  if (results[0].status === "fulfilled") {
    applyRelease("customer", results[0].value);
    synced += 1;
  }
  if (results[1].status === "fulfilled") {
    applyRelease("kitchen", results[1].value);
    synced += 1;
  }

  if (note) {
    if (synced === 2) {
      note.textContent = "Synced live with the Rubina Kitchen release manifest. Every link above points to the latest verified release.";
    } else if (synced === 1) {
      note.textContent = "Partially synced with the live release manifest. Cached release details shown where unavailable.";
    } else {
      note.textContent = "Showing latest published v1.2.1 details. Direct downloads remain available on GitHub Releases.";
    }
  }
}

function setupCopyButtons() {
  const live = document.getElementById("copyStatus");
  for (const btn of document.querySelectorAll(".copy-btn")) {
    btn.addEventListener("click", async () => {
      const targetId = btn.getAttribute("data-copy-target");
      const target = targetId ? document.getElementById(targetId) : null;
      const text = target?.textContent?.trim();
      if (!text) return;

      try {
        await navigator.clipboard.writeText(text);
        const original = btn.textContent;
        btn.textContent = "Copied";
        if (live) live.textContent = "SHA-256 checksum copied to clipboard.";
        setTimeout(() => {
          btn.textContent = original;
        }, 1600);
      } catch (_) {
        const range = document.createRange();
        range.selectNodeContents(target);
        const sel = window.getSelection();
        sel?.removeAllRanges();
        sel?.addRange(range);
        if (live) live.textContent = "Checksum selected. Press copy to copy it.";
      }
    });
  }
}

function setupThemeToggle() {
  const meta = document.querySelector('meta[name="color-scheme"]');
  const btn = document.getElementById("themeToggle");
  if (!meta || !btn) return;

  const mq = window.matchMedia("(prefers-color-scheme: dark)");

  const getSystemScheme = () => (mq.matches ? "dark" : "light");
  const getStoredScheme = () => {
    try {
      const val = localStorage.getItem("color-scheme");
      return val === "light" || val === "dark" ? val : null;
    } catch (_) {
      return null;
    }
  };
  const getRenderedScheme = () => getStoredScheme() ?? getSystemScheme();

  const applyMeta = (stored) => {
    meta.content = stored ?? "light dark";
  };

  btn.addEventListener("click", () => {
    const target = getRenderedScheme() === "dark" ? "light" : "dark";
    const system = getSystemScheme();
    if (target === system) {
      try {
        localStorage.removeItem("color-scheme");
      } catch (_) {}
      applyMeta(null);
    } else {
      try {
        localStorage.setItem("color-scheme", target);
      } catch (_) {}
      applyMeta(target);
    }
  });

  window.addEventListener("storage", (e) => {
    if (e.key === "color-scheme") {
      applyMeta(getStoredScheme());
    }
  });
}

setupThemeToggle();
setupCopyButtons();
hydrateReleases();
