import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const projectRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const contentRoot = path.join(projectRoot, "content");
const errors = [];

function readJSON(relativePath) {
  const absolutePath = path.join(projectRoot, relativePath);
  try {
    return JSON.parse(fs.readFileSync(absolutePath, "utf8"));
  } catch (error) {
    errors.push(`${relativePath}: ${error.message}`);
    return null;
  }
}

function requireText(value, label) {
  if (typeof value !== "string" || !value.trim()) errors.push(`${label}: expected non-empty text`);
}

function requireUnique(values, label) {
  const seen = new Set();
  for (const value of values) {
    if (seen.has(value)) errors.push(`${label}: duplicate id "${value}"`);
    seen.add(value);
  }
}

function isCountryCode(value) {
  return typeof value === "string" && /^[a-z0-9-]{2,20}$/.test(value);
}

const catalog = readJSON("content/catalog.json");
if (!catalog) {
  console.error(errors.join("\n"));
  process.exit(1);
}

if (catalog.schemaVersion !== 1) errors.push("content/catalog.json: unsupported schemaVersion");
requireText(catalog.schoolYear, "catalog.schoolYear");
if (!Array.isArray(catalog.countriesWithContent) || !catalog.countriesWithContent.length) {
  errors.push("catalog.countriesWithContent: expected a non-empty array");
}
if (!Array.isArray(catalog.sourceCountries)) errors.push("catalog.sourceCountries: expected an array");
if (!Array.isArray(catalog.lessons)) errors.push("catalog.lessons: expected an array");

const sourceCountries = Array.isArray(catalog.sourceCountries) ? catalog.sourceCountries : [];
const lessons = Array.isArray(catalog.lessons) ? catalog.lessons : [];
requireUnique(sourceCountries, "catalog.sourceCountries");
requireUnique(lessons.map((lesson) => lesson.id), "lessons");
const sources = [];

for (const country of sourceCountries) {
  if (!isCountryCode(country)) {
    errors.push(`catalog.sourceCountries: invalid country code "${country}"`);
    continue;
  }
  const registry = readJSON(`content/${country}/sources.json`);
  if (!registry) continue;
  if (registry.schemaVersion !== 1) errors.push(`content/${country}/sources.json: unsupported schemaVersion`);
  if (registry.country !== country) errors.push(`content/${country}/sources.json: country does not match its path`);
  requireText(registry.checkedAt, `content/${country}/sources.json checkedAt`);
  if (!Array.isArray(registry.sources)) {
    errors.push(`content/${country}/sources.json sources: expected an array`);
    continue;
  }
  sources.push(...registry.sources);
}

requireUnique(sources.map((source) => source.id), "sources");
const sourceById = new Map(sources.map((source) => [source.id, source]));
const registeredContentFiles = new Set();

for (const source of sources) {
  requireText(source.id, "source.id");
  requireText(source.title, `source ${source.id} title`);
  requireText(source.provider, `source ${source.id} provider`);
  requireText(source.country, `source ${source.id} country`);
  requireText(source.editionDate, `source ${source.id} editionDate`);
  requireText(source.dateStatus, `source ${source.id} dateStatus`);
  requireText(source.verificationNote, `source ${source.id} verificationNote`);
  requireText(source.reusePolicy, `source ${source.id} reusePolicy`);
  requireText(source.licenseStatus, `source ${source.id} licenseStatus`);
  requireText(source.verificationStatus, `source ${source.id} verificationStatus`);
  requireText(source.checkedAt, `source ${source.id} checkedAt`);
  if (source.licenseStatus === "not-verified" && source.reusePolicy !== "link-only") {
    errors.push(`source ${source.id}: unverified reuse rights must remain link-only`);
  }
  if (!sourceCountries.includes(source.country)) errors.push(`source ${source.id}: country has no registered source file`);
  try {
    const parsedURL = new URL(source.url);
    if (!["http:", "https:"].includes(parsedURL.protocol)) errors.push(`source ${source.id}: URL must use HTTP or HTTPS`);
  } catch {
    errors.push(`source ${source.id}: invalid URL`);
  }
}

