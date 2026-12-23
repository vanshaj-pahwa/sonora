// Draws a row of rounded bars, the Sonora mark at poster scale, into every .bars element.
// data-heights lists the bar heights left to right; bars are centred on data-y and spread
// evenly between data-x0 and data-x1.
document.querySelectorAll(".bars").forEach((el) => {
  const h = el.dataset.heights.split(",").map(Number);
  const w = Number(el.dataset.w), y = Number(el.dataset.y);
  const x0 = Number(el.dataset.x0), x1 = Number(el.dataset.x1);
  const step = (x1 - x0 - w) / (h.length - 1);
  h.forEach((height, i) => {
    const s = document.createElement("span");
    Object.assign(s.style, { left: x0 + i * step + "px", width: w + "px", top: y - height / 2 + "px", height: height + "px" });
    el.appendChild(s);
  });
});
