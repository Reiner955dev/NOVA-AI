import express from "express";
import path from "node:path";
import { fileURLToPath } from "node:url";

const app = express();
const here = path.dirname(fileURLToPath(import.meta.url));
const port = Number(process.env.PORT || 10000);

app.disable("x-powered-by");
app.get("/health", (_req, res) => res.json({ ok: true, app: "Orbit AI" }));
app.use(express.static(path.join(here, "public")));
app.get("*", (_req, res) => res.sendFile(path.join(here, "public", "index.html")));

app.listen(port, "0.0.0.0", () => {
  console.log(`Orbit AI listening on ${port}`);
});