from __future__ import annotations

import csv
import json
import math
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable

import numpy as np
from astropy.io import fits
from astropy.time import Time
from astropy.wcs import WCS
from scipy.ndimage import gaussian_filter, maximum_filter


@dataclass
class Frame:
    path: Path
    time: Time
    data: np.ndarray
    wcs: WCS | None = None


@dataclass(frozen=True)
class Detection:
    x: float
    y: float
    flux: float


def parse_time(value: str) -> Time:
    """Parse an ISO-8601 UTC timestamp or an MJD value from a manifest."""
    value = value.strip()
    if not value:
        raise ValueError("empty observation time")
    try:
        numeric = float(value)
    except ValueError:
        try:
            return Time(value, format="isot", scale="utc")
        except ValueError:
            return Time(value, scale="utc")
    return Time(numeric, format="mjd", scale="utc")


def _time_from_fits(header) -> Time | None:
    if header.get("MJD-OBS") is not None:
        return Time(float(header["MJD-OBS"]), format="mjd", scale="utc")
    value = header.get("DATE-OBS")
    if value:
        try:
            return Time(str(value), format="isot", scale="utc")
        except ValueError:
            return Time(str(value), scale="utc")
    return None


def read_frame(path: Path, time_value: str | None = None) -> Frame:
    path = path.expanduser().resolve()
    suffix = path.suffix.lower()
    wcs = None
    if suffix in {".fits", ".fit", ".fts", ".fz"}:
        with fits.open(path, memmap=False) as hdul:
            image_hdu = next((h for h in hdul if getattr(h, "data", None) is not None), None)
            if image_hdu is None:
                raise ValueError(f"no image data found in {path}")
            data = np.asarray(image_hdu.data, dtype=np.float32).squeeze()
            header = image_hdu.header.copy()
            if data.ndim != 2:
                raise ValueError(f"expected a 2-D image in {path}, got shape {data.shape}")
            # Avoid asking Astropy to infer a WCS for ordinary FITS images; doing so
            # can emit misleading date-fix warnings when only MJD-OBS is present.
            if header.get("CTYPE1") and header.get("CTYPE2"):
                try:
                    candidate_wcs = WCS(header)
                    if candidate_wcs.has_celestial:
                        wcs = candidate_wcs.celestial
                except Exception:
                    wcs = None
            time = parse_time(time_value) if time_value else _time_from_fits(header)
    else:
        try:
            from PIL import Image
        except ImportError as exc:  # pragma: no cover - dependency declared in pyproject
            raise RuntimeError("Pillow is required to read PNG/TIFF/JPEG images") from exc
        with Image.open(path) as image:
            data = np.asarray(image.convert("F"), dtype=np.float32)
        time = parse_time(time_value) if time_value else None

    if time is None:
        raise ValueError(f"no observation time found for {path}; add it to the manifest")
    if not np.isfinite(data).any():
        raise ValueError(f"image has no finite pixels: {path}")
    return Frame(path=path, time=time, data=data, wcs=wcs)


def read_manifest(manifest_path: Path) -> list[Frame]:
    manifest_path = manifest_path.expanduser().resolve()
    frames: list[Frame] = []
    with manifest_path.open(newline="", encoding="utf-8-sig") as handle:
        reader = csv.DictReader(handle)
        if not reader.fieldnames or "image" not in reader.fieldnames or "time" not in reader.fieldnames:
            raise ValueError("manifest CSV must have columns named 'image' and 'time'")
        for row_number, row in enumerate(reader, start=2):
            image_name = (row.get("image") or "").strip()
            time_value = (row.get("time") or "").strip()
            if not image_name or not time_value:
                raise ValueError(f"manifest row {row_number} needs both image and time")
            image_path = Path(image_name)
            if not image_path.is_absolute():
                image_path = manifest_path.parent / image_path
            frames.append(read_frame(image_path, time_value))
    if len(frames) < 3:
        raise ValueError("at least three time-separated images are required")
    frames.sort(key=lambda frame: float(frame.time.mjd))
    shape = frames[0].data.shape
    mismatches = [str(f.path) for f in frames if f.data.shape != shape]
    if mismatches:
        raise ValueError("all images must have the same dimensions and be registered/aligned; mismatches: " + ", ".join(mismatches))
    if len({round(float(frame.time.mjd), 10) for frame in frames}) < 3:
        raise ValueError("at least three distinct observation times are required")
    return frames


def detect_sources(data: np.ndarray, threshold_sigma: float = 6.0, max_sources: int = 500) -> list[Detection]:
    """Detect compact positive peaks using a local median background and robust noise estimate."""
    if threshold_sigma <= 0:
        raise ValueError("threshold_sigma must be positive")
    finite = np.isfinite(data)
    if not finite.any():
        return []
    filled = np.where(finite, data, np.nanmedian(data[finite]))
    # Gaussian smoothing is linear-time and scales to megapixel CCD frames. A broad
    # kernel follows gradual sky backgrounds while mostly preserving compact sources.
    background_sigma = max(3.0, min(data.shape) / 100.0)
    background = gaussian_filter(filled, sigma=background_sigma, mode="reflect", truncate=3.0)
    residual = filled - background
    sample = residual[finite]
    center = float(np.median(sample))
    mad = float(np.median(np.abs(sample - center)))
    sigma = 1.4826 * mad
    if not math.isfinite(sigma) or sigma <= 0:
        sigma = float(np.std(sample))
    if not math.isfinite(sigma) or sigma <= 0:
        return []
    peak_map = maximum_filter(residual, size=3, mode="nearest")
    ys, xs = np.nonzero(finite & (residual == peak_map) & (residual > center + threshold_sigma * sigma))
    values = residual[ys, xs]
    order = np.argsort(values)[::-1][:max_sources]
    return [Detection(float(xs[i]), float(ys[i]), float(values[i])) for i in order]


