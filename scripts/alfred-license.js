// node scripts/alfred-license.js setup            (once)
// node scripts/alfred-license.js make email@x.com monthly|yearly|lifetime
const c = require("crypto"), fs = require("fs"), path = require("path");
const secret = path.join(require("os").homedir(), "alfred-license-private.pem");
const [cmd, email, plan, number] = process.argv.slice(2);
if (cmd === "setup") {
  // Reuses an existing private key, so running setup again never invalidates sold keys.
  if (!fs.existsSync(secret)) {
    const k = c.generateKeyPairSync("rsa", { modulusLength: 2048 });
    fs.writeFileSync(secret, k.privateKey.export({ type: "pkcs8", format: "pem" }));
  }
  const pub = c.createPublicKey(fs.readFileSync(secret)).export({ type: "spki", format: "der" }).toString("base64");
  const file = "shared/src/commonMain/kotlin/com/alfred/shared/membership/LicensePublicKey.kt";
  fs.writeFileSync(file, fs.readFileSync(file, "utf8").replace(/KEY = ".*"/, `KEY = "${pub}"`));
  console.log("Private key saved to " + secret + ". Back it up and never commit it.");
} else {
  // A 4th value numbers a Founder key: make rahul lifetime 7
  // 2years and lifetime unlock everything. Separate several people with commas: one key each.
  const plans = { monthly: ["PREMIUM", 31], yearly: ["PREMIUM", 366], "2years": ["LUXURY", 731], lifetime: ["LUXURY", 0] };
  if (cmd !== "make" || !email || !plans[plan]) throw new Error("make <email,email> monthly|yearly|2years|lifetime");
  const [tier, days] = plans[plan];
  for (const person of email.split(",").map((e) => e.trim()).filter(Boolean)) {
    const data = Buffer.from(`${tier}|${days ? Date.now() + days * 864e5 : 0}|${person}${number ? "|" + number : ""}`);
    const sig = c.sign("sha256", data, fs.readFileSync(secret));
    console.log(`${person}\nALF1.${data.toString("base64url")}.${sig.toString("base64url")}\n`);
  }
}
