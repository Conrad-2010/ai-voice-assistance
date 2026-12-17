document.getElementById("toggle").addEventListener("click", async () => {
  const [tab] = await chrome.tabs.query({active:true, currentWindow:true});
  if (!tab?.id || !/^https?:/.test(tab.url || "")) { document.getElementById("status").textContent = "Open a normal website tab first."; return; }
  try {
    await chrome.scripting.executeScript({target:{tabId:tab.id}, files:["reader.js"]});
    const [{result}] = await chrome.scripting.executeScript({target:{tabId:tab.id}, func:() => window.__readItEnabled === true});
    document.getElementById("status").textContent = result ? "Reader enabled on this tab." : "Could not enable reader.";
  } catch(e) { document.getElementById("status").textContent = "This page does not allow extensions."; }
});
