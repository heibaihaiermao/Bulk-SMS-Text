# GroupText Phase 2 — Directory UI slice 1

This patch connects the Contacts and Groups destinations to the Phase 2 repository/use-case layer.

## Included

- Contacts directory with live name/phone search.
- Add and edit contact form with the current default-country-aware phone normalizer.
- Multi-group selection when creating or editing a contact.
- Existing normalized phone match reuse through `SaveContactUseCase`.
- Contact details, group membership display, and safe contact deletion confirmation.
- Groups directory with live search and member counts.
- Create, rename, and delete groups.
- Group details with member list, contact details navigation, and a separate remove-from-group action.
- Add existing contacts to a group in one operation.
- Add manually from Group Details; the current group is preselected and successful save returns to Group Details.
- Caller-aware navigation: opening a contact from Group Details pushes the same Contact Details route onto the Groups tab stack, so Back returns to the originating group.
- Hilt ViewModels with lifecycle-aware StateFlow collection.

## Explicitly not included

- Android address-book import or CSV import (Phase 4).
- Audience Builder, ANY/ALL matching, draft persistence, exclusions, or manual audience-only recipients (Phase 3).
- Templates (Phase 4).
- SMS review, SIM readiness workflow, or SMS sending (Phases 5–6).

## Installer behaviour

The installer follows the simple Version 1 style:

- Checks expected files before writing.
- Refuses to overwrite unexpected new-file targets.
- Creates a timestamped backup beside the project directory.
- Writes UTF-8 without BOM.
- Restores existing files and removes newly-created files if installation fails.
- Does not run Git commands, stage files, commit, push, or create a PR.

## Validation

For this UI-only slice, run lint and assembleDebug. The Room repository instrumented tests were already run and passed in the preceding slice; this patch does not change database entities, DAOs, repositories, or migrations. Perform a focused on-device walkthrough of Contacts and Groups.
