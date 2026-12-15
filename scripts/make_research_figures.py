#!/usr/bin/env python3
"""Create small, reproducible English-labelled figures from downloaded public FITS data.

Raw FITS files are intentionally not committed. Download them with the documented
scripts first, then run this utility from the repository root.
"""
from __future__ import annotations

from pathlib import Path
import json

import numpy as np
from astropy.io import fits
from PIL import Image, ImageDraw, ImageFont

from skytrack.transit import _load_curve
from explore_tic4206066_secondary import FILES, QLP_FILE, bin_curve, read_product

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/tic4206066"
OUT = ROOT / "docs" / "assets"
OUT.mkdir(parents=True, exist_ok=True)


def font(size: int = 24) -> ImageFont.ImageFont:
    try:
        return ImageFont.truetype("DejaVuSans.ttf", size)
    except OSError:
        return ImageFont.load_default()


def draw_m13_preview() -> None:
    path = ROOT / "data/demo/m13/M13_blue_0001.fits"
    with fits.open(path, memmap=False) as hdul:
        image = np.asarray(hdul[0].data, dtype=float)
    finite = np.isfinite(image)
    low, high = np.percentile(image[finite], [1.0, 99.7])
    scaled = np.clip((image - low) / (high - low), 0, 1)
    scaled[~finite] = 0
    # Keep the repository preview compact while retaining the field context.
    pil = Image.fromarray(np.uint8(scaled * 255), mode="L")
    pil.thumbnail((1000, 1000), Image.Resampling.LANCZOS)
    canvas = Image.new("RGB", (pil.width, pil.height + 74), "white")
    canvas.paste(pil.convert("RGB"), (0, 0))
    draw = ImageDraw.Draw(canvas)
    draw.text((16, pil.height + 8), "M13 demo FITS frame 1 — display stretch only; no WCS", fill="#222", font=font(20))
    canvas.save(OUT / "m13-demo-frame.png", optimize=True)


