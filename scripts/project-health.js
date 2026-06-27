import { existsSync, readFileSync } from "node:fs";

const problems = [];
for (const file of [
  "README.md",
  ".github/workflows/ci.yml",
  "ai-backend/pom.xml",
  "ai-frontend/package.json",
  "ai-backend/starter-web/src/main/resources/application.yml"
]) {
  if (!existsSync(file)) problems.push(`missing ${file}`);
}

const frontend = JSON.parse(readFileSync("ai-frontend/package.json", "utf8"));
for (const script of ["test", "build"]) {
  if (!frontend.scripts?.[script]) problems.push(`frontend missing npm script: ${script}`);
}

const readme = readFileSync("README.md", "utf8");
for (const section of ["Highlights", "Architecture", "Production Readiness", "Roadmap"]) {
  if (!readme.includes(section)) problems.push(`README missing section: ${section}`);
}

if (problems.length) {
  console.error(problems.map((item) => `[health] ${item}`).join("\n"));
  process.exit(1);
}

console.log("[health] nextgen-ai-starter repository checks passed");
