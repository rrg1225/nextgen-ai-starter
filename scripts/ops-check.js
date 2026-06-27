import { existsSync, readFileSync } from "node:fs";

const problems = [];
for (const file of [
  "README.md",
  "CONTRIBUTING.md",
  "SECURITY.md",
  "docs/ENTERPRISE_READINESS.md",
  "docs/OPERATIONS.md",
  ".github/pull_request_template.md",
  ".github/workflows/ci.yml",
  "ai-frontend/package.json",
  "ai-backend/pom.xml",
]) {
  if (!existsSync(file)) problems.push(`missing ${file}`);
}

if (existsSync("ai-frontend/package.json")) {
  const pkg = JSON.parse(readFileSync("ai-frontend/package.json", "utf8"));
  for (const script of ["test", "build"]) {
    if (!pkg.scripts?.[script]) problems.push(`frontend missing npm script: ${script}`);
  }
}

const ci = existsSync(".github/workflows/ci.yml") ? readFileSync(".github/workflows/ci.yml", "utf8") : "";
if (ci && !ci.includes("node scripts/ops-check.js")) {
  problems.push("CI does not run node scripts/ops-check.js");
}

if (problems.length) {
  console.error(problems.map((problem) => `[ops] ${problem}`).join("\n"));
  process.exit(1);
}

console.log("[ops] NextGen AI Starter operational readiness checks passed");
