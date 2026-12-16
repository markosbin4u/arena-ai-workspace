from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

from .core import analyze_frames, read_manifest, write_candidates
from .transit import search_tls, search_transits, write_result


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="skytrack",
        description="Screen astronomical image sequences or light curves for candidate signals.",
    )
    subparsers = parser.add_subparsers(dest="command", required=True)

    scan = subparsers.add_parser("scan", help="detect and link moving sources in aligned image sequences")
    scan.add_argument("manifest", type=Path, help="CSV with image,time columns (time is ISO UTC or MJD)")
    scan.add_argument("--output", type=Path, default=Path("candidates.csv"), help="output candidate table")
    scan.add_argument("--threshold", type=float, default=6.0, help="source detection threshold in robust noise sigmas (default: 6)")
    scan.add_argument("--max-sources", type=int, default=500, help="brightest detections retained per image (default: 500)")
    scan.add_argument("--min-detections", type=int, default=3, help="minimum number of frames a candidate must appear in (default: 3)")
    scan.add_argument("--min-speed", type=float, default=0.25, help="minimum motion in pixels/day (default: 0.25)")
    scan.add_argument("--max-speed", type=float, default=20.0, help="maximum motion in pixels/day (default: 20)")
    scan.add_argument("--tolerance", type=float, default=2.0, help="track-linking radius in pixels (default: 2)")

    transit = subparsers.add_parser("transit", help="run a Box Least Squares search on a TESS/Kepler light-curve FITS file")
    transit.add_argument("lightcurve", type=Path, nargs="+", help="one or more FITS light curves containing TIME and a flux column")
    transit.add_argument("--min-period", type=float, default=0.5, help="minimum trial period in days (default: 0.5)")
    transit.add_argument("--max-period", type=float, default=15.0, help="maximum trial period in days (default: 15)")
    transit.add_argument("--frequency-factor", type=float, default=1.0, help="BLS frequency grid factor (smaller is finer; default: 1)")
    transit.add_argument("--bin-minutes", type=float, default=10.0, help="bin photometry before BLS to speed up searches (default: 10; zero disables)")
    transit.add_argument("--tls", action="store_true", help="also run Transit Least Squares (install the research extra)")
    transit.add_argument("--output", type=Path, help="optional JSON file for the strongest signal")
    return parser


def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    try:
        if args.command == "transit":
            result = search_transits(
                args.lightcurve,
                min_period=args.min_period,
                max_period=args.max_period,
                frequency_factor=args.frequency_factor,
                bin_minutes=args.bin_minutes,
            )
            if args.tls:
                result["tls"] = search_tls(
                    args.lightcurve,
                    min_period=args.min_period,
                    max_period=args.max_period,
                    bin_minutes=args.bin_minutes,
                )
            if args.output:
                write_result(args.output, result)
            print(json.dumps(result, indent=2))
            print("A BLS/TLS peak is only a transit-like signal; it is not proof of a planet.")
            return 0

        frames = read_manifest(args.manifest)
        detections, tracks = analyze_frames(
            frames,
            threshold_sigma=args.threshold,
            max_sources=args.max_sources,
            min_detections=args.min_detections,
            min_speed=args.min_speed,
            max_speed=args.max_speed,
            tolerance_px=args.tolerance,
        )
        write_candidates(args.output, tracks)
    except (OSError, ValueError, RuntimeError, ImportError) as exc:
        print(f"skytrack: error: {exc}", file=sys.stderr)
        return 2

    print(f"Read {len(frames)} images; detections per frame: {', '.join(map(str, (len(d) for d in detections)))}")
    print(f"Found {len(tracks)} moving-source candidate track(s). Results: {args.output}")
    print("These are screening candidates, not confirmed planets. Verify each against astrometry, image artifacts, and independent observations.")
    return 0


if __name__ == "__main__":  # pragma: no cover
    raise SystemExit(main())
