(() => {
  if (window.__readItEnabled) { window.__readItEnabled = false; window.__readItObserver?.disconnect(); window.speechSynthesis?.cancel(); return; }
  window.__readItEnabled = true;
  const seen = new Set();
  const speak = text => {
    const clean = (text || "").replace(/\\s+/g, " ").trim();
    if (!clean || clean.length < 3 || clean.length > 500 || seen.has(clean)) return;
    seen.add(clean);
    if (seen.size > 100) seen.delete(seen.values().next().value);
    const utterance = new SpeechSynthesisUtterance(clean);
    utterance.rate = 1;
    window.speechSynthesis.speak(utterance);
  };
  const isVisible = el => !!(el && (el.offsetWidth || el.offsetHeight || el.getClientRects().length));
  const observer = new MutationObserver(records => {
    if (!window.__readItEnabled || document.hidden) return;
    for (const record of records) for (const node of record.addedNodes) {
      if (node.nodeType !== Node.ELEMENT_NODE) continue;
      const el = node;
      if (el.matches?.("script,style,noscript,svg,iframe,input,textarea,[contenteditable=true]")) continue;
      if (!isVisible(el)) continue;
      const text = el.innerText || el.textContent || "";
      if (text && text.length < 1200) speak(text);
    }
  });
  observer.observe(document.body || document.documentElement, {childList:true,subtree:true});
  window.__readItObserver = observer;
  speak("ReadIt is on for this tab.");
})();
