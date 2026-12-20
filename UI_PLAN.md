# GroupText UI Plan

## 1. Visual baseline

The approved baseline is the selected GroupText reference image, with the exact 424 × 110 layered teal SVG provided by the user. The SVG spans the full device width. CSS clips it to a shallow header band using `height: clamp(58px, 7.5dvh, 72px)` and `overflow: hidden`, and translates the image by `translateY(-25.5%)` so the lower layered wave details remain visible. The source SVG aspect ratio is preserved. The wave layer uses z-index 3; the scrollable viewport sits above it so content remains legible. Main content starts at 56px from the top using `padding: 56px 20px 28px`.

| Token | Value | Use |
|---|---|---|
| Brand | `#105C57` | Primary action, selected controls, navigation state |
| Brand strong | `#0B514D` | Pressed / hover treatment |
| Brand soft | `#EAF5F3` | Selected template and subtle selected surfaces |
| Main text | `#17212B` | Headings and primary content |
| Secondary text | `#667485` | Descriptions, metadata, phone numbers |
| Border | `#E3E9EC` | Dividers, fields, card outlines |
| Page surface | `#FFFFFF` | Main interface background |
| Soft surface | `#F7F9FA` | Shelves, secondary controls |
| Success / error | `#18844A` / `#D64545` | Send outcomes and audience adjustments |

Typography uses a system-first sans-serif stack so the prototype remains self-contained. Spacing, heading hierarchy, card density, subtle shadows, rounded corners, hover lift, focus rings, and the restrained icon treatment follow the reference.

## 2. Reusable visual components

| Component | Responsibility |
|---|---|
| `WaveHeader` | Reusable edge-to-edge layered teal header. Source asset: `assets/top-wave.svg`; shallow clipped viewport with the SVG shifted upward, preserving its native aspect ratio. |
| `StatusBar` | Android-style time and device indicators. |
| `PageHeading` | Main title, back control, and optional action, with reserved space for the pinned Settings shortcut. |
| `GlobalSettingsShortcut` | Fixed upper-right Settings action shared by all screens. |
| `GroupPicker` | Reusable checkbox-based multi-select group assignment used by manual contact creation. |
| `BottomNavigation` | New Message, Contacts, Groups, Templates. |
| `MessageComposer` | Draft text, character count, and estimated SMS segments. |
| `SavedTemplateShelf` | Horizontal preview strip; arrow navigates to the dedicated Saved Templates picker screen. |
| `RecipientSummary` | Unique count, manual additions, exclusions, and one navigation arrow. |
| `PrimaryAction` | Teal full-width action, including Review and Send. |
| `DataRow` / `ContactRow` | Consistent text-first directory and list rows. |
| `StatusPill` | Compact group, source, validation, and send status labels. |
| `SearchField` / `FilterChip` | Search, filter, and sort controls. |

Icons are reusable inline SVG symbols in `index.html`. No external icon service is required. The wave is an independent SVG asset. The current visual language does not require paper texture, torn-paper edges, or other raster textures.

## 3. Screen map in the prototype

| Screen | Main purpose |
|---|---|
| New Message | Compose a message, browse the saved-template carousel or open the dedicated Saved Templates picker, inspect the audience, then review and continue. |
| Select Audience | Select groups, choose OR/AND, and inspect one unified recipient list. |
| Add Recipient | Enter a name and number manually first, or add an existing contact from the directory below. Optional saved-contact group assignment supports multiple groups. |
| Add Group Member Manually | Create a shared contact, add it to the current group, and optionally assign additional groups. |
| Contacts | Search the shared contact directory and start contact/import actions. |
| Contact Details | Inspect contact information and current group memberships. |
| Manage Groups | Change one contact's group memberships without duplicating the contact. |
| Add / Edit Contact | Create or update a contact record. |
| Import Contacts | Choose phone contact import or CSV import. |
| Phone Contacts | Select multiple sample device contacts. |
| Import CSV | Select a local CSV file or load the sample preview. |
| CSV Preview | Edit rows, remove rows, select rows, review invalid/duplicate numbers, and assign groups per row. |
| Groups | Browse, search, and create groups. |
| Group Details | View members, open Contact Details by tapping a member, add members from Contacts or manually, rename, and delete a group. The group title appears only once. |
| Saved Templates | Search and select a saved template from Favourites or All Templates; selecting one returns to New Message with the draft populated. |
| Templates | Search saved templates, manage favourites, and open the editor. |
| Template Editor | Create or update template name, body, and favourite state. |
| Review and Confirm | Read-only message, audience summary, SIM method, and recipient-count send action. |
| Sending Messages | Simulated per-recipient progress and cancel-remaining behaviour. |
| Batch Results | Successful/failed/cancelled summary and retry-failed action. |
| Recent Sends | Inspect locally retained batch summaries. |
| Settings | SMS preference placeholders, country default, appearance, and prototype information. |

## 4. State and behaviour rules

