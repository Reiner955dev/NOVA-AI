import express from "express";
import { App } from "@octokit/app";
import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StreamableHTTPServerTransport } from "@modelcontextprotocol/sdk/server/streamableHttp.js";
import { z } from "zod";

const required = ["GITHUB_APP_ID", "GITHUB_PRIVATE_KEY", "GITHUB_REPOSITORY", "MCP_ACCESS_TOKEN"];
for (const name of required) {
  if (!process.env[name]) throw new Error(`Missing required environment variable: ${name}`);
}

const [owner, repo] = process.env.GITHUB_REPOSITORY.split("/");
if (!owner || !repo) throw new Error("GITHUB_REPOSITORY must look like owner/repository");

const privateKey = process.env.GITHUB_PRIVATE_KEY.replace(/\\n/g, "\n");
const githubApp = new App({ appId: process.env.GITHUB_APP_ID, privateKey });

async function getInstallationOctokit() {
  const { data: installations } = await githubApp.octokit.request("GET /app/installations");
  const installation = installations.find(
    item => item.account?.login?.toLowerCase() === owner.toLowerCase()
  );
  if (!installation) throw new Error(`NOVA-AI-MCP is not installed for ${owner}.`);
  return githubApp.getInstallationOctokit(installation.id);
}

function createMcpServer() {
  const server = new McpServer({ name: "NOVA-AI-MCP", version: "1.0.0" });

  server.registerTool("list_repository_files", {
    description: `List files and folders in ${owner}/${repo}.`,
    inputSchema: { path: z.string().optional() }
  }, async ({ path = "" }) => {
    const octokit = await getInstallationOctokit();
    const { data } = await octokit.request("GET /repos/{owner}/{repo}/contents/{path}", { owner, repo, path });
    const items = Array.isArray(data) ? data : [data];
    return { content: [{ type: "text", text: JSON.stringify(items.map(x => ({
      name: x.name, path: x.path, type: x.type, size: x.size
    })), null, 2) }] };
  });

  server.registerTool("read_repository_file", {
    description: `Read a text file from ${owner}/${repo}.`,
    inputSchema: { path: z.string().min(1) }
  }, async ({ path }) => {
    const octokit = await getInstallationOctokit();
    const { data } = await octokit.request("GET /repos/{owner}/{repo}/contents/{path}", { owner, repo, path });
    if (Array.isArray(data) || data.type !== "file") throw new Error("The requested path is not a file.");
    return { content: [{ type: "text", text: Buffer.from(data.content, "base64").toString("utf8") }] };
  });

  server.registerTool("write_repository_file", {
    description: `Create or update a text file in ${owner}/${repo}. Only use when explicitly requested.`,
    inputSchema: {
      path: z.string().min(1),
      content: z.string(),
      message: z.string().min(1)
    }
  }, async ({ path, content, message }) => {
    const octokit = await getInstallationOctokit();
    let sha;
    try {
      const existing = await octokit.request("GET /repos/{owner}/{repo}/contents/{path}", { owner, repo, path });
      if (!Array.isArray(existing.data)) sha = existing.data.sha;
    } catch (error) {
      if (error.status !== 404) throw error;
    }
    const { data } = await octokit.request("PUT /repos/{owner}/{repo}/contents/{path}", {
      owner, repo, path, message,
      content: Buffer.from(content, "utf8").toString("base64"),
      ...(sha ? { sha } : {})
    });
    return { content: [{ type: "text", text: `Saved ${data.content.path} in commit ${data.commit.sha}.` }] };
  });

  return server;
}

const app = express();
app.use(express.json({ limit: "1mb" }));

function requireToken(req, res, next) {
  const header = req.headers.authorization || "";
  const supplied = header.startsWith("Bearer ") ? header.slice(7) : "";
  if (supplied !== process.env.MCP_ACCESS_TOKEN) return res.status(401).json({ error: "Unauthorized" });
  next();
}

app.get("/", (_req, res) => res.status(200).send("NOVA-AI-MCP is running."));
app.get("/health", (_req, res) => res.json({ ok: true, service: "NOVA-AI-MCP" }));

app.post("/mcp", requireToken, async (req, res) => {
  const server = createMcpServer();
  const transport = new StreamableHTTPServerTransport({ sessionIdGenerator: undefined });
  res.on("close", () => { transport.close(); server.close(); });
  try {
    await server.connect(transport);
    await transport.handleRequest(req, res, req.body);
  } catch (error) {
    console.error("MCP request failed:", error);
    if (!res.headersSent) res.status(500).json({ error: "MCP request failed" });
  }
});

const port = Number(process.env.PORT || 3000);
app.listen(port, "0.0.0.0", () => console.log(`NOVA-AI-MCP listening on ${port}`));
