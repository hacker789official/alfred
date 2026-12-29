// node scripts/alfred-license.js setup            (once)
// node scripts/alfred-license.js make email@x.com monthly|yearly|lifetime
const c = require("crypto"), fs = require("fs"), path = require("path");
const secret = path.join(require("os").homedir(), "alfred-license-private.pem");
const [cmd, email, plan] = process.argv.slice(2);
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
  const days = { monthly: 31, yearly: 366, lifetime: 0 }[plan];
  if (cmd !== "make" || !email || days === undefined) throw new Error("make <email> monthly|yearly|lifetime");
  const data = Buffer.from(`${days ? "PREMIUM" : "LUXURY"}|${days ? Date.now() + days * 864e5 : 0}|${email}`);
  const sig = c.sign("sha256", data, fs.readFileSync(secret));
  console.log(`ALF1.${data.toString("base64url")}.${sig.toString("base64url")}`);
}
