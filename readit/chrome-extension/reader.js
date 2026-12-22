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

  const cleanText = value => (value || "").replace(/\s+/g, " ").trim();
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
    document.querySelectorAll(".message-in").forEach(el => alreadyPresent.add(el));
  }

  function readWhatsAppMessage(message) {
    if (!(message instanceof Element) || alreadyPresent.has(message) || !isVisible(message)) return;
    alreadyPresent.add(message);

    // Prefer WhatsApp's message-text elements so timestamps and chat controls are skipped.
    const textElements = message.querySelectorAll(
      ".selectable-text, [data-testid='selectable-text'], .copyable-text"
    );
    const parts = [...textElements]
      .map(el => cleanText(el.innerText || el.textContent))
      .filter(Boolean);

    // Fallback for WhatsApp layouts where the message-text class names differ.
    const text = parts.length ? [...new Set(parts)].join(". ") : cleanText(message.innerText);
    if (text) speak(text);
  }

  function inspectWhatsAppNode(node) {
    if (!(node instanceof Element)) return;

    // A message may be added as a child inside an already-existing incoming bubble.
    const parentMessage = node.closest(".message-in");
    if (parentMessage) readWhatsAppMessage(parentMessage);

    // Or WhatsApp may add a wrapper containing one or more incoming bubbles.
    if (node.matches(".message-in")) readWhatsAppMessage(node);
    node.querySelectorAll(".message-in").forEach(readWhatsAppMessage);
  }

  if (isWhatsApp) {
    // Ignore messages already on screen when ReadIt is enabled.
    markExistingWhatsAppMessages();

    window.__readItObserver = new MutationObserver(records => {
      if (!window.__readItEnabled || document.hidden) return;
      for (const record of records) {
        if (record.type === "characterData") {
          const parent = record.target.parentElement;
          if (parent) inspectWhatsAppNode(parent);
          continue;
        }
        for (const node of record.addedNodes) {
          if (node.nodeType === Node.ELEMENT_NODE) inspectWhatsAppNode(node);
          else if (node.nodeType === Node.TEXT_NODE && node.parentElement) inspectWhatsAppNode(node.parentElement);
        }
      }
    });

    window.__readItObserver.observe(document.body || document.documentElement, {
      childList: true,
      subtree: true,
      characterData: true
    });
    speak("ReadIt is ready for new incoming WhatsApp messages.");
  } else {
    window.__readItObserver = new MutationObserver(records => {
      if (!window.__readItEnabled || document.hidden) return;
      for (const record of records) {
        for (const node of record.addedNodes) {
          if (node.nodeType !== Node.ELEMENT_NODE) continue;
          if (node.matches("script,style,noscript,svg,iframe,input,textarea,[contenteditable=true]")) continue;
          if (!isVisible(node)) continue;
          const text = node.innerText || node.textContent || "";
          if (text && text.length < 700) speak(text);
        }
      }
    });
    window.__readItObserver.observe(document.body || document.documentElement, {childList:true, subtree:true});
    speak("ReadIt is on for this tab.");
  }
})();