for (const lesson of lessons) {
  const label = `lesson ${lesson.id || "<missing id>"}`;
  for (const field of ["id", "country", "stage", "year", "subject", "title", "summary", "contentPath", "sourceId", "academicYear", "contentOrigin", "contentLicense", "reviewStatus", "lastCurriculumCheck"]) {
    requireText(lesson[field], `${label} ${field}`);
  }
  if (!catalog.countriesWithContent?.includes(lesson.country)) errors.push(`${label}: country missing from countriesWithContent`);
  const source = sourceById.get(lesson.sourceId);
  if (!source) errors.push(`${label}: unknown sourceId "${lesson.sourceId}"`);
  else if (source.country !== lesson.country) errors.push(`${label}: source country does not match lesson country`);
  if (!lesson.curriculumEdition || !["unknown", "verified", "archived"].includes(lesson.curriculumEdition.status)) {
    errors.push(`${label}: curriculumEdition.status must be unknown, verified, or archived`);
  } else requireText(lesson.curriculumEdition.note, `${label} curriculumEdition.note`);
  if (!Number.isInteger(lesson.exerciseCount) || lesson.exerciseCount < 1) errors.push(`${label}: exerciseCount must be a positive integer`);
  if (!Array.isArray(lesson.searchTerms) || lesson.searchTerms.length === 0) errors.push(`${label}: searchTerms must be a non-empty array`);

  const relativePath = lesson.contentPath;
  if (typeof relativePath !== "string" || !relativePath.startsWith("content/") || relativePath.split(/[\\/]/).includes("..")) {
    errors.push(`${label}: contentPath must remain under content/`);
    continue;
  }
  const branchFolder = lesson.branch || "common";
  const expectedPrefix = `${path.posix.join("content", lesson.country, lesson.stage, lesson.year, branchFolder, lesson.subject)}/`;
  if (!relativePath.startsWith(expectedPrefix)) errors.push(`${label}: contentPath must follow country/stage/year/branch/subject folders`);
  registeredContentFiles.add(path.normalize(relativePath));
  const content = readJSON(relativePath);
  if (!content) continue;
  if (content.schemaVersion !== 1) errors.push(`${relativePath}: unsupported schemaVersion`);
  if (content.id !== lesson.id) errors.push(`${relativePath}: content id does not match catalog id`);
  if (!content.placement || typeof content.placement !== "object") {
    errors.push(`${relativePath}: placement metadata is required`);
  } else {
    for (const field of ["country", "stage", "year", "subject"]) {
      requireText(content.placement[field], `${relativePath} placement.${field}`);
      if (content.placement[field] !== lesson[field]) errors.push(`${relativePath}: placement.${field} does not match catalog`);
    }
    if ((content.placement.branch ?? null) !== (lesson.branch ?? null)) errors.push(`${relativePath}: placement.branch does not match catalog`);
  }
  if (content.academicYear !== lesson.academicYear) errors.push(`${relativePath}: academicYear does not match catalog`);
  const provenance = content.provenance;
  if (!provenance || typeof provenance !== "object") {
    errors.push(`${relativePath}: provenance metadata is required`);
  } else {
    for (const field of ["curriculumSourceId", "sourceCheckedAt", "sourceVerificationStatus", "sourceLicenseStatus", "sourceReusePolicy", "contentOrigin", "contentLicense", "reviewStatus"]) {
      requireText(provenance[field], `${relativePath} provenance.${field}`);
    }
    if (!source || provenance.curriculumSourceId !== source.id) errors.push(`${relativePath}: provenance source does not match catalog`);
    if (provenance.contentOrigin !== lesson.contentOrigin) errors.push(`${relativePath}: content origin does not match catalog`);
    if (provenance.contentLicense !== lesson.contentLicense) errors.push(`${relativePath}: content license does not match catalog`);
    if (provenance.reviewStatus !== lesson.reviewStatus) errors.push(`${relativePath}: review status does not match catalog`);
    if (source && provenance.sourceVerificationStatus !== source.verificationStatus) errors.push(`${relativePath}: source verification status does not match registry`);
    if (source && provenance.sourceLicenseStatus !== source.licenseStatus) errors.push(`${relativePath}: source license status does not match registry`);
    if (source && provenance.sourceReusePolicy !== source.reusePolicy) errors.push(`${relativePath}: source reuse policy does not match registry`);
    if (provenance.sourceCheckedAt !== lesson.lastCurriculumCheck) errors.push(`${relativePath}: source check date does not match catalog`);
    if (provenance.curriculumEdition?.status !== lesson.curriculumEdition?.status) errors.push(`${relativePath}: curriculum edition status does not match catalog`);
    requireText(provenance.curriculumEdition?.note, `${relativePath} provenance.curriculumEdition.note`);
  }
  if (!Array.isArray(content.sections) || content.sections.length === 0) errors.push(`${relativePath}: at least one explanation section is required`);
  for (const section of content.sections || []) {
    requireText(section.heading, `${relativePath} section heading`);
    requireText(section.text, `${relativePath} section text`);
  }
  if (!Array.isArray(content.examples) || content.examples.length === 0) errors.push(`${relativePath}: at least one worked example is required`);
  for (const example of content.examples || []) {
    requireText(example.expression, `${relativePath} example expression`);
    if (!Array.isArray(example.steps) || example.steps.length === 0) errors.push(`${relativePath}: each example needs solution steps`);
  }
  if (!Array.isArray(content.exercises) || content.exercises.length !== lesson.exerciseCount) errors.push(`${relativePath}: exercise count does not match catalog`);
  for (const exercise of content.exercises || []) {
    requireText(exercise.question, `${relativePath} exercise question`);
    if (!Array.isArray(exercise.answer) || exercise.answer.length === 0) errors.push(`${relativePath}: every exercise needs a solution`);
  }
}

function collectLessonJSON(directory) {
  if (!fs.existsSync(directory)) return [];
  return fs.readdirSync(directory, { withFileTypes: true }).flatMap((entry) => {
    const fullPath = path.join(directory, entry.name);
    if (entry.isDirectory()) return collectLessonJSON(fullPath);
    return entry.isFile() && entry.name.endsWith(".json")
      && !["sources.json", "catalog.json"].includes(entry.name)
      ? [path.relative(projectRoot, fullPath)]
      : [];
  });
}

for (const file of collectLessonJSON(contentRoot)) {
  if (!registeredContentFiles.has(path.normalize(file))) errors.push(`${file}: lesson file is not listed in catalog.json`);
}

if (errors.length) {
  console.error(`Curriculum validation failed (${errors.length} issue${errors.length === 1 ? "" : "s"}):\n- ${errors.join("\n- ")}`);
  process.exit(1);
}

console.log(`Curriculum validated: ${lessons.length} lesson files, ${sources.length} source records, ${catalog.schoolYear}.`);