- The message draft is independent from audience selection. Navigating between screens does not clear either state.
- Selecting a template copies its content into the current draft. Editing the draft does not update the saved template.
- The Saved Templates arrow opens a dedicated Saved Templates picker screen. The picker groups favourites and all remaining saved templates, supports search and favourite toggling, and returns to New Message after a template is selected.
- The homepage recipient summary has one arrow as its entry point. Do not add a second View / Edit Recipients button on the homepage.
- A first-use or just-sent homepage starts with an empty message and an empty audience. Show a short empty recipient prompt and a Select Recipients action; disable Review and Send until both message and audience are valid. After a normal batch is completed and the user selects Done, clear the composition and audience while retaining the batch record.
- The Select Audience screen uses a clearly visible Add Recipient button. On Add Recipient, the manual form appears before the existing contact search. Manually entered recipients can be added to the current audience only, or also saved in the shared Contacts directory. When saving to Contacts is selected, show a checkbox multi-select for optional group assignments. The standalone Add Contact form also supports multiple group assignments. Audience-only records do not appear in the shared Contacts directory.
- Added and Excluded indicators are derived from the active unique audience candidates. Do not count stale exclusions that are not in the current candidate set. Excluded recipients remain legible and their names are never struck through.
- Group selection, OR/AND switching, recipient filters, and include/exclude checkboxes update their affected controls and counts in place; they must not rebuild the entire screen.
- The top-level Contacts, Groups, and Templates pages use explicit text buttons for Add Contact, Create Group, and Create Template. The Create Template button appears above the search field, consistent with the other management pages.
- Add Group Members includes both selecting existing contacts and an Add Manually route. Manual creation adds the person to the shared Contacts directory and the active group, with optional additional group memberships.
- Tapping a contact row from Group Details opens the same Contact Details screen used by the Contacts directory; the remove-from-group action remains independent.
- Group Details shows the group name in its page heading only; the next line shows the member count without repeating the name.
- A shared Settings icon is pinned to the upper-right corner in the common screen shell, so it remains in the same position as content scrolls or the user changes pages.
- The empty audience state uses a compact explanatory panel and a full-width teal Select Recipients primary action. Do not duplicate these actions with a plus icon in the top-right corner.
- The Cancel Remaining action on Sending Messages is anchored to the bottom of the scroll viewport so it remains reachable while the status list scrolls.
- Recent Sends rows use the first few words of the sent message as their primary label. Batch Details displays the complete original message content.
- Back navigation uses an entry stack. A Batch Details page returns to the page from which it was opened (the homepage or Recent Sends), rather than using one hard-coded destination.
- The audience group selector uses additional left/right inset and taller rows so checkboxes and labels do not sit close to the list-card border.
- The content starts at 56px from the top of the device viewport. The decorative SVG is not allowed to push the content lower. The `wave-header` and `screen-content` sizing and positioning follow the approved CSS values.
- Group matching is calculated using the selected OR or AND condition. Manual additions are merged into the group result. Exclusions are applied last.
- The unique audience count is based on normalized phone numbers. The same number cannot appear twice in the resulting audience.
- Excluded recipients remain visible in the unified recipient list and can be included again.
- CSV group assignments are stored per row. Confirming an import reuses a matching contact and adds only missing group memberships.
- Review shows the message as read-only and states the recipient count in the send action.
- The prototype send flow is simulated. Retry includes only recipients that failed in the preceding batch.

## 5. Suggested native Android component mapping

When moving from the HTML prototype to the native app, keep the same visual and interaction boundaries:

- `AppScaffold`: status/header region, scrollable content, and bottom navigation.
- `WaveHeader`: reusable decorative SVG/vector header.
- `MessageComposerCard`, `SavedTemplateShelf`, `RecipientSummary`, `PrimaryAction`.
- `AudienceGroupSelector`, `MatchModeSelector`, `RecipientList`, `RecipientSourceLabel`.
- `ContactList`, `ContactEditor`, `GroupList`, `GroupMemberEditor`.
- `CsvImportPreview` with editable row state and per-row group assignments.
- `TemplateList`, `TemplateEditor`, `ReviewSummary`, `SendProgress`, `BatchResult`.

For production, connect these UI states to the local persistence layer and Android Contacts Provider. Keep carrier SMS submission behind a separate sending service using the approved Android API and permission flow. The HTML prototype does not implement Android permissions, SIM access, `SmsManager`, durable contact storage, or delivery callbacks.

## 6. Validation sequence

1. Review visual hierarchy and scrolling at 360–430 dp widths and at the Galaxy S20's normal text scale.
2. Verify template insertion and draft preservation.
3. Test audience count consistency for OR, AND, manual additions, exclusions, and duplicate numbers.
4. Test existing-contact matching and per-row group assignments in CSV preview.
5. Verify Review and Confirm is read-only and the send action includes the exact recipient count.
6. Map the approved HTML components to native Android components and test with Android accessibility settings.


## Settings preferences and fixed header layer

The light appearance is the only supported visual mode in this concept. Settings provides a default outgoing SIM selector and a default country selector. The selected preferences persist locally in the HTML prototype. The SIM options are illustrative only; native Android implementation must enumerate the device's active SIM subscriptions. The default country calling code is applied to manually entered local numbers and CSV numbers that do not already use an international prefix. The wave, status bar, and fixed back/settings controls remain above the scrollable content; the control layer is transparent and does not obscure the wave.
