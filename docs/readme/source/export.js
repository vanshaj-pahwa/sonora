// Renders the README images with headless Chrome.
//
//   node docs/readme/source/export.js [path-to-chrome]
//
// Writes full quality PNGs to docs/readme/source/out. compress.ps1 then turns them into the
// compressed files the README uses. Replace a file in shots/ to update a screen.
const { execFileSync } = require("child_process");
const fs = require("fs");
const path = require("path");

const here = __dirname;
const out = path.join(here, "out");
fs.mkdirSync(out, { recursive: true });

const chrome =
  process.argv[2] ||
  [
    "C:/Program Files/Google/Chrome/Application/chrome.exe",
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
    "/usr/bin/google-chrome",
  ].find((p) => fs.existsSync(p));
if (!chrome) throw new Error("Chrome not found; pass its path as the first argument.");

const url = (file, query = "") => "file:///" + path.join(here, file).replace(/\\/g, "/") + query;

const jobs = [
  ["banner.png", url("banner.html"), 1280, 640],
  ["social-preview.png", url("banner.html", "?v=social"), 1280, 640],
  ["download-button.png", url("button.html"), 520, 128, true],
  ...["home", "player", "artist", "lyrics", "downloads", "library", "widgets", "look", "glass"].map((id) => [
    `panel-${id}.png`,
    url("panel.html", `?id=${id}`),
    1080,
    1920,
  ]),
];

for (const [name, target, w, h, transparent] of jobs) {
  const args = [
    "--headless=new",
    "--disable-gpu",
    "--hide-scrollbars",
    "--force-device-scale-factor=1",
    "--allow-file-access-from-files",
    "--virtual-time-budget=4000",
    `--window-size=${w},${h}`,
    `--screenshot=${path.join(out, name)}`,
  ];
  if (transparent) args.push("--default-background-color=00000000");
  execFileSync(chrome, [...args, target], { stdio: "ignore" });
  console.log("rendered", name);
}
