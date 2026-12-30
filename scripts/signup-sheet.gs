// Google Sheet: Extensions > Apps Script. Paste this, then Deploy as a web app (execute as you, access: anyone).
function doPost(e) {
  var p = e.parameter;
  // A leading apostrophe stops typed text from running as a spreadsheet formula.
  var clean = function (v) { return "'" + String(v || "").slice(0, 120); };
  SpreadsheetApp.getActiveSpreadsheet().getSheets()[0].appendRow([new Date(), clean(p.name), clean(p.email), clean(p.file)]);
  return ContentService.createTextOutput("ok");
}