def draw_phase_fold() -> None:
    paths = [
        ("Sector 6 · SPOC", ROOT / "data/research/tic4206066/hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits", "#2878b5"),
        ("Sector 32 · SPOC", ROOT / "data/research/tic4206066/hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits", "#e07a24"),
        ("Sector 98 · QLP", ROOT / "data/research/tic4206066/hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits", "#2a8f62"),
    ]
    period = 3.182787209960385
    epoch = 1468.421818877046
    width, height = 1800, 1260
    image = Image.new("RGB", (width, height), "white")
    draw = ImageDraw.Draw(image)
    title_font, label_font, small_font = font(34), font(22), font(18)
    draw.text((110, 30), "TIC 4206066 — reported signal A, phase folded", fill="#111", font=title_font)
    draw.text((110, 78), f"Targeted local BLS ephemeris: P = {period:.9f} d; T0 = {epoch:.6f} BTJD · 10-minute bins · relative flux in ppm", fill="#333", font=small_font)

    left, right = 190, width - 90
    x_min, x_max = -5.0, 5.0
    y_min, y_max = -2200.0, 1800.0
    panel_top, panel_h, panel_gap = 150, 270, 55
    xmap = lambda x: left + (x - x_min) / (x_max - x_min) * (right - left)
    colors = []

    for i, (label, path, color) in enumerate(paths):
        time, flux, _, _ = _load_curve(path)
        phase_hours = ((time - epoch + period / 2) % period - period / 2) * 24
        keep = np.abs(phase_hours) <= 5.0
        phase_hours, flux = phase_hours[keep], flux[keep]
        flux_ppm = (flux - np.median(flux)) * 1e6
        # Bin separately by sector so the heterogeneous cadence/products remain visible.
        bin_w = 10.0 / 60.0
        ids = np.floor((phase_hours - x_min) / bin_w).astype(int)
        centers, medians = [], []
        for bid in np.unique(ids):
            take = ids == bid
            if take.sum() < 1:
                continue
            centers.append(float(np.median(phase_hours[take])))
            medians.append(float(np.median(flux_ppm[take])))

        top = panel_top + i * (panel_h + panel_gap)
        bottom = top + panel_h
        colors.append((label, color))
        draw.rectangle((left, top, right, bottom), outline="#666", width=2)
        # Horizontal guides and vertical transit center.
        for yv in (-2000, -1000, 0, 1000):
            yy = bottom - (yv - y_min) / (y_max - y_min) * panel_h
            draw.line((left, yy, right, yy), fill="#dddddd", width=1)
            draw.text((left - 92, yy - 12), f"{yv:,}", fill="#444", font=small_font)
        draw.line((xmap(0), top, xmap(0), bottom), fill="#777", width=2)
        draw.text((left, top - 34), label, fill=color, font=label_font)
        for xh, yp in zip(centers, medians):
            if not (y_min <= yp <= y_max):
                continue
            xx = xmap(xh)
            yy = bottom - (yp - y_min) / (y_max - y_min) * panel_h
            r = 4
            draw.ellipse((xx-r, yy-r, xx+r, yy+r), fill=color, outline=color)

    bottom = panel_top + 2 * (panel_h + panel_gap) + panel_h
    draw.text((width // 2 - 100, bottom + 28), "Time from predicted transit center (hours)", fill="#222", font=label_font)
    for xh in range(-5, 6):
        xx = xmap(xh)
        draw.line((xx, panel_top, xx, bottom), fill="#f1f1f1", width=1)
        draw.text((xx - 14, bottom + 2), str(xh), fill="#444", font=small_font)
    draw.text((110, height - 34), "Targeted replication only. Phase folding at the selected ephemeris is not independent confirmation; blending and systematics remain possible.", fill="#333", font=small_font)
    image.save(OUT / "tic4206066-signal-a-phase-folded.png", optimize=True)


def draw_secondary_b() -> None:
    result_path = ROOT / "data/research/tic4206066/secondary-detrended-result.json"
    result = json.loads(result_path.read_text(encoding="utf-8"))
    config = next(c for c in result["configurations"]
                  if c["processing"]["running_median_window_days"] == 1.0
                  and c["processing"]["qlp_flux"] == "DET_FLUX")
    fit = config["strongest_local_BLS_peak"]
    period, epoch = float(fit["period_days"]), float(fit["transit_epoch_btjd"])
    sector_inputs = [(6, FILES[0][1], "PDCSAP_FLUX", "#2878b5"),
                     (32, FILES[1][1], "PDCSAP_FLUX", "#e07a24"),
                     (98, QLP_FILE, "DET_FLUX", "#2a8f62")]
    width, height = 1800, 1260
    image = Image.new("RGB", (width, height), "white")
    draw = ImageDraw.Draw(image)
    title_font, label_font, small_font = font(34), font(22), font(18)
    draw.text((110, 30), "TIC 4206066 — reported signal B, exploratory fold", fill="#111", font=title_font)
    draw.text((110, 78), f"Post-hoc 10.9–11.3 d BLS: P = {period:.9f} d; T0 = {epoch:.6f} BTJD · relative flux in ppm", fill="#333", font=small_font)

    left, right = 190, width - 90
    x_min, x_max = -6.0, 6.0
    y_min, y_max = -2500.0, 1800.0
    panel_top, panel_h, panel_gap = 150, 270, 55
    xmap = lambda x: left + (x - x_min) / (x_max - x_min) * (right - left)
    for i, (sector, filename, flux_name, color) in enumerate(sector_inputs):
        time, flux, error, _ = read_product(DATA / filename, flux_name, trend_window_days=1.0)
        time, flux, error = bin_curve(time, flux, error)
        phase_hours = ((time - epoch + period / 2) % period - period / 2) * 24
        keep = np.abs(phase_hours) <= 6.0
        phase_hours, flux = phase_hours[keep], flux[keep]
        flux_ppm = (flux - np.median(flux)) * 1e6
        bin_w = 10.0 / 60.0
        ids = np.floor((phase_hours - x_min) / bin_w).astype(int)
        centers, medians = [], []
        for bid in np.unique(ids):
            take = ids == bid
            centers.append(float(np.median(phase_hours[take])))
            medians.append(float(np.median(flux_ppm[take])))

        top = panel_top + i * (panel_h + panel_gap)
        bottom = top + panel_h
        draw.rectangle((left, top, right, bottom), outline="#666", width=2)
        for yv in (-2000, -1000, 0, 1000):
            yy = bottom - (yv - y_min) / (y_max - y_min) * panel_h
            draw.line((left, yy, right, yy), fill="#dddddd", width=1)
            draw.text((left - 92, yy - 12), f"{yv:,}", fill="#444", font=small_font)
        draw.line((xmap(0), top, xmap(0), bottom), fill="#777", width=2)
        draw.text((left, top - 34), f"Sector {sector} · {('QLP' if sector == 98 else 'SPOC')}", fill=color, font=label_font)
        for xh, yp in zip(centers, medians):
            if y_min <= yp <= y_max:
                xx, yy = xmap(xh), bottom - (yp - y_min) / (y_max - y_min) * panel_h
                draw.ellipse((xx-4, yy-4, xx+4, yy+4), fill=color, outline=color)

    bottom = panel_top + 2 * (panel_h + panel_gap) + panel_h
    for xh in range(-6, 7, 2):
        xx = xmap(xh)
        draw.line((xx, panel_top, xx, bottom), fill="#f1f1f1", width=1)
        draw.text((xx - 14, bottom + 2), str(xh), fill="#444", font=small_font)
    draw.text((width // 2 - 100, bottom + 28), "Time from fitted transit center (hours)", fill="#222", font=label_font)
    draw.text((110, height - 34), "Exploratory targeted recovery only. Not a blind significance test, preregistered verdict, or planet confirmation.", fill="#333", font=small_font)
    image.save(OUT / "tic4206066-signal-b-exploratory.png", optimize=True)


def main() -> None:
    draw_m13_preview()
    draw_phase_fold()
    draw_secondary_b()
    print(f"Wrote figures to {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
