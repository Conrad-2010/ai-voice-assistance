(() => {
  // Clicking the extension button again turns ReadIt off.
  if (window.__readItEnabled) {
    window.__readItEnabled = false;
    window.__readItObserver?.disconnect();
    window.speechSynthesis?.cancel();
    return;
  }

  window.__readItEnabled = true;
  const seen = new Set();
  const alreadyPresent = new WeakSet();
  const isWhatsApp = location.hostname === "web.whatsapp.com";

  const cleanText = value => (value || "").replace(/\\s+/g, " ").trim();
  const isVisible = el => !!(el && (el.offsetWidth || el.offsetHeight || el.getClientRects().length));

  function speak(value) {
    const text = cleanText(value);
    if (!text || text.length < 2 || text.length > 700 || seen.has(text)) return;
    seen.add(text);
    if (seen.size > 150) seen.delete(seen.values().next().value);

    const utterance = new SpeechSynthesisUtterance(text);
    utterance.rate = 1;
    window.speechSynthesis.speak(utterance);
  }

  function markExistingWhatsAppMessages() {
    document.querySelectorAll(".message-in .selectable-text, [data-testid='msg-container'] .message-in .selectable-text")
      .forEach(el => alreadyPresent.add(el));
  }

  function readWhatsAppNode(node) {
    if (!(node instanceof Element)) return;
    const candidates = [];
    if (node.matches(".message-in .selectable-text")) candidates.push(node);
    candidates.push(...node.querySelectorAll(".message-in .selectable-text"));

    for (const el of candidates) {
      if (alreadyPresent.has(el) || !isVisible(el)) continue;
      alreadyPresent.add(el);
      const message = el.closest(".message-in");
      // Only incoming messages are selected; outgoing .message-out messages are ignored.
      if (!message) continue;
      const text = cleanText(el.innerText || el.textContent);
      if (text) speak(text);
    }
  }

  function readGenericNode(node) {
    if (!(node instanceof Element)) return;
    if (node.matches("script,style,noscript,svg,iframe,input,textarea,[contenteditable=true]")) return;
    if (!isVisible(node)) return;
    const text = node.innerText || node.textContent || "";
    if (text && text.length < 700) speak(text);
  }

  if (isWhatsApp) {
    // Do not read messages already on screen when the reader is switched on.
    markExistingWhatsAppMessages();
    window.__readItObserver = new MutationObserver(records => {
      if (!window.__readItEnabled || document.hidden) return;
      for (const record of records) {
        for (const node of record.addedNodes) {
          if (node.nodeType === Node.ELEMENT_NODE) readWhatsAppNode(node);
        }
      }
    });
    window.__readItObserver.observe(document.body || document.documentElement, {childList:true, subtree:true});
    speak("ReadIt is ready for new incoming WhatsApp messages.");
  } else {
    window.__readItObserver = new MutationObserver(records => {
      if (!window.__readItEnabled || document.hidden) return;
      for (const record of records) {
        for (const node of record.addedNodes) {
          if (node.nodeType === Node.ELEMENT_NODE) readGenericNode(node);
        }
      }
    });
    window.__readItObserver.observe(document.body || document.documentElement, {childList:true, subtree:true});
    speak("ReadIt is on for this tab.");
  }
})();
