## Why

Tapping a verb in the list does nothing, and the tablet right pane is a placeholder. Verb details (Screen 2) is where a
user reads a verb's meaning, synonyms and full conjugation.

Requirements: [Notion](https://app.notion.com/p/VerbeClair-requirements-3f1d02620bc1804180a7f241233fdacb) section 7
(D-1…D-16), section 5 (NV-2, NV-3, NV-4), L-11, A-3, N-2…N-6, N-14, N-15, N-17, SY-11. API:
[Notion](https://app.notion.com/p/VerbeClair-API-3f1d02620bc18082b1d7d0bad9581b31), *Get verb details*.

## What Changes

- New Verb details screen for phone portrait, phone landscape and tablet, in light and dark: header, synonym chips,
  conjugation by mood and tense, favourite, test button and last score, "verb no longer available" state, and the
  English fallback tag in a Romanian app.
- Conjugated forms are built from their parts by the API rules, with the ending highlighted.
- Navigation: a list tap opens details on phones, synonyms open further details with back history, and tapping the
  selected Verbs tab returns to the list. On tablets the details open in the list's right pane.
- The local verb database can be observed for one verb, so open details follow data changes and deletion.

Not in this change:
- **D-13 (listen to a form)** and the X-08 "no French voice" state: a follow-up change. The speaker icons that Figma
  draws on every row are left out until then.
- Romanian translation data (A-11). Only the D-16 English fallback is built.
- Test setup (Screen 4). The test button reports the verb and nothing else, as on the list.
- Per-tab back stacks for Tests and Settings (NV-2), until those screens exist.
- Recording seen verbs (AD-1), which comes with ads.

## Capabilities

### New Capabilities
- `verb-details-screen`: what Screen 2 shows, how forms are written, its states, layouts and navigation.

### Modified Capabilities
- `verb-list-screen`: opening a verb, the tablet right pane, and re-tapping the Verbs tab.
- `verb-data`: reading and observing the details of one verb.
- `design-system-components`: app bar, mood header, conjugation row, tense card, synonym chip, language fallback tag.
- `continuous-integration`: coverage floors; a module measured from its device tests is checked by the device tests job,
  and a new module starts at 80 %.
- `agent-quality-gates`: the push check and `/finalize` also check the device coverage floor after the device tests.

## Impact

- New module `:feature:verbdetails`.
- `:core:domain`, `:core:data`, `:core:database`: details model, form text builder, observed read. No schema change.
- `:core:designsystem`: new components; its resources become public. The theme's text styles now keep their full line height, so text on the existing
  verb list screen is a few dp taller. `:core:presentation`: labels shared by both features.
- `:feature:verblist`: draws only the list pane and the no-verb right pane; the details pane is the app's; labels move out.
- `:shared`: the Verbs stack as a list-detail scaffold, and Koin wiring. New dependencies: the material3 adaptive layout and navigation artifacts.

Figma screens (preview comments use these URLs):

| Frame | Light | Dark |
|---|---|---|
| D-01 terminer, top | [12-486](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486) | [13-1092](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092) |
| D-02 aller, scrolled | [12-559](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-559) | [13-1136](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1136) |
| D-03 s'appeler | [12-615](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-615) | [13-1169](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1169) |
| D-04 payer | [12-667](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-667) | [13-1198](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1198) |
| D-05 falloir | [12-717](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-717) | [13-1225](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1225) |
| D-06 verb no longer available | [12-780](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-780) | [13-1269](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1269) |
| D-07 English fallback | [152-15587](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15587) | [154-16442](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=154-16442) |
| PL-02 landscape | [87-9815](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=87-9815) | [90-12124](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12124) |
| TP-01 tablet portrait, terminer | [88-744](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=88-744) | [90-12250](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12250) |
| TL-01 tablet landscape, terminer | [89-1153](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=89-1153) | [90-12336](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12336) |
| TP-05 tablet portrait, falloir | [110-14196](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14196) | [110-14614](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14614) |
| TL-05 tablet landscape, falloir | [110-14684](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14684) | [110-15080](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-15080) |

Figma components:

- Components page: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=3-64
- App bar: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-56
- Mood header: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-60
- Conjugation row: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
- Tense card: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-72
- Chip: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=5-101
- Synonym chip: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=5-100
- Language fallback tag: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15346
- Empty state: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-135
- Button: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=5-89
- Snackbar: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-144
- Screens page: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=3-65