def find_tracks(
    detections: list[list[Detection]],
    times_mjd: list[float],
    *,
    min_detections: int = 3,
    min_speed: float = 0.25,
    max_speed: float = 20.0,
    tolerance_px: float = 2.0,
) -> list[dict]:
    """Link detections along a constant-velocity path in registered pixel coordinates."""
    if len(detections) != len(times_mjd) or len(times_mjd) < 3:
        raise ValueError("detections and times must describe at least three frames")
    if not 3 <= min_detections <= len(times_mjd):
        raise ValueError("min_detections must be between 3 and the number of frames")
    if min_speed < 0 or max_speed <= min_speed or tolerance_px <= 0:
        raise ValueError("require 0 <= min_speed < max_speed and tolerance_px > 0")
    if any(b <= a for a, b in zip(times_mjd, times_mjd[1:])):
        raise ValueError("observation times must be strictly increasing")

    first_i, last_i = 0, len(times_mjd) - 1
    baseline = times_mjd[last_i] - times_mjd[first_i]
    tracks: dict[tuple[int, ...], dict] = {}
    for start_i, start in enumerate(detections[first_i]):
        for end_i, end in enumerate(detections[last_i]):
            dx = end.x - start.x
            dy = end.y - start.y
            speed = math.hypot(dx, dy) / baseline
            if speed < min_speed or speed > max_speed:
                continue
            matched: list[dict | None] = [None] * len(times_mjd)
            matched[first_i] = {"frame": first_i, "x": start.x, "y": start.y, "flux": start.flux}
            matched[last_i] = {"frame": last_i, "x": end.x, "y": end.y, "flux": end.flux}
            matched_indices = [-1] * len(times_mjd)
            matched_indices[first_i] = start_i
            matched_indices[last_i] = end_i
            for frame_i in range(1, last_i):
                fraction = (times_mjd[frame_i] - times_mjd[first_i]) / baseline
                expected_x = start.x + fraction * dx
                expected_y = start.y + fraction * dy
                nearest, nearest_dist = None, float("inf")
                for source_i, source in enumerate(detections[frame_i]):
                    distance = math.hypot(source.x - expected_x, source.y - expected_y)
                    if distance < nearest_dist:
                        nearest, nearest_dist = source_i, distance
                if nearest is not None and nearest_dist <= tolerance_px:
                    source = detections[frame_i][nearest]
                    matched[frame_i] = {"frame": frame_i, "x": source.x, "y": source.y, "flux": source.flux}
                    matched_indices[frame_i] = nearest

            points = [item for item in matched if item is not None]
            if len(points) < min_detections:
                continue
            signature = tuple(matched_indices)
            if signature in tracks:
                continue
            tracks[signature] = {
                "detection_count": len(points),
                "speed_px_per_day": speed,
                "dx_px_per_day": dx / baseline,
                "dy_px_per_day": dy / baseline,
                "start_mjd": times_mjd[first_i],
                "end_mjd": times_mjd[last_i],
                "track": points,
            }
    return sorted(tracks.values(), key=lambda item: (-item["detection_count"], item["speed_px_per_day"]))


def analyze_frames(
    frames: list[Frame],
    *,
    threshold_sigma: float = 6.0,
    max_sources: int = 500,
    min_detections: int = 3,
    min_speed: float = 0.25,
    max_speed: float = 20.0,
    tolerance_px: float = 2.0,
) -> tuple[list[list[Detection]], list[dict]]:
    detections = [detect_sources(frame.data, threshold_sigma, max_sources) for frame in frames]
    times = [float(frame.time.mjd) for frame in frames]
    tracks = find_tracks(
        detections, times, min_detections=min_detections, min_speed=min_speed,
        max_speed=max_speed, tolerance_px=tolerance_px,
    )
    for track in tracks:
        first = track["track"][0]
        wcs = frames[first["frame"]].wcs
        if wcs is not None:
            try:
                sky = wcs.pixel_to_world(first["x"], first["y"])
                track["ra_deg"] = float(sky.ra.deg)
                track["dec_deg"] = float(sky.dec.deg)
            except Exception:
                track["ra_deg"] = track["dec_deg"] = None
        else:
            track["ra_deg"] = track["dec_deg"] = None
    return detections, tracks


def write_candidates(path: Path, tracks: Iterable[dict]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    fields = ["candidate_id", "detection_count", "speed_px_per_day", "dx_px_per_day", "dy_px_per_day", "start_mjd", "end_mjd", "ra_deg", "dec_deg", "track_json"]
    with path.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=fields)
        writer.writeheader()
        for number, track in enumerate(tracks, start=1):
            writer.writerow({
                "candidate_id": f"ST-{number:04d}",
                "detection_count": track["detection_count"],
                "speed_px_per_day": f"{track['speed_px_per_day']:.6f}",
                "dx_px_per_day": f"{track['dx_px_per_day']:.6f}",
                "dy_px_per_day": f"{track['dy_px_per_day']:.6f}",
                "start_mjd": f"{track['start_mjd']:.8f}",
                "end_mjd": f"{track['end_mjd']:.8f}",
                "ra_deg": "" if track["ra_deg"] is None else f"{track['ra_deg']:.8f}",
                "dec_deg": "" if track["dec_deg"] is None else f"{track['dec_deg']:.8f}",
                "track_json": json.dumps(track["track"], separators=(",", ":")),
            })
