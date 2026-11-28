# Features

One folder per feature, named `<NNN>-<slug>` (see `CLAUDE.md`):

```
docs/features/001-catalog-schema/
  intent.md   what and why          (/intent)
  spec.md     behaviour + criteria  (/spec)
  plan.md     ordered tasks         (/plan)
```

Run the stages in order: `/intent <idea>` -> `/spec` -> `/plan` -> `/build-feature`. Each file has a
`Status` line; the product owner sets it to accepted (intent) or Approved (spec, plan) before the next
stage starts.
