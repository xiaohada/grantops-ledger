# This week's targets (actionable)

> Allo / Grants Stack are in maintenance mode. Prefer live data registries and active apps.

## Pick #1 this week (recommended)

**Repo:** [opensource-observer/oss-funding](https://github.com/opensource-observer/oss-funding)  
**Issue:** [#34 Capital allocator wishlist](https://github.com/opensource-observer/oss-funding/issues/34) (`help wanted`)

Unchecked datasets to onboard (CSV + funder YAML per their schema):

- clr.fund (all rounds)
- Giveth
- Ethereum Foundation
- Arbitrum Foundation (extra programs)
- Octant (recent epochs)
- Optimism Gov Grants (extra programs)
- Futarchy experiments

Maintainer note on [#52](https://github.com/opensource-observer/oss-funding/issues/52): prefer **onboarding new datasets** over premature validation/perf work (dataset is still small).

**Fit:** maps cleanly onto `gf_round` / `gf_contribution` / `ops_source` in this ledger. Deliverable = public PR of one funder CSV pack.

## Pick #2 (frontend / product)

**Repo:** [greenpill-dev-guild/green-goods](https://github.com/greenpill-dev-guild/green-goods)  
Work is tracked mainly in **Linear**; GitHub still has open UX/bugs. Confirm scope on Discord before large work. Paid tasks need a written brief.

Examples of open GitHub items (verify still open before starting):

- [#434](https://github.com/greenpill-dev-guild/green-goods/issues/434) polish home dashboard cards
- [#431](https://github.com/greenpill-dev-guild/green-goods/issues/431) assessment loading / deep links
- [#420](https://github.com/greenpill-dev-guild/green-goods/issues/420) public Dune metrics dashboard (data angle)

Guide: https://docs.greengoods.app/builders/how-to-contribute

## Pick #3 (reference only)

**Repo:** [gitcoinco/grants-stack](https://github.com/gitcoinco/grants-stack) — field model for Round/Project; do not expect new bounties.

## Search queries (paste in GitHub)

```text
org:opensource-observer is:issue is:open
repo:opensource-observer/oss-funding label:"help wanted"
org:greenpill-dev-guild is:issue is:open
label:bounty is:issue is:open grant OR funding OR indexer
```

## Success criteria (this week)

1. Fork `oss-funding`, add **one** funder dataset that closes a checkbox on #34, open PR; **or**
2. Ship a CSV→`GfRound` import job in this repo and publish the repo on GitHub.
