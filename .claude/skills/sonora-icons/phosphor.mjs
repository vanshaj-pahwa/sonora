// Generates SonoraIcons ImageVector files from Phosphor SVGs.
// Usage: node phosphor.mjs <path to @phosphor-icons/core/assets> <ui/icon dir> [Name ...]
// With no names, every entry in ICONS is written.
import fs from "node:fs";
import path from "node:path";

// SonoraIcons name -> Phosphor icon, optionally "name:fill". Regular weight unless marked.
const ICONS = {
  AccessAlarm: "alarm", Add: "plus", AddCircleOutline: "plus-circle", AddPhotoAlternate: "image",
  Airplane: "airplane-tilt",
  Album: "vinyl-record", ArrowBackIosNew: "caret-left", ArrowForward: "arrow-right", ArrowForwardIos: "caret-right",
  ArrowOutward: "arrow-up-right", ArrowUpLeft: "arrow-up-left", AutoGraph: "chart-line-up",
  Barbell: "barbell", Bluetooth: "bluetooth", CalendarToday: "calendar-blank", Cast: "screencast", Check: "check",
  CheckCircle: "check-circle", Close: "x", CloudOff: "cloud-slash", CloudRain: "cloud-rain", CloudUpload: "cloud-arrow-up",
  Confetti: "confetti", ContentCopy: "copy", ContentPaste: "clipboard-text",
  Cookie: "cookie", Delete: "trash", DeviceMobile: "device-mobile", DirectionsCar: "car", Done: "check",
  Download: "download-simple", DownloadForOffline: "arrow-circle-down",
  DownloadForOfflineOutlined: "download-simple", Downloading: "cloud-arrow-down",
  DragHandle: "dots-six-vertical", Edit: "pencil-simple", Error: "warning-circle",
  Favorite: "heart:fill", FavoriteBorder: "heart", FileAudio: "file-audio", Folder: "folder", Fullscreen: "corners-out",
  FullscreenExit: "corners-in", GridView: "squares-four", HandTap: "hand-tap", HardDrive: "hard-drive", Headphones: "headphones",
  History: "clock-counter-clockwise", Home: "house", HomeFilled: "house:fill", Info: "info",
  Insights: "chart-bar", KeyboardArrowDown: "caret-down", KeyboardDoubleArrowDown: "caret-double-down",
  KeyboardDoubleArrowLeft: "caret-double-left", KeyboardDoubleArrowRight: "caret-double-right",
  KeyboardDoubleArrowUp: "caret-double-up", Leaf: "leaf", LibraryMusic: "books", Lightning: "lightning", Lock: "lock", LogoDev: "code",
  Lyrics: "microphone-stage", Mic: "microphone", Moon: "moon", MoreVert: "dots-three-vertical", Movie: "film-slate",
  MusicNote: "music-note", MusicNotesFilled: "music-notes:fill", Notifications: "bell", OpenInNew: "arrow-square-out", Pause: "pause",
  PauseFilled: "pause:fill", PauseCircle: "pause-circle:fill", Palette: "palette", PeopleAlt: "users",
  Person: "user",
  PersonAdd: "user-plus", PlayArrow: "play", PlayArrowFilled: "play:fill", PlayCircle: "play-circle:fill",
  PlayCircleOutlined: "play-circle",
  PlaylistAdd: "list-plus", PlaylistPlay: "playlist", PlaylistPlayFilled: "playlist:fill",
  Podcasts: "broadcast", PushPin: "push-pin", QueueMusic: "queue", Remove: "minus", Repeat: "repeat",
  RepeatOne: "repeat-once", RssFeed: "rss", ScreenRotation: "device-rotate",
  Search: "magnifying-glass", SearchFilled: "magnifying-glass:fill", Sensors: "radio",
  Settings: "gear", Share: "share-network", Shuffle: "shuffle", SkipNext: "skip-forward", SkipNextFilled: "skip-forward:fill",
  SkipPrevious: "skip-back", SkipPreviousFilled: "skip-back:fill", Smiley: "smiley", Sort: "funnel-simple", Speaker: "speaker-hifi", Speed: "gauge",
  Subtitles: "subtitles", SubtitlesOff: "subtitles-slash", SwapVert: "arrows-down-up", Target: "target",
  Sync: "arrows-clockwise", SyncDisabled: "cloud-slash", ThumbDown: "thumbs-down",
  ThumbUp: "thumbs-up", ThumbsUpDown: "thumbs-up", TipsAndUpdates: "lightbulb", TrendingUp: "trend-up",
  Tune: "sliders-horizontal", UnfoldLess: "arrows-in-line-vertical",
  UnfoldMore: "arrows-out-line-vertical", Update: "clock-clockwise", ViewList: "list-bullets",
  VolumeOff: "speaker-slash", VolumeUp: "speaker-high", WaterDrop: "drop",
  Wifi: "wifi-high", WifiOff: "wifi-slash",
};

// Glyphs that point along the reading direction and must flip in RTL.
const MIRRORED = new Set(["ArrowBackIosNew", "ArrowForward", "ArrowForwardIos", "ArrowOutward", "ArrowUpLeft", "QueueMusic", "Sort", "TrendingUp", "VolumeOff", "VolumeUp", "PlaylistPlay", "PlaylistPlayFilled", "PlaylistAdd", "ViewList"]);

const [assets, outDir, ...only] = process.argv.slice(2);
if (!assets || !outDir) throw new Error("usage: node phosphor.mjs <assets dir> <icon dir> [Name ...]");

for (const name of only.length ? only : Object.keys(ICONS)) {
  const spec = ICONS[name];
  if (!spec) throw new Error(`no mapping for ${name}`);
  const [icon, weight = "regular"] = spec.split(":");
  const file = path.join(assets, weight, weight === "regular" ? `${icon}.svg` : `${icon}-${weight}.svg`);
  const svg = fs.readFileSync(file, "utf8");
  const shapes = [...svg.matchAll(/<(\w+)\b[^>]*>/g)].map((m) => m[1]).filter((t) => t !== "svg");
  if (shapes.length === 0 || shapes.some((t) => t !== "path")) throw new Error(`${file}: expected only <path>, got ${shapes}`);
  const paths = [...svg.matchAll(/<path\b[^>]*\bd="([^"]+)"[^>]*>/g)].map((m) => m[1]);
  if (paths.length !== shapes.length) throw new Error(`${file}: a path has no d attribute`);
  if (/opacity=/.test(svg)) throw new Error(`${file}: has opacity`);
  const adds = paths.map((d) => `                .addPath(pathData = addPathNodes("${d}"), fill = SolidColor(Color.Black))`).join("\n");
  const mirror = MIRRORED.has(name) ? "\n                    autoMirror = true," : "";
  const kt = `package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.${name}: ImageVector
    get() {
        _${name}?.let { return it }
        return ImageVector
            .Builder(
                    name = "${name}",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,${mirror}
                )
${adds}
                .build()
                .also { _${name} = it }
    }

private var _${name}: ImageVector? = null
`;
  fs.writeFileSync(path.join(outDir, `${name}.kt`), kt.replace(/\n/g, "\r\n"));
}
console.log(`wrote ${only.length || Object.keys(ICONS).length} icons`);
