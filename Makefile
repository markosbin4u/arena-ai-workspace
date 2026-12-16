PYTHON ?= .venv/bin/python
PIP ?= .venv/bin/pip

.PHONY: setup test check data verify-data reproduce toi270d-data toi270d tic4206066-preregistered-search

setup:
	python3 -m venv .venv
	.venv/bin/python -m pip install --upgrade pip
	$(PIP) install -r requirements-lock.txt
	$(PIP) install --no-build-isolation --no-deps -e .

test:
	$(PYTHON) -m pytest -q

check:
	$(PYTHON) -m compileall -q src scripts tests
	git diff --check

data:
	./scripts/download_m13_demo.sh
	./scripts/download_tess_demo.sh
	./scripts/download_tic4206066_data.sh

verify-data:
	sha256sum -c data/SHA256SUMS

# Rebuild all recorded TIC 4206066 analyses and figures from the public inputs.
# Raw FITS data are downloaded into ignored data paths and are never committed.
reproduce: data verify-data test
	$(PYTHON) scripts/validate_tic4206066.py
	$(PYTHON) scripts/explore_tic4206066_secondary.py
	$(PYTHON) scripts/analyze_tic4206066_robustness.py
	$(PYTHON) scripts/analyze_tic4206066_event_level.py
	$(PYTHON) scripts/make_research_figures.py

# Optional, separate positive-control benchmark on a confirmed multi-planet system.
toi270d-data:
	./scripts/download_toi270d_data.sh

toi270d: toi270d-data
	$(PYTHON) scripts/analyze_toi270d_positive_control.py
	$(PYTHON) scripts/analyze_toi270d_event_times.py

# Run only the preregistered target-wide statistic. This target does not run the
# matched-star/bootstrap null; that requires a separate raw-control ensemble.
tic4206066-preregistered-search:
	./scripts/download_tic4206066_data.sh
	grep 'data/research/tic4206066/' data/SHA256SUMS | sha256sum -c -
	$(PYTHON) scripts/analyze_tic4206066_preregistered_search.py